-- Datos de prueba de Capit@l Humano (idempotente: se puede ejecutar varias veces).
-- Se ejecuta automáticamente al iniciar la API (spring.sql.init.mode=always) o a mano con:
--   psql -U capital -d capital_humano -f api/src/main/resources/data.sql
--
-- Consultor: usuario JPEREZ, contraseña "consultor" (LDAP simulado).
-- Candidato con cuestionario ACTIVO: DNI 28345678, clave ABCD2345 (GARCIA LUIS).
-- La competencia NEGOCIACIÓN tiene un factor con una sola pregunta: el puesto JEFE DE COMPRAS
-- no puede evaluarse (CU025 flujo 9.A).
INSERT INTO empresa (id_empresa, nombre) VALUES
  (1, 'LOOPCORTEX'),
  (2, 'VSOFTWARE'),
  (3, 'AGRO LITORAL S.A.'),
  (4, 'CAPITAL HUMANO CONSULTORES')
ON CONFLICT (id_empresa) DO NOTHING;
INSERT INTO consultor (id_consultor, id_empresa, usuario, nombre, apellido) VALUES
  (1, 4, 'JPEREZ', 'JUAN', 'PEREZ')
ON CONFLICT (id_consultor) DO NOTHING;

INSERT INTO opcion_de_respuesta (id_opcion, nombre, descripcion) VALUES
  (1, 'VERDADERO / FALSO', NULL),
  (2, 'FRECUENCIA', NULL),
  (3, 'GRADO DE ACUERDO', NULL),
  (4, 'SI / NO', NULL)
ON CONFLICT (id_opcion) DO NOTHING;
INSERT INTO item_opcion_de_respuesta (id_item, id_opcion, orden, descripcion) VALUES
  (1, 1, 1, 'VERDADERO'),
  (2, 1, 2, 'FALSO'),
  (3, 2, 1, 'SIEMPRE'),
  (4, 2, 2, 'CASI SIEMPRE'),
  (5, 2, 3, 'A VECES'),
  (6, 2, 4, 'NUNCA'),
  (7, 3, 1, 'TOTALMENTE DE ACUERDO'),
  (8, 3, 2, 'DE ACUERDO'),
  (9, 3, 3, 'NI DE ACUERDO NI EN DESACUERDO'),
  (10, 3, 4, 'EN DESACUERDO'),
  (11, 3, 5, 'TOTALMENTE EN DESACUERDO'),
  (12, 4, 1, 'SI'),
  (13, 4, 2, 'NO')
ON CONFLICT (id_item) DO NOTHING;

INSERT INTO competencia (id_competencia, codigo, nombre, descripcion, tipo) VALUES
  (1, 'GP', 'GESTIÓN DE PROYECTOS', NULL, 'TECNICA'),
  (2, 'LID', 'LIDERAZGO', NULL, 'ACTITUDINAL'),
  (3, 'TEQ', 'TRABAJO EN EQUIPO', NULL, 'ACTITUDINAL'),
  (4, 'COM', 'COMUNICACIÓN', NULL, 'ACTITUDINAL'),
  (5, 'JAVA', 'PROGRAMACIÓN JAVA', NULL, 'TECNICA'),
  (6, 'NEG', 'NEGOCIACIÓN', NULL, 'ACTITUDINAL')
ON CONFLICT (id_competencia) DO NOTHING;
INSERT INTO factor (id_factor, id_competencia, codigo, nombre, nro_orden) VALUES
  (1, 1, 'GP-T', 'GESTIÓN DEL TIEMPO', 1),
  (2, 1, 'GP-C', 'GESTIÓN DE COSTOS', 2),
  (3, 1, 'GP-R', 'GESTIÓN DE RIESGOS', 3),
  (4, 2, 'LID-D', 'TOMA DE DECISIONES', 1),
  (5, 2, 'LID-M', 'MOTIVACIÓN DEL EQUIPO', 2),
  (6, 3, 'TEQ-C', 'COLABORACIÓN', 1),
  (7, 3, 'TEQ-F', 'MANEJO DE CONFLICTOS', 2),
  (8, 4, 'COM-O', 'COMUNICACIÓN ORAL', 1),
  (9, 4, 'COM-E', 'COMUNICACIÓN ESCRITA', 2),
  (10, 5, 'JAVA-OO', 'ORIENTACIÓN A OBJETOS', 1),
  (11, 5, 'JAVA-C', 'COLECCIONES Y STREAMS', 2),
  (12, 6, 'NEG-A', 'ARGUMENTACIÓN', 1)
