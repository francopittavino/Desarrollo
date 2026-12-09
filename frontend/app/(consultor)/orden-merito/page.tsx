"use client";

import { useState } from "react";
import Alerta from "@/components/Alerta";
import Cargando from "@/components/Cargando";
import { api, mensajeDeError } from "@/lib/api";
import type { Evaluacion, ItemOrdenMerito, OrdenMerito, PuestoEvaluado } from "@/lib/tipos";

type ErrorUI = { message: string; errores: string[] } | null;

const fecha = (valor: string | null) =>
  valor ? new Date(valor).toLocaleString("es-AR", { dateStyle: "short", timeStyle: "short" }) : "-";

function TablaCandidatos({ items, conPuntaje }: { items: ItemOrdenMerito[]; conPuntaje: boolean }) {
  if (items.length === 0) return <p className="py-2 text-sm text-slate-500">Sin candidatos.</p>;
  // Solo los que alcanzaron la puntuación mínima tienen posición en el ranking
  const conPosicion = items.some((i) => i.posicion != null);
  return (
    <table className="tabla mb-2">
      <thead>
        <tr>
          {conPosicion && <th className="w-12">#</th>}
          <th>Apellido y nombre</th><th>Documento</th>
          {conPuntaje ? <th className="text-right">Puntaje</th> : <><th>Inicio</th><th>Último ingreso</th><th>Accesos</th></>}
        </tr>
      </thead>
      <tbody>
        {items.map((i) => (
          <tr key={`${i.tipoDoc}-${i.nroDoc}`}>
            {conPosicion && <td>{i.posicion}</td>}
            <td>{i.apellido}, {i.nombre}</td>
            <td>{i.tipoDoc} {i.nroDoc}</td>
            {conPuntaje ? (
              <td className="text-right font-semibold">{i.puntaje?.toFixed(2)}</td>
            ) : (
              <><td>{fecha(i.fechaInicio)}</td><td>{fecha(i.ultimoIngreso)}</td><td>{i.cantAccesos ?? 0}</td></>
            )}
          </tr>
        ))}
      </tbody>
    </table>
  );
}

/** CU028 - Emitir orden de mérito de los candidatos evaluados para un puesto. */
export default function OrdenMeritoPage() {
  const [filtros, setFiltros] = useState({ codigo: "", nombre: "", empresa: "" });
  const [puestos, setPuestos] = useState<PuestoEvaluado[] | null>(null);
  const [puesto, setPuesto] = useState<PuestoEvaluado | null>(null);
  const [evaluaciones, setEvaluaciones] = useState<Evaluacion[]>([]);
  const [elegidas, setElegidas] = useState<number[]>([]);
  const [reporte, setReporte] = useState<OrdenMerito | null>(null);
  const [error, setError] = useState<ErrorUI>(null);
  const [cargando, setCargando] = useState(false);

  async function ejecutar(accion: () => Promise<void>) {
    setError(null);
    setCargando(true);
    try {
      await accion();
    } catch (err) {
      setError(mensajeDeError(err));
    } finally {
      setCargando(false);
    }
  }

  function buscar(e: React.FormEvent) {
    e.preventDefault();
    if (!filtros.codigo.trim() && !filtros.nombre.trim() && !filtros.empresa.trim()) {
      setError({ message: "Debe ingresar al menos uno de los criterios de búsqueda", errores: [] });
      return;
    }
    setPuesto(null);
    setReporte(null);
    ejecutar(async () => setPuestos(await api<PuestoEvaluado[]>("/orden-merito/puestos", { query: filtros })));
  }

  const elegirPuesto = (p: PuestoEvaluado) =>
    ejecutar(async () => {
      setReporte(null);
      setPuesto(p);
      const lista = await api<Evaluacion[]>(`/orden-merito/puestos/${p.id}/evaluaciones`);
      setEvaluaciones(lista);
      setElegidas(lista.map((ev) => ev.id));
    });

  function alternar(id: number) {
    setElegidas((e) => (e.includes(id) ? e.filter((x) => x !== id) : [...e, id]));
  }

  function emitir() {
    if (elegidas.length === 0) {
      setError({ message: "Debe seleccionar al menos una evaluación", errores: [] });
      return;
    }
    const todas = elegidas.length === evaluaciones.length;
    ejecutar(async () =>
      setReporte(await api<OrdenMerito>(`/orden-merito/puestos/${puesto!.id}`, { query: { evaluaciones: todas ? undefined : elegidas } })),
    );
  }

  return (
    <>
      <div className="no-imprimir">
        <h1 className="titulo">Emitir orden de mérito</h1>
        <p className="subtitulo">Busque el puesto, elija las evaluaciones a considerar y emita el reporte.</p>
        {error && <Alerta tipo="error" mensaje={error.message} errores={error.errores} onCerrar={() => setError(null)} />}

        <form onSubmit={buscar} className="tarjeta mb-6 grid gap-4 md:grid-cols-4 md:items-end">
          {(["codigo", "nombre", "empresa"] as const).map((campo) => (
            <div key={campo}>
              <label htmlFor={campo} className="etiqueta">{{ codigo: "Código", nombre: "Puesto", empresa: "Empresa" }[campo]}</label>
              <input id={campo} className="campo" value={filtros[campo]} placeholder="Contiene..."
                onChange={(e) => setFiltros({ ...filtros, [campo]: e.target.value })} />
            </div>
          ))}
          <button type="submit" className="boton" disabled={cargando}>Buscar</button>
        </form>

        {puestos && (
          <div className="mb-6 grid gap-6 lg:grid-cols-2">
            <div className="tarjeta overflow-x-auto p-0">
              {puestos.length === 0 ? <p className="p-6 text-sm text-slate-500">No hay puestos evaluados con esos criterios.</p> : (
                <table className="tabla">
                  <thead><tr><th>Código</th><th>Puesto</th><th>Empresa</th><th>Completos</th></tr></thead>
                  <tbody>
                    {puestos.map((p) => (
                      <tr key={p.id} onClick={() => elegirPuesto(p)}
                        className={`cursor-pointer hover:bg-slate-50 ${puesto?.id === p.id ? "bg-neutral-100" : ""}`}>
                        <td>{p.codigo}</td><td>{p.nombre}</td><td>{p.empresa}</td>
                        <td>{p.evaluacionesCompletas}/{p.candidatos}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              )}
            </div>
            {puesto && (
              <div className="tarjeta">
                <h2 className="mb-3 font-semibold text-slate-800">Evaluaciones de {puesto.nombre}</h2>
                <ul className="mb-4 space-y-2 text-sm">
                  {evaluaciones.map((ev) => (
                    <li key={ev.id}>
                      <label className="flex cursor-pointer items-center gap-2">
                        <input type="checkbox" checked={elegidas.includes(ev.id)} onChange={() => alternar(ev.id)} />
                        N° {ev.id} — {fecha(ev.fechaCreacion)} — {ev.cantCompletos}/{ev.cantCandidatos} completos
                      </label>
                    </li>
                  ))}
                </ul>
                <button type="button" className="boton" onClick={emitir} disabled={cargando}>Emitir orden de mérito</button>
              </div>
            )}
          </div>
        )}
        {cargando && <Cargando />}
      </div>

      {reporte && (
        <div className="tarjeta">
          <div className="mb-6 flex items-start justify-between">
            <div>
              <h2 className="text-xl font-semibold text-slate-800">Orden de mérito — {reporte.puesto}</h2>
              <p className="text-sm text-slate-500">
                {reporte.codigo} · {reporte.empresa} · Evaluaciones: {reporte.evaluaciones} · Emitido el {fecha(new Date().toISOString())}
              </p>
            </div>
            <button type="button" className="boton-secundario no-imprimir" onClick={() => window.print()}>Imprimir</button>
          </div>

          <h3 className="mb-1 font-semibold text-green-800">Alcanzaron la puntuación mínima del puesto</h3>
          <TablaCandidatos items={reporte.alcanzaron} conPuntaje />

          <h3 className="mb-1 mt-6 font-semibold text-red-700">No alcanzaron la puntuación mínima</h3>
          <TablaCandidatos items={reporte.noAlcanzaron} conPuntaje />

          {reporte.porEstado.map((g) => (
            <div key={g.estado}>
              <h3 className="mb-1 mt-6 font-semibold text-slate-700">Cuestionarios en estado {g.estado}</h3>
              <TablaCandidatos items={g.candidatos} conPuntaje={false} />
            </div>
          ))}
        </div>
      )}
    </>
  );
}
