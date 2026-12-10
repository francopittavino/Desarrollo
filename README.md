# Capital Humano — TP Desarrollo de Software 2026

Implementación de los casos de uso del TP de Diseño de Sistemas (Capital Humano): evaluación de candidatos por
competencias mediante cuestionarios.

| Carpeta | Contenido |
|---|---|
| [`api/`](api) | Backend Spring Boot 4 (Java 25): API REST, lógica de negocio, DAO (Spring Data JPA / Hibernate), tests |
| [`frontend/`](frontend) | Frontend Next.js 16 (App Router, TypeScript, Tailwind) |
| [`api/src/main/resources/schema.sql`](api/src/main/resources/schema.sql) | Script de creación de tablas (PostgreSQL) |
| [`api/src/main/resources/data.sql`](api/src/main/resources/data.sql) | Script de datos iniciales (seed) |
| [`docs/diagramas/`](docs/diagramas) | Diagramas de clases, secuencia, entidad-relación y despliegue (reflejan el código) |

## Requisitos

- **Java 25** (JDK). Maven no hace falta: se usa el wrapper `mvnw` incluido.
- **PostgreSQL** 14 o superior.
- **Node.js 20.9** o superior (para Next.js).

## 1. Base de datos

Crear el usuario y la base (una sola vez):

```sql
CREATE ROLE capital LOGIN PASSWORD 'capital';
CREATE DATABASE capital_humano OWNER capital;
```

Las tablas y los datos iniciales **se crean solos al iniciar la API** (`spring.sql.init.mode=always`). Ambos scripts
son idempotentes, así que se pueden volver a correr sin duplicar datos. Para ejecutarlos a mano:

```bash
psql -U capital -d capital_humano -f api/src/main/resources/schema.sql
psql -U capital -d capital_humano -f api/src/main/resources/data.sql   # seed
```

Para volver al estado inicial: `DROP DATABASE capital_humano;`, crearla de nuevo y reiniciar la API.

La conexión se configura en `api/src/main/resources/application.properties` y se puede pisar con las variables de
entorno `DB_URL`, `DB_USER` y `DB_PASSWORD` (por defecto `jdbc:postgresql://localhost:5432/capital_humano`,
`capital` / `capital`).

## 2. Backend (API)

```bash
cd api
./mvnw spring-boot:run          # Windows: mvnw.cmd spring-boot:run
```

- API: <http://localhost:8080/api>
- Documentación Swagger: <http://localhost:8080/swagger-ui.html>. Para probar los endpoints protegidos, ejecutar
  `POST /api/auth/login`, copiar el `token` de la respuesta y pegarlo en el botón **Authorize**.

### Tests unitarios

```bash
cd api
./mvnw test                     # JUnit 5 + Mockito; genera target/site/jacoco/index.html
```

Los tests están en `api/src/test/java` y prueban la capa de servicio con mocks de los DAO. Cobertura de líneas
(JaCoCo) de las clases de servicio testeadas:

| Clase | Líneas | Ramas |
|---|---|---|
| `PreguntaService` | 100 % | 87,5 % |
| `OrdenMeritoService` | 100 % | 88,9 % |
| `EvaluacionService` | 100 % | 94,4 % |
| `GeneradorClaves` | 100 % | 100 % |
| `CuestionarioService` | 98,6 % | 90,0 % |
| `CandidatoService` | 96,4 % | 88,5 % |
| `Validador` | 96,8 % | 95,5 % |
| `ExportadorExcel` | 93,5 % | 100 % |

## 3. Frontend

```bash
cd frontend
cp .env.example .env.local      # NEXT_PUBLIC_API_URL=http://localhost:8080/api
npm install
npm run dev                     # http://localhost:3000
```

Si el frontend corre en otra URL, indicarla a la API con la variable de entorno `FRONTEND_URL` (CORS).

## Usuarios de prueba (seed)

| Rol | Datos de ingreso |
|---|---|
| Consultor | usuario `JPEREZ`, contraseña `consultor` (LDAP simulado: la contraseña es la misma para todos los consultores) |
| Candidato con cuestionario ACTIVO | DNI `28345678`, clave `ABCD2345` (GARCIA, LUIS) |

Otros datos útiles del seed: el puesto `082 - ENCARGADO` (LOOPCORTEX) tiene una evaluación con cuestionarios en
todos los estados, para emitir la orden de mérito; el puesto `JEFE DE COMPRAS` no puede evaluarse porque la
competencia NEGOCIACIÓN no tiene preguntas suficientes (CU025, flujo 9.A).

