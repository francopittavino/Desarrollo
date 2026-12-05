"use client";

import { useEffect } from "react";
import Link from "next/link";
import { usePathname, useRouter } from "next/navigation";
import { api } from "@/lib/api";
import { borrarSesion } from "@/lib/sesion";
import { useSesion } from "@/lib/useSesion";

const MENU = [
  { href: "/menu", texto: "Inicio" },
  { href: "/preguntas", texto: "Preguntas" },
  { href: "/opciones", texto: "Opciones de respuesta" },
  { href: "/competencias", texto: "Competencias" },
  { href: "/puestos", texto: "Puestos" },
  { href: "/candidatos/importar", texto: "Importar candidatos" },
  { href: "/evaluaciones/nueva", texto: "Evaluar candidatos" },
  { href: "/orden-merito", texto: "Orden de mérito" },
];

/** Layout de las pantallas del consultor: verifica la sesión (CU001) y muestra la navegación. */
export default function ConsultorLayout({ children }: { children: React.ReactNode }) {
  const router = useRouter();
  const ruta = usePathname();
  const sesion = useSesion();
  const autorizado = sesion?.tipoAcceso === "CONSULTOR";

  useEffect(() => {
    // Sin sesión de consultor no se puede acceder a estas pantallas
    if (sesion !== undefined && !autorizado) router.replace("/login");
  }, [sesion, autorizado, router]);

  async function cerrarSesion() {
    await api("/auth/logout", { method: "POST" }).catch(() => undefined);
    borrarSesion();
    router.replace("/login");
  }

  if (!sesion || !autorizado) return null;

  return (
    <div className="flex flex-1 flex-col">
      <header className="no-imprimir border-b border-slate-200 bg-white">
        <div className="mx-auto flex max-w-6xl items-center justify-between px-6 py-3">
          <Link href="/menu" className="text-lg font-bold text-blue-800">Capit@l Humano</Link>
          <div className="flex items-center gap-4 text-sm">
            <span className="text-slate-600">{sesion.nombre} ({sesion.usuario})</span>
            <button type="button" onClick={cerrarSesion} className="boton-secundario py-1">Cerrar sesión</button>
          </div>
        </div>
        <nav className="mx-auto flex max-w-6xl flex-wrap gap-1 px-6 pb-2 text-sm">
          {MENU.map((item) => {
            const activo = item.href === "/menu" ? ruta === "/menu" : ruta.startsWith(item.href.split("/").slice(0, 2).join("/"));
            return (
              <Link key={item.href} href={item.href}
                className={`rounded px-3 py-1.5 ${activo ? "bg-blue-50 font-medium text-blue-800" : "text-slate-600 hover:bg-slate-100"}`}>
                {item.texto}
              </Link>
            );
          })}
        </nav>
      </header>
      <main className="mx-auto w-full max-w-6xl flex-1 p-6">{children}</main>
    </div>
  );
}
