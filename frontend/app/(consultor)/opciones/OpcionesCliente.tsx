"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import Alerta from "@/components/Alerta";
import Cargando from "@/components/Cargando";
import { api, mensajeDeError } from "@/lib/api";
import { tomarAviso } from "@/lib/aviso";
import type { OpcionRespuesta } from "@/lib/tipos";

/**
 * CU024 - Parte interactiva de Gestionar opciones de respuesta (búsqueda por nombre y detalle).
 * Recibe por props la lista inicial que obtuvo la page en el servidor.
 */
export default function OpcionesCliente({ inicial }: { inicial: OpcionRespuesta[] }) {
  const [nombre, setNombre] = useState("");
  const [resultados, setResultados] = useState<OpcionRespuesta[] | null>(inicial);
  const [buscando, setBuscando] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [exito, setExito] = useState<string | null>(null);
  const [abierta, setAbierta] = useState<number | null>(null);

  async function buscar(e?: React.FormEvent) {
    e?.preventDefault();
    setBuscando(true);
    setError(null);
    try {
      setResultados(await api<OpcionRespuesta[]>("/opciones-respuesta", { query: { nombre: nombre.trim() } }));
    } catch (err) {
      setError(mensajeDeError(err).message);
    } finally {
      setBuscando(false);
    }
  }

  useEffect(() => {
    // Mensaje de confirmación que dejó el alta (CU029), guardado en el navegador
    const aviso = tomarAviso();
    if (aviso) queueMicrotask(() => setExito(aviso));
  }, []);

  return (
    <>
      <div className="mb-6 flex items-start justify-between gap-4">
        <div>
          <h1 className="titulo">Opciones de respuesta</h1>
          <p className="subtitulo !mb-0">Busque por nombre (vacío muestra todas).</p>
        </div>
        <Link href="/opciones/nueva" className="boton">+ Nueva opción</Link>
      </div>

      {exito && <Alerta tipo="exito" mensaje={exito} onCerrar={() => setExito(null)} />}
      {error && <Alerta tipo="error" mensaje={error} onCerrar={() => setError(null)} />}

      <form onSubmit={buscar} className="tarjeta mb-6 flex items-end gap-4">
        <div className="flex-1">
          <label htmlFor="nombre" className="etiqueta">Nombre</label>
          <input id="nombre" className="campo" value={nombre} maxLength={100} placeholder="Contiene..." onChange={(e) => setNombre(e.target.value)} />
        </div>
        <button type="submit" className="boton" disabled={buscando}>Buscar</button>
      </form>

      {buscando && <Cargando />}
      {!buscando && resultados && (
        <div className="tarjeta overflow-x-auto p-0">
          {resultados.length === 0 ? (
            <p className="p-6 text-sm text-slate-500">No se encontraron opciones de respuesta.</p>
          ) : (
            <table className="tabla">
              <thead>
                <tr><th>Nombre</th><th>Descripción</th><th>Opciones</th><th className="w-32"></th></tr>
              </thead>
              <tbody>
                {resultados.map((o) => (
                  <tr key={o.id} className="align-top">
                    <td className="font-medium">{o.nombre}</td>
                    <td className="text-slate-600">{o.descripcion ?? "-"}</td>
                    <td>
                      {abierta === o.id ? (
                        <ol className="list-decimal pl-5">
                          {o.items.map((i) => <li key={i.id}>{i.descripcion}</li>)}
                        </ol>
                      ) : (
                        <span className="text-slate-600">{o.items.length} opciones</span>
                      )}
                    </td>
                    <td className="text-right">
                      <button type="button" className="text-sm text-blue-700 hover:underline"
                        onClick={() => setAbierta(abierta === o.id ? null : o.id)}>
                        {abierta === o.id ? "Ocultar" : "Ver detalle"}
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          )}
        </div>
      )}
    </>
  );
}
