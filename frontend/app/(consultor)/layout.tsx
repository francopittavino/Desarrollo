import Link from "next/link";
import { redirect } from "next/navigation";
import { BotonCerrarSesion, MenuConsultor } from "@/components/MenuConsultor";
import { obtenerSesionServidor } from "@/lib/apiServidor";

/**
 * Layout de las pantallas del consultor (Server Component). proxy.ts ya verificó la sesión (CU001);
 * acá se lee de la cookie para mostrar el usuario. La navegación y el cierre de sesión son
 * Client Components porque usan la ruta actual y eventos.
 */
export default async function ConsultorLayout({ children }: { children: React.ReactNode }) {
  const sesion = await obtenerSesionServidor();
  if (sesion?.tipoAcceso !== "CONSULTOR") redirect("/login");

  return (
    <div className="flex flex-1 flex-col">
      <header className="no-imprimir border-b border-slate-200 bg-white">
        <div className="mx-auto flex max-w-6xl items-center justify-between px-6 py-3">
          <Link href="/menu" className="text-lg font-bold text-blue-800">Capit@l Humano</Link>
          <div className="flex items-center gap-4 text-sm">
            <span className="text-slate-600">{sesion.nombre} ({sesion.usuario})</span>
            <BotonCerrarSesion />
          </div>
        </div>
        <MenuConsultor />
      </header>
      <main className="mx-auto w-full max-w-6xl flex-1 p-6">{children}</main>
    </div>
  );
}
