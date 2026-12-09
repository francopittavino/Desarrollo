"use client";

import { useRef, useState } from "react";
import Alerta from "@/components/Alerta";
import { apiArchivo, mensajeDeError } from "@/lib/api";
import type { ResultadoImportacion } from "@/lib/tipos";

const COLUMNAS = [
  "Nro. candidato", "Apellido", "Nombre", "Nro. documento", "Tipo documento (DNI, LE, LC, PP)",
  "Fecha nacimiento (aaaa-mm-dd)", "Género (H/M)", "Nacionalidad", "Email", "Escolaridad", "Eliminado (True/False)",
];

/** CU006 - Importar candidatos desde un archivo CSV separado por punto y coma. */
export default function ImportarCandidatosPage() {
  const entrada = useRef<HTMLInputElement>(null);
  const [archivo, setArchivo] = useState<File | null>(null);
  const [resultado, setResultado] = useState<ResultadoImportacion | null>(null);
  const [error, setError] = useState<{ message: string; errores: string[] } | null>(null);
  const [importando, setImportando] = useState(false);

  function elegir(e: React.ChangeEvent<HTMLInputElement>) {
    setResultado(null);
    setError(null);
    const elegido = e.target.files?.[0] ?? null;
    if (elegido && !elegido.name.toLowerCase().endsWith(".csv")) {
      setError({ message: "El archivo debe tener extensión .csv", errores: [] });
      setArchivo(null);
      return;
    }
    setArchivo(elegido);
  }

  async function importar(e: React.FormEvent) {
    e.preventDefault();
    if (!archivo) {
      setError({ message: "Debe seleccionar un archivo CSV", errores: [] });
      return;
    }
    setImportando(true);
    setError(null);
    try {
      const datos = new FormData();
      datos.append("archivo", archivo);
      setResultado(await apiArchivo<ResultadoImportacion>("/candidatos/importar", datos));
      setArchivo(null);
      if (entrada.current) entrada.current.value = "";
    } catch (err) {
      setError(mensajeDeError(err));
    } finally {
      setImportando(false);
    }
  }

  return (
    <>
      <h1 className="titulo">Importar candidatos</h1>
      <p className="subtitulo">
        Los candidatos nuevos se dan de alta, los existentes (mismo nro. de candidato) se actualizan y los marcados como
        eliminados se dan de baja. Si alguna fila tiene errores no se importa ninguna.
      </p>

      {resultado && (
        <Alerta tipo="exito" mensaje="La importación finalizó correctamente"
          errores={[`Creados: ${resultado.creados}`, `Actualizados: ${resultado.actualizados}`, `Eliminados: ${resultado.eliminados}`]}
          onCerrar={() => setResultado(null)} />
      )}
      {error && <Alerta tipo="error" mensaje={error.message} errores={error.errores} onCerrar={() => setError(null)} />}

      <div className="grid gap-6 lg:grid-cols-2">
        <form onSubmit={importar} className="tarjeta space-y-4">
          <label htmlFor="archivo" className="etiqueta">Archivo CSV</label>
          <input id="archivo" ref={entrada} type="file" accept=".csv,text/csv" onChange={elegir}
            className="block w-full text-sm file:mr-4 file:rounded-md file:border-0 file:bg-neutral-100 file:px-4 file:py-2 file:text-sm file:font-medium file:text-black hover:file:bg-neutral-200" />
          {archivo && <p className="text-sm text-slate-600">Seleccionado: {archivo.name} ({Math.ceil(archivo.size / 1024)} KB)</p>}
          <button type="submit" className="boton" disabled={importando || !archivo}>
            {importando ? "Importando..." : "Importar"}
          </button>
        </form>

        <div className="tarjeta text-sm">
          <h2 className="mb-2 font-semibold text-slate-800">Formato del archivo</h2>
          <p className="mb-2 text-slate-600">Separado por punto y coma (;), con una línea de encabezado y estas columnas en orden:</p>
          <ol className="mb-3 list-decimal pl-5 text-slate-600">
            {COLUMNAS.map((c) => <li key={c}>{c}</li>)}
          </ol>
          <a href="/ejemplo-candidatos.csv" download className="text-black hover:underline">Descargar archivo de ejemplo</a>
        </div>
      </div>
    </>
  );
}
