"use client";

import { useState } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import Alerta from "@/components/Alerta";
import { api, mensajeDeError } from "@/lib/api";
import { dejarAviso } from "@/lib/aviso";
import type { OpcionRespuesta } from "@/lib/tipos";

/** CU029 - Dar de alta opción de respuesta con su lista ordenada de opciones. */
export default function NuevaOpcionPage() {
  const router = useRouter();
  const [nombre, setNombre] = useState("");
  const [descripcion, setDescripcion] = useState("");
  const [items, setItems] = useState<string[]>(["", ""]);
  const [faltantes, setFaltantes] = useState<string[]>([]);
  const [error, setError] = useState<{ message: string; errores: string[] } | null>(null);
  const [guardando, setGuardando] = useState(false);

  const cambiarItem = (i: number, valor: string) => setItems(items.map((v, j) => (j === i ? valor : v)));
  const quitarItem = (i: number) => setItems(items.filter((_, j) => j !== i));
  function mover(i: number, delta: number) {
    const copia = [...items];
    [copia[i], copia[i + delta]] = [copia[i + delta], copia[i]];
    setItems(copia);
  }

  async function guardar(e: React.FormEvent) {
    e.preventDefault();
    setError(null);
    const cargados = items.map((i) => i.trim()).filter(Boolean);
    const vacios = [!nombre.trim() && "nombre", !descripcion.trim() && "descripcion"].filter(Boolean) as string[];
    setFaltantes(vacios);
    const errores: string[] = [];
    if (vacios.length > 0) errores.push("Complete el nombre y la descripción");
    if (cargados.length < 2) errores.push("Debe ingresar al menos 2 opciones");
    if (new Set(cargados.map((c) => c.toUpperCase())).size !== cargados.length) errores.push("Las opciones no pueden repetirse");
    if (errores.length > 0) {
      setError({ message: "Revise los datos ingresados", errores });
      return;
    }

    setGuardando(true);
    try {
      const creada = await api<OpcionRespuesta>("/opciones-respuesta", {
        body: {
          nombre: nombre.trim(),
          descripcion: descripcion.trim(),
          items: cargados.map((d, i) => ({ orden: i + 1, descripcion: d })),
        },
      });
      dejarAviso(`La opción de respuesta "${creada.nombre}" se dio de alta correctamente.`);
      router.push("/opciones");
    } catch (err) {
      setError(mensajeDeError(err));
    } finally {
      setGuardando(false);
    }
  }

  const clase = (campo: string) => `campo ${faltantes.includes(campo) ? "campo-error" : ""}`;

  return (
    <>
      <h1 className="titulo">Nueva opción de respuesta</h1>
      <p className="subtitulo">Cargue las opciones en el orden en que se mostrarán al candidato.</p>

      <form onSubmit={guardar} noValidate className="tarjeta space-y-5">
        {error && <Alerta tipo="error" mensaje={error.message} errores={error.errores} onCerrar={() => setError(null)} />}
        <div>
          <label htmlFor="nombre" className="etiqueta">Nombre *</label>
          <input id="nombre" className={clase("nombre")} value={nombre} maxLength={100} onChange={(e) => setNombre(e.target.value)} />
        </div>
        <div>
          <label htmlFor="descripcion" className="etiqueta">Descripción *</label>
          <textarea id="descripcion" rows={2} className={clase("descripcion")} value={descripcion} maxLength={300}
            onChange={(e) => setDescripcion(e.target.value)} />
        </div>

        <div>
          <p className="etiqueta">Opciones (mínimo 2) *</p>
          <ul className="space-y-2">
            {items.map((item, i) => (
              <li key={i} className="flex items-center gap-2">
                <span className="w-6 text-right text-sm text-slate-500">{i + 1}.</span>
                <input className="campo" value={item} maxLength={200} aria-label={`Opción ${i + 1}`}
                  onChange={(e) => cambiarItem(i, e.target.value)} />
                <button type="button" className="boton-secundario px-2" disabled={i === 0} onClick={() => mover(i, -1)} aria-label="Subir">↑</button>
                <button type="button" className="boton-secundario px-2" disabled={i === items.length - 1} onClick={() => mover(i, 1)} aria-label="Bajar">↓</button>
                <button type="button" className="boton-secundario px-2" disabled={items.length <= 2} onClick={() => quitarItem(i)} aria-label="Quitar">✕</button>
              </li>
            ))}
          </ul>
          <button type="button" className="mt-3 text-sm text-blue-700 hover:underline" onClick={() => setItems([...items, ""])}>
            + Agregar opción
          </button>
        </div>

        <div className="flex justify-end gap-3">
          <Link href="/opciones" className="boton-secundario">Cancelar</Link>
          <button type="submit" className="boton" disabled={guardando}>{guardando ? "Guardando..." : "Dar de alta"}</button>
        </div>
      </form>
    </>
  );
}
