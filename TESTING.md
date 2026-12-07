# Gameplay checks for Borya English 1.2.2

## Gooba conversation regression

The control test used Minecraft 1.21.11, Fabric Loader 0.19.5, Gooba’s 40 enabled mod JARs, a copy of an existing survival world and the profile’s saved keybindings. Borya was alive and within conversation range. The profile assigned R to his wheel and backslash to Essential’s emotes. ViaFabricPlus had 26.2 selected.

Two runs used Borya 1.2.1. With OpSec 1.1.7.1 set to **Spoof as Vanilla**, the game received K and opened skills. Tapping R, holding R through keyboard repeats and pressing R from skills all failed to open the wheel. In the comparison run, explicitly allowing Borya’s mod messages in the disposable profile restored the wheel. Clicking **Follow me** changed the companion’s follow state on the server. The earlier 1.2.1 controls test used different OpSec defaults and missed this profile-specific failure.

With the 1.2.2 JAR installed and the original OpSec settings restored in the test copy, a macOS R keypress opened Borya’s conversation wheel. Holding R through repeats, pressing K then R, and right-clicking Borya with both hands empty also opened it. Clicking the visible **Follow me** option changed the integrated server’s follow state from off to on.

## Other Minecraft versions

On **26.1, 26.1.2, 26.2 and 26.3**, R opened the wheel from normal gameplay and from the main skills screen. Each test clicked the visible **Follow me** option and checked that the authoritative follow state changed on the integrated server.

## Essential Host World

On **1.21.11**, the host kept Gooba’s original OpSec settings, opened Borya’s wheel, then used Essential 1.5.2.1 to share the world. A second Minecraft client joined and opened its own wheel with R over Fabric networking. The guest clicked the visible **Follow me** option. The host stayed in the world while the guest had the wheel open, and the server applied the guest’s choice.

On **26.3**, both the host and the guest opened their wheels with R. The guest selected **Follow me**, and the host server confirmed that following turned on. These tests connected two local clients through the port opened by Essential. They did not exercise internet invitations.

## Release files

All five JARs built from source matched the independent installer’s reconstruction from the original English archive.

| Minecraft Java | JAR SHA-256 |
| --- | --- |
| 1.21.11 | `a124409ae5aaa555df0e464ffadd20b21650b7629c95997c37e5fa3a43b25350` |
| 26.1 | `6a64647c796e1bbbcdb4c63e98598240b6957ec2cb721d9220120ecc84523928` |
| 26.1.2 | `34a6ff16dd4da3383827974679df3ae42415ffddd98bb10a72d6c90772e0c6a8` |
| 26.2 | `7131ef32fde29e8d0666d9fb17f40dd1e7d13eb09ef1e778971ff7548752fcc3` |
| 26.3 | `fe6610e762ecdaace4836f1e486ac579717db1a2b7ef84bf7eb7fdd730558d61` |

Earlier reports cover the centered skills UI, encounter dialogue, original cat sounds and operator commands. [1.2.1 skills and click tests](../../blob/v1.2.1/TESTING.md) · [1.2.0 dialogue and command tests](../../blob/v1.2.0/TESTING.md)
