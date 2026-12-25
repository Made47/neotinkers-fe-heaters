# FE Heaters for Tinkers'

🇬🇧 [In English](README.md)

Grzejniki elektryczne do [Neo Tinkers'](https://github.com/vancevoj/neotinkers) na NeoForge 1.21.1. Topią na Forge Energy, więc lawa nie jest potrzebna.

| Blok | Co ogrzewa |
| --- | --- |
| Suszony kamienny grzejnik elektryczny | piec metalurgiczny (w ścianie), piec topniczy (pod nim) |
| Palony kamienny grzejnik elektryczny | odlewnię (w ścianie), topiarkę (pod nią) |

Wstaw grzejnik w ścianę zamiast zbiornika paliwa i podłącz dowolny kabel FE. Wystarczy jeden, większa liczba to większy zapas energii. Energię widać na pasku paliwa w oknie pieca. Kliknij grzejnik prawym przyciskiem, żeby zobaczyć, ile jej ma.

Receptura: 4 suszone lub palone cegły w rogach, 4 sztabki złota po bokach, blok redstone'u w środku.

## Ustawienia

Grzejnik daje 1500 °C i szybkość 15, tyle co płomienna krew. 2000 FE starcza na 10 jednostek ciepła. Piec topniczy pobiera 50 FE/t, a piec metalurgiczny i odlewnia tym więcej, im są większe.

- Koszt, temperatura i szybkość są w recepturze `feheaters:fuel/energy`. Zmienisz je paczką danych albo KubeJS, zobacz [przykład](examples/kubejs/server_scripts/fe_heaters.js).
- Pojemność (100 000 FE) i największa ilość przyjmowana naraz (10 000 FE) są w konfiguracji serwera `feheaters-server.toml`.

## Budowanie

```
./gradlew build
```

Pomysł pochodzi z [Tinkers Construct electric Heaters](https://www.curseforge.com/minecraft/mc-mods/tinkers-construct-electric-heaters) na Forge 1.20.1. Kod i tekstury są nowe. To nie jest oficjalny mod Tinkers' Construct ani Neo Tinkers'. Licencja: MIT.
