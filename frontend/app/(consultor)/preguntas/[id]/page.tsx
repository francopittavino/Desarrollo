"use client";

import { useEffect, useState } from "react";
import Link from "next/link";
import { useParams, useRouter } from "next/navigation";
import Alerta from "@/components/Alerta";
import Cargando from "@/components/Cargando";
import PreguntaForm, { type PreguntaRequest } from "@/components/PreguntaForm";
import { api, mensajeDeError } from "@/lib/api";
import { dejarAviso } from "@/lib/aviso";
import type { Pregunta } from "@/lib/tipos";

/** CU022 - Modificar pregunta. */
export default function ModificarPreguntaPage() {
  const { id } = useParams<{ id: string }>();
  const router = useRouter();
  const [pregunta, setPregunta] = useState<Pregunta | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    api<Pregunta>(`/preguntas/${id}`).then(setPregunta).catch((e) => setError(mensajeDeError(e).message));
  }, [id]);

  async function guardar(request: PreguntaRequest) {
    const modificada = await api<Pregunta>(`/preguntas/${id}`, { method: "PUT", body: request });
    dejarAviso(`La pregunta "${modificada.nombre}" se modificó correctamente.`);
    router.push("/preguntas");
  }

  return (
    <>
      <h1 className="titulo">Modificar pregunta</h1>
      <p className="subtitulo">Los campos marcados con * son obligatorios.</p>
      {error && (
        <>
          <Alerta tipo="error" mensaje={error} />
          <Link href="/preguntas" className="boton-secundario">Volver</Link>
        </>
      )}
      {!error && !pregunta && <Cargando />}
      {pregunta && <PreguntaForm inicial={pregunta} textoBoton="Guardar cambios" onGuardar={guardar} />}
    </>
  );
}