ON CONFLICT (id_factor) DO NOTHING;


INSERT INTO puesto (id_puesto, id_empresa, codigo, nombre, descripcion) VALUES
  (1, 1, '082', 'ENCARGADO', 'ENCARGADO DE PROYECTOS DE SOFTWARE'),
  (2, 2, '710', 'ENCARGADO', 'ENCARGADO DE ÁREA DE SOPORTE'),
  (3, 2, 'DEV-SR', 'DESARROLLADOR JAVA SR', 'DESARROLLADOR BACKEND JAVA SENIOR'),
  (4, 3, 'JC-01', 'JEFE DE COMPRAS', 'RESPONSABLE DE COMPRAS E INSUMOS'),
  (5, 3, 'AN-FUN', 'ANALISTA FUNCIONAL', 'ANALISTA FUNCIONAL DE SISTEMAS DE GESTIÓN')
ON CONFLICT (id_puesto) DO NOTHING;
INSERT INTO caracteristica_puesto (id_puesto, id_competencia, ponderacion_minima) VALUES
  (1, 1, 4.0),
  (1, 2, 3.0),
  (1, 3, 3.0),
  (2, 1, 5.0),
  (2, 3, 5.0),
  (2, 4, 5.0),
  (3, 5, 6.5),
  (3, 3, 5.0),
  (3, 4, 4.0),
  (4, 4, 5.0),
  (4, 6, 6.0),
  (5, 1, 5.0),
  (5, 4, 5.0)
ON CONFLICT (id_puesto, id_competencia) DO NOTHING;

INSERT INTO candidato (id_candidato, nro_candidato, apellido, nombre, tipo_doc, nro_doc, fecha_nacimiento, genero, nacionalidad, email, escolaridad) VALUES
  (1, '00123', 'GARCIA', 'LUIS', 'DNI', '28345678', '1981-03-14', 'H', 'ARGENTINA', 'lgarcia@mail.com', 'UNIVERSITARIO'),
  (2, '00124', 'LOPEZ', 'PEDRO', 'DNI', '31234567', '1985-07-02', 'H', 'ARGENTINA', 'plopez@mail.com', 'UNIVERSITARIO'),
  (3, '00125', 'MARTINEZ', 'ANA', 'DNI', '26345678', '1978-11-21', 'M', 'ARGENTINA', 'amartinez@mail.com', 'TERCIARIO'),
  (4, '00126', 'TORRES', 'ROSA', 'DNI', '39876543', '1996-01-30', 'M', 'ARGENTINA', 'rtorres@mail.com', 'SECUNDARIO'),
  (5, '00127', 'GARCIA', 'PEDRO', 'DNI', '30111222', '1983-05-09', 'H', 'ARGENTINA', 'pgarcia@mail.com', 'UNIVERSITARIO'),
  (6, '00128', 'FERNANDEZ', 'LUCIA', 'DNI', '35222333', '1990-09-17', 'M', 'ARGENTINA', 'lfernandez@mail.com', 'UNIVERSITARIO'),
  (7, '00129', 'SOSA', 'MARTIN', 'DNI', '33444555', '1988-12-01', 'H', 'ARGENTINA', 'msosa@mail.com', 'TERCIARIO'),
  (8, '00130', 'ROMERO', 'JULIETA', 'DNI', '40555666', '1997-04-25', 'M', 'ARGENTINA', 'jromero@mail.com', 'UNIVERSITARIO'),
  (9, '00131', 'BENITEZ', 'CARLOS', 'LE', '7654321', '1960-02-11', 'H', 'ARGENTINA', 'cbenitez@mail.com', 'SECUNDARIO'),
  (10, '00132', 'ACOSTA', 'VALENTINA', 'DNI', '41888999', '1998-08-08', 'M', 'ARGENTINA', 'vacosta@mail.com', 'UNIVERSITARIO'),
  (11, '00133', 'MEDINA', 'DIEGO', 'DNI', '29999000', '1982-06-19', 'H', 'ARGENTINA', 'dmedina@mail.com', 'UNIVERSITARIO'),
  (12, '00134', 'HERRERA', 'SOFIA', 'PP', 'AAB123456', '1993-10-05', 'M', 'ARGENTINA', 'sherrera@mail.com', 'POSGRADO'),
  (13, '00135', 'SUAREZ', 'TOMAS', 'DNI', '38123123', '1994-03-03', 'H', 'ARGENTINA', 'tsuarez@mail.com', 'UNIVERSITARIO'),
  (14, '00136', 'GIMENEZ', 'CAROLINA', 'DNI', '36456456', '1991-12-12', 'M', 'ARGENTINA', 'cgimenez@mail.com', 'TERCIARIO')
