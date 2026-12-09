# AutoLevel (Cobbleverse / Cobblemon 1.7.3 · Minecraft 1.21.1 · Fabric)

Tus Pokémon (party y PC) ganan XP solos cada cierto tiempo, sin combatir.
Usa `Pokemon#addExperienceWithPlayer` de Cobblemon, así que se respeta el nivel máximo,
los movimientos nuevos y las evoluciones normales. No toca stats ni Pokémon salvajes/ajenos.

## Compilar el .jar (opción A: GitHub, sin instalar nada)
1. Creá un repositorio nuevo en GitHub y subí TODO el contenido de esta carpeta (incluida `.github`).
2. Pestaña **Actions** → workflow **Build** → esperá el tilde verde.
3. Entrá a la ejecución → sección **Artifacts** → descargá `autolevel-jar` → dentro está `autolevel-1.0.0.jar`.
   (Si falla, copiá el error rojo del log: sirve para corregir cualquier diferencia de API.)

## Compilar (opción B: en tu PC)
Requisitos: JDK 21 y Gradle 8.10+. En la carpeta del proyecto: `gradle build`.
El jar queda en `build/libs/autolevel-1.0.0.jar` (no uses el `-sources`).

## Instalar
Copiá el jar a la carpeta `mods` de tu instancia de Cobbleverse (en el servidor también, si jugás en uno).

## Config (`config/autolevel.json`, se crea al primer arranque)
- `intervalSeconds`: cada cuántos segundos se da XP (60 por defecto).
- `xpPerInterval`: XP por Pokémon en cada intervalo (100 por defecto).
- `applyToParty` / `applyToPC`: a quién aplicar.
- `enabled`: interruptor global. `disabledPlayers`: jugadores que lo apagaron para sí.

## Comandos
- `/autolevel [status]` · `/autolevel on` · `/autolevel off` (cada jugador, para sí mismo)
- `/autolevel server on|off` y `/autolevel reload` (solo ops / permiso 2)
