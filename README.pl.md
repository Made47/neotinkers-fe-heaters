# Neo Tinkers' FE Heaters

🇬🇧 [In English](README.md)

Grzejniki elektryczne do [Neo Tinkers'](https://github.com/vancevoj/neotinkers) na NeoForge 1.21.1. Topią na Forge Energy, więc lawa nie jest potrzebna.

| Blok | Co ogrzewa |
| --- | --- |
| Suszony kamienny grzejnik elektryczny | piec metalurgiczny (w ścianie), piec topniczy (pod nim) |
| Palony kamienny grzejnik elektryczny | odlewnię (w ścianie), topiarkę (pod nią) |

Wstaw grzejnik w ścianę zamiast zbiornika paliwa i podłącz dowolny kabel FE. Wystarczy jeden, większa liczba to większy zapas energii. Energię widać na pasku paliwa w oknie pieca. Kliknij grzejnik prawym przyciskiem, żeby zobaczyć, ile jej ma.

Receptura: 4 suszone lub palone cegły w rogach, 4 sztabki złota po bokach, blok redstone'u w środku.

## Ustawienia

Piec pobiera FE prosto z grzejników i tylko wtedy, gdy pracuje. Grzejniki mają pierwszeństwo przed innym paliwem, a gdy zabraknie energii, zbiorniki z lawą przejmują grzanie.

Piec topniczy i topiarka zużywają 50 FE/t. Piec metalurgiczny i odlewnia zużywają wielokrotność tej wartości, rosnącą z ich wielkością tak jak przy innych paliwach. Grzejnik daje 1500 °C i szybkość 15, tyle co płomienna krew.

Wszystko zmienisz w konfiguracji serwera `tconstructfeheaters-server.toml`: `energyPerTick`, `temperature`, `speed`, `capacity` (100 000 FE) i `maxInput` (10 000 FE naraz).

## Budowanie

```
./gradlew build
```

Pomysł pochodzi z [Tinkers Construct electric Heaters](https://www.curseforge.com/minecraft/mc-mods/tinkers-construct-electric-heaters) na Forge 1.20.1. Kod i tekstury są nowe. To nie jest oficjalny mod Tinkers' Construct ani Neo Tinkers'. Licencja: MIT.
