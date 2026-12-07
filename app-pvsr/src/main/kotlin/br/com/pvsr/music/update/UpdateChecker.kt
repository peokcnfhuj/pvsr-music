package br.com.pvsr.music.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.util.Log
import androidx.core.content.FileProvider
import br.com.pvsr.music.BuildConfig
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray

/**
 * Aviso de atualização dentro do app: consulta as releases do GitHub
 * (peokcnfhuj/pvsr-music), procura a mais recente com APK do PVSR Music
 * (app-pvsr-*.apk), compara com a versão instalada e, se houver versão
 * nova, oferece baixar e instalar por cima — sem desinstalar.
 *
 * Nunca trava o app: qualquer falha de rede ou de leitura só retorna
 * null (sem aviso). O aviso aparece no máximo uma vez por versão
 * (quem toca em "Depois" não vê de novo aquela versão).
 */
data class AppUpdate(
    val version: String,
    val tag: String,
    val downloadUrl: String,
    val fileName: String,
)

object UpdateChecker {
    private const val TAG = "PVSRUpdate"
    private const val RELEASES_URL =
        "https://api.github.com/repos/peokcnfhuj/pvsr-music/releases?per_page=20"
    private const val PREFS = "pvsr_update"
    private const val KEY_DISMISSED_VERSION = "dismissed_version"

    /** Retorna a atualização disponível, ou null se não houver / falhar. */
    suspend fun checkForUpdate(): AppUpdate? = withContext(Dispatchers.IO) {
        try {
            val connection = (URL(RELEASES_URL).openConnection() as HttpURLConnection).apply {
                connectTimeout = 10_000
                readTimeout = 10_000
                setRequestProperty("Accept", "application/vnd.github+json")
            }
            if (connection.responseCode != HttpURLConnection.HTTP_OK) return@withContext null
            val body = connection.inputStream.bufferedReader().use { it.readText() }
            connection.disconnect()
            val releases = JSONArray(body)
            for (i in 0 until releases.length()) {
                val release = releases.getJSONObject(i)
                val assets = release.optJSONArray("assets") ?: continue
                for (j in 0 until assets.length()) {
                    val asset = assets.getJSONObject(j)
                    val name = asset.optString("name")
                    if (!name.startsWith("app-pvsr-") || !name.endsWith(".apk")) continue
                    val downloadUrl = asset.optString("browser_download_url")
                    if (downloadUrl.isBlank()) continue
                    val tag = release.optString("tag_name")
                    val version = tag.removePrefix("v").removeSuffix("-app-pvsr")
                    if (version.isBlank()) continue
                    // A lista vem da mais recente para a mais antiga: se a
                    // mais recente com APK do PVSR não for mais nova que a
                    // instalada, não há atualização.
                    if (!isNewerVersion(version, BuildConfig.VERSION_NAME)) {
                        return@withContext null
                    }
                    return@withContext AppUpdate(
                        version = version,
                        tag = tag,
                        downloadUrl = downloadUrl,
                        fileName = name,
                    )
                }
            }
            null
        } catch (e: Exception) {
            Log.w(TAG, "Falha ao verificar atualização", e)
            null
        }
    }

    /** "1.1.0" > "1.0.0"? Compara número por número (1.10 > 1.9). */
    fun isNewerVersion(remote: String, local: String): Boolean {
        val r = remote.split(".").map { it.toIntOrNull() ?: 0 }
        val l = local.split(".").map { it.toIntOrNull() ?: 0 }
        val size = maxOf(r.size, l.size)
        for (i in 0 until size) {
            val rv = r.getOrElse(i) { 0 }
            val lv = l.getOrElse(i) { 0 }
            if (rv != lv) return rv > lv
        }
        return false
    }

    fun wasDismissed(context: Context, version: String): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_DISMISSED_VERSION, null) == version

    fun markDismissed(context: Context, version: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY_DISMISSED_VERSION, version).apply()
    }

    /** Baixa o APK para a pasta de downloads do app. Null se falhar. */
    suspend fun downloadApk(context: Context, update: AppUpdate): File? =
        withContext(Dispatchers.IO) {
            try {
                val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
                    ?: context.cacheDir
                val file = File(dir, update.fileName)
                val connection =
                    (URL(update.downloadUrl).openConnection() as HttpURLConnection).apply {
                        connectTimeout = 15_000
                        readTimeout = 60_000
                        instanceFollowRedirects = true
                    }
                if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                    return@withContext null
                }
                connection.inputStream.use { input ->
                    FileOutputStream(file).use { output -> input.copyTo(output) }
                }
                connection.disconnect()
                if (!file.exists() || file.length() == 0L) return@withContext null
                file
            } catch (e: Exception) {
                Log.w(TAG, "Falha ao baixar APK", e)
                null
            }
        }

    /** Abre o instalador do sistema para o APK baixado. O Android pede
     *  para permitir "instalar apps desconhecidos" na primeira vez. */
    fun installApk(context: Context, apk: File) {
        val uri: Uri = FileProvider.getUriForFile(
            context,
            "${BuildConfig.APPLICATION_ID}.fileprovider",
            apk,
        )
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(intent)
    }
}
