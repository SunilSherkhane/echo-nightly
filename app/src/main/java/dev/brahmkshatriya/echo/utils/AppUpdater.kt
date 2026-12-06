package dev.brahmkshatriya.echo.utils

import android.content.Context
import android.os.Build
import dev.brahmkshatriya.echo.BuildConfig
import dev.brahmkshatriya.echo.R
import dev.brahmkshatriya.echo.common.helpers.ContinuationCallback.Companion.await
import dev.brahmkshatriya.echo.common.models.Message
import dev.brahmkshatriya.echo.di.App
import dev.brahmkshatriya.echo.utils.ContextUtils.appVersion
import dev.brahmkshatriya.echo.utils.ContextUtils.getTempFile
import dev.brahmkshatriya.echo.utils.Serializer.toData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import okhttp3.OkHttpClient
import okhttp3.Request
import okio.use
import java.io.File
import java.util.zip.ZipFile

object AppUpdater {

    private val client = OkHttpClient()

    @Suppress("KotlinConstantConditions")
    suspend fun updateApp(app: App): File? {
        val throwableFlow = app.throwFlow
        val messageFlow = app.messageFlow
        val githubRepo = app.context.getString(R.string.app_github_repo)
        val appType = BuildConfig.BUILD_TYPE
        val version = appVersion()

        val url = try {
            when (appType) {
                "stable" -> {
                    val currentVersion = version.substringBefore('_')
                    val updateUrl = "https://api.github.com/repos/$githubRepo/releases"
                    getGithubUpdateUrl(currentVersion, updateUrl, client)
                }

                "nightly" -> {
                    val hash = version.substringBefore("(").substringAfter('_')
                    val id = getGithubWorkflowId(hash, githubRepo, client)
                    "https://nightly.link/$githubRepo/actions/runs/$id/artifact.zip"
                }

                else -> null
            }
        } catch (e: Exception) {
            reportUpdateError(app, e)
            null
        }
        val downloadUrl = url ?: return null

        messageFlow.emit(
            Message(
                app.context.run {
                    getString(R.string.downloading_update_for_x, getString(R.string.app_name))
                }
            )
        )
        return try {
            val download = downloadUpdate(app.context, downloadUrl, client).getOrThrow()
            if (appType == "stable") download else unzipApk(download)
        } catch (e: Exception) {
            reportUpdateError(app, e)
            null
        }
    }

    private suspend fun reportUpdateError(app: App, error: Throwable) {
        val detail = if (error is UpdateException) error.cause?.message else error.message
        app.throwFlow.emit(error)
        app.messageFlow.emit(
            Message(
                app.context.getString(
                    R.string.update_failed,
                    detail ?: error.javaClass.simpleName
                )
            )
        )
    }

    private val githubRegex = Regex("""https://api[.](?:github)[.](?:com)/repos/([^/]+)/([^/]+)/""")
    suspend fun getGithubUpdateUrl(
        currentVersion: String,
        updateUrl: String,
        client: OkHttpClient
    ) = run {
        val (user, repo) = githubRegex.find(updateUrl)?.destructured
            ?: throw Exception("Invalid Github URL")
        val url = "https://api.github.com/repos/$user/$repo/releases/latest"
        val request = Request.Builder().url(url).build()
        val res = runCatching {
            client.newCall(request).await().use {
                it.body.string().toData<GithubReleaseResponse>()
            }.getOrThrow()
        }.getOrElse {
            throw Exception("Failed to fetch latest release", it)
        }
        if (res.tagName != currentVersion) {
            res.assets.sortedByDescending {
                it.name.contains(Build.SUPPORTED_ABIS.first())
            }.firstOrNull {
                it.name.endsWith("apk")
            }?.browserDownloadUrl ?: throw Exception("No EApk assets found")
        } else {
            null
        }
    }

    private suspend fun getGithubWorkflowId(
        hash: String,
        githubRepo: String,
        client: OkHttpClient
    ): Long {
        val url =
            "https://api.github.com/repos/$githubRepo/actions/workflows/nightly.yml/runs?per_page=100&conclusion=success"
        val request = Request.Builder().url(url).build()
        val body = client.newCall(request).await().use { it.body?.string() }
            ?: throw Exception("Empty response from GitHub API")
        val run = body.toData<GithubRunsResponse>().getOrThrow().workflowRuns
            .firstOrNull { it.sha.take(7) == hash }
            ?: throw Exception("No successful nightly build for commit $hash")
        return run.id
    }

    @Serializable
    data class GithubReleaseResponse(
        @SerialName("tag_name")
        val tagName: String,
        @SerialName("created_at")
        val createdAt: String,
        val assets: List<Asset>
    ) {
        @Serializable
        data class Asset(
            val name: String,
            @SerialName("browser_download_url")
            val browserDownloadUrl: String
        )
    }

    @Serializable
    data class GithubRunsResponse(
        @SerialName("workflow_runs")
        val workflowRuns: List<Run>
    ) {
        @Serializable
        data class Run(
            val id: Long,
            @SerialName("head_sha")
            val sha: String,
        )
    }

    suspend fun downloadUpdate(
        context: Context,
        url: String,
        client: OkHttpClient
    ) = runIOCatching {
        val request = Request.Builder().url(url).build()
        client.newCall(request).await().use { response ->
            if (!response.isSuccessful) {
                throw Exception("Update download failed (HTTP ${response.code})")
            }
            val body = response.body
                ?: throw Exception("Update download failed: empty response")
            val file = context.getTempFile()
            body.byteStream().use { input ->
                file.outputStream().use { output -> input.copyTo(output) }
            }
            file
        }
    }

    private fun unzipApk(file: File): File {
        val header = ByteArray(2)
        val headerRead = file.inputStream().use { it.read(header) }
        if (headerRead < 2 || header[0] != 'P'.code.toByte() || header[1] != 'K'.code.toByte()) {
            throw Exception("Update is not a valid APK or zip archive")
        }
        ZipFile(file).use { zip ->
            val apkEntry = zip.entries().asSequence().firstOrNull {
                !it.isDirectory && it.name.endsWith(".apk", ignoreCase = true)
            }
            if (apkEntry != null) {
                val apkFile = File.createTempFile("temp", ".apk", file.parentFile!!)
                zip.getInputStream(apkEntry).use { input ->
                    apkFile.outputStream().use { output -> input.copyTo(output) }
                }
                return apkFile
            }
            val entries = zip.entries().asSequence().map { it.name }.toList()
            val isApk = entries.any { it == "AndroidManifest.xml" } && entries.any { it.endsWith(".dex") }
            if (isApk) return file
            throw Exception("No APK file found in the update")
        }
    }

    suspend fun getUpdateFileUrl(
        currentVersion: String,
        updateUrl: String,
        client: OkHttpClient
    ) = runIOCatching {
        if (updateUrl.isEmpty()) return@runIOCatching null
        if (updateUrl.startsWith("https://api.github.com/repos/")) {
            getGithubUpdateUrl(currentVersion, updateUrl, client)
        } else {
            throw Exception("Unsupported update url")
        }
    }

    private suspend fun <T> runIOCatching(
        block: suspend () -> T
    ) = withContext(Dispatchers.IO) {
        runCatching { runCatching { block() }.getOrElse { throw UpdateException(it) } }
    }

    class UpdateException(override val cause: Throwable) : Exception(cause) {
        override val message: String
            get() = "Update failed: ${cause.message}"
    }
}