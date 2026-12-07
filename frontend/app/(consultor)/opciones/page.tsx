import Alerta from "@/components/Alerta";
import { apiServidorSeguro } from "@/lib/apiServidor";
import type { OpcionRespuesta } from "@/lib/tipos";
import OpcionesCliente from "./OpcionesCliente";

/**
 * CU024 - Gestionar opciones de respuesta (Server Component): obtiene en el servidor la lista de
 * opciones y se la pasa al Client Component interactivo. Mientras tanto se muestra loading.tsx.
 */
export default async function OpcionesPage() {
  const resultado = await apiServidorSeguro<OpcionRespuesta[]>("/opciones-respuesta");
  if (resultado.error !== null) return <Alerta tipo="error" mensaje={resultado.error} />;
  return <OpcionesCliente inicial={resultado.datos} />;
}
