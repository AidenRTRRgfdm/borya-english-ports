# Gameplay checks for Borya English 1.2.1

## Skills and conversations

On 1.21.11 the test ran a copy of the Gooba Client mod set and its resource packs at 1920 × 1080 with GUI Scale 2. In 1.2.0 the visible Done button was centered at (640, 686). Clicking that spot left the screen open. At GUI Scale 4 the old skills layout disappeared.

With 1.2.1 installed, the title, Borya and **Done** were horizontally centered at x=960 on the 1920-pixel-wide screen. The preview showed his eyes and the six skill buttons around him. Clicking the visible Done button at (960, 1028) closed the screen. A separate 1280 × 720 check at GUI Scale 3 clicked the Borya skill icon at (640, 92) and opened the centered branch page. Clicking the visible node at (359, 267) selected it. Escape returned to skills, and clicking Done at (640, 686) returned to the world.

![Borya centered on the corrected Gooba skills screen at GUI Scale 2](docs/skills-screen.webp)

In the Gooba test, pressing R in the world or on the main K skills screen opened the conversation. Selecting the visible **Follow me** changed the companion’s follow state on the server. Right-clicking with an offhand shield kept the game in its normal view. Clearing both hands and right-clicking the same companion opened his conversation wheel.

A separate survival run on each release JAR covered Minecraft **1.21.11, 26.1, 26.1.2, 26.2 and 26.3**. At 1920 × 1080, the visible Done button closed the skills screen at GUI Scales 2 and 4 in every version. Each run opened the wheel from K with R, selected Follow me, checked the server-side change, and tested right-clicking Borya with a shield and with both hands empty.

On 26.3, Minecraft uses SDL mouse button codes. Left-clicking **Ask…** showed the requests. Right-clicking returned to the main wheel, where left-clicking **Follow me** enabled following on the server.

## Essential Host World

On Minecraft 1.21.11 with Fabric Loader 0.19.5 and Essential 1.5.2.1, one player shared a singleplayer world through **Host World**. A second client joined the integrated server through the port that Essential opened. Both players pressed R and received their own conversation wheel. Both clients used the same 1.2.1 release JAR and the Gooba profile’s emote binding. This check used two local players on one computer. Internet invitations were outside this test.

## Release verification

The source build and the standalone installer independently produced the same five JARs. The installer reconstructed them from the original English archive and the patches in this repository.

| Minecraft Java | JAR SHA-256 |
| --- | --- |
| 1.21.11 | `6bbb61de15e2d246425d50a586a588d6612e2ac506b239f73ac06e8ad998c548` |
| 26.1 | `02b68a54fbdc0949dd39faf130a1f94ba5259caa4bd40ddd17e3c52328c38e34` |
| 26.1.2 | `3a20d2dfa8b5bbbb6d30bd18111d692db08527b261577ff6aad0f92f0607f143` |
| 26.2 | `ac7397dcc8f8df488f7382158866be4f58955b4d9b89bbee7d6470332210296d` |
| 26.3 | `025ff2533b80dac214850fab790f0761f21fd9230b137705dd46f05046c77eee` |

The previous release also tested the original cat sounds, version-specific dialogue, admin commands and two-player Essential hosting on all five Minecraft versions. [1.2.0 gameplay checks](../../blob/v1.2.0/TESTING.md)
