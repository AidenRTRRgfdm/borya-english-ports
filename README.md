# Borya English for Fabric

An unofficial five-version port of DoNila's Borya companion with snixxyy's English translation. Borya keeps his conversation wheel, inventory, skills and remote camera. He also speaks new English lines when he notices recent additions nearby.

| Minecraft Java | Java to play | Minimum Fabric Loader | Fabric API used for this build | New recordings included |
| --- | --- | --- | --- | ---: |
| 1.21.11 | 21 | 0.19.5 | 0.141.7+1.21.11 | 36 |
| 26.1 | 25 | 0.20.1 | 0.155.4+26.1.2 | 51 |
| 26.1.2 | 25 | 0.20.1 | 0.155.4+26.1.2 | 51 |
| 26.2 | 25 | 0.20.1 | 0.161.1+26.2 | 63 |
| 26.3 | 25 | 0.20.1 | 0.168.0+26.3 | 79 |

The first set includes encounters with creakings, happy ghasts, copper golems, spears and nautiluses. The later sets add reactions to baby animals, golden dandelions, sulfur cubes, sulfur caves and features of the dappled forest. The 26.1.2 hotfix has the same dialogue set as 26.1.

## Install

1. Choose your exact Minecraft version and install Fabric Loader at or above the minimum shown for that profile. [Fabric Installer](https://fabricmc.net/use/installer/)
2. Install the Fabric API release from the table. The API build ending in `+26.1.2` supports both 26.1 and 26.1.2. [Fabric API versions](https://modrinth.com/mod/fabric-api/versions)
3. Download the JAR matching your exact Minecraft version from [GitHub Releases](../../releases). Put it in your profile’s `mods` folder alongside Fabric API. Keep one Borya JAR in each profile. For multiplayer, install the same versions on the client and server.
4. Open a world. With the default controls, **R** opens the conversation wheel, **H** shows Borya's window, **K** opens skills, and **B** marks a problem. Rebind the keys in Controls. The English project's original release includes the companion guide. [Original English release](https://github.com/snixxyy/borya-english/releases/tag/v1.0)

The optional Python installer can also reconstruct the JAR. It downloads the original English release, applies the patch for your version, and verifies the result against the release hash. For an offline install using a previously downloaded original, run `python3 install.py 26.3 --base borya_beta_by_snixxyy.zip`. To reconstruct every version in one run, use `python3 install.py all`.

Voice triggers include items held by nearby players, visible mobs, nearby blocks and Borya's biome. Automatic lines have a 45-second cooldown and individual topics have a ten-minute cooldown. The English subtitles appear in the speech bubble and in Minecraft's subtitle overlay when enabled. To preview a specific recording as an operator, type `/borya admin voice preview ` and use Tab to select a line available for that version.

## Commands

| Command | In-game effect |
| --- | --- |
| `/borya admin waypoint save home` | Save the command source's current position in this dimension. |
| `/borya admin waypoint list` | List this dimension's saved locations. |
| `/borya admin waypoint send home` | Move the nearest loaded story Borya in this dimension to an unobstructed waypoint. |
| `/borya admin waypoint remove home` | Delete the waypoint. |
| `/borya fun crowd 8 red` | Spawn up to eight temporary Boryas with the tag `borya_red`. |
| `/borya fun fight @e[tag=borya_red] @e[tag=borya_blue]` | Assign targets after spawning a second crowd tagged `blue`. |
| `/borya fun ceasefire` | Stop active fun Boryas fighting in this dimension. |
| `/borya fun clear` | Remove temporary fun Boryas from this dimension. |

The commands require operator permission or cheats. A bare `/borya fun crowd` requests 12 Boryas. You can request 1–48 at a time, with up to 96 loaded in one dimension. They need open ground and expire after two minutes of loaded game time. Your story companion keeps his inventory and progress.

For a group fight, stand on open ground and run these in order:

```mcfunction
/borya fun crowd 8 red
/borya fun crowd 8 blue
/borya fun fight @e[type=mcfriend:fun_borya,tag=borya_red] @e[type=mcfriend:fun_borya,tag=borya_blue]
```

Use `/borya fun ceasefire` to stop the fight and `/borya fun clear` to remove the temporary actors. Named waypoints, audio previews, temporary crowds and selected fights are additions to the original dashboard controls.

## Essential multiplayer

Install the matching Borya JAR, Fabric API and Essential on both computers. The host opens a single-player world, then selects **Host World** in Essential and invites the other player. Borya's default **K** binding can overlap with Essential's bindings. You can rebind either one in Minecraft's Controls menu. [Essential downloads](https://essential.gg/downloads)

The test report records the release hash, normal survival checks and two-client hosting checks for each version. [Gameplay test results](TESTING.md)

## Build

Install **Python 3.11+**, **curl**, and a **Java 25 JDK** with both `java` and `javac`. Put the JDK on your PATH or set `JAVA_HOME` to its installation directory. On Windows, use `py -3` in place of `python3`.

Build every target from the repository root:

```sh
python3 build.py
```

Build one or several targets:

```sh
python3 build.py 1.21.11
python3 build.py 26.1 26.1.2 26.2 26.3
```

Each finished Fabric JAR appears in `dist/`. The first build downloads the pinned upstream sources, English release, game files, libraries and Fabric build tools into `.build/`. Cached downloads are hash-checked on reuse. Deleting `.build/` resets the cache. The build only prepares files inside its own checkout.

The skills screen uses Minecraft’s current entity preview and blur rendering. Its highlights and shading can differ from the original 1.21.1 screen.

## How the source is assembled

The Java base comes from the Fabric 1.21.1 source roots in the pinned community repository. The assembler verifies the tree, applies the changes in `overlay/`, adds the new Java under `src/main/java/`, then adapts that source for each Minecraft release. Changes to an existing Java file are recorded as character ranges and insertions in its matching JSON file. Each patch has before-and-after SHA-256 hashes. [Pinned community source](https://github.com/norwenkenji/mcfriend/tree/d0dff7611fdbb5c24ed01ab1fc0f38c60f93d8c6)

The original artwork, sounds, license notice and English strings are read from the verified upstream English release at build time. The English string index contains class/constant offsets and lookup hashes. Mojang's 1.21.11 official names and Fabric intermediary names are combined locally, allowing this target to compile under Mojang names and run in Fabric's intermediary namespace. The 26.x versions use Mojang's unobfuscated game classes. Upstream authors retain their respective rights. [Original mod and credit](https://github.com/snixxyy/borya-english) · [Upstream license](https://github.com/norwenkenji/mcfriend/blob/d0dff7611fdbb5c24ed01ab1fc0f38c60f93d8c6/LICENSE)

To inspect the generated Java for a specific version, run `python3 build.py --prepare 26.3`. The shared patched source is in `.build/base/` and the adapted target is in `.build/26.3/src/`. The version-specific changes live in `adapters/`. After editing the shared files in `.build/base/`, run `python3 tools/update_overlay.py` before rebuilding to save your edits into the tracked patch set. Input artifact URLs, versions and hashes are in `inputs.lock.json`.

## New voice audio

The 79 original recordings are packaged as mono 24 kHz Ogg Vorbis. Each row in `voices/dialogue.json` supplies the text, first supported version, and possible trigger IDs. Every normal build uses the included clips and works without a speech service.

The new voice was synthesized locally with Kokoro 1.0 using a blend of the preset voices am_puck and am_fenrir. To render edits, install the optional Python dependencies from `voices/requirements.txt`, place `kokoro-v1.0.onnx` and `voices-v1.0.bin` in `voices/models/`, and run `python3 voices/render.py`. [Kokoro model card](https://huggingface.co/hexgrad/Kokoro-82M) · [ONNX model and voices](https://github.com/thewh1teagle/kokoro-onnx/releases/tag/model-files-v1.0)

The original author asks that Borya ports stay noncommercial. [Author’s permission and conditions](https://github.com/norwenkenji/mcfriend/blob/d0dff7611fdbb5c24ed01ab1fc0f38c60f93d8c6/docs/AUTHOR_PERMISSION.md)
