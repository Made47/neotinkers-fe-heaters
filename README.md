# Neo Tinkers' FE Heaters

🇵🇱 [Po polsku](README.pl.md)

Electric heaters for [Neo Tinkers'](https://github.com/vancevoj/neotinkers) on NeoForge 1.21.1. They melt with Forge Energy, so no lava is needed.

| Block | Heats |
| --- | --- |
| Seared Electric Heater | smeltery (in a wall), melter (below it) |
| Scorched Electric Heater | foundry (in a wall), alloyer (below it) |

Put the heater in the wall where the fuel tank would go and connect any FE cable. One is enough, more of them store more energy. The energy shows in the fuel bar of the smeltery. Right click a heater to see how much it holds.

Recipe: 4 seared or scorched bricks in the corners, 4 gold ingots on the sides, a redstone block in the middle.

## Settings

The structure takes FE straight from the heaters, only while it works. Heaters go before other fuels, and tanks with lava take over when the energy runs out.

A melter or alloyer uses 50 FE/t. A smeltery or foundry uses a multiple of that, growing with its size like for other fuels. Heat is 1500 °C with speed 15, the same as blazing blood.

All of it is in the server config `tconstructfeheaters-server.toml`: `energyPerTick`, `temperature`, `speed`, `capacity` (100,000 FE) and `maxInput` (10,000 FE at once).

## Build

```
./gradlew build
```

Inspired by [Tinkers Construct electric Heaters](https://www.curseforge.com/minecraft/mc-mods/tinkers-construct-electric-heaters) for Forge 1.20.1. The code and textures are new. Not an official Tinkers' Construct or Neo Tinkers' mod. License: MIT.