ON CONFLICT (id_candidato) DO NOTHING;

-- Preguntas (las ponderaciones de cada pregunta suman 10)
INSERT INTO pregunta (id_pregunta, id_factor, id_opcion, nombre, enunciado) VALUES
  (1, 1, 1, 'LÍNEA BASE DEL CRONOGRAMA', '¿CUANDO SE DEFINE UN CRONOGRAMA DEBE ESTABLECERSE UNA LÍNEA BASE PARA CONTROLAR LOS DESVÍOS?'),
  (2, 1, 1, 'ACTIVIDAD FIN A COMIENZO', 'EN UN CRONOGRAMA, UNA DEPENDENCIA FIN A COMIENZO INDICA QUE UNA ACTIVIDAD NO PUEDE EMPEZAR HASTA QUE TERMINE SU PREDECESORA'),
  (3, 1, 1, 'CAMINO CRÍTICO', 'ATRASAR UNA ACTIVIDAD DEL CAMINO CRÍTICO NO AFECTA LA FECHA DE FIN DEL PROYECTO'),
  (4, 2, 1, 'VALOR GANADO', 'LA METODOLOGÍA DE VALOR GANADO PERMITE PREDECIR CUÁNTO DINERO SE GASTARÁ EN UN PROYECTO SEGÚN SUS AVANCES'),
  (5, 2, 2, 'CONTROL DEL PRESUPUESTO', '¿CON QUÉ FRECUENCIA CONTROLA EL PRESUPUESTO DE SUS PROYECTOS CONTRA LO REALMENTE GASTADO?'),
  (6, 2, 1, 'RESERVA DE CONTINGENCIA', 'LA RESERVA DE CONTINGENCIA SE UTILIZA PARA CUBRIR RIESGOS IDENTIFICADOS'),
  (7, 3, 2, 'REGISTRO DE RIESGOS', '¿MANTIENE UN REGISTRO ACTUALIZADO DE LOS RIESGOS DE SUS PROYECTOS?'),
  (8, 3, 1, 'RIESGOS POSITIVOS', 'LOS RIESGOS SOLO PUEDEN TENER UN IMPACTO NEGATIVO EN EL PROYECTO'),
  (9, 3, 4, 'PLAN DE RESPUESTA', '¿DEFINE UN PLAN DE RESPUESTA PARA LOS RIESGOS DE ALTA PROBABILIDAD E IMPACTO?'),
  (10, 4, 3, 'DECISIONES CON INFORMACIÓN', 'ANTES DE TOMAR UNA DECISIÓN IMPORTANTE RECOPILO LA INFORMACIÓN NECESARIA'),
  (11, 4, 3, 'ASUMIR RESPONSABILIDAD', 'ASUMO LA RESPONSABILIDAD POR LAS DECISIONES QUE TOMO, AUNQUE EL RESULTADO NO SEA EL ESPERADO'),
  (12, 4, 3, 'POSTERGAR DECISIONES', 'SUELO POSTERGAR LAS DECISIONES DIFÍCILES HASTA QUE SEA INEVITABLE TOMARLAS'),
  (13, 5, 2, 'RECONOCER LOGROS', '¿CON QUÉ FRECUENCIA RECONOCE PÚBLICAMENTE LOS LOGROS DE SU EQUIPO?'),
  (14, 5, 3, 'OBJETIVOS COMPARTIDOS', 'COMPARTO CON EL EQUIPO LOS OBJETIVOS Y EL PROPÓSITO DEL TRABAJO QUE REALIZAMOS'),
  (15, 5, 2, 'DESARROLLO DEL EQUIPO', '¿PROMUEVE INSTANCIAS DE CAPACITACIÓN PARA LOS INTEGRANTES DE SU EQUIPO?'),
  (16, 6, 3, 'AYUDA A COMPAÑEROS', 'SOY PARTIDARIO DE AYUDAR A MIS COMPAÑEROS DE TRABAJO PARA BENEFICIAR LOS INTERESES DEL EQUIPO'),
  (17, 6, 2, 'COMPARTIR CONOCIMIENTO', '¿CON QUÉ FRECUENCIA COMPARTE CON SU EQUIPO LO QUE APRENDE?'),
  (18, 6, 3, 'TRABAJO INDIVIDUAL', 'PREFIERO RESOLVER LOS PROBLEMAS SOLO ANTES QUE PEDIR AYUDA AL EQUIPO'),
  (19, 7, 3, 'ESCUCHA ACTIVA', 'ANTE UN CONFLICTO ESCUCHO TODAS LAS POSTURAS ANTES DE OPINAR'),
  (20, 7, 2, 'DESACUERDOS ABIERTOS', '¿PLANTEA LOS DESACUERDOS DE FORMA ABIERTA Y RESPETUOSA?'),
  (21, 7, 1, 'IGNORAR CONFLICTOS', 'LA MEJOR FORMA DE MANEJAR UN CONFLICTO ES IGNORARLO HASTA QUE DESAPAREZCA'),
  (22, 8, 3, 'PRESENTACIONES', 'ME SIENTO CÓMODO PRESENTANDO IDEAS ANTE UN GRUPO'),
  (23, 8, 2, 'ADAPTAR EL MENSAJE', '¿ADAPTA SU FORMA DE HABLAR SEGÚN QUIÉN SEA SU INTERLOCUTOR?'),
  (24, 8, 4, 'CONFIRMAR COMPRENSIÓN', '¿VERIFICA QUE SU INTERLOCUTOR HAYA COMPRENDIDO EL MENSAJE?'),
  (25, 9, 3, 'CORREOS CLAROS', 'REDACTO CORREOS BREVES Y CON UN OBJETIVO CLARO'),
  (26, 9, 2, 'REVISAR ORTOGRAFÍA', '¿REVISA LA ORTOGRAFÍA DE SUS DOCUMENTOS ANTES DE ENVIARLOS?'),
  (27, 9, 4, 'DOCUMENTAR ACUERDOS', '¿DEJA POR ESCRITO LOS ACUERDOS ALCANZADOS EN LAS REUNIONES?'),
  (28, 10, 1, 'POLIMORFISMO', 'EL POLIMORFISMO PERMITE QUE OBJETOS DE DISTINTAS CLASES RESPONDAN AL MISMO MENSAJE'),
  (29, 10, 1, 'CLASE ABSTRACTA', 'UNA CLASE ABSTRACTA PUEDE INSTANCIARSE DIRECTAMENTE CON NEW'),
  (30, 10, 1, 'ENCAPSULAMIENTO', 'EL ENCAPSULAMIENTO OCULTA EL ESTADO INTERNO DE UN OBJETO Y EXPONE SOLO SU COMPORTAMIENTO'),
  (31, 11, 1, 'HASHSET Y DUPLICADOS', 'UN HASHSET PERMITE ELEMENTOS DUPLICADOS'),
  (32, 11, 1, 'FILTER EN STREAMS', 'EL MÉTODO FILTER DE UN STREAM DEVUELVE UN NUEVO STREAM CON LOS ELEMENTOS QUE CUMPLEN EL PREDICADO'),
  (33, 11, 1, 'USO DE OPTIONAL', 'OPTIONAL SE USA PARA REPRESENTAR UN VALOR QUE PUEDE ESTAR AUSENTE SIN USAR NULL'),
  (34, 12, 2, 'ARGUMENTOS CON DATOS', '¿RESPALDA SUS ARGUMENTOS CON DATOS CONCRETOS EN UNA NEGOCIACIÓN?')
