import Link from "next/link";
import Alerta from "@/components/Alerta";
import { apiServidorSeguro } from "@/lib/apiServidor";
import type { Pregunta } from "@/lib/tipos";
import ModificarPreguntaCliente from "./ModificarPreguntaCliente";

/**
 * CU022 - Modificar pregunta (Server Component). El id llega en params (una Promise) por ser una
 * ruta dinámica; la pregunta se obtiene en el servidor y se pasa al formulario (Client Component).
 */
export default async function ModificarPreguntaPage({ params }: PageProps<"/preguntas/[id]">) {
  const { id } = await params;
  const resultado = await apiServidorSeguro<Pregunta>(`/preguntas/${id}`);

  return (
    <>
      <h1 className="titulo">Modificar pregunta</h1>
      <p className="subtitulo">Los campos marcados con * son obligatorios.</p>
      {resultado.error !== null ? (
        <>
          <Alerta tipo="error" mensaje={resultado.error} />
          <Link href="/preguntas" className="boton-secundario">Volver</Link>
        </>
      ) : (
        <ModificarPreguntaCliente pregunta={resultado.datos} />
      )}
    </>
  );
}
