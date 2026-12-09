# Borya English for Fabric

Borya is a cat who can follow you around Minecraft, carry items and learn skills. Ride past him on a nautilus or take him into a sulfur cave and he might have something to say. His words appear in English speech bubbles while he meows and grumbles.

This is an unofficial Fabric port of DoNila’s mod with snixxyy’s English translation.

[![Borya and a wolf by a campfire beneath the aurora](screenshots/winter-lookout.png)](screenshots/winter-lookout.png)

[View the five 4K screenshots](screenshots/)

| Minecraft Java | Java to play | Minimum Fabric Loader | Fabric API used for this build | New encounter lines | Distinct dialogue templates |
| --- | --- | --- | --- | ---: | ---: |
| 1.21.11 | 21 | 0.19.5 | 0.141.7+1.21.11 | 48 | 6,069 |
| 26.1 | 25 | 0.20.1 | 0.155.4+26.1.2 | 84 | 6,105 |
| 26.1.2 | 25 | 0.20.1 | 0.155.4+26.1.2 | 84 | 6,105 |
| 26.2 | 25 | 0.20.1 | 0.161.1+26.2 | 99 | 6,120 |
| 26.3 | 25 | 0.20.1 | 0.168.0+26.3 | 119 | 6,140 |

Later versions include the reactions from earlier drops. The dialogue totals count each line once, even if Borya says it in several situations or fills in a different item name.

Borya notices what you’re holding or riding, along with nearby creatures, blocks and biomes. Give him a moment between comments.

| Minecraft drop | Encounters to try with Borya nearby |
| --- | --- |
| 1.21.11 | Carry a spear, ride a nautilus, or meet a copper golem sorting chests. |
| 26.1 and 26.1.2 | Hold a golden dandelion, or bring Borya to a fox kit, snifflet or baby squid. The 26.1.2 hotfix shares 26.1’s dialogue. |
| 26.2 | Explore a sulfur cave, meet a sulfur cube, or show him a bucket holding one. |
| 26.3 | Enter an abandoned camp, set down a cushion, or walk through a dappled forest. |

## Install

1. Install Fabric Loader for your Minecraft version. The table lists the minimum loader version. [Fabric Installer](https://fabricmc.net/use/installer/)
2. Put the matching Fabric API JAR in the `mods` folder. The build ending in `+26.1.2` supports both 26.1 and 26.1.2. [Fabric API versions](https://modrinth.com/mod/fabric-api/versions)
3. Put one Borya English JAR for that exact Minecraft version in the same folder. For multiplayer, install the same Fabric Loader, Fabric API and Borya versions on the server and each client. [Borya English releases](../../releases)

## Controls

- **Talk to Borya** — Stand near him and press **R**, or right-click him with both hands empty. Choose **Ask…** to see what you can ask him to do. In a new world, **Get some wood** and **Find some food** become available after three minutes of normal play.
- **Find Borya** — Press **R** and choose **Highlight Borya**. A gold outline shows through walls for 10 seconds while he’s in rendering range. His location appears above your hotbar. If he’s in another dimension, you’ll see which one. If his chunk is unloaded, you’ll see his last known area when one has been recorded. Only the player who asks sees the outline.
- **K** opens his skill trees. **H** shows his camera and status. **B** marks a problem.
- **R** also opens the conversation wheel from the main skills screen. You can change the key under **Options → Controls → Key Binds → Borya’s choice wheel**. [Original English guide](https://github.com/snixxyy/borya-english/releases/tag/v1.0)

## Playing together

Everyone in the world shares the same Borya, up to the usual player limit for your host. After the first in-game day, anyone near him can press **R** and choose **Follow me** when he’s free. He follows whichever living player is closest in his dimension, so he’ll turn around if a friend gets closer. He ignores spectators and sometimes stops to rest or finish a task. To call him off, open the wheel again and choose **You don't have to follow me**. Far from home, the wheel can offer **Go home** instead.

Skill points belong to the group. If a friend unlocks a skill, you’ll see it in **K** right away. Borya, Combat and Mine each have their own points. If two players try to spend the last point at the same time, only one purchase goes through. Anyone who joins later sees the same upgrades, even after the world has been saved and reopened.

## Commands

With cheats enabled or operator permissions, you can preview Borya’s dialogue, save waypoints or spawn a crowd. To try a line, stand near Borya, type `/borya admin dialogue preview ` and press **Tab** to see the choices for your version.

| Command | In-game effect |
| --- | --- |
| `/borya admin dialogue preview nautilus_1` | Have Borya comment on a nautilus. |
| `/borya admin voice preview nautilus_1` | Older spelling for the same dialogue preview. |
| `/borya admin waypoint save home` | Save your current position as `home`. |
| `/borya admin waypoint list` | List this dimension's saved locations. |
| `/borya admin waypoint send home` | Move the nearest loaded story Borya in this dimension to an unobstructed waypoint. |
| `/borya admin waypoint remove home` | Delete the waypoint. |
| `/borya fun crowd 8 red` | Spawn up to eight temporary Boryas with the tag `borya_red`. |
| `/borya fun fight @e[tag=borya_red] @e[tag=borya_blue]` | Make the red crowd fight the blue crowd. |
| `/borya fun ceasefire` | Stop active fun Boryas fighting in this dimension. |
| `/borya fun clear` | Remove temporary fun Boryas from this dimension. |

`/borya fun crowd` spawns up to 12 Boryas by default. You can request 1–48 at a time, with up to 96 loaded in one dimension. They need open ground and expire after two minutes of loaded game time. Your story companion keeps his inventory and progress.

For a group fight, stand on open ground and run these in order.

```mcfunction
/borya fun crowd 8 red
/borya fun crowd 8 blue
/borya fun fight @e[type=mcfriend:fun_borya,tag=borya_red] @e[type=mcfriend:fun_borya,tag=borya_blue]
```

Use `/borya fun ceasefire` to stop the fight and `/borya fun clear` to remove the temporary actors.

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