ON CONFLICT (id_pregunta) DO NOTHING;

INSERT INTO ponderacion_item (id_ponderacion, id_pregunta, id_item, valor) VALUES
  (1, 1, 1, 10),
  (2, 1, 2, 0),
  (3, 2, 1, 10),
  (4, 2, 2, 0),
  (5, 3, 1, 0),
  (6, 3, 2, 10),
  (7, 4, 1, 10),
  (8, 4, 2, 0),
  (9, 5, 3, 4),
  (10, 5, 4, 3),
  (11, 5, 5, 2),
  (12, 5, 6, 1),
  (13, 6, 1, 10),
  (14, 6, 2, 0),
  (15, 7, 3, 4),
  (16, 7, 4, 3),
  (17, 7, 5, 2),
  (18, 7, 6, 1),
  (19, 8, 1, 0),
  (20, 8, 2, 10),
  (21, 9, 12, 10),
  (22, 9, 13, 0),
  (23, 10, 7, 4),
  (24, 10, 8, 3),
  (25, 10, 9, 2),
  (26, 10, 10, 1),
  (27, 10, 11, 0),
  (28, 11, 7, 4),
  (29, 11, 8, 3),
  (30, 11, 9, 2),
  (31, 11, 10, 1),
  (32, 11, 11, 0),
  (33, 12, 7, 0),
  (34, 12, 8, 1),
  (35, 12, 9, 2),
  (36, 12, 10, 3),
  (37, 12, 11, 4),
  (38, 13, 3, 4),
  (39, 13, 4, 3),
  (40, 13, 5, 2),
  (41, 13, 6, 1),
  (42, 14, 7, 4),
  (43, 14, 8, 3),
  (44, 14, 9, 2),
  (45, 14, 10, 1),
  (46, 14, 11, 0),
  (47, 15, 3, 4),
  (48, 15, 4, 3),
  (49, 15, 5, 2),
  (50, 15, 6, 1),
  (51, 16, 7, 4),
  (52, 16, 8, 3),
  (53, 16, 9, 2),
  (54, 16, 10, 1),
  (55, 16, 11, 0),
  (56, 17, 3, 4),
  (57, 17, 4, 3),
  (58, 17, 5, 2),
  (59, 17, 6, 1),
  (60, 18, 7, 0),
  (61, 18, 8, 1),
  (62, 18, 9, 2),
  (63, 18, 10, 3),
  (64, 18, 11, 4),
  (65, 19, 7, 4),
  (66, 19, 8, 3),
  (67, 19, 9, 2),
  (68, 19, 10, 1),
  (69, 19, 11, 0),
  (70, 20, 3, 4),
  (71, 20, 4, 3),
  (72, 20, 5, 2),
  (73, 20, 6, 1),
  (74, 21, 1, 0),
  (75, 21, 2, 10),
  (76, 22, 7, 4),
  (77, 22, 8, 3),
  (78, 22, 9, 2),
  (79, 22, 10, 1),
  (80, 22, 11, 0),
  (81, 23, 3, 4),
  (82, 23, 4, 3),
  (83, 23, 5, 2),
  (84, 23, 6, 1),
  (85, 24, 12, 10),
  (86, 24, 13, 0),
  (87, 25, 7, 4),
  (88, 25, 8, 3),
  (89, 25, 9, 2),
  (90, 25, 10, 1),
  (91, 25, 11, 0),
  (92, 26, 3, 4),
  (93, 26, 4, 3),
  (94, 26, 5, 2),
  (95, 26, 6, 1),
  (96, 27, 12, 10),
  (97, 27, 13, 0),
  (98, 28, 1, 10),
  (99, 28, 2, 0),
  (100, 29, 1, 0),
  (101, 29, 2, 10),
  (102, 30, 1, 10),
  (103, 30, 2, 0),
  (104, 31, 1, 0),
  (105, 31, 2, 10),
  (106, 32, 1, 10),
  (107, 32, 2, 0),
  (108, 33, 1, 10),
  (109, 33, 2, 0),
  (110, 34, 3, 4),
  (111, 34, 4, 3),
  (112, 34, 5, 2),
  (113, 34, 6, 1)
