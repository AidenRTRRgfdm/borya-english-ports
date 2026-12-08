# Borya English for Fabric

An unofficial five-version port of DoNila's Borya companion with snixxyy's English translation. Borya keeps his conversation wheel, inventory, skills and remote camera. When he notices new Minecraft items, creatures or places, he reacts with an English text bubble and his original cat sounds.

[![Borya beside a lantern in a mineshaft](screenshots/lantern-portrait-preview.webp)](screenshots/)

[View the five 4K screenshots](screenshots/)

| Minecraft Java | Java to play | Minimum Fabric Loader | Fabric API used for this build | New encounter lines | Distinct dialogue templates |
| --- | --- | --- | --- | ---: | ---: |
| 1.21.11 | 21 | 0.19.5 | 0.141.7+1.21.11 | 48 | 6,069 |
| 26.1 | 25 | 0.20.1 | 0.155.4+26.1.2 | 84 | 6,105 |
| 26.1.2 | 25 | 0.20.1 | 0.155.4+26.1.2 | 84 | 6,105 |
| 26.2 | 25 | 0.20.1 | 0.161.1+26.2 | 99 | 6,120 |
| 26.3 | 25 | 0.20.1 | 0.168.0+26.3 | 119 | 6,140 |

Each build includes the encounter lines from earlier drops. The dialogue count combines the original phrase catalog with those encounters and counts repeated English wording once. Each line with placeholders counts as one template. Borya displays the text in bubbles and makes his original cat sounds.

| Minecraft drop | Encounters to try with Borya nearby |
| --- | --- |
| 1.21.11 | Carry a spear, ride a nautilus, or meet a copper golem sorting chests. |
| 26.1 and 26.1.2 | Hold a golden dandelion, or bring Borya to a fox kit, snifflet or baby squid. The 26.1.2 hotfix shares 26.1’s dialogue. |
| 26.2 | Explore a sulfur cave, meet a sulfur cube, or show him a bucket holding one. |
| 26.3 | Enter an abandoned camp, set down a cushion, or walk through a dappled forest. |

## Install