Para evaluar a un candidato nuevo y completar su cuestionario: en el frontend, *Evaluar candidatos* → elegir el
candidato y el puesto → *Generar claves* → *Confirmar*. Después se ingresa como candidato con su documento y la
clave generada.

## Casos de uso y endpoints

Todos los endpoints (salvo el login) requieren el header `Authorization: Bearer <token>` que devuelve el CU001. Los de
`/api/cuestionario` son del candidato y el resto del consultor. Los errores se devuelven como
`{ "message": "...", "errores": ["..."] }` con estado 400 (validación), 401 (sin sesión), 403 (sin permiso para ese tipo de usuario), 404 (no existe) o 409 (conflicto).

| CU | Descripción | Método y endpoint | Pantalla |
|---|---|---|---|
| 01 | Autenticar usuario | `POST /api/auth/login` · `POST /api/auth/logout` | `/login` |
| 06 | Importar candidatos | `POST /api/candidatos/importar` (multipart, campo `archivo`) | `/candidatos/importar` |
| 08 | Buscar puestos | `GET /api/puestos?codigo=&nombre=&empresa=` · `GET /api/puestos/{id}` | `/puestos` |
| 09 | Dar de alta puesto | `POST /api/puestos` | `/puestos/nuevo` |
| 12 | Buscar competencias | `GET /api/competencias?nombre=` · `GET /api/competencias/{id}/factores` | `/competencias` |
| 13 | Dar de alta competencia | `POST /api/competencias` | `/competencias` |
| 16 | Buscar factores | `GET /api/factores?competencia=&nombre=` | — |
| 17 | Dar de alta factor | `POST /api/factores` | `/competencias` |
| 20 | Gestionar preguntas | `GET /api/preguntas?idCompetencia=&idFactor=&nombre=` · `GET /api/preguntas/{id}` | `/preguntas` |
| 21 | Dar de alta pregunta | `POST /api/preguntas` | `/preguntas/nueva` |
| 22 | Modificar pregunta | `PUT /api/preguntas/{id}` | `/preguntas/{id}` |
| 23 | Dar de baja pregunta | `DELETE /api/preguntas/{id}` | `/preguntas` |
| 24 | Gestionar opciones de respuesta | `GET /api/opciones-respuesta?nombre=` · `GET /api/opciones-respuesta/{id}` | `/opciones` |
| 29 | Dar de alta opción de respuesta | `POST /api/opciones-respuesta` | `/opciones/nueva` |
| 25 | Evaluar candidatos | `GET /api/candidatos?apellido=&nombre=&nroCandidato=` · `POST /api/evaluaciones/verificar-candidatos` · `GET /api/evaluaciones/puestos/{idPuesto}/competencias` · `POST /api/evaluaciones/claves` · `POST /api/evaluaciones` · `GET /api/evaluaciones/{id}/claves.xls` | `/evaluaciones/nueva` |
| 26 | Completar cuestionario | `POST /api/cuestionario/ingreso` · `POST /api/cuestionario/iniciar` · `GET /api/cuestionario/bloque` · `POST /api/cuestionario/bloque` | `/cuestionario` |
| 28 | Emitir orden de mérito | `GET /api/orden-merito/puestos?codigo=&nombre=&empresa=` · `GET /api/orden-merito/puestos/{idPuesto}/evaluaciones` · `GET /api/orden-merito/puestos/{idPuesto}?evaluaciones=1,2` | `/orden-merito` |
| — | Empresas (auxiliar del CU09) | `GET /api/empresas` | — |

El CU033 (generar pregunta con IA) es opcional y no se implementó.

### Ejemplos con curl