ON CONFLICT (id_ponderacion) DO NOTHING;

-- Evaluación de ejemplo para el puesto 1 (ENCARGADO - LOOPCORTEX)
INSERT INTO evaluacion (id_evaluacion, id_puesto, id_consultor, fecha_creacion, bloque_tamanio) VALUES
  (1, 1, 1, CURRENT_TIMESTAMP - INTERVAL '10 days', 4)
ON CONFLICT (id_evaluacion) DO NOTHING;

INSERT INTO cuestionario (id_cuestionario, id_evaluacion, id_candidato, clave, estado, fecha_inicio, fecha_fin, fecha_cambio_estado, fecha_ultimo_acceso, cant_accesos, accesos_maximos, tiempo_max) VALUES
  (1, 1, 2, 'KP7Q2ZMA', 'COMPLETO', CURRENT_TIMESTAMP - INTERVAL '2 days', CURRENT_TIMESTAMP - INTERVAL '2 days' + INTERVAL '25 minutes', CURRENT_TIMESTAMP - INTERVAL '2 days' + INTERVAL '25 minutes', CURRENT_TIMESTAMP - INTERVAL '2 days', 1, 5, 60),
  (2, 1, 6, 'R8TW3XNB', 'COMPLETO', CURRENT_TIMESTAMP - INTERVAL '2 days', CURRENT_TIMESTAMP - INTERVAL '2 days' + INTERVAL '40 minutes', CURRENT_TIMESTAMP - INTERVAL '2 days' + INTERVAL '40 minutes', CURRENT_TIMESTAMP - INTERVAL '2 days', 2, 5, 60),
  (3, 1, 3, 'HG4M6YCD', 'COMPLETO', CURRENT_TIMESTAMP - INTERVAL '1 day', CURRENT_TIMESTAMP - INTERVAL '1 day' + INTERVAL '30 minutes', CURRENT_TIMESTAMP - INTERVAL '1 day' + INTERVAL '30 minutes', CURRENT_TIMESTAMP - INTERVAL '1 day', 1, 5, 60),
  (4, 1, 4, 'WE5N9PFH', 'INCOMPLETO', CURRENT_TIMESTAMP - INTERVAL '1 day', NULL, CURRENT_TIMESTAMP - INTERVAL '1 day' + INTERVAL '61 minutes', CURRENT_TIMESTAMP - INTERVAL '1 day', 1, 5, 60),
  (5, 1, 1, 'ABCD2345', 'ACTIVO', NULL, NULL, CURRENT_TIMESTAMP, NULL, 0, 5, 60),
  (6, 1, 7, 'ZX8C3VBN', 'SIN CONTESTAR', NULL, NULL, CURRENT_TIMESTAMP - INTERVAL '3 days', NULL, 0, 5, 60)
