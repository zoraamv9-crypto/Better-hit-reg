# BetterHitreg for Minecraft 1.8.9 (Forge)

Client-side only. When you left-click a mob/player the server will accept a hit on, your client
plays the hurt flash and hurt sound immediately instead of waiting for the server round-trip.
The server's own hurt sound is swallowed when it arrives so hits don't double up.

Commands: `/hitreg toggle | sound | playersonly | alertdelays | status`
(`alertdelays` prints how many ms the server took to confirm each hit.)

## Build
Needs JDK 8 and the 1.8.9 Forge toolchain (ForgeGradle 2.1, which only works on Gradle 2.x).
Easiest: copy `src/`, `build.gradle` into the official 1.8.9 MDK (it ships the right gradle wrapper), then
`./gradlew setupDecompWorkspace` and `./gradlew build`. The jar lands in `build/libs/`.

## Build from a phone (GitHub Actions)
Create a GitHub repo, upload these files (keep the `.github/workflows` folder), open the
Actions tab, run "Build", then download the `BetterHitreg-1.8.9-jar` artifact.
Use the jar that does not end in `-sources`/`-dev`.
