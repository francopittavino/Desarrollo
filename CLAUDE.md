# TP Desarrollo de Software 2026: Capit@l Humano

Implementación en Spring Boot (`api/`) + Next.js (`frontend/`) de los CU del TP de Diseño. Entrega: **13/12/2026**.
Cómo levantarlo y endpoints por CU: ver `README.md`.

## Prioridad de trabajo (leer al iniciar cada sesión)

1. **El material de la cátedra manda.** Está en `material-catedra/` (Teoria/, Practica/, Extra/).
   Ante cualquier duda de cómo hacer algo, primero se consulta ese material y se sigue lo dado en clase,
   **aunque eso implique cambiar código que ya está hecho**. Lo existente se adapta al material, no al revés.
   - Antes de tocar una capa, revisar el apunte/guía correspondiente (p. ej. `Teoria/14-Spring boot.pdf`,
     `Practica/Guia 5 ... (API REST)`, `Practica/NextJS - DS 2026.pdf`, `Teoria/15-Pruebas.pdf`, `Teoria/09-patrones.pdf`).
   - Usar Lombok e Hibernate/JPA donde se pueda; inyección por constructor (`@RequiredArgsConstructor`).
   - Capas controller → service → DAO/repository; controllers con DTOs, `ResponseEntity`, errores con
     `@RestControllerAdvice`. Tests con JUnit + Mockito.
2. Recién después, mantener y mejorar lo ya implementado (requisitos del enunciado: cobertura ≥80% en
   3 servicios, 4 patrones, README con endpoints por CU, diagramas).

`material-catedra/` está en `.gitignore`: es solo local, no se sube al repo (que es público).
Si no está en tu compu, copiá ahí la carpeta de material de la materia.

## Independencia del repo de Diseño

El repo del TP de Diseño (`francopittavino/Design`) es **independiente** y no se mezcla con este.
De ahí solo se toma lo necesario (ideas del modelo); no se copia su código ni se lo agrega como submódulo.
El TP de Diseño es **solo una guía**: no se entrega tal cual. Los diagramas de `docs/diagramas/` son los de
este TP y se modifican para que reflejen el código real (si el código cambia, se actualizan los diagramas).

## Flujo de trabajo

- Se trabaja directo en `main`. Al empezar: `/iniciar-sesion`; al terminar: `/cerrar-sesion`.
- Commits en español, estilo Conventional Commits. Nunca `push --force`.