ON CONFLICT (id_cuestionario) DO NOTHING;

INSERT INTO pregunta_cuestionario (id_pregunta_cuest, id_cuestionario, id_pregunta, nro_orden, nro_bloque) VALUES
  (1, 1, 1, 1, 1),
  (2, 1, 4, 2, 1),
  (3, 1, 7, 3, 1),
  (4, 1, 10, 4, 1),
  (5, 1, 13, 5, 2),
  (6, 1, 16, 6, 2),
  (7, 1, 19, 7, 2),
  (8, 1, 2, 8, 2),
  (9, 1, 5, 9, 3),
  (10, 1, 8, 10, 3),
  (11, 1, 11, 11, 3),
  (12, 1, 14, 12, 3),
  (13, 1, 17, 13, 4),
  (14, 1, 20, 14, 4),
  (15, 2, 1, 1, 1),
  (16, 2, 4, 2, 1),
  (17, 2, 7, 3, 1),
  (18, 2, 10, 4, 1),
  (19, 2, 13, 5, 2),
  (20, 2, 16, 6, 2),
  (21, 2, 19, 7, 2),
  (22, 2, 2, 8, 2),
  (23, 2, 5, 9, 3),
  (24, 2, 8, 10, 3),
  (25, 2, 11, 11, 3),
  (26, 2, 14, 12, 3),
  (27, 2, 17, 13, 4),
  (28, 2, 20, 14, 4),
  (29, 3, 1, 1, 1),
  (30, 3, 4, 2, 1),
  (31, 3, 7, 3, 1),
  (32, 3, 10, 4, 1),
  (33, 3, 13, 5, 2),
  (34, 3, 16, 6, 2),
  (35, 3, 19, 7, 2),
  (36, 3, 2, 8, 2),
  (37, 3, 5, 9, 3),
  (38, 3, 8, 10, 3),
  (39, 3, 11, 11, 3),
  (40, 3, 14, 12, 3),
  (41, 3, 17, 13, 4),
  (42, 3, 20, 14, 4),
  (43, 4, 1, 1, 1),
  (44, 4, 4, 2, 1),
  (45, 4, 7, 3, 1),
  (46, 4, 10, 4, 1),
  (47, 4, 13, 5, 2),
  (48, 4, 16, 6, 2),
  (49, 4, 19, 7, 2),
  (50, 4, 2, 8, 2),
  (51, 4, 5, 9, 3),
  (52, 4, 8, 10, 3),
  (53, 4, 11, 11, 3),
  (54, 4, 14, 12, 3),
  (55, 4, 17, 13, 4),
  (56, 4, 20, 14, 4)
