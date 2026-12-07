// Módulo :app-pvsr — PVSR Music novo, do zero (opção B: dentro do fork).
// Adaptado do scaffold de ~/workspace/pvsr-music-app/ (Fase 0).
//
// Regra de ouro deste módulo: os motores são referenciados NO LUGAR, por
// dependência Gradle — nenhum arquivo de motor foi copiado para cá (a cópia
// foi barrada por segurança e não pode ser tentada de novo, por nenhum
// caminho). O módulo :app atual (rebrand) não é tocado por este arquivo.
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
}

android {
    namespace = "br.com.pvsr.music"
    // SDK 37: igual ao :app e ao plano. O runner do GitHub Actions traz a
    // 37 pré-instalada (foi assim que o build do rebrand compilou). O
    // scaffold local usava 36 porque a 37 não existe para download (404).
    compileSdk = 37

    defaultConfig {
        applicationId = "br.com.pvsr.music"
        minSdk = 26
        targetSdk = 37
        versionCode = 2
        versionName = "1.1.0"
    }

    buildTypes {
        debug {
            // Testes lado a lado com o rebrand (decisão do Reis): o app de
            // teste instala como br.com.pvsr.music.dev — o debug do rebrand
            // é br.com.pvsr.music.debug, então os dois cabem juntos.
            applicationIdSuffix = ".dev"
            versionNameSuffix = "-dev"
        }
        release {
            // Release assinado com a chave FIXA de lançamento (segredos
            // PVSR_KEYSTORE_BASE64, PVSR_KEY_ALIAS, PVSR_KEYSTORE_PASSWORD
            // e PVSR_KEY_PASSWORD no GitHub — workflow release-pvsr-app.yml).
            // A assinatura fixa é o que permite atualizar o app por cima,
            // sem desinstalar (a chave debug muda a cada runner e o Android
            // recusa a atualização). Quem tem o debug instalado
            // (br.com.pvsr.music.dev) precisa desinstalar UMA vez para
            // migrar para este release (br.com.pvsr.music); depois disso,
            // as atualizações instalam por cima. O módulo do rebrand (:app)
            // não é mais distribuído, então o release é deste módulo.
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    buildFeatures {
        compose = true
        // Necessário para o UpdateChecker.kt (usa BuildConfig.VERSION_NAME):
        // no AGP atual a classe BuildConfig só é gerada com isto ligado.
        buildConfig = true
    }

    lint {
        warningsAsErrors = false
        abortOnError = false
    }
}

// AGP 9 (9.2.1): o plugin org.jetbrains.kotlin.android não existe mais —
// o suporte a Kotlin vem embutido no AGP. Mesmo padrão do :app, que compila.
kotlin {
    jvmToolchain(21)
}

dependencies {
    // UI nova (Compose) — mesmos aliases do :app.
    implementation(libs.activity)
    implementation(libs.compose.runtime)
    implementation(libs.compose.foundation)
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.util)
    implementation(libs.material3)
    // Tema de Views do app (Theme.Material3.DayNight.NoActionBar, pai do
    // Theme.PVSRMusic em themes.xml) — vem do Material Components, NÃO do
    // material3 do Compose. Sem ele o AAPT falha em processDebugResources.
    implementation(libs.google.material)
    implementation(libs.navigation)
    implementation(libs.viewmodel.compose)
    implementation(libs.lifecycle.runtime.compose)
    compileOnly("androidx.compose.ui:ui-tooling-preview:${libs.versions.compose.get()}")
    debugImplementation("androidx.compose.ui:ui-tooling-preview:${libs.versions.compose.get()}")

    // Reprodução de áudio (Media3) — ExoPlayer + sessão de mídia para tocar
    // em segundo plano, notificação e controles de fone.
    implementation(libs.media3)
    implementation(libs.media3.session)

    // Capas reais (Coil 3) — as capas chegam por URL nos dados do
    // YouTube Music / Spotify; sem ele só haveria gradiente.
    implementation(libs.coil)
    implementation(libs.coil.network.okhttp)

    // Cofre dos cookies de login (sp_dc, cookie do YouTube, poToken) —
    // nunca em texto aberto, como exige o PLANO.md.
    implementation("androidx.security:security-crypto:1.1.0-alpha07")

    // Ktor direto (como no :app): os motores declaram o Ktor como
    // implementation, então o PvsrApp não o enxergaria sem isso — é o
    // que faz o fetch do SpotifyHashDiscovery (gqlClient.get + bodyAsText).
    implementation(libs.ktor.client.core)
    implementation(libs.ktor.client.okhttp)

    // Motores referenciados NO LUGAR (Fase 1 — nada copiado). Todos já
    // compilam neste projeto como dependências do :app.
    implementation(project(":core"))                        // fachada -> :core:innertube (YouTube Music)
    implementation(project(":spotifycore"))                // catálogo/busca Spotify (só catálogo — áudio vem do YouTube)
    implementation(project(":flaccore"))                   // FLAC (desligado por padrão na v1)
    implementation(project(":cipher-api"))                 // contrato do decifrador de assinatura
    implementation(project(":morideobfuscator"))           // cifra Rhino (fallback)
    implementation(project(":morideobfuscator-quickjs"))   // cifra QuickJS (preferido)
    implementation(project(":lyrics:kugou"))
    implementation(project(":lyrics:lrclib"))
    implementation(project(":lyrics:simpmusic"))
    implementation(project(":lyrics:betterlyrics"))
    implementation(project(":lyrics:unison"))
    implementation(project(":lyrics:youlyplus"))
    implementation(project(":core:audio-dsp"))             // EQ/DSP (só processadores sem JNI na v1)
    implementation(project(":lastfm"))                     // atrás de flag; chaves via initialize(), nunca fixas
    implementation(project(":canvas"))                     // Fase 4; fora da v1

    // NÃO incluído nesta fase (ver AUDITORIA.md):
    // - :database — depende de :designsystem (só por um resize de URL,
    //   §1.1). A correção (remover essa dependência) entra na Fase 1.
    // - :shazamkit — fora da v1. :addons e :moriextractor — inviáveis na v1.
    // - :designsystem — é a UI antiga; não é dependência (só o motor de
    //   karaokê será copiado com crédito, na Fase 4).
}
