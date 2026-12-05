"use client";

import { useCallback, useEffect, useRef, useState } from "react";
import { useRouter } from "next/navigation";
import Alerta from "@/components/Alerta";
import Cargando from "@/components/Cargando";
import { api, mensajeDeError } from "@/lib/api";
import { borrarSesion } from "@/lib/sesion";
import { useSesion } from "@/lib/useSesion";
import type { Bloque, EstadoCuestionario } from "@/lib/tipos";

/** CU026 - Completar cuestionario: instrucciones, bloques de preguntas y finalización. */
export default function CuestionarioPage() {
  const router = useRouter();
  const sesion = useSesion();
  // Evita registrar dos ingresos (cada ingreso cuenta como un acceso del candidato)
  const ingresoRegistrado = useRef(false);
  const [estado, setEstado] = useState<EstadoCuestionario | null>(null);
  const [bloque, setBloque] = useState<Bloque | null>(null);
  const [respuestas, setRespuestas] = useState<Record<number, number>>({});
  const [sinResponder, setSinResponder] = useState<number[]>([]);
  const [error, setError] = useState<string | null>(null);
  const [procesando, setProcesando] = useState(false);

  const cargarBloque = useCallback(async () => {
    const actual = await api<Bloque>("/cuestionario/bloque");
    setBloque(actual);
    setRespuestas({});
    setSinResponder([]);
    window.scrollTo({ top: 0 });
  }, []);

  /** Aplica el estado devuelto por la API y, si corresponde, trae el bloque a responder. */
  const aplicarEstado = useCallback(
    async (nuevo: EstadoCuestionario) => {
      setEstado(nuevo);
      if (nuevo.vigente && nuevo.estado === "EN PROCESO") await cargarBloque();
      else setBloque(null);
    },
    [cargarBloque],
  );

  useEffect(() => {
    if (sesion === undefined) return;
    if (sesion?.tipoAcceso !== "CANDIDATO") {
      router.replace("/login");
      return;
    }
    if (ingresoRegistrado.current) return;
    ingresoRegistrado.current = true;
    // Paso 1: registrar el ingreso y verificar los plazos
    api<EstadoCuestionario>("/cuestionario/ingreso", { method: "POST" })
      .then(aplicarEstado)
      .catch((e) => setError(mensajeDeError(e).message));
  }, [sesion, router, aplicarEstado]);

  async function ejecutar(accion: () => Promise<void>) {
    setError(null);
    setProcesando(true);
    try {
      await accion();
    } catch (err) {
      setError(mensajeDeError(err).message);
    } finally {
      setProcesando(false);
    }
  }

  // Paso 3: aceptar las instrucciones
  const comenzar = () => ejecutar(async () => aplicarEstado(await api<EstadoCuestionario>("/cuestionario/iniciar", { method: "POST" })));

  // Pasos 5-8: enviar las respuestas del bloque
  function enviarBloque(e: React.FormEvent) {
    e.preventDefault();
    if (!bloque) return;
    const faltan = bloque.preguntas.filter((p) => respuestas[p.idPreguntaCuestionario] === undefined).map((p) => p.idPreguntaCuestionario);
    setSinResponder(faltan);
    if (faltan.length > 0) {
      setError("Debe responder todas las preguntas del bloque para continuar.");
      return;
    }
    ejecutar(async () => {
      const nuevo = await api<EstadoCuestionario>("/cuestionario/bloque", {
        body: {
          nroBloque: bloque.nroBloque,
          respuestas: bloque.preguntas.map((p) => ({ idPreguntaCuestionario: p.idPreguntaCuestionario, idItem: respuestas[p.idPreguntaCuestionario] })),
        },
      });
      await aplicarEstado(nuevo);
    });
  }

  async function salir() {
    await api("/auth/logout", { method: "POST" }).catch(() => undefined);
    borrarSesion();
    router.replace("/login");
  }

  if (sesion?.tipoAcceso !== "CANDIDATO") return null;
  const progreso = bloque ? Math.round(((bloque.nroBloque - 1) / bloque.cantBloques) * 100) : 0;

  return (
    <div className="flex flex-1 flex-col">
      <header className="border-b border-slate-200 bg-white">
        <div className="mx-auto flex max-w-3xl items-center justify-between px-6 py-3">
          <span className="text-lg font-bold text-blue-800">Capit@l Humano</span>
          <div className="flex items-center gap-4 text-sm">
            <span className="text-slate-600">{sesion.nombre}</span>
            <button type="button" onClick={salir} className="boton-secundario py-1">Salir</button>
          </div>
        </div>
      </header>

      <main className="mx-auto w-full max-w-3xl flex-1 p-6">
        {estado && (
          <div className="mb-4">
            <h1 className="titulo">Cuestionario de evaluación</h1>
            <p className="text-sm text-slate-500">Puesto: {estado.puesto} · {estado.empresa}</p>
          </div>
        )}
        {error && <Alerta tipo="error" mensaje={error} onCerrar={() => setError(null)} />}
        {!estado && !error && <Cargando texto="Verificando su cuestionario..." />}

        {/* Cuestionario finalizado, vencido o sin posibilidad de continuar */}
        {estado && (!estado.vigente || estado.mensaje) && !bloque && (
          <div className="tarjeta space-y-4">
            <Alerta tipo={estado.estado === "COMPLETO" ? "exito" : "aviso"}
              mensaje={estado.mensaje ?? `El cuestionario se encuentra en estado ${estado.estado} y no puede completarse.`} />
            <button type="button" className="boton" onClick={salir}>Finalizar</button>
          </div>
        )}

        {/* Paso 2: instrucciones */}
        {estado?.vigente && estado.estado === "ACTIVO" && (
          <div className="tarjeta space-y-4">
            <h2 className="font-semibold text-slate-800">Instrucciones</h2>
            <p className="whitespace-pre-line text-sm leading-relaxed text-slate-700">{estado.instrucciones}</p>
            <div className="flex justify-end gap-3">
              <button type="button" className="boton-secundario" onClick={salir}>Salir</button>
              <button type="button" className="boton" onClick={comenzar} disabled={procesando}>
                {procesando ? "Preparando..." : "Aceptar y comenzar"}
              </button>
            </div>
          </div>
        )}

        {/* Paso 4: bloque de preguntas */}
        {bloque && (
          <form onSubmit={enviarBloque} noValidate className="space-y-4">
            <div>
              <div className="mb-1 flex justify-between text-sm text-slate-600">
                <span>Bloque {bloque.nroBloque} de {bloque.cantBloques}</span><span>{progreso}% completado</span>
              </div>
              <div className="h-2 rounded-full bg-slate-200">
                <div className="h-2 rounded-full bg-blue-700 transition-all" style={{ width: `${progreso}%` }} />
              </div>
            </div>

            {bloque.preguntas.map((p) => (
              <fieldset key={p.idPreguntaCuestionario}
                className={`tarjeta ${sinResponder.includes(p.idPreguntaCuestionario) ? "border-red-400" : ""}`}>
                <legend className="sr-only">Pregunta {p.nroOrden}</legend>
                <p className="mb-3 font-medium text-slate-800">{p.nroOrden}. {p.enunciado}</p>
                <div className="space-y-2">
                  {p.opciones.map((o) => (
                    <label key={o.idItem} className="flex cursor-pointer items-center gap-3 rounded-md border border-slate-200 px-3 py-2 text-sm hover:bg-slate-50 has-[:checked]:border-blue-600 has-[:checked]:bg-blue-50">
                      <input type="radio" name={`p-${p.idPreguntaCuestionario}`} value={o.idItem}
                        checked={respuestas[p.idPreguntaCuestionario] === o.idItem}
                        onChange={() => {
                          setRespuestas({ ...respuestas, [p.idPreguntaCuestionario]: o.idItem });
                          setSinResponder((s) => s.filter((x) => x !== p.idPreguntaCuestionario));
                        }} />
                      {o.descripcion}
                    </label>
                  ))}
                </div>
                {sinResponder.includes(p.idPreguntaCuestionario) && <p className="ayuda-error">Seleccione una respuesta</p>}
              </fieldset>
            ))}

            <div className="flex justify-end">
              <button type="submit" className="boton" disabled={procesando}>
                {procesando ? "Guardando..." : bloque.nroBloque === bloque.cantBloques ? "Finalizar cuestionario" : "Siguiente bloque"}
              </button>
            </div>
          </form>
        )}
      </main>
    </div>
  );
}