```bash
API=http://localhost:8080/api

# CU001 - Login del consultor (guardar el token)
TOKEN=$(curl -s -X POST $API/auth/login -H "Content-Type: application/json" \
  -d '{"tipoAcceso":"CONSULTOR","usuario":"JPEREZ","password":"consultor"}' | sed -E 's/.*"token":"([^"]+)".*/\1/')
AUTH="Authorization: Bearer $TOKEN"

# CU013 - Alta de competencia
curl -X POST $API/competencias -H "$AUTH" -H "Content-Type: application/json" \
  -d '{"codigo":"ORG","nombre":"Organización","descripcion":"Planifica y prioriza tareas","tipo":"ACTITUDINAL"}'

# CU017 - Alta de factor (idCompetencia de la respuesta anterior)
curl -X POST $API/factores -H "$AUTH" -H "Content-Type: application/json" \
  -d '{"codigo":"ORG-P","nombre":"Planificación","descripcion":"Arma planes de trabajo","idCompetencia":7,"nroOrden":1}'

# CU029 - Alta de opción de respuesta
curl -X POST $API/opciones-respuesta -H "$AUTH" -H "Content-Type: application/json" \
  -d '{"nombre":"Calidad","descripcion":"Escala de calidad","items":[{"orden":1,"descripcion":"Bueno"},{"orden":2,"descripcion":"Regular"},{"orden":3,"descripcion":"Malo"}]}'

# CU024 - Buscar opciones de respuesta
curl "$API/opciones-respuesta?nombre=frecuencia" -H "$AUTH"

# CU009 - Alta de puesto
curl -X POST $API/puestos -H "$AUTH" -H "Content-Type: application/json" \
  -d '{"codigo":"QA-1","nombre":"Tester QA","descripcion":"Pruebas de software","idEmpresa":2,
       "caracteristicas":[{"idCompetencia":1,"ponderacion":6},{"idCompetencia":2,"ponderacion":5}]}'

# CU020 - Buscar preguntas (al menos un criterio)
curl "$API/preguntas?idCompetencia=1" -H "$AUTH"

# CU021 - Alta de pregunta (las ponderaciones deben sumar 10)
curl -X POST $API/preguntas -H "$AUTH" -H "Content-Type: application/json" \
  -d '{"idCompetencia":1,"idFactor":2,"nombre":"Revisión del presupuesto","enunciado":"¿El presupuesto debe revisarse en cada hito?",
       "idOpcionRespuesta":1,"ponderaciones":[{"idItem":1,"valor":10},{"idItem":2,"valor":0}]}'

# CU022 - Modificar pregunta / CU023 - Dar de baja pregunta
curl -X PUT $API/preguntas/1 -H "$AUTH" -H "Content-Type: application/json" \
  -d '{"idCompetencia":1,"idFactor":1,"nombre":"Línea base","enunciado":"¿Se define una línea base del cronograma?",
       "idOpcionRespuesta":1,"ponderaciones":[{"idItem":1,"valor":10},{"idItem":2,"valor":0}]}'
curl -X DELETE $API/preguntas/1 -H "$AUTH"

# CU006 - Importar candidatos (CSV separado por ';' con encabezado; ver frontend/public/ejemplo-candidatos.csv)
curl -X POST $API/candidatos/importar -H "$AUTH" -F "archivo=@frontend/public/ejemplo-candidatos.csv"

# CU025 - Evaluar candidatos
curl -X POST $API/evaluaciones/verificar-candidatos -H "$AUTH" -H "Content-Type: application/json" -d '{"idsCandidatos":[3]}'
curl $API/evaluaciones/puestos/1/competencias -H "$AUTH"
curl -X POST $API/evaluaciones/claves -H "$AUTH" -H "Content-Type: application/json" -d '{"idsCandidatos":[3]}'
curl -X POST $API/evaluaciones -H "$AUTH" -H "Content-Type: application/json" \
  -d '{"idPuesto":1,"candidatos":[{"idCandidato":3,"clave":"<CLAVE_GENERADA>"}]}'
curl -o claves.xls $API/evaluaciones/<ID_EVALUACION>/claves.xls -H "$AUTH"

# CU028 - Orden de mérito
curl "$API/orden-merito/puestos?nombre=encargado" -H "$AUTH"
curl "$API/orden-merito/puestos/1" -H "$AUTH"

# CU001 + CU026 - Login del candidato y cuestionario
CAND=$(curl -s -X POST $API/auth/login -H "Content-Type: application/json" \
  -d '{"tipoAcceso":"CANDIDATO","tipoDoc":"DNI","nroDoc":"28345678","clave":"ABCD2345"}' | sed -E 's/.*"token":"([^"]+)".*/\1/')
curl -X POST $API/cuestionario/ingreso -H "Authorization: Bearer $CAND"
curl -X POST $API/cuestionario/iniciar -H "Authorization: Bearer $CAND"
curl $API/cuestionario/bloque -H "Authorization: Bearer $CAND"
curl -X POST $API/cuestionario/bloque -H "Authorization: Bearer $CAND" -H "Content-Type: application/json" \
  -d '{"nroBloque":1,"respuestas":[{"idPreguntaCuestionario":<ID>,"idItem":<ID_ITEM>}]}'
```

