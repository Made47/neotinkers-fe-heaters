# FE Heaters for Tinkers'

🇵🇱 [Po polsku](README.pl.md)

Electric heaters for [Neo Tinkers'](https://github.com/vancevoj/neotinkers) on NeoForge 1.21.1. They melt with Forge Energy, so no lava is needed.

| Block | Heats |
| --- | --- |
| Seared Electric Heater | smeltery (in a wall), melter (below it) |
| Scorched Electric Heater | foundry (in a wall), alloyer (below it) |

Put the heater in the wall where the fuel tank would go and connect any FE cable. One is enough, more of them store more energy. The energy shows in the fuel bar of the smeltery. Right click a heater to see how much it holds.

Recipe: 4 seared or scorched bricks in the corners, 4 gold ingots on the sides, a redstone block in the middle.

## Settings

Heat is 1500 °C with speed 15, the same as blazing blood. 2000 FE lasts for 10 units of heat. A melter uses 50 FE/t, and a smeltery or foundry uses more the larger it is.

- Cost, temperature and speed are in the recipe `feheaters:fuel/energy`. Change it with a data pack or KubeJS, see [the example](examples/kubejs/server_scripts/fe_heaters.js).
- Capacity (100,000 FE) and the most energy taken at once (10,000 FE) are in the server config `feheaters-server.toml`.

## Build

```
./gradlew build
```

Inspired by [Tinkers Construct electric Heaters](https://www.curseforge.com/minecraft/mc-mods/tinkers-construct-electric-heaters) for Forge 1.20.1. The code and textures are new. Not an official Tinkers' Construct or Neo Tinkers' mod. License: MIT.
