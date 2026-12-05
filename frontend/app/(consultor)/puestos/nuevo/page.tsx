"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import Alerta from "@/components/Alerta";
import { api, mensajeDeError } from "@/lib/api";
import { dejarAviso } from "@/lib/aviso";
import type { Competencia, Empresa, Puesto } from "@/lib/tipos";

type Fila = { idCompetencia: string; ponderacion: string };

/** CU009 - Dar de alta puesto con sus competencias y la ponderación mínima requerida (0 a 10). */
export default function NuevoPuestoPage() {
  const router = useRouter();
  const [empresas, setEmpresas] = useState<Empresa[]>([]);
  const [competencias, setCompetencias] = useState<Competencia[]>([]);
  const [datos, setDatos] = useState({ codigo: "", nombre: "", descripcion: "", idEmpresa: "" });
  const [filas, setFilas] = useState<Fila[]>([{ idCompetencia: "", ponderacion: "" }]);
  const [faltantes, setFaltantes] = useState<string[]>([]);
  const [error, setError] = useState<{ message: string; errores: string[] } | null>(null);
  const [guardando, setGuardando] = useState(false);

  useEffect(() => {
    api<Empresa[]>("/empresas").then(setEmpresas).catch((e) => setError(mensajeDeError(e)));
    api<Competencia[]>("/competencias").then(setCompetencias).catch((e) => setError(mensajeDeError(e)));
  }, []);

  const cambiarFila = (i: number, cambio: Partial<Fila>) => setFilas(filas.map((f, j) => (j === i ? { ...f, ...cambio } : f)));
  const elegidas = filas.map((f) => f.idCompetencia);

  async function guardar(e: React.FormEvent) {
    e.preventDefault();
    setError(null);
    const vacios = (["codigo", "nombre", "descripcion", "idEmpresa"] as const).filter((c) => !datos[c].trim());
    setFaltantes(vacios);
    const completas = filas.filter((f) => f.idCompetencia);
    const errores: string[] = [];
    if (vacios.length > 0) errores.push("Complete los campos obligatorios");
    if (completas.length === 0) errores.push("Debe agregar al menos una competencia");
    if (completas.some((f) => f.ponderacion === "" || Number(f.ponderacion) < 0 || Number(f.ponderacion) > 10)) {
      errores.push("La ponderación de cada competencia debe ser un número entre 0 y 10");
    }
    if (errores.length > 0) {
      setError({ message: "Revise los datos ingresados", errores });
      return;
    }

    setGuardando(true);
    try {
      const creado = await api<Puesto>("/puestos", {
        body: {
          codigo: datos.codigo.trim(),
          nombre: datos.nombre.trim(),
          descripcion: datos.descripcion.trim(),
          idEmpresa: Number(datos.idEmpresa),
          caracteristicas: completas.map((f) => ({ idCompetencia: Number(f.idCompetencia), ponderacion: Number(f.ponderacion) })),
        },
      });
      dejarAviso(`El puesto "${creado.nombre}" se dio de alta correctamente.`);
      router.push("/puestos");
    } catch (err) {
      setError(mensajeDeError(err));
    } finally {
      setGuardando(false);
    }
  }

  const clase = (campo: string) => `campo ${faltantes.includes(campo) ? "campo-error" : ""}`;

  return (
    <>
      <h1 className="titulo">Nuevo puesto</h1>
      <p className="subtitulo">Los campos marcados con * son obligatorios.</p>

      <form onSubmit={guardar} noValidate className="tarjeta space-y-5">
        {error && <Alerta tipo="error" mensaje={error.message} errores={error.errores} onCerrar={() => setError(null)} />}
        <div className="grid gap-4 md:grid-cols-3">
          <div>
            <label htmlFor="codigo" className="etiqueta">Código *</label>
            <input id="codigo" className={clase("codigo")} value={datos.codigo} maxLength={20}
              onChange={(e) => setDatos({ ...datos, codigo: e.target.value })} />
          </div>
          <div className="md:col-span-2">
            <label htmlFor="nombre" className="etiqueta">Nombre del puesto *</label>
            <input id="nombre" className={clase("nombre")} value={datos.nombre} maxLength={100}
              onChange={(e) => setDatos({ ...datos, nombre: e.target.value })} />
          </div>
        </div>
        <div>
          <label htmlFor="empresa" className="etiqueta">Empresa *</label>
          <select id="empresa" className={clase("idEmpresa")} value={datos.idEmpresa} onChange={(e) => setDatos({ ...datos, idEmpresa: e.target.value })}>
            <option value="">Seleccione una empresa</option>
            {empresas.map((emp) => <option key={emp.id} value={emp.id}>{emp.nombre}</option>)}
          </select>
        </div>
        <div>
          <label htmlFor="descripcion" className="etiqueta">Descripción *</label>
          <textarea id="descripcion" rows={3} className={clase("descripcion")} value={datos.descripcion} maxLength={300}
            onChange={(e) => setDatos({ ...datos, descripcion: e.target.value })} />
        </div>

        <div>
          <p className="etiqueta">Características del puesto *</p>
          <table className="tabla">
            <thead><tr><th>Competencia</th><th className="w-40">Ponderación (0-10)</th><th className="w-12"></th></tr></thead>
            <tbody>
              {filas.map((f, i) => (
                <tr key={i}>
                  <td>
                    <select className="campo" value={f.idCompetencia} aria-label={`Competencia ${i + 1}`}
                      onChange={(e) => cambiarFila(i, { idCompetencia: e.target.value })}>
                      <option value="">Seleccione una competencia</option>
                      {competencias
                        .filter((c) => c.id === Number(f.idCompetencia) || !elegidas.includes(String(c.id)))
                        .map((c) => <option key={c.id} value={c.id}>{c.nombre}</option>)}
                    </select>
                  </td>
                  <td>
                    <input type="number" min={0} max={10} step="0.5" className="campo" value={f.ponderacion}
                      aria-label={`Ponderación ${i + 1}`} onChange={(e) => cambiarFila(i, { ponderacion: e.target.value })} />
                  </td>
                  <td>
                    <button type="button" className="boton-secundario px-2" disabled={filas.length === 1} aria-label="Quitar"
                      onClick={() => setFilas(filas.filter((_, j) => j !== i))}>✕</button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
          <button type="button" className="mt-3 text-sm text-blue-700 hover:underline disabled:opacity-40"
            disabled={filas.length >= competencias.length}
            onClick={() => setFilas([...filas, { idCompetencia: "", ponderacion: "" }])}>
            + Agregar competencia
          </button>
        </div>

        <div className="flex justify-end gap-3">
          <Link href="/puestos" className="boton-secundario">Cancelar</Link>
          <button type="submit" className="boton" disabled={guardando}>{guardando ? "Guardando..." : "Dar de alta"}</button>
        </div>
      </form>
    </>
  );
}
