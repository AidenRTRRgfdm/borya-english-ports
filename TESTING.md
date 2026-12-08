# Gameplay checks for Borya English 1.3.0

## Gooba 1.21.11 with Essential

The host ran Gooba with ViaFabricPlus 4.4.15, Krypton 0.2.10 and its original strict OpSec settings. The guest selected native 1.21.11 in ViaFabricPlus, turned off Spoof as Vanilla and allowed `mcfriend` in OpSec’s custom whitelist. Both players connected and saw one story Borya with the same entity UUID.

The guest opened **R** and chose **Follow me**. The server recorded Borya walking toward the nearer host. After the players changed places, that same Borya turned and walked toward the nearer guest. The host chose **Stop following**. The guest reopened the wheel and saw **Follow me** again.

With both **K** screens open, the guest bought Mine and the host bought Combat. Their screens and the server agreed on the remaining points and unlocked nodes. A purchase that lacked its prerequisite was rejected. When both players clicked the same node at once, the world charged once. When they selected different nodes with one point left, exactly one node unlocked.

The host saved and closed the world. Both Minecraft processes restarted and the guest joined again. The same Borya, unlocked nodes and point balances were present in the reopened world.

## Minecraft 26.1, 26.1.2, 26.2 and 26.3

Each version ran two Minecraft clients through Essential Host World. The host and guest both saw one Borya, the guest turned following on and the host turned it off. From the open skills screen the two clients exercised the purchase handler for the Mine and Combat branches, Wooden Sword and Stone Pickaxe. Changes appeared on both clients and an attempted purchase with no remaining points was refused. A separate singleplayer world on each version also accepted a first tool purchase and deducted the point.

The multiplayer tests ran separate Minecraft processes on one computer, connected through the port Essential opened. They covered hosting, joining and gameplay after connection. Internet invitations were outside these tests.

## Playing with two guests

On all five Minecraft versions, a host and two guests connected to the same Essential world in three separate game clients. Each client saw the same story Borya UUID.

On Gooba 1.21.11, the first guest bought Mine. The second guest joined afterwards, saw Mine already unlocked and bought Combat. All three open skills screens showed both unlocks and two points left. Each player used the conversation wheel. When following was active, the Gooba wheel offered **You don't have to follow me**. Borya walked toward the host, then turned and walked toward the second guest when that guest became closest. All three clients had the full Gooba profile, including ViaFabricPlus and Krypton.

On 26.1, 26.1.2, 26.2 and 26.3, the second guest turned following back on from the conversation wheel. During the skills check, the second guest saw the first four purchases and bought the fifth skill. The host and first guest saw that purchase and the updated point balance.

A separate 26.3 server test used four simulated players. Each could open Borya’s wheel, and moving each one closer in turn switched Borya’s target through all four. A late joiner received the current unlocks, and all four received the next purchase.

## Dedicated servers and saved data

Separate server-only Fabric launches on 1.21.11 and 26.3 loaded the mod, started a test world, applied a first tool purchase and rejected a duplicate. After shutdown, the world’s saved skill data contained the unlock and one spent point. All five versions also passed 63 checks covering purchase rules, prerequisite validation, points, packet round trips and isolation between play sessions.

## Release files

The independent installer reconstructed all five built JARs byte for byte from the pinned English release.

| Minecraft Java | JAR SHA-256 |
| --- | --- |
| 1.21.11 | `fbce3c005e4a9ff0fe4957e71106c9f57b5e2a0464169bee5c766caefee4400c` |
| 26.1 | `302aa663f1259e4a157fe8da32d7c180d2b54a1a119d51c0071aed999b889539` |
| 26.1.2 | `d0881d6bd72fa4021b7c3ca42cc2ef6c8d9b1bc8a3a9da5566e7c98e39b9e2ba` |
| 26.2 | `0f5e320f4d03709fea3b97449da9918be0cd7afb8b2e78f07669ea4c9fb5212a` |
| 26.3 | `81180d7b8b9cfc34fa0c293f28b7c32a0e4b6b9e0175482c1ebf07916186f038` |

Earlier reports cover the skills UI layout, dialogue, original cat sounds, operator commands and the Gooba conversation wheel. [1.2.2 gameplay checks](../../blob/v1.2.2/TESTING.md)