ON CONFLICT (id_pregunta_cuest) DO NOTHING;

INSERT INTO respuesta_candidata (id_respuesta, id_pregunta_cuest, id_item, ponderacion) VALUES
  (1, 1, 1, 10),
  (2, 2, 1, 10),
  (3, 3, 4, 3),
  (4, 4, 7, 4),
  (5, 5, 3, 4),
  (6, 6, 7, 4),
  (7, 7, 7, 4),
  (8, 8, 1, 10),
  (9, 9, 4, 3),
  (10, 10, 2, 10),
  (11, 11, 7, 4),
  (12, 12, 7, 4),
  (13, 13, 3, 4),
  (14, 14, 3, 4),
  (15, 15, 2, 0),
  (16, 16, 1, 10),
  (17, 17, 4, 3),
  (18, 18, 8, 3),
  (19, 19, 3, 4),
  (20, 20, 8, 3),
  (21, 21, 7, 4),
  (22, 22, 2, 0),
  (23, 23, 4, 3),
  (24, 24, 2, 10),
  (25, 25, 8, 3),
  (26, 26, 7, 4),
  (27, 27, 4, 3),
  (28, 28, 4, 3),
  (29, 29, 2, 0),
  (30, 30, 2, 0),
  (31, 31, 5, 2),
  (32, 32, 10, 1),
  (33, 33, 4, 3),
  (34, 34, 9, 2),
  (35, 35, 9, 2),
  (36, 36, 2, 0),
  (37, 37, 5, 2),
  (38, 38, 1, 0),
  (39, 39, 9, 2),
  (40, 40, 9, 2),
  (41, 41, 4, 3),
  (42, 42, 5, 2),
  (43, 43, 1, 10),
  (44, 44, 2, 0),
  (45, 45, 3, 4),
  (46, 46, 8, 3),
  (47, 47, 3, 4),
  (48, 48, 7, 4),
  (49, 49, 7, 4),
  (50, 50, 1, 10)
ON CONFLICT (id_respuesta) DO NOTHING;

INSERT INTO resultado_competencia (id_resultado_comp, id_cuestionario, id_competencia, puntaje_obtenido) VALUES
  (1, 1, 1, 7.67),
  (2, 1, 2, 4.0),
  (3, 1, 3, 4.0),
  (4, 2, 1, 4.33),
  (5, 2, 2, 3.5),
  (6, 2, 3, 3.25),
  (7, 3, 1, 0.67),
  (8, 3, 2, 2.0),
  (9, 3, 3, 2.25)
ON CONFLICT (id_resultado_comp) DO NOTHING;

