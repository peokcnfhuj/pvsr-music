# :app-pvsr — PVSR Music novo, do zero (dentro do fork)

Módulo novo do aplicativo de música do Reis, construído como PVSR Music
desde a primeira tela: nome PVSR Music em todas as telas, verde Spotify
`#1DB954` fixo (sem cor dinâmica por capa de álbum), tema escuro, textos
em pt-BR. O módulo `:app` atual (rebrand) continua existindo e em uso,
intocado, como versão de reserva.

**Estado: Fase 2 — telas ligadas aos motores.** Início com seções reais
do YouTube Music (capas reais), busca de verdade no YouTube Music e no
catálogo do Spotify, tocador funcional com áudio do YouTube Music,
biblioteca real após login por cookie colado, mini-player real. O módulo
`:app` atual (rebrand) continua existindo e em uso, intacto, como versão
de reserva.

## Identidade

- `applicationId br.com.pvsr.music` (debug com sufixo `.dev` →
  `br.com.pvsr.music.dev`, instalado lado a lado com o rebrand, cujo debug
  é `br.com.pvsr.music.debug`).
- Nome PVSR Music em todas as telas; verde `#1DB954` fixo; zero
  "Yuma"/"ArchiveTune" (varredura de marca antes de cada entrega).

## Fontes de música (honesto, como no plano)

- **YouTube Music** (InnerTube, interface não-oficial): fonte principal de áudio.
- **Spotify**: só catálogo e busca — o áudio de uma faixa do Spotify vem do
  YouTube Music, e a tela mostra isso sem fingir.
- **Arquivos locais** do celular, no mesmo tocador.

## Build

Só pelo GitHub Actions (o Gradle não roda localmente nesta VM — o sandbox
intercepta as conexões TCP do Java). Workflow
`.github/workflows/build-pvsr-app.yml` (disparo manual), mesmo padrão do
`build.yml` do rebrand:

```bash
./gradlew :app-pvsr:assembleDebug
```

O artefato é `app-pvsr-debug` (APK debug, instala lado a lado com o
rebrand). O release não é construído: ele teria o mesmo `applicationId`
do rebrand e os dois não caberiam instalados juntos — isso se resolve na
v1.

## O que a Fase 2 ligou (onde está cada coisa)

- **Início** (`ui/home/`): `HomeViewModel` chama `YouTube.home()` e
  mostra as seções reais (título, músicas e playlists/álbuns com capas
  reais via Coil). Tocar numa música toca; tocar num cartão toca a
  playlist/álbum (`YouTube.playlist()`).
- **Busca** (`ui/search/`): `SearchViewModel` busca de verdade com
  debounce de 500 ms — YouTube Music (`YouTube.search()`) e catálogo
  Spotify (`Spotify.search()`), em paralelo. Resultados tocáveis; a tela
  avisa que o áudio do Spotify vem do YouTube Music.
- **Tocador** (`playback/` + `ui/player/`): `PvsrPlayerService`
  (MediaSessionService + ExoPlayer) e `PlayerRepository` (fila,
  MediaController, play/pause, próximo/anterior, repetir, aleatório,
  avanço automático). O áudio resolve na hora de tocar:
  `StreamResolver` → `YouTube.player(WEB_REMIX)` → melhor formato de
  áudio (Opus 251 de preferência) → `NewPipeUtils.getStreamUrl()` (decifra
  via `CipherBridge`, QuickJS preferido, fallback Rhino — ver
  `cipher/CipherInit.kt`, igual ao `CipherBootstrap` do `:app`).
  Uma faixa do Spotify é casada com o YouTube Music antes de tocar
  (`SpotifyRepository.matchToYouTube()`).
- **Biblioteca** (`ui/library/`): após login, playlists curtidas, álbuns
  salvos e artistas salvos (`YouTube.library()` nos browseIds
  `FEmusic_liked_playlists`, `FEmusic_liked_albums`,
  `FEmusic_library_corpus_artists`), músicas curtidas (playlist `LM`) e
  playlists do Spotify (`Spotify.myPlaylists()`). Tocar num artista toca
  as principais músicas dele (`YouTube.artist()`).
- **Contas** (`ui/login/`): login colando cookie — YouTube Music (cookie
  + poToken opcional, validado por `accountDataSyncId()` +
  `accountInfo()`) e Spotify (`sp_dc` → `SpotifyAuth.fetchAccessToken()`
  → `Spotify.me()`). Os cookies ficam em `EncryptedSharedPreferences`
  (`data/SessionStore.kt`); o app nunca pede senha.
- **Mini-player** (`MainActivity.kt`): mostra a faixa tocando, com
  play/pause funcionando, e abre a tela do tocador. A notificação de
  mídia pede `POST_NOTIFICATIONS` na abertura (Android 13+).

## Limitações conhecidas da Fase 2

- Sem download/offline, sem letras, sem EQ, sem arquivos locais — o
  tocador só toca stream do YouTube Music.
- A fila não sobrevive ao fechar o app; o login é só por cookie colado
  (não há login por conta Google/Spotify).
- O Ktor é declarado direto neste módulo (`libs.ktor.client.core`) porque
  os motores o declaram como `implementation` — sem isso o
  `SpotifyHashDiscovery` do `PvsrApp` não compilaria.
- Não testado em aparelho ainda: o build só roda no GitHub Actions e o
  primeiro teste no celular do Reis é o próximo passo.

`:core` (→ `:core:innertube`), `:spotifycore`, `:flaccore`, `:cipher-api`,
`:morideobfuscator`, `:morideobfuscator-quickjs`, 6 módulos de letras,
`:core:audio-dsp`, `:lastfm`, `:canvas`. Fora nesta fase: `:database`
(depende de `:designsystem` — correção na Fase 1, ver `AUDITORIA.md`
§1.1), `:shazamkit` (fora da v1), `:addons` e `:moriextractor`
(inviáveis na v1).

## Licença

GPL-3.0 (ver `LICENSE` na raiz). Créditos aos autores dos motores
referenciados: Rukamori / ArchiveTune, MuwMx / YumaPlayer,
Metrolist / SimpMusic. Auditoria e plano em
`~/workspace/pvsr-music-app/AUDITORIA.md` e `PLANO.md`.