1. Choose your exact Minecraft version and install Fabric Loader at or above the minimum shown for that profile. [Fabric Installer](https://fabricmc.net/use/installer/)
2. Install the Fabric API release from the table. The API build ending in `+26.1.2` supports both 26.1 and 26.1.2. [Fabric API versions](https://modrinth.com/mod/fabric-api/versions)
3. Download the JAR matching your exact Minecraft version from [GitHub Releases](../../releases). Put it in your profile’s `mods` folder alongside Fabric API. Keep one Borya JAR in each profile. For multiplayer, install the same versions on the client and server.
4. Open a world and find Borya. Tap **R** to open his conversation wheel, or empty both hands and **right-click Borya**. Click **Ask…** to see available requests. On a new world, early requests can stay gray during the first three minutes of play.
5. **K** opens Borya’s skills, **H** shows his camera and status, and **B** marks a problem. You can also press the conversation key from the main skills screen. To change it, open **Options → Controls → Key Binds → Borya’s choice wheel**. [Original English guide and release](https://github.com/snixxyy/borya-english/releases/tag/v1.0)

## Playing together

The host and every guest in the same world share one story Borya. Group size follows your host’s player limit. Anyone nearby can press **R** and choose **Follow me** or **Stop following**. While follow mode is on, he tracks the closest living player in his dimension and can switch to another player as you move. Spectators are excluded. Borya still needs rest and can pause for his other tasks.

Any player can press **K** to buy an available skill. Borya, Combat and Mine each use their own pool of points shared by everyone in the world. Every open skills screen updates after a purchase. Friends who join later see the current balance and unlocks. When two players spend the last point at once, the server accepts one purchase. The world keeps its upgrades when the host saves and reopens it.

For Essential on **Gooba 1.21.11**, install Borya **1.3.0** on the host and every guest. The host can keep ViaFabricPlus 4.4.15, Krypton 0.2.10 and the original Gooba OpSec settings. A friend joining from Gooba should select **1.21.11** in ViaFabricPlus. On the guest, turn **Spoof as Vanilla** off, set OpSec’s **Whitelist Mode** to **CUSTOM**, and allow **Borya English** (`mcfriend`).

The optional Python installer can also reconstruct the JAR. It downloads the original English release, applies the patch for your version, and verifies the result against the release hash. For an offline install using a previously downloaded original, run `python3 install.py 26.3 --base borya_beta_by_snixxyy.zip`. To reconstruct every version in one run, use `python3 install.py all`.

Borya reacts to the nearest player's held items and mount, creatures he can see, nearby blocks, biomes and abandoned camps. He pauses between comments and waits before revisiting the same topic. To hear his native delivery on demand, an operator or single-player host with cheats can preview a line beside the nearest loaded story Borya. Press Tab after `/borya admin dialogue preview ` to list the lines available in your version.

## Commands

| Command | In-game effect |
| --- | --- |
| `/borya admin dialogue preview nautilus_1` | Show Borya’s English nautilus line with his original vocal effects. |
| `/borya admin voice preview nautilus_1` | Older spelling for the same dialogue preview. |
| `/borya admin waypoint save home` | Save the command source's current position in this dimension. |
| `/borya admin waypoint list` | List this dimension's saved locations. |
| `/borya admin waypoint send home` | Move the nearest loaded story Borya in this dimension to an unobstructed waypoint. |
| `/borya admin waypoint remove home` | Delete the waypoint. |
| `/borya fun crowd 8 red` | Spawn up to eight temporary Boryas with the tag `borya_red`. |
| `/borya fun fight @e[tag=borya_red] @e[tag=borya_blue]` | Assign targets after spawning a second crowd tagged `blue`. |
| `/borya fun ceasefire` | Stop active fun Boryas fighting in this dimension. |
| `/borya fun clear` | Remove temporary fun Boryas from this dimension. |

The commands require operator permission or cheats. A bare `/borya fun crowd` requests 12 Boryas. You can request 1–48 at a time, with up to 96 loaded in one dimension. They need open ground and expire after two minutes of loaded game time. Your story companion keeps his inventory and progress.

For a group fight, stand on open ground and run these in order.

```mcfunction
/borya fun crowd 8 red
/borya fun crowd 8 blue
/borya fun fight @e[type=mcfriend:fun_borya,tag=borya_red] @e[type=mcfriend:fun_borya,tag=borya_blue]
```

Use `/borya fun ceasefire` to stop the fight and `/borya fun clear` to remove the temporary actors.

## Essential multiplayer

Install the matching Borya JAR, Fabric API and Essential on every computer. The host opens a single-player world, selects **Host World** in Essential and invites the other players. Essential can also use **R** for its emote wheel. If the emote wheel opens, change its binding in **Options → Controls → Key Binds**, or right-click Borya with both hands empty. You can resolve a **K** conflict in the same menu. [Essential downloads](https://essential.gg/downloads)

The test report covers singleplayer and shared Borya controls and progression in Essential-hosted worlds. [Gameplay test results](TESTING.md)

## Build

Install **Python 3.11+**, **curl**, and a **Java 25 JDK** with both `java` and `javac`. Put the JDK on your PATH or set `JAVA_HOME` to its installation directory. On Windows, use `py -3` in place of `python3`.

Build every target from the repository root.

```sh
python3 build.py
```

Build one or several targets.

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

## Dialogue

The text and triggers for the added reactions are in `voices/dialogue.json`. Each entry lists its first supported game version. The mod uses Borya’s original sounds, including six calm meows and five grumbles.

The original author asks that Borya ports stay noncommercial. [Author’s permission and conditions](https://github.com/norwenkenji/mcfriend/blob/d0dff7611fdbb5c24ed01ab1fc0f38c60f93d8c6/docs/AUTHOR_PERMISSION.md)
