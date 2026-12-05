"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import Alerta from "@/components/Alerta";
import { api, mensajeDeError } from "@/lib/api";
import type { Competencia, Factor, OpcionRespuesta, Pregunta } from "@/lib/tipos";

export type PreguntaRequest = {
  idCompetencia: number | null;
  idFactor: number | null;
  nombre: string;
  enunciado: string;
  descripcion: string;
  idOpcionRespuesta: number | null;
  ponderaciones: { idItem: number; valor: number }[];
};

type Props = {
  inicial?: Pregunta;
  textoBoton: string;
  onGuardar: (request: PreguntaRequest) => Promise<void>;
};

const MAX = { nombre: 200, enunciado: 500, descripcion: 300 };

/** Formulario de pregunta usado por el CU021 (alta) y el CU022 (modificación). */
export default function PreguntaForm({ inicial, textoBoton, onGuardar }: Props) {
  const modificando = inicial !== undefined;
  const [competencias, setCompetencias] = useState<Competencia[]>([]);
  const [factores, setFactores] = useState<Factor[]>([]);
  const [opciones, setOpciones] = useState<OpcionRespuesta[]>([]);

  const [idCompetencia, setIdCompetencia] = useState(inicial?.idCompetencia?.toString() ?? "");
  const [idFactor, setIdFactor] = useState(inicial?.idFactor?.toString() ?? "");
  const [nombre, setNombre] = useState(inicial?.nombre ?? "");
  const [enunciado, setEnunciado] = useState(inicial?.enunciado ?? "");
  const [descripcion, setDescripcion] = useState(inicial?.descripcion ?? "");
  const [idOpcion, setIdOpcion] = useState(inicial?.idOpcionRespuesta?.toString() ?? "");
  const [ponderaciones, setPonderaciones] = useState<Record<number, string>>(
    Object.fromEntries((inicial?.ponderaciones ?? []).map((p) => [p.idItem, String(p.valor)])),
  );

  const [faltantes, setFaltantes] = useState<string[]>([]);
  const [error, setError] = useState<{ message: string; errores: string[] } | null>(null);
  const [guardando, setGuardando] = useState(false);

  useEffect(() => {
    api<Competencia[]>("/competencias").then(setCompetencias).catch((e) => setError(mensajeDeError(e)));
    api<OpcionRespuesta[]>("/opciones-respuesta").then(setOpciones).catch((e) => setError(mensajeDeError(e)));
  }, []);

  useEffect(() => {
    if (!idCompetencia) return;
    api<Factor[]>(`/competencias/${idCompetencia}/factores`).then(setFactores).catch((e) => setError(mensajeDeError(e)));
  }, [idCompetencia]);

  const opcion = opciones.find((o) => o.id === Number(idOpcion));
  const suma = (opcion?.items ?? []).reduce((total, item) => total + (Number(ponderaciones[item.id]) || 0), 0);

  function elegirOpcion(valor: string) {
    setIdOpcion(valor);
    setPonderaciones({});
  }

  async function guardar(e: React.FormEvent) {
    e.preventDefault();
    setError(null);

    const vacios = [
      !idCompetencia && "competencia",
      !idFactor && "factor",
      !nombre.trim() && "nombre",
      !enunciado.trim() && "enunciado",
      !idOpcion && "opcion",
    ].filter(Boolean) as string[];
    setFaltantes(vacios);
    if (vacios.length > 0) {
      setError({ message: "Complete los campos obligatorios", errores: [] });
      return;
    }
    const valores = (opcion?.items ?? []).map((item) => Number(ponderaciones[item.id] ?? 0));
    if (valores.some((v) => Number.isNaN(v) || v < 0 || v > 10)) {
      setError({ message: "Cada ponderación debe ser un número entre 0 y 10", errores: [] });
      return;
    }
    if (Math.abs(suma - 10) > 0.001) {
      setError({ message: `Las ponderaciones deben sumar 10 puntos (suman ${suma.toFixed(2)})`, errores: [] });
      return;
    }

    setGuardando(true);
    try {
      await onGuardar({
        idCompetencia: Number(idCompetencia),
        idFactor: Number(idFactor),
        nombre: nombre.trim(),
        enunciado: enunciado.trim(),
        descripcion: descripcion.trim(),
        idOpcionRespuesta: Number(idOpcion),
        ponderaciones: (opcion?.items ?? []).map((item) => ({ idItem: item.id, valor: Number(ponderaciones[item.id] ?? 0) })),
      });
    } catch (err) {
      setError(mensajeDeError(err));
    } finally {
      setGuardando(false);
    }
  }

  const clase = (campo: string) => `campo ${faltantes.includes(campo) ? "campo-error" : ""}`;

  return (
    <form onSubmit={guardar} noValidate className="tarjeta space-y-5">
      {error && <Alerta tipo="error" mensaje={error.message} errores={error.errores} onCerrar={() => setError(null)} />}

      <div className="grid gap-4 md:grid-cols-2">
        <div>
          <label htmlFor="competencia" className="etiqueta">Competencia *</label>
          <select id="competencia" className={clase("competencia")} value={idCompetencia} disabled={modificando}
            onChange={(e) => { setIdCompetencia(e.target.value); setIdFactor(""); setFactores([]); }}>
            <option value="">Seleccione una competencia</option>
            {competencias.map((c) => <option key={c.id} value={c.id}>{c.nombre}</option>)}
          </select>
        </div>
        <div>
          <label htmlFor="factor" className="etiqueta">Factor *</label>
          <select id="factor" className={clase("factor")} value={idFactor} disabled={modificando || !idCompetencia}
            onChange={(e) => setIdFactor(e.target.value)}>
            <option value="">{idCompetencia ? "Seleccione un factor" : "Primero elija una competencia"}</option>
            {factores.map((f) => <option key={f.id} value={f.id}>{f.nombre}</option>)}
          </select>
        </div>
      </div>
      {modificando && <p className="-mt-3 text-xs text-slate-500">La competencia y el factor no se pueden modificar.</p>}

      <div>
        <label htmlFor="nombre" className="etiqueta">Nombre de la pregunta *</label>
        <input id="nombre" className={clase("nombre")} value={nombre} maxLength={MAX.nombre} onChange={(e) => setNombre(e.target.value)} />
      </div>
      <div>
        <label htmlFor="enunciado" className="etiqueta">Pregunta *</label>
        <textarea id="enunciado" rows={3} className={clase("enunciado")} value={enunciado} maxLength={MAX.enunciado}
          onChange={(e) => setEnunciado(e.target.value)} />
        <p className="text-right text-xs text-slate-400">{enunciado.length}/{MAX.enunciado}</p>
      </div>
      <div>
        <label htmlFor="descripcion" className="etiqueta">Descripción</label>
        <textarea id="descripcion" rows={2} className="campo" value={descripcion} maxLength={MAX.descripcion}
          onChange={(e) => setDescripcion(e.target.value)} />
      </div>

      <div>
        <label htmlFor="opcion" className="etiqueta">Opción de respuesta *</label>
        <select id="opcion" className={clase("opcion")} value={idOpcion} onChange={(e) => elegirOpcion(e.target.value)}>
          <option value="">Seleccione una opción de respuesta</option>
          {opciones.map((o) => <option key={o.id} value={o.id}>{o.nombre}</option>)}
        </select>
      </div>

      {opcion && (
        <div>
          <p className="etiqueta">Ponderación de cada respuesta (deben sumar 10)</p>
          <table className="tabla">
            <thead>
              <tr><th>Respuesta</th><th className="w-40">Ponderación</th></tr>
            </thead>
            <tbody>
              {opcion.items.map((item) => (
                <tr key={item.id}>
                  <td>{item.descripcion}</td>
                  <td>
                    <input type="number" min={0} max={10} step="0.5" className="campo" aria-label={`Ponderación de ${item.descripcion}`}
                      value={ponderaciones[item.id] ?? ""} placeholder="0"
                      onChange={(e) => setPonderaciones({ ...ponderaciones, [item.id]: e.target.value })} />
                  </td>
                </tr>
              ))}
            </tbody>
            <tfoot>
              <tr>
                <td className="text-right font-medium">Total</td>
                <td className={`font-semibold ${Math.abs(suma - 10) < 0.001 ? "text-green-700" : "text-red-600"}`}>
                  {suma.toFixed(2)} / 10
                </td>
              </tr>
            </tfoot>
          </table>
        </div>
      )}

      <div className="flex justify-end gap-3">
        <Link href="/preguntas" className="boton-secundario">Cancelar</Link>
        <button type="submit" className="boton" disabled={guardando}>{guardando ? "Guardando..." : textoBoton}</button>
      </div>
    </form>
  );
}
