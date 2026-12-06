# Borya English gameplay checks

The 1.1.0 results below cover a new survival world and a separate world shared through Essential 1.5.2.1. The host and guest ran separate Minecraft clients with the matching Fabric API and Fabric Loader 0.20.1. Each installed mod matched its release hash.

| Minecraft Java | New English lines | Normal single-player | Essential Host World with a guest | JAR SHA-256 |
| --- | ---: | --- | --- | --- |
| 1.21.11 | 36 | Passed | Passed | `31dc3da3824f7538836ea1310a422adc437e950953d2c9ad32628580b515d51b` |
| 26.1 | 51 | Passed | Passed | `80174b5007035e264d0375023a2d018a28cf525b8cd58f26fde174047d9ab7f3` |
| 26.1.2 | 51 | Passed | Passed | `3173f814a2c789566cc58986212b81887e52a7fac9612b0e355f3e9c6a42b250` |
| 26.2 | 63 | Passed | Passed | `436223280652e075e378f3ee4177d1921add08f4c6b81455032c8df456a26bdc` |
| 26.3 | 79 | Passed | Passed | `fa264bb3da9f9a1f26f2a895f895ddd24107356521e805caafdc4353e3fa6b1f` |

In normal survival, the story companion spawned and appeared on the client. The conversation wheel, Borya’s window, skills and report screens all opened. A saved companion retained its identity, health and a seven-item stack in the original bag slot. Minecraft resolved the sound resources for the entire build. The client played both a preview and an automatic line triggered by holding a spear.

The command tests spawned 12 red and two blue temporary Boryas. The red group attacked the selected blue group and dealt damage. Ceasefire cleared their targets, then cleanup removed the temporary Boryas and left the story companion alive. Named waypoint save, list, send and removal all passed.

The Essential test activated the mod's Host World action and checked that it created a sharing session. A second local client connected to the integrated server on the port published by that action. The guest saw the same companion, opened all four screens and was denied the operator commands. These tests used disposable offline identities on one computer. Essential's account service and friend invitations across the internet were outside this test.

The release installer also rebuilt all five JARs from the original English archive and matched the hashes above.

On 26.3, choosing **Follow me** in the conversation wheel changed Borya’s follow state on the server. In another hosted world, the guest’s sound manager played the nautilus preview issued after joining. The guest saw four temporary Boryas appear and disappear on command while the same story companion remained visible.

## Minecraft 1.21.11 loader correction

Version `1.1.1+mc1.21.11` declares Fabric Loader 0.19.5 as its minimum. The 805 compiled classes, all 36 new audio clips, and the other resources match the 1.1.0 JAR byte for byte. The corrected JAR has SHA-256 `4d229cce5eb9468e3104b0b6fce6d14431cf0b13d70d9505c74a20d13988c300`.

The corrected JAR passed a fresh survival-world test and a two-client Essential 1.5.2.1 Host World test with Fabric Loader 0.19.5 and Fabric API 0.141.7+1.21.11. The checks confirmed that the guest could join, dialogue played, and operator-only commands rejected the guest. A separate profile with 41 enabled mods passed dependency resolution with 162 resolved mod entries. The source build and the standalone installer independently reproduced the corrected SHA-256.
