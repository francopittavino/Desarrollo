import Alerta from "@/components/Alerta";
import { apiServidorSeguro } from "@/lib/apiServidor";
import type { PuestoResumen } from "@/lib/tipos";
import PuestosCliente from "./PuestosCliente";

/**
 * CU008 - Buscar puestos (Server Component): obtiene en el servidor la lista de puestos y se la
 * pasa al Client Component con los filtros. Mientras tanto se muestra loading.tsx.
 */
export default async function PuestosPage() {
  const resultado = await apiServidorSeguro<PuestoResumen[]>("/puestos");
  if (resultado.error !== null) return <Alerta tipo="error" mensaje={resultado.error} />;
  return <PuestosCliente inicial={resultado.datos} />;
}
