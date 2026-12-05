// Tipos de los DTO que devuelve la API de Spring Boot (paquete com.deso.capitalhumano.dto).

export type TipoAcceso = "CONSULTOR" | "CANDIDATO";

export type Sesion = {
  token: string;
  tipoAcceso: TipoAcceso;
  usuario: string;
  nombre: string;
};

export type Empresa = { id: number; nombre: string };

export type Competencia = {
  id: number;
  codigo: string;
  nombre: string;
  descripcion: string | null;
  tipo: "TECNICA" | "ACTITUDINAL";
};

export type Factor = {
  id: number;
  codigo: string;
  nombre: string;
  descripcion: string | null;
  nroOrden: number;
  idCompetencia: number;
  competencia: string;
};

export type ItemOpcion = { id: number; orden: number; descripcion: string };

export type OpcionRespuesta = {
  id: number;
  nombre: string;
  descripcion: string | null;
  items: ItemOpcion[];
};

export type PreguntaResumen = {
  id: number;
  competencia: string;
  factor: string;
  nombre: string;
};

export type Pregunta = {
  id: number;
  nombre: string;
  enunciado: string;
  descripcion: string | null;
  idCompetencia: number;
  competencia: string;
  idFactor: number;
  factor: string;
  idOpcionRespuesta: number;
  opcionRespuesta: string;
  ponderaciones: { idItem: number; orden: number; descripcion: string; valor: number }[];
};

export type PuestoResumen = { id: number; codigo: string; nombre: string; empresa: string };

export type Puesto = {
  id: number;
  codigo: string;
  nombre: string;
  descripcion: string;
  idEmpresa: number;
  empresa: string;
  caracteristicas: { idCompetencia: number; competencia: string; ponderacionMinima: number }[];
};

export type Candidato = {
  id: number;
  nroCandidato: string;
  apellido: string;
  nombre: string;
  tipoDoc: string;
  nroDoc: string;
};

export type ResultadoImportacion = { creados: number; actualizados: number; eliminados: number };

export type CompetenciasPuesto = {
  idPuesto: number;
  codigo: string;
  puesto: string;
  empresa: string;
  competencias: { idCompetencia: number; nombre: string; ponderacionMinima: number; evaluable: boolean }[];
  noEvaluables: string[];
};

export type CandidatoClave = Omit<Candidato, "id"> & { idCandidato: number; clave: string };

export type Evaluacion = {
  id: number;
  idPuesto: number;
  puesto: string;
  empresa: string;
  fechaCreacion: string;
  cantCandidatos: number;
  cantCompletos: number;
};

export type PuestoEvaluado = {
  id: number;
  codigo: string;
  nombre: string;
  empresa: string;
  candidatos: number;
  evaluacionesCompletas: number;
};

export type ItemOrdenMerito = {
  posicion: number | null;
  tipoDoc: string;
  nroDoc: string;
  apellido: string;
  nombre: string;
  estado: string;
  puntaje: number | null;
  fechaInicio: string | null;
  fechaFin: string | null;
  ultimoIngreso: string | null;
  cantAccesos: number | null;
};

export type OrdenMerito = {
  idPuesto: number;
  codigo: string;
  puesto: string;
  empresa: string;
  evaluaciones: string;
  alcanzaron: ItemOrdenMerito[];
  noAlcanzaron: ItemOrdenMerito[];
  porEstado: { estado: string; candidatos: ItemOrdenMerito[] }[];
};

export type EstadoCuestionario = {
  idCuestionario: number;
  estado: string;
  vigente: boolean;
  candidato: string;
  puesto: string;
  empresa: string;
  instrucciones: string;
  cantBloques: number;
  bloqueActual: number;
  mensaje: string | null;
};

export type Bloque = {
  nroBloque: number;
  cantBloques: number;
  preguntas: {
    idPreguntaCuestionario: number;
    nroOrden: number;
    enunciado: string;
    opciones: { idItem: number; descripcion: string }[];
  }[];
};
