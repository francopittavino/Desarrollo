"use client";

import { useRouter } from "next/navigation";
import PreguntaForm, { type PreguntaRequest } from "@/components/PreguntaForm";
import { api } from "@/lib/api";
import { dejarAviso } from "@/lib/aviso";
import type { Pregunta } from "@/lib/tipos";

/** CU022 - Formulario de modificación: recibe por props la pregunta que obtuvo la page en el servidor. */
export default function ModificarPreguntaCliente({ pregunta }: { pregunta: Pregunta }) {
  const router = useRouter();

  async function guardar(request: PreguntaRequest) {
    const modificada = await api<Pregunta>(`/preguntas/${pregunta.id}`, { method: "PUT", body: request });
    dejarAviso(`La pregunta "${modificada.nombre}" se modificó correctamente.`);
    router.push("/preguntas");
  }

  return <PreguntaForm inicial={pregunta} textoBoton="Guardar cambios" onGuardar={guardar} />;
}
