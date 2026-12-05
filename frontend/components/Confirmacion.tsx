"use client";

type Props = {
  titulo: string;
  mensaje: string;
  textoConfirmar?: string;
  peligro?: boolean;
  procesando?: boolean;
  onConfirmar: () => void;
  onCancelar: () => void;
};

/** Ventana modal de confirmación (reemplaza al window.confirm del navegador). */
export default function Confirmacion({
  titulo,
  mensaje,
  textoConfirmar = "Aceptar",
  peligro = false,
  procesando = false,
  onConfirmar,
  onCancelar,
}: Props) {
  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 p-4" role="dialog" aria-modal="true">
      <div className="w-full max-w-md rounded-lg bg-white p-6 shadow-xl">
        <h2 className="mb-2 text-lg font-semibold text-slate-800">{titulo}</h2>
        <p className="mb-6 text-sm text-slate-600">{mensaje}</p>
        <div className="flex justify-end gap-3">
          <button type="button" className="boton-secundario" onClick={onCancelar} disabled={procesando}>
            Cancelar
          </button>
          <button type="button" className={peligro ? "boton-peligro" : "boton"} onClick={onConfirmar} disabled={procesando}>
            {procesando ? "Procesando..." : textoConfirmar}
          </button>
        </div>
      </div>
    </div>
  );
}
