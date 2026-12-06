// PVSR Music — inicialização dos motores de decifra de assinatura do YouTube.
//
// Os motores (Rhino e QuickJS) vivem nos módulos :morideobfuscator e
// :morideobfuscator-quickjs e entram por dependência Gradle; aqui só se
// registram as fábricas deles no CipherBridge (API pública de :cipher-api)
// e se escolhe o QuickJS como preferido, com fallback automático para o
// Rhino. Sem isso, nenhum stream do YouTube Music resolve (o player
// precisa decifrar a assinatura da URL).
package br.com.pvsr.music.cipher

import android.content.Context
import moe.rukamori.archivetune.cipher.CipherBridge
import moe.rukamori.archivetune.cipher.CipherEngineType
import moe.rukamori.archivetune.innertube.YouTube
import moe.rukamori.archivetune.obfuscator.MoriCipherConfig
import moe.rukamori.archivetune.obfuscator.MoriCipherRuntime
import moe.rukamori.archivetune.obfuscator.MoriPlayerScriptProvider
import moe.rukamori.archivetune.obfuscator.MoriRhinoCipherAdapter
import moe.rukamori.archivetune.obfuscator.quickjs.QuickJsCipher
import moe.rukamori.archivetune.obfuscator.quickjs.QuickJsCipherAdapter
import moe.rukamori.archivetune.obfuscator.quickjs.asQuickJsProvider
import java.io.File

object CipherInit {
    @Volatile
    private var initialized = false

    @Synchronized
    fun init(context: Context) {
        if (initialized) {
            CipherBridge.selectEngine(CipherEngineType.QUICKJS)
            return
        }
        val appContext = context.applicationContext
        val cacheDir = File(appContext.noBackupFilesDir, "mori_cipher")

        CipherBridge.registerFactory(CipherEngineType.RHINO) {
            MoriCipherRuntime.initialize(
                MoriCipherConfig(
                    cacheDirectory = cacheDir,
                    proxyProvider = { YouTube.streamProxy },
                ),
            )
            MoriRhinoCipherAdapter()
        }

        CipherBridge.registerFactory(CipherEngineType.QUICKJS) {
            val provider = MoriPlayerScriptProvider(
                cacheDirectory = cacheDir,
                proxyProvider = { YouTube.streamProxy },
            )
            val cipher = QuickJsCipher(
                context = appContext,
                playerScriptProvider = provider.asQuickJsProvider(),
            )
            QuickJsCipherAdapter(cipher)
        }

        CipherBridge.selectEngine(CipherEngineType.QUICKJS)
        initialized = true
    }
}
