"use client";

import { useState } from "react";
import Link from "next/link";
import Alerta from "@/components/Alerta";
import Cargando from "@/components/Cargando";
import { api, descargar, mensajeDeError } from "@/lib/api";
import type { Candidato, CandidatoClave, CompetenciasPuesto, Evaluacion, PuestoResumen } from "@/lib/tipos";

type ErrorUI = { message: string; errores: string[] } | null;
const PASOS = ["Candidatos", "Puesto", "Claves", "Finalizado"];

/** CU025 - Evaluar candidatos: asistente de 4 pasos. */
export default function EvaluarCandidatosPage() {
  const [paso, setPaso] = useState(0);
  const [error, setError] = useState<ErrorUI>(null);
  const [procesando, setProcesando] = useState(false);

  // Paso 1: candidatos
  const [filtroCand, setFiltroCand] = useState({ apellido: "", nombre: "", nroCandidato: "" });
  const [candidatos, setCandidatos] = useState<Candidato[] | null>(null);
  const [seleccionados, setSeleccionados] = useState<Candidato[]>([]);

  // Paso 2: puesto
  const [filtroPuesto, setFiltroPuesto] = useState({ codigo: "", nombre: "", empresa: "" });
  const [puestos, setPuestos] = useState<PuestoResumen[] | null>(null);
  const [competencias, setCompetencias] = useState<CompetenciasPuesto | null>(null);

  // Pasos 3 y 4
  const [claves, setClaves] = useState<CandidatoClave[]>([]);
  const [evaluacion, setEvaluacion] = useState<Evaluacion | null>(null);

  async function ejecutar(accion: () => Promise<void>) {
    setError(null);
    setProcesando(true);
    try {
      await accion();
    } catch (err) {
      setError(mensajeDeError(err));
    } finally {
      setProcesando(false);
    }
  }

  const buscarCandidatos = (e: React.FormEvent) => {
    e.preventDefault();
    ejecutar(async () => setCandidatos(await api<Candidato[]>("/candidatos", { query: filtroCand })));
  };

  function alternar(c: Candidato) {
    setSeleccionados((s) => (s.some((x) => x.id === c.id) ? s.filter((x) => x.id !== c.id) : [...s, c]));
  }

  // Pasos 4-6 del CU: los candidatos no pueden tener cuestionarios activos o en proceso
  function confirmarCandidatos() {
    if (seleccionados.length === 0) {
      setError({ message: "Debe seleccionar uno o más candidatos", errores: [] });
      return;
    }
    ejecutar(async () => {
      await api("/evaluaciones/verificar-candidatos", { body: { idsCandidatos: seleccionados.map((c) => c.id) } });
      setPaso(1);
    });
  }

  const buscarPuestos = (e: React.FormEvent) => {
    e.preventDefault();
    setCompetencias(null);
    ejecutar(async () => setPuestos(await api<PuestoResumen[]>("/puestos", { query: filtroPuesto })));
  };

  // Pasos 8-9: competencias del puesto y las que no pueden evaluarse
  const elegirPuesto = (p: PuestoResumen) =>
    ejecutar(async () => setCompetencias(await api<CompetenciasPuesto>(`/evaluaciones/puestos/${p.id}/competencias`)));

  // Paso 11: generar las claves
  const generarClaves = () =>
    ejecutar(async () => {
      setClaves(await api<CandidatoClave[]>("/evaluaciones/claves", { body: { idsCandidatos: seleccionados.map((c) => c.id) } }));
      setPaso(2);
    });

  // Pasos 12-13: guardar la evaluación
  const confirmarEvaluacion = () =>
    ejecutar(async () => {
      setEvaluacion(
        await api<Evaluacion>("/evaluaciones", {
          body: { idPuesto: competencias!.idPuesto, candidatos: claves.map((c) => ({ idCandidato: c.idCandidato, clave: c.clave })) },
        }),
      );
      setPaso(3);
    });

  const descargarClaves = () =>
    ejecutar(() => descargar(`/evaluaciones/${evaluacion!.id}/claves.xls`, `claves-evaluacion-${evaluacion!.id}.xls`));

  function reiniciar() {
    setPaso(0);
    setSeleccionados([]);
    setCandidatos(null);
    setPuestos(null);
    setCompetencias(null);
    setClaves([]);
    setEvaluacion(null);
    setError(null);
  }

  return (
    <>
      <h1 className="titulo">Evaluar candidatos</h1>
      <p className="subtitulo">Seleccione los candidatos y el puesto para generar sus cuestionarios.</p>

      <ol className="mb-6 flex gap-2 text-sm">
        {PASOS.map((nombre, i) => (
          <li key={nombre} className={`flex-1 rounded-md border px-3 py-2 ${i === paso ? "border-black bg-neutral-100 font-medium text-black" : i < paso ? "border-green-200 bg-green-50 text-green-800" : "border-slate-200 bg-white text-slate-400"}`}>
            {i + 1}. {nombre}
          </li>
        ))}
      </ol>

      {error && <Alerta tipo="error" mensaje={error.message} errores={error.errores} onCerrar={() => setError(null)} />}

      {paso === 0 && (
        <div className="grid gap-6 lg:grid-cols-3">
          <div className="space-y-4 lg:col-span-2">
            <form onSubmit={buscarCandidatos} className="tarjeta grid gap-3 md:grid-cols-4 md:items-end">
              {(["apellido", "nombre", "nroCandidato"] as const).map((campo) => (
                <div key={campo}>
                  <label htmlFor={campo} className="etiqueta">{{ apellido: "Apellido", nombre: "Nombre", nroCandidato: "Nro. candidato" }[campo]}</label>
                  <input id={campo} className="campo" value={filtroCand[campo]} placeholder="Contiene..."
                    onChange={(e) => setFiltroCand({ ...filtroCand, [campo]: e.target.value })} />
                </div>
              ))}
              <button type="submit" className="boton" disabled={procesando}>Buscar</button>
            </form>
            {candidatos && (
              <div className="tarjeta overflow-x-auto p-0">
                {candidatos.length === 0 ? <p className="p-6 text-sm text-slate-500">No se encontraron candidatos.</p> : (
                  <table className="tabla">
                    <thead><tr><th className="w-10"></th><th>Nro.</th><th>Apellido y nombre</th><th>Documento</th></tr></thead>
                    <tbody>
                      {candidatos.map((c) => (
                        <tr key={c.id} className="cursor-pointer hover:bg-slate-50" onClick={() => alternar(c)}>
                          <td><input type="checkbox" readOnly checked={seleccionados.some((s) => s.id === c.id)} aria-label={`Seleccionar ${c.apellido}`} /></td>
                          <td>{c.nroCandidato}</td>
                          <td>{c.apellido}, {c.nombre}</td>
                          <td>{c.tipoDoc} {c.nroDoc}</td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                )}
              </div>
            )}
          </div>
          <div className="tarjeta h-fit">
            <h2 className="mb-3 font-semibold text-slate-800">Seleccionados ({seleccionados.length})</h2>
            {seleccionados.length === 0 ? <p className="text-sm text-slate-500">Busque y marque los candidatos a evaluar.</p> : (
              <ul className="mb-4 space-y-1 text-sm">
                {seleccionados.map((c) => (
                  <li key={c.id} className="flex justify-between">
                    <span>{c.apellido}, {c.nombre}</span>
                    <button type="button" className="text-red-600 hover:underline" onClick={() => alternar(c)}>Quitar</button>
                  </li>
                ))}
              </ul>
            )}
            <button type="button" className="boton w-full" disabled={procesando || seleccionados.length === 0} onClick={confirmarCandidatos}>
              Siguiente
            </button>
          </div>
        </div>
      )}

      {paso === 1 && (
        <div className="space-y-4">
          <form onSubmit={buscarPuestos} className="tarjeta grid gap-3 md:grid-cols-4 md:items-end">
            {(["codigo", "nombre", "empresa"] as const).map((campo) => (
              <div key={campo}>
                <label htmlFor={`p-${campo}`} className="etiqueta">{{ codigo: "Código", nombre: "Puesto", empresa: "Empresa" }[campo]}</label>
                <input id={`p-${campo}`} className="campo" value={filtroPuesto[campo]} placeholder="Contiene..."
                  onChange={(e) => setFiltroPuesto({ ...filtroPuesto, [campo]: e.target.value })} />
              </div>
            ))}
            <button type="submit" className="boton" disabled={procesando}>Buscar puestos</button>
          </form>

          <div className="grid gap-6 lg:grid-cols-2">
            {puestos && (
              <div className="tarjeta overflow-x-auto p-0">
                {puestos.length === 0 ? <p className="p-6 text-sm text-slate-500">No se encontraron puestos.</p> : (
                  <table className="tabla">
                    <thead><tr><th>Código</th><th>Puesto</th><th>Empresa</th></tr></thead>
                    <tbody>
                      {puestos.map((p) => (
                        <tr key={p.id} onClick={() => elegirPuesto(p)}
                          className={`cursor-pointer hover:bg-slate-50 ${competencias?.idPuesto === p.id ? "bg-neutral-100" : ""}`}>
                          <td>{p.codigo}</td><td>{p.nombre}</td><td>{p.empresa}</td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                )}
              </div>
            )}
            {competencias && (
              <div className="tarjeta">
                <h2 className="font-semibold text-slate-800">{competencias.puesto}</h2>
                <p className="mb-3 text-sm text-slate-500">{competencias.codigo} · {competencias.empresa}</p>
                <table className="tabla mb-4">
                  <thead><tr><th>Competencia</th><th>Ponderación</th><th>Evaluable</th></tr></thead>
                  <tbody>
                    {competencias.competencias.map((c) => (
                      <tr key={c.idCompetencia}>
                        <td>{c.nombre}</td><td>{c.ponderacionMinima}</td>
                        <td className={c.evaluable ? "text-green-700" : "text-red-600"}>{c.evaluable ? "Sí" : "No"}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
                {competencias.noEvaluables.length > 0 && (
                  <Alerta tipo="aviso" mensaje="El puesto no puede evaluarse porque estas competencias no tienen factores o preguntas suficientes:"
                    errores={competencias.noEvaluables} />
                )}
              </div>
            )}
          </div>

          <div className="flex justify-between">
            <button type="button" className="boton-secundario" onClick={() => setPaso(0)}>Anterior</button>
            <button type="button" className="boton" onClick={generarClaves}
              disabled={procesando || !competencias || competencias.noEvaluables.length > 0}>
              Generar claves
            </button>
          </div>
        </div>
      )}

      {paso === 2 && (
        <div className="space-y-4">
          <div className="tarjeta overflow-x-auto p-0">
            <table className="tabla">
              <thead><tr><th>Nro.</th><th>Apellido y nombre</th><th>Documento</th><th>Clave de ingreso</th></tr></thead>
              <tbody>
                {claves.map((c) => (
                  <tr key={c.idCandidato}>
                    <td>{c.nroCandidato}</td><td>{c.apellido}, {c.nombre}</td><td>{c.tipoDoc} {c.nroDoc}</td>
                    <td className="font-mono font-semibold">{c.clave}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
          <p className="text-sm text-slate-600">
            Puesto: <strong>{competencias?.puesto}</strong> ({competencias?.empresa}). Al confirmar se crean los cuestionarios en estado Activo.
          </p>
          <div className="flex justify-between">
            <button type="button" className="boton-secundario" onClick={() => setPaso(1)} disabled={procesando}>Anterior</button>
            <button type="button" className="boton" onClick={confirmarEvaluacion} disabled={procesando}>
              {procesando ? "Guardando..." : "Confirmar evaluación"}
            </button>
          </div>
        </div>
      )}

      {paso === 3 && evaluacion && (
        <div className="tarjeta space-y-4">
          <Alerta tipo="exito" mensaje={`La evaluación N° ${evaluacion.id} se creó correctamente para ${evaluacion.cantCandidatos} candidato(s).`} />
          <p className="text-sm text-slate-600">
            Descargue el archivo con las claves para entregárselas a los candidatos. Con su documento y su clave podrán ingresar a completar el cuestionario.
          </p>
          <div className="flex gap-3">
            <button type="button" className="boton" onClick={descargarClaves} disabled={procesando}>Descargar Excel de claves</button>
            <button type="button" className="boton-secundario" onClick={reiniciar}>Nueva evaluación</button>
            <Link href="/menu" className="boton-secundario">Volver al menú</Link>
          </div>
        </div>
      )}

      {procesando && paso < 3 && <Cargando texto="Procesando..." />}
    </>
  );
}