INSERT INTO resultado_factor (id_resultado_fact, id_resultado_comp, id_factor, puntaje_obtenido) VALUES
  (1, 1, 1, 10.0),
  (2, 1, 2, 6.5),
  (3, 1, 3, 6.5),
  (4, 2, 4, 4.0),
  (5, 2, 5, 4.0),
  (6, 3, 6, 4.0),
  (7, 3, 7, 4.0),
  (8, 4, 1, 0.0),
  (9, 4, 2, 6.5),
  (10, 4, 3, 6.5),
  (11, 5, 4, 3.0),
  (12, 5, 5, 4.0),
  (13, 6, 6, 3.0),
  (14, 6, 7, 3.5),
  (15, 7, 1, 0.0),
  (16, 7, 2, 1.0),
  (17, 7, 3, 1.0),
  (18, 8, 4, 1.5),
  (19, 8, 5, 2.5),
  (20, 9, 6, 2.5),
  (21, 9, 7, 2.0)
ON CONFLICT (id_resultado_fact) DO NOTHING;

-- Secuencias
SELECT setval(pg_get_serial_sequence('empresa', 'id_empresa'), COALESCE((SELECT MAX(id_empresa) FROM empresa), 1));
SELECT setval(pg_get_serial_sequence('consultor', 'id_consultor'), COALESCE((SELECT MAX(id_consultor) FROM consultor), 1));
SELECT setval(pg_get_serial_sequence('opcion_de_respuesta', 'id_opcion'), COALESCE((SELECT MAX(id_opcion) FROM opcion_de_respuesta), 1));
SELECT setval(pg_get_serial_sequence('item_opcion_de_respuesta', 'id_item'), COALESCE((SELECT MAX(id_item) FROM item_opcion_de_respuesta), 1));
SELECT setval(pg_get_serial_sequence('competencia', 'id_competencia'), COALESCE((SELECT MAX(id_competencia) FROM competencia), 1));
SELECT setval(pg_get_serial_sequence('factor', 'id_factor'), COALESCE((SELECT MAX(id_factor) FROM factor), 1));
SELECT setval(pg_get_serial_sequence('puesto', 'id_puesto'), COALESCE((SELECT MAX(id_puesto) FROM puesto), 1));
SELECT setval(pg_get_serial_sequence('caracteristica_puesto', 'id_caracteristica'), COALESCE((SELECT MAX(id_caracteristica) FROM caracteristica_puesto), 1));
SELECT setval(pg_get_serial_sequence('candidato', 'id_candidato'), COALESCE((SELECT MAX(id_candidato) FROM candidato), 1));
SELECT setval(pg_get_serial_sequence('pregunta', 'id_pregunta'), COALESCE((SELECT MAX(id_pregunta) FROM pregunta), 1));
SELECT setval(pg_get_serial_sequence('ponderacion_item', 'id_ponderacion'), COALESCE((SELECT MAX(id_ponderacion) FROM ponderacion_item), 1));
SELECT setval(pg_get_serial_sequence('evaluacion', 'id_evaluacion'), COALESCE((SELECT MAX(id_evaluacion) FROM evaluacion), 1));
SELECT setval(pg_get_serial_sequence('cuestionario', 'id_cuestionario'), COALESCE((SELECT MAX(id_cuestionario) FROM cuestionario), 1));
SELECT setval(pg_get_serial_sequence('pregunta_cuestionario', 'id_pregunta_cuest'), COALESCE((SELECT MAX(id_pregunta_cuest) FROM pregunta_cuestionario), 1));
SELECT setval(pg_get_serial_sequence('respuesta_candidata', 'id_respuesta'), COALESCE((SELECT MAX(id_respuesta) FROM respuesta_candidata), 1));
SELECT setval(pg_get_serial_sequence('resultado_competencia', 'id_resultado_comp'), COALESCE((SELECT MAX(id_resultado_comp) FROM resultado_competencia), 1));
SELECT setval(pg_get_serial_sequence('resultado_factor', 'id_resultado_fact'), COALESCE((SELECT MAX(id_resultado_fact) FROM resultado_factor), 1));
