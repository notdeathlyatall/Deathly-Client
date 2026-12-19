# Deathly Client

Deathly client, the BEST fabric client! (Utility Client)

Multi-version Minecraft modding workspace. Each folder is one mod for a supported Minecraft version and loader. Every version contains the same Deathly Client GUI. The GUI is visual only: there are no modules and no gameplay logic yet.

## Supported versions

| Loader  | Minecraft versions |
| ------- | ------------------ |
| Fabric  | 1.21.1, 1.21.11, 26.1.2, 26.2, 26.3, 26.4.1 |
| Ornithe | 1.8.9 |
| Forge   | 1.8.9 |

## Building

Requires Java 25. Then, from the repository root:

```
./gradlew build
```

Each built mod jar lands in the `build/libs/` folder of its module, for example `fabric/26.4.1/build/libs/deathly-client-fabric-26.4.1-0.22.9.jar`. Build a single module with:

```
./gradlew :fabric:26.4.1:build
```

## Releasing

Run the **Build and Release** GitHub Actions workflow (Actions tab → Build and Release → Run workflow). One run builds all 8 jars and publishes a GitHub Release with them.

The release is tagged `0.22.9` and every jar carries that version in its name. Each later run bumps the middle number: `0.23.9`, `0.24.9`, and so on.

## The GUI

Press **Left Alt** in game to open the Deathly Client window (Forge: you can change the key in Controls).

The window is a direct port of `gui/index.html`:

- Sidebar: Combat, Mace, Misc, Movement, Spear, Visual, Settings, Theme, Configs, Socials, Keybinds.
- Mace page: 7 visual module cards (Mace Pot shows as enabled), last card cut at the window edge.
- Combat page: empty module list.
- Drag the window by its header or by empty sidebar space.
- Close with `Esc`.

Text uses the same fonts as the web page: Inter and Playfair Display (subset files in `gui/font/`, under the SIL Open Font License). Modern versions load them as Minecraft font resources. The 1.8.9 versions draw text from a small pre-rendered font atlas in `gui/atlas/`. The rest is still colored rectangles; no libraries and no background work.

## Servers kick me for using the mod!

If a server kicks you for using the mod, use [Exploit Preventer](https://modrinth.com/mod/exploit-preventer). Install Exploit Preventer alongside Deathly Client and the kick should stop.

## Notes

- Java 25 is needed for Minecraft 26.x (the game itself requires it); older modules build for Java 21 or Java 8.
- Minecraft 26.x jars are no longer obfuscated, so those modules need no mappings. 1.21.x modules use official Mojang mappings; the Ornithe module uses Feather mappings.

## License

GPL-3.0 — see [LICENSE](LICENSE). Bundled fonts (Inter, Playfair Display) are under the SIL Open Font License; see `gui/font/OFL-Inter.txt` and `gui/font/OFL-PlayfairDisplay.txt`.
