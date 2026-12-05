"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import Alerta from "@/components/Alerta";
import Cargando from "@/components/Cargando";
import Confirmacion from "@/components/Confirmacion";
import { api, mensajeDeError } from "@/lib/api";
import { tomarAviso } from "@/lib/aviso";
import type { Competencia, Factor, PreguntaResumen } from "@/lib/tipos";

/** CU020 - Gestionar preguntas: búsqueda y acceso al alta (CU021), modificación (CU022) y baja (CU023). */
export default function PreguntasPage() {
  const [competencias, setCompetencias] = useState<Competencia[]>([]);
  const [factores, setFactores] = useState<Factor[]>([]);
  const [idCompetencia, setIdCompetencia] = useState("");
  const [idFactor, setIdFactor] = useState("");
  const [nombre, setNombre] = useState("");

  const [resultados, setResultados] = useState<PreguntaResumen[] | null>(null);
  const [buscando, setBuscando] = useState(false);
  const [error, setError] = useState<{ message: string; errores: string[] } | null>(null);
  const [exito, setExito] = useState<string | null>(null);
  const [aEliminar, setAEliminar] = useState<PreguntaResumen | null>(null);
  const [eliminando, setEliminando] = useState(false);

  useEffect(() => {
    const aviso = tomarAviso();
    api<Competencia[]>("/competencias")
      .then((lista) => {
        setCompetencias(lista);
        if (aviso) setExito(aviso);
      })
      .catch((e) => setError(mensajeDeError(e)));
  }, []);

  useEffect(() => {
    if (!idCompetencia) return;
    api<Factor[]>(`/competencias/${idCompetencia}/factores`).then(setFactores).catch((e) => setError(mensajeDeError(e)));
  }, [idCompetencia]);

  async function buscar(e?: React.FormEvent) {
    e?.preventDefault();
    setError(null);
    if (!idCompetencia && !idFactor && !nombre.trim()) {
      setError({ message: "Debe ingresar al menos uno de los criterios de búsqueda", errores: [] });
      return;
    }
    setBuscando(true);
    try {
      setResultados(
        await api<PreguntaResumen[]>("/preguntas", { query: { idCompetencia, idFactor, nombre: nombre.trim() } }),
      );
    } catch (err) {
      setError(mensajeDeError(err));
    } finally {
      setBuscando(false);
    }
  }

  async function eliminar() {
    if (!aEliminar) return;
    setEliminando(true);
    try {
      await api(`/preguntas/${aEliminar.id}`, { method: "DELETE" });
      setExito(`La pregunta "${aEliminar.nombre}" se dio de baja correctamente.`);
      setResultados((r) => r?.filter((p) => p.id !== aEliminar.id) ?? null);
    } catch (err) {
      setError(mensajeDeError(err));
    } finally {
      setEliminando(false);
      setAEliminar(null);
    }
  }

  return (
    <>
      <div className="mb-6 flex items-start justify-between gap-4">
        <div>
          <h1 className="titulo">Gestionar preguntas</h1>
          <p className="subtitulo !mb-0">Busque preguntas por competencia, factor o nombre.</p>
        </div>
        <Link href="/preguntas/nueva" className="boton">+ Nueva pregunta</Link>
      </div>

      {exito && <Alerta tipo="exito" mensaje={exito} onCerrar={() => setExito(null)} />}
      {error && <Alerta tipo="error" mensaje={error.message} errores={error.errores} onCerrar={() => setError(null)} />}

      <form onSubmit={buscar} className="tarjeta mb-6 grid gap-4 md:grid-cols-4 md:items-end">
        <div>
          <label htmlFor="competencia" className="etiqueta">Competencia</label>
          <select id="competencia" className="campo" value={idCompetencia} onChange={(e) => { setIdCompetencia(e.target.value); setIdFactor(""); setFactores([]); }}>
            <option value="">Todas</option>
            {competencias.map((c) => <option key={c.id} value={c.id}>{c.nombre}</option>)}
          </select>
        </div>
        <div>
          <label htmlFor="factor" className="etiqueta">Factor</label>
          <select id="factor" className="campo" value={idFactor} disabled={!idCompetencia} onChange={(e) => setIdFactor(e.target.value)}>
            <option value="">Todos</option>
            {factores.map((f) => <option key={f.id} value={f.id}>{f.nombre}</option>)}
          </select>
        </div>
        <div>
          <label htmlFor="nombre" className="etiqueta">Nombre</label>
          <input id="nombre" className="campo" value={nombre} maxLength={200} placeholder="Contiene..." onChange={(e) => setNombre(e.target.value)} />
        </div>
        <button type="submit" className="boton" disabled={buscando}>Buscar</button>
      </form>

      {buscando && <Cargando texto="Buscando preguntas..." />}
      {!buscando && resultados && (
        <div className="tarjeta overflow-x-auto p-0">
          {resultados.length === 0 ? (
            <p className="p-6 text-sm text-slate-500">No se encontraron preguntas con los criterios ingresados.</p>
          ) : (
            <table className="tabla">
              <thead>
                <tr><th>Competencia</th><th>Factor</th><th>Nombre</th><th className="w-48 text-right">Acciones</th></tr>
              </thead>
              <tbody>
                {resultados.map((p) => (
                  <tr key={p.id}>
                    <td>{p.competencia}</td>
                    <td>{p.factor}</td>
                    <td>{p.nombre}</td>
                    <td className="space-x-2 whitespace-nowrap text-right">
                      <Link href={`/preguntas/${p.id}`} className="boton-secundario py-1">Modificar</Link>
                      <button type="button" className="boton-peligro py-1" onClick={() => setAEliminar(p)}>Eliminar</button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </div>
      )}

      {aEliminar && (
        <Confirmacion
          titulo="Dar de baja pregunta"
          mensaje={`¿Está seguro de que desea eliminar la pregunta "${aEliminar.nombre}"? Esta operación no se puede deshacer.`}
          textoConfirmar="Eliminar"
          peligro
          procesando={eliminando}
          onConfirmar={eliminar}
          onCancelar={() => setAEliminar(null)}
        />
      )}
    </>
  );
}
