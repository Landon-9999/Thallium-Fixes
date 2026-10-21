# Thallium Fixes

Thallium Fixes is an open-source performance and bug-fix mod for Forge 1.12.2. It includes client performance fixes for various mods. Along with a few server-side memory allocation & memory leak patches.

## How to use
Thallium Fixes requires Forge 14.23.5.2847 or newer and [Thallium Relauncher](https://codeberg.org/landon9999/thallium-relauncher) with its native mixin-loading support, running on Java 21+.

1. Set up Thallium Relauncher for your Forge 1.12.2 instance.
2. Place the Thallium Fixes jar into that instance's `mods` folder.
3. Launch the instance normally with Thallium Relauncher installed.

For help getting set up, join our [Discord server](https://discord.gg/pEXyrPyrYJ).

## Configuration
Configuration files are generated in `config/thalliumfixes/`

- `modules.properties`: enable or disable the memory, server, and compatibility modules.
- `client.cfg`: biome ID caching, Forge fluid rendering optimizations, and Neat lighting. These settings are also available under **Mods > Thallium Fixes > Config**.
- `server.cfg`: queued chunk saving and the incremental autosave budget, which defaults to four chunks per server tick across all dimensions.

Restart Minecraft after changing settings.

## Building
Build with JDK 21:

```sh
./gradlew reobfJar
```

The mod targets Java 8 bytecode. The output is `build/libs/ThalliumFixes-0.1.jar`.

## License
Thallium Fixes is released under the GNU General Public License version 3. The full GNU license texts
are in `COPYING` and `COPYING.LESSER`.

Redistribution and attribution information is in [NOTICE.md](NOTICE.md).

## AI Disclosure/Credits
AI was used in the development process of this mod, however it does not ever replace a human in the loop verifying all changes made. Likewise this does not mean I support all usage of AI or other issues regarding it. Further info on this can be found on the [wiki](https://wiki.landon9999.me) for all my mods.

## Credits

### Alpha QA Testers

- Bouncebot
- Carrots
- EliteMeats
- Hellothere006161
- Kenshii
- [Nischi](https://github.com/Nischhelm)
- WingsofRain
