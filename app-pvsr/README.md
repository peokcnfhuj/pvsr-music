# :app-pvsr — PVSR Music novo, do zero (dentro do fork)

Módulo novo do aplicativo de música do Reis, construído como PVSR Music
desde a primeira tela: nome PVSR Music em todas as telas, verde Spotify
`#1DB954` fixo (sem cor dinâmica por capa de álbum), tema escuro, textos
em pt-BR. O módulo `:app` atual (rebrand) continua existindo e em uso,
intocado, como versão de reserva.

**Estado: Fase 0 — scaffold adaptado para dentro do fork.** O app abre com
o tema verde e navegação básica (Início / Pesquisar / Biblioteca +
mini-tocador de mentirinha). Os motores entram na Fase 1, referenciados no
lugar por dependência Gradle — **nenhum arquivo de motor foi copiado**
(a cópia foi barrada por segurança).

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

## Motores (referenciados no lugar, nada copiado)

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