## Arquitectura

```
frontend (Next.js)  ──HTTP/JSON──▶  controller ─▶ service ─▶ dao ─▶ PostgreSQL
                                      (DTO)      (negocio)   (JPA)
```

- **controller**: endpoints REST; reciben y devuelven DTOs y no tienen lógica de negocio.
- **service**: lógica de negocio (cumplen el rol de los *gestores*), independiente de la presentación.
- **dao**: patrón DAO con Spring Data JPA (`JpaRepository`, consultas derivadas y JPQL).
- **domain**: entidades JPA (Lombok).
- **exception**: excepciones propias y `GlobalExceptionHandler` (`@RestControllerAdvice`).
- **Validaciones**: los DTO de entrada usan Bean Validation (`@NotBlank`, `@NotNull`, `@Size`) y los controllers `@Valid`,
  con lo que los datos mal formados se rechazan con 400 antes de llegar al service. Las reglas de negocio (que las
  ponderaciones sumen 10, que no haya duplicados, etc.) las valida cada service con `Validador`.

Cada pantalla es una página de `frontend/app`:

- La sesión (token del CU001) se guarda en una cookie de sesión del navegador.
- `frontend/proxy.ts` corre en el servidor antes de cada pantalla: sin sesión redirige al login, y si el tipo de
  usuario no corresponde (consultor / candidato) lo lleva a su pantalla.
- El layout del consultor y las pantallas de listado (opciones de respuesta, puestos, modificar pregunta) son
  **Server Components**: obtienen los datos de la API en el servidor (`lib/apiServidor.ts`) y se los pasan por props
  a un Client Component con la parte interactiva (filtros, formularios). Las rutas dinámicas leen `await params`.
- Los formularios y pantallas con mucha interacción (alta de pregunta, cuestionario, evaluar candidatos) son
  Client Components (`"use client"`) que llaman a la API con `lib/api.ts`.

### Patrones de diseño

| Patrón | Dónde |
|---|---|
| **State** | Ciclo de vida del cuestionario: `domain/estado/EstadoCuestionario` y sus estados (`EstadoActivo`, `EstadoEnProceso`, `EstadoCompleto`, `EstadoIncompleto`, `EstadoSinContestar`, `EstadoFinal`) |
| **Factory** | `EstadoCuestionarioFactory` crea el estado a partir del valor guardado en la base |
| **Strategy** | Autenticación del CU001: `EstrategiaAutenticacion` con `AutenticacionConsultor` y `AutenticacionCandidato` |
| **Composite** | Cálculo del puntaje del cuestionario (CU026, usado en el CU028): `domain/puntaje/ComponentePuntaje` (componente), `PuntajeSimple` (hoja: ponderación elegida), `PuntajeCompuesto` con `PuntajeFactor` (suma / 2) y `PuntajePromedio` (competencia y cuestionario) |
| **Observer** | Auditoría de bajas (CU023): `PublicadorBajas` notifica a los `ObservadorBaja` (`AuditoriaObserver`, `LogBajasObserver`) |
| **DAO** | Paquete `dao`: acceso a datos separado de la lógica de negocio |
| **Builder** | `@Builder` de Lombok en entidades, DTO, `Sesion` y `EventoBaja` (por ejemplo `Pregunta.builder()...build()` en el CU021) |

## Diagramas

Los diagramas reflejan el código de este repositorio. El TP de Diseño de Sistemas se usó como guía.

- Clases: [`docs/diagramas/clases`](docs/diagramas/clases), en tres vistas:
  - **Dominio**: entidades, enumeraciones y el patrón State con su Factory.
  - **Capas**: controllers, services y DAO, con sus dependencias.
  - **Patrones**: Strategy, Observer, State + Factory, Composite, DAO y Builder.
- Secuencia: uno por cada CU implementado (CU001, CU006, CU009, CU013, CU017, CU020 a CU029) en [`docs/diagramas/secuencia`](docs/diagramas/secuencia)
- Entidad-relación (generado desde `schema.sql`): [`docs/diagramas/entidad-relacion`](docs/diagramas/entidad-relacion)
- Despliegue: [`docs/diagramas/despliegue`](docs/diagramas/despliegue)

Cada diagrama está como fuente PlantUML (`.puml`) y como imagen (`.png`). Para regenerar las imágenes:

```bash
java -jar plantuml.jar -charset UTF-8 -tpng "docs/diagramas/**/*.puml"
```
