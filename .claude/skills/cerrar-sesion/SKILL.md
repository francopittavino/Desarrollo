---
name: cerrar-sesion
description: Cierra una sesión de trabajo guardando todos los cambios en un commit y subiéndolos al repo remoto (git push). Usar cuando el usuario diga "cerrar sesión", "/cerrar-sesion" o quiera subir su trabajo al terminar.
---

# Cerrar sesión

Sube el trabajo local de `C:\Desarrollo` a `origin` (https://github.com/francopittavino/Desarrollo).

## Pasos

1. Ejecutar `git status --short`.
   - Si no hay cambios y no hay commits pendientes de push, informar que todo está al día y terminar.
2. Revisar los archivos modificados. Si alguno parece contener secretos (`.env`, credenciales, tokens, `.claude/settings.local.json`), excluirlo y avisar al usuario.
3. `git add -A` (sin los archivos excluidos) y crear un commit con un mensaje breve en español que describa los cambios (mirar `git diff --cached --stat`). Si el usuario pasó un mensaje como argumento, usar ese.
4. `git pull --rebase origin main` para integrar cambios remotos (omitir si `origin/main` todavía no existe).
   - Si hay conflictos, explicarlos y ayudar a resolverlos. Nunca usar `push --force`.
5. `git push -u origin main`.
6. Mostrar un resumen: commit(s) subidos y confirmación del push.
