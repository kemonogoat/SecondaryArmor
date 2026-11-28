# SecondaryArmor (NeoForge 1.21.1)

Segunda armadura junto a la vanilla. Botón casquito dentro de la caja del jugador (gris oscuro = cerrado, gris = abierto).
En cada slot, estilo Curios: puntito arriba a la derecha = visibilidad (también en la armadura vanilla); abajo a la derecha = check (efecto activo) / X (efecto negado) / candado (el servidor desactiva los efectos).

## Compilar
```
./gradlew build        # el .jar queda en build/libs/
./gradlew runClient    # probar
```
Requiere JDK 21. Si `neo_version` (gradle.properties) o la versión de `net.neoforged.moddev` (build.gradle) no resuelven, pon las últimas de https://projects.neoforged.net/neoforged/neoforge y https://projects.neoforged.net/neoforged/moddevgradle

## Config
`config/secondaryarmor-common.toml` → `secondaryArmorGivesEffects = false|true` (false = candado "Server disables secondary effect")

## Portar a otra versión o modloader
Ver [PORTING.md](PORTING.md).
