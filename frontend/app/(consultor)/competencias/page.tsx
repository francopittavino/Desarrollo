"use client";

import { useEffect, useState } from "react";
import Alerta from "@/components/Alerta";
import Cargando from "@/components/Cargando";
import { api, mensajeDeError } from "@/lib/api";
import type { Competencia, Factor } from "@/lib/tipos";

type ErrorUI = { message: string; errores: string[] } | null;

/** CU013 - Dar de alta competencia y CU017 - Dar de alta factor (necesarios para cargar preguntas). */
export default function CompetenciasPage() {
  const [competencias, setCompetencias] = useState<Competencia[] | null>(null);
  const [seleccionada, setSeleccionada] = useState<Competencia | null>(null);
  const [factores, setFactores] = useState<Factor[]>([]);
  const [exito, setExito] = useState<string | null>(null);
  const [errorGeneral, setErrorGeneral] = useState<string | null>(null);

  const [comp, setComp] = useState({ codigo: "", nombre: "", descripcion: "", tipo: "TECNICA" });
  const [errorComp, setErrorComp] = useState<ErrorUI>(null);
  const [fac, setFac] = useState({ codigo: "", nombre: "", descripcion: "", nroOrden: "" });
  const [errorFac, setErrorFac] = useState<ErrorUI>(null);
  const [guardando, setGuardando] = useState(false);

  async function cargarCompetencias() {
    try {
      setCompetencias(await api<Competencia[]>("/competencias"));
    } catch (e) {
      setErrorGeneral(mensajeDeError(e).message);
    }
  }

  async function seleccionar(c: Competencia) {
    setSeleccionada(c);
    setErrorFac(null);
    try {
      const lista = await api<Factor[]>(`/competencias/${c.id}/factores`);
      setFactores(lista);
      setFac({ codigo: "", nombre: "", descripcion: "", nroOrden: String(lista.length + 1) });
    } catch (e) {
      setErrorGeneral(mensajeDeError(e).message);
    }
  }

  useEffect(() => {
    api<Competencia[]>("/competencias")
      .then(setCompetencias)
      .catch((e) => setErrorGeneral(mensajeDeError(e).message));
  }, []);

  async function altaCompetencia(e: React.FormEvent) {
    e.preventDefault();
    setErrorComp(null);
    setExito(null);
    if (!comp.codigo.trim() || !comp.nombre.trim() || !comp.descripcion.trim()) {
      setErrorComp({ message: "Complete código, nombre y descripción", errores: [] });
      return;
    }
    setGuardando(true);
    try {
      const creada = await api<Competencia>("/competencias", { body: comp });
      setExito(`La competencia "${creada.nombre}" se dio de alta correctamente.`);
      setComp({ codigo: "", nombre: "", descripcion: "", tipo: "TECNICA" });
      await cargarCompetencias();
      await seleccionar(creada);
    } catch (err) {
      setErrorComp(mensajeDeError(err));
    } finally {
      setGuardando(false);
    }
  }

  async function altaFactor(e: React.FormEvent) {
    e.preventDefault();
    if (!seleccionada) return;
    setErrorFac(null);
    setExito(null);
    if (!fac.codigo.trim() || !fac.nombre.trim() || !fac.descripcion.trim() || !fac.nroOrden) {
      setErrorFac({ message: "Complete todos los campos del factor", errores: [] });
      return;
    }
    setGuardando(true);
    try {
      const creado = await api<Factor>("/factores", {
        body: { ...fac, nroOrden: Number(fac.nroOrden), idCompetencia: seleccionada.id },
      });
      setExito(`El factor "${creado.nombre}" se agregó a ${seleccionada.nombre}.`);
      await seleccionar(seleccionada);
    } catch (err) {
      setErrorFac(mensajeDeError(err));
    } finally {
      setGuardando(false);
    }
  }

  return (
    <>
      <h1 className="titulo">Competencias y factores</h1>
      <p className="subtitulo">Seleccione una competencia para ver y agregar sus factores.</p>
      {exito && <Alerta tipo="exito" mensaje={exito} onCerrar={() => setExito(null)} />}
      {errorGeneral && <Alerta tipo="error" mensaje={errorGeneral} />}

      <div className="grid gap-6 lg:grid-cols-2">
        <div className="space-y-6">
          <div className="tarjeta p-0">
            {!competencias ? <div className="px-6"><Cargando /></div> : (
              <table className="tabla">
                <thead><tr><th>Código</th><th>Nombre</th><th>Tipo</th></tr></thead>
                <tbody>
                  {competencias.map((c) => (
                    <tr key={c.id} onClick={() => seleccionar(c)}
                      className={`cursor-pointer hover:bg-slate-50 ${seleccionada?.id === c.id ? "bg-neutral-100" : ""}`}>
                      <td>{c.codigo}</td><td>{c.nombre}</td><td className="text-xs">{c.tipo}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            )}
          </div>

          <form onSubmit={altaCompetencia} noValidate className="tarjeta space-y-3">
            <h2 className="font-semibold text-slate-800">Nueva competencia (CU013)</h2>
            {errorComp && <Alerta tipo="error" mensaje={errorComp.message} errores={errorComp.errores} />}
            <div className="grid grid-cols-3 gap-3">
              <input className="campo" placeholder="Código *" maxLength={20} value={comp.codigo} aria-label="Código"
                onChange={(e) => setComp({ ...comp, codigo: e.target.value })} />
              <input className="campo col-span-2" placeholder="Nombre *" maxLength={100} value={comp.nombre} aria-label="Nombre"
                onChange={(e) => setComp({ ...comp, nombre: e.target.value })} />
            </div>
            <textarea className="campo" rows={2} placeholder="Descripción *" maxLength={300} value={comp.descripcion} aria-label="Descripción"
              onChange={(e) => setComp({ ...comp, descripcion: e.target.value })} />
            <div className="flex items-center justify-between gap-3">
              <select className="campo w-auto" value={comp.tipo} aria-label="Tipo" onChange={(e) => setComp({ ...comp, tipo: e.target.value })}>
                <option value="TECNICA">Técnica</option>
                <option value="ACTITUDINAL">Actitudinal</option>
              </select>
              <button type="submit" className="boton" disabled={guardando}>Dar de alta</button>
            </div>
          </form>
        </div>

        <div className="tarjeta">
          {!seleccionada ? (
            <p className="text-sm text-slate-500">Seleccione una competencia de la lista.</p>
          ) : (
            <>
              <h2 className="font-semibold text-slate-800">Factores de {seleccionada.nombre}</h2>
              <ol className="my-4 space-y-1 text-sm">
                {factores.length === 0 && <li className="text-slate-500">La competencia todavía no tiene factores.</li>}
                {factores.map((f) => (
                  <li key={f.id}><span className="text-slate-400">{f.nroOrden}.</span> {f.nombre} <span className="text-xs text-slate-400">({f.codigo})</span></li>
                ))}
              </ol>
              <form onSubmit={altaFactor} noValidate className="space-y-3 border-t border-slate-100 pt-4">
                <h3 className="text-sm font-semibold text-slate-700">Nuevo factor (CU017)</h3>
                {errorFac && <Alerta tipo="error" mensaje={errorFac.message} errores={errorFac.errores} />}
                <div className="grid grid-cols-4 gap-3">
                  <input className="campo" placeholder="Código *" maxLength={20} value={fac.codigo} aria-label="Código del factor"
                    onChange={(e) => setFac({ ...fac, codigo: e.target.value })} />
                  <input className="campo col-span-2" placeholder="Nombre *" maxLength={100} value={fac.nombre} aria-label="Nombre del factor"
                    onChange={(e) => setFac({ ...fac, nombre: e.target.value })} />
                  <input className="campo" type="number" min={1} placeholder="Orden *" value={fac.nroOrden} aria-label="Número de orden"
                    onChange={(e) => setFac({ ...fac, nroOrden: e.target.value })} />
                </div>
                <textarea className="campo" rows={2} placeholder="Descripción *" maxLength={300} value={fac.descripcion} aria-label="Descripción del factor"
                  onChange={(e) => setFac({ ...fac, descripcion: e.target.value })} />
                <div className="text-right">
                  <button type="submit" className="boton" disabled={guardando}>Agregar factor</button>
                </div>
              </form>
            </>
          )}
        </div>
      </div>
    </>
  );
}
