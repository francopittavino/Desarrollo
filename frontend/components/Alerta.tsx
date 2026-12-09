"use client";

import { useEffect, useRef } from "react";

type Props = {
  tipo: "error" | "exito" | "aviso" | "info";
  mensaje: string;
  errores?: string[];
  onCerrar?: () => void;
};

const estilos = {
  error: "border-red-200 bg-red-50 text-red-800",
  exito: "border-green-200 bg-green-50 text-green-800",
  aviso: "border-amber-200 bg-amber-50 text-amber-800",
  info: "border-neutral-300 bg-neutral-100 text-black",
};

/** Mensaje de feedback al usuario (errores de validación de la API, confirmaciones, avisos). */
export default function Alerta({ tipo, mensaje, errores = [], onCerrar }: Props) {
  const caja = useRef<HTMLDivElement>(null);

  // Al aparecer (o cambiar el mensaje) se desplaza a la vista para que el usuario lo note.
  useEffect(() => {
    caja.current?.scrollIntoView({ behavior: "smooth", block: "nearest" });
  }, [mensaje]);

  return (
    <div ref={caja} role={tipo === "error" ? "alert" : "status"} className={`mb-4 rounded-md border px-4 py-3 text-sm ${estilos[tipo]}`}>
      <div className="flex items-start justify-between gap-4">
        <div>
          <p className="font-medium">{mensaje}</p>
          {errores.length > 0 && (
            <ul className="mt-1 list-disc pl-5">
              {errores.map((e) => (
                <li key={e}>{e}</li>
              ))}
            </ul>
          )}
        </div>
        {onCerrar && (
          <button type="button" onClick={onCerrar} aria-label="Cerrar mensaje" className="opacity-60 hover:opacity-100">
            ✕
          </button>
        )}
      </div>
    </div>
  );
}
