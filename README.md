# Client Titles (Fabric, Minecraft Java 26.3)

Client-side only. Only you see the titles; nobody else (and no server) knows.

## Commands
- `/title <user> <title> [color]`  e.g. `/title Drdonutt YT #ffffff` (color defaults to white)
- `/title remove <user>`
- `/title list`

Color can be `#RRGGBB`, `#RGB`, or a name like `red`, `dark_purple`.
Multi-word titles work: `/title Drdonutt Big Streamer #ff00ff`. Type `[YT]` if you want the brackets.
Titles are saved in `config/clienttitles.json`.

## Install
Needs Fabric Loader 0.19.5+, Fabric API, Java 25. Put the built jar in `mods/`.

## Build
Push to GitHub, open the Actions tab, run "build", download the `clienttitles-jar` artifact.
Or locally with Java 25 + Gradle 9.6: `gradle build` -> `build/libs/clienttitles-1.0.0.jar`.
If Fabric API 0.165.0+26.3 isn't found, change `fabric_api_version` in gradle.properties.
