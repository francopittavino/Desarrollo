---
name: iniciar-sesion
description: Inicia una sesión de trabajo trayendo los últimos cambios del repo remoto (git pull). Usar cuando el usuario diga "iniciar sesión", "/iniciar-sesion" o quiera sincronizar antes de empezar a trabajar.
---

# Iniciar sesión

Sincroniza el repo local `C:\Desarrollo` con `origin` (https://github.com/francopittavino/Desarrollo) antes de empezar a trabajar.

## Pasos

1. Ejecutar `git status --short` para ver si hay cambios locales sin commitear.
   - Si los hay, avisar al usuario y preguntar si quiere guardarlos con `git stash` antes del pull, o abortar. No descartar cambios por tu cuenta.
2. Ejecutar `git fetch origin`.
3. Si la rama remota `origin/main` todavía no existe (repo vacío), informar que no hay nada para traer y terminar.
4. Ejecutar `git pull --rebase origin main`.
   - Si hay conflictos, listar los archivos en conflicto, explicarlos y ayudar a resolverlos. No usar `--force` ni `reset --hard`.
5. Si se hizo `stash` en el paso 1, ejecutar `git stash pop`.
6. Leer `CLAUDE.md` (sección "Prioridad de trabajo") y tenerla presente toda la sesión: el material de `material-catedra/` tiene prioridad sobre lo ya implementado. Verificar que exista `material-catedra/`; si no está, avisar al usuario que la copie (no se versiona).
7. Mostrar un resumen breve: commits nuevos traídos (`git log --oneline ORIG_HEAD..HEAD` si aplica), estado final y un recordatorio de una línea de la prioridad de trabajo.
