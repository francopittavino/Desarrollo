"use client";

import { useRouter } from "next/navigation";
import PreguntaForm, { type PreguntaRequest } from "@/components/PreguntaForm";
import { api } from "@/lib/api";
import { dejarAviso } from "@/lib/aviso";
import type { Pregunta } from "@/lib/tipos";

/** CU021 - Dar de alta pregunta. */
export default function NuevaPreguntaPage() {
  const router = useRouter();

  async function guardar(request: PreguntaRequest) {
    const creada = await api<Pregunta>("/preguntas", { body: request });
    dejarAviso(`La pregunta "${creada.nombre}" se dio de alta correctamente.`);
    router.push("/preguntas");
  }

  return (
    <>
      <h1 className="titulo">Nueva pregunta</h1>
      <p className="subtitulo">Los campos marcados con * son obligatorios.</p>
      <PreguntaForm textoBoton="Dar de alta" onGuardar={guardar} />
    </>
  );
}
