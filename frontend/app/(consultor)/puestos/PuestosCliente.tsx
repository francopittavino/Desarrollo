"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import Alerta from "@/components/Alerta";
import Cargando from "@/components/Cargando";
import { api, mensajeDeError } from "@/lib/api";
import { tomarAviso } from "@/lib/aviso";
import type { Puesto, PuestoResumen } from "@/lib/tipos";

/**
 * CU008 - Parte interactiva de Buscar puestos (filtros y detalle).
 * Recibe por props la lista inicial que obtuvo la page en el servidor.
 */
export default function PuestosCliente({ inicial }: { inicial: PuestoResumen[] }) {
  const [filtros, setFiltros] = useState({ codigo: "", nombre: "", empresa: "" });
  const [resultados, setResultados] = useState<PuestoResumen[] | null>(inicial);
  const [detalle, setDetalle] = useState<Puesto | null>(null);
  const [buscando, setBuscando] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [exito, setExito] = useState<string | null>(null);

  async function buscar(e?: React.FormEvent) {
    e?.preventDefault();
    setBuscando(true);
    setError(null);
    setDetalle(null);
    try {
      setResultados(await api<PuestoResumen[]>("/puestos", { query: filtros }));
    } catch (err) {
      setError(mensajeDeError(err).message);
    } finally {
      setBuscando(false);
    }
  }

  async function verDetalle(id: number) {
    try {
      setDetalle(await api<Puesto>(`/puestos/${id}`));
    } catch (err) {
      setError(mensajeDeError(err).message);
    }
  }

  useEffect(() => {
    // Mensaje de confirmación que dejó el alta (CU009), guardado en el navegador
    const aviso = tomarAviso();
    if (aviso) queueMicrotask(() => setExito(aviso));
  }, []);

  return (
    <>
      <div className="mb-6 flex items-start justify-between gap-4">
        <div>
          <h1 className="titulo">Puestos</h1>
          <p className="subtitulo !mb-0">Busque por código, nombre o empresa.</p>
        </div>
        <Link href="/puestos/nuevo" className="boton">+ Nuevo puesto</Link>
      </div>

      {exito && <Alerta tipo="exito" mensaje={exito} onCerrar={() => setExito(null)} />}
      {error && <Alerta tipo="error" mensaje={error} onCerrar={() => setError(null)} />}

      <form onSubmit={buscar} className="tarjeta mb-6 grid gap-4 md:grid-cols-4 md:items-end">
        {(["codigo", "nombre", "empresa"] as const).map((campo) => (
          <div key={campo}>
            <label htmlFor={campo} className="etiqueta">{{ codigo: "Código", nombre: "Nombre", empresa: "Empresa" }[campo]}</label>
            <input id={campo} className="campo" value={filtros[campo]} placeholder="Contiene..."
              onChange={(e) => setFiltros({ ...filtros, [campo]: e.target.value })} />
          </div>
        ))}
        <button type="submit" className="boton" disabled={buscando}>Buscar</button>
      </form>

      {buscando && <Cargando />}
      {!buscando && resultados && (
        <div className="grid gap-6 lg:grid-cols-3">
          <div className="tarjeta overflow-x-auto p-0 lg:col-span-2">
            {resultados.length === 0 ? (
              <p className="p-6 text-sm text-slate-500">No se encontraron puestos.</p>
            ) : (
              <table className="tabla">
                <thead><tr><th>Código</th><th>Nombre</th><th>Empresa</th><th></th></tr></thead>
                <tbody>
                  {resultados.map((p) => (
                    <tr key={p.id} className={detalle?.id === p.id ? "bg-neutral-100" : ""}>
                      <td>{p.codigo}</td>
                      <td>{p.nombre}</td>
                      <td>{p.empresa}</td>
                      <td className="text-right">
                        <button type="button" className="text-sm text-black hover:underline" onClick={() => verDetalle(p.id)}>Ver</button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            )}
          </div>
          {detalle && (
            <div className="tarjeta">
              <h2 className="font-semibold text-slate-800">{detalle.nombre}</h2>
              <p className="mb-3 text-sm text-slate-500">{detalle.codigo} · {detalle.empresa}</p>
              <p className="mb-4 text-sm">{detalle.descripcion}</p>
              <p className="etiqueta">Competencias requeridas</p>
              <ul className="space-y-1 text-sm">
                {detalle.caracteristicas.map((c) => (
                  <li key={c.idCompetencia} className="flex justify-between">
                    <span>{c.competencia}</span><span className="font-medium">{c.ponderacionMinima}</span>
                  </li>
                ))}
              </ul>
            </div>
          )}
        </div>
      )}
    </>
  );
}
