# Gameplay checks for Borya English 1.2.0

The same release JAR was loaded into a fresh survival world and a second world shared through Essential 1.5.2.1. Each client checked which sound Minecraft played when Borya noticed a newly introduced item.

| Minecraft Java | Encounter lines | Item shown to Borya | Singleplayer | Essential host and guest |
| --- | ---: | --- | --- | --- |
| 1.21.11 | 48 | Iron spear | Passed | Passed |
| 26.1 | 84 | Golden dandelion | Passed | Passed |
| 26.1.2 | 84 | Golden dandelion | Passed | Passed |
| 26.2 | 99 | Cinnabar | Passed | Passed |
| 26.3 | 119 | Straw bed | Passed | Passed |

## Dialogue and appearance

Holding the item in the table near the story companion triggered an English bubble and one of his original meows or grumbles. Showing him the item again during its cooldown produced no repeat across three observation intervals. Advancing the disposable world clock past the cooldown allowed another reaction. The dialogue preview command also triggered a bubble and the corresponding native sound.

The clients checked that Minecraft selected Borya’s registered renderer both for the live entity and for its render state. They also resolved his original black-cat texture. The port includes all 14 original OGG files, including all six calm meows and five grumbles. Their bytes and the original sound definitions match the English 1.0 JAR.

## Essential Host World

The host opened a singleplayer world and activated Essential’s Host World action. A second Minecraft client joined the listener opened by Essential. Both clients saw the same companion and each client's sound manager reported Borya’s reactions. The guest lacked operator permission and Minecraft denied both the dialogue preview and crowd commands. The tests used two disposable offline players on one computer. Internet friend invitations remain untested.

## Minecraft 1.21.11 and Fabric Loader 0.19.5

The 1.21.11 survival and Essential checks ran on Loader 0.19.5. A separate check resolved the release with the Gooba Client profile’s 41 enabled top-level JARs, including all 162 resolved mod entries. A disposable copy of that mod set entered a new world, opened all four companion screens and triggered the spear reaction with the original sound and skin. The 26.x tests used Loader 0.20.1.

## Encounter checks

The game tests also showed Borya an item while his original sleep state suppressed the bubble. He reacted after waking without waiting for the topic cooldown. In 26.1.2 a visible piglet triggered a baby-animal reaction. On 26.3 the host placed a blue cushion and emptied their hand. Both sides saw the same seat reaction and each client played an original calm meow.

## Operator commands

In 26.3 the host spawned 12 red and two blue temporary Boryas, then selected the teams with entity selectors. The red fighters acquired targets and dealt two points of damage. Ceasefire cleared their targets. Cleanup removed all 14 temporary actors and left the story companion alive. Saving, listing, sending Borya to and removing a named waypoint all passed. The test checked Borya’s position after the teleport.

## Release files

The source build and the standalone installer independently produced the same five files. The installer reconstructed each one from the original English archive and its version-specific patch.

| Minecraft Java | JAR SHA-256 |
| --- | --- |
| 1.21.11 | `47f10d1f639401b52fe90a3f898c35d55a46406c1b9a7a7c603cf5446c36f213` |
| 26.1 | `d6a65ebdea13ac7b89cde1b67a024822f88fd01386eed8e0b5f67c9d0499c532` |
| 26.1.2 | `298f360d9edb408f677c157a0cd60550a35559fdd7f5fb15a55220275720c946` |
| 26.2 | `c1529e570eace619e80ea0c0f25d5e5f3a9f1d7f7bc087501fdd7895176ec113` |
| 26.3 | `e12840078fd8750ba10428ea91a5c333fa8f9f3c07245f7bca79947acc4d3302` |
