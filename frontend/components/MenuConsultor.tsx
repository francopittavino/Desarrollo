"use client";

import Link from "next/link";
import { usePathname, useRouter } from "next/navigation";
import { api } from "@/lib/api";
import { borrarSesion } from "@/lib/sesion";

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

/** Navegación del consultor: necesita la ruta actual (usePathname), por eso es un Client Component. */
export function MenuConsultor() {
  const ruta = usePathname();
  return (
    <nav className="mx-auto flex max-w-6xl flex-wrap gap-1 px-6 pb-2 text-sm">
      {MENU.map((item) => {
        const activo = item.href === "/menu" ? ruta === "/menu" : ruta.startsWith(item.href.split("/").slice(0, 2).join("/"));
        return (
          <Link key={item.href} href={item.href}
            className={`rounded px-3 py-1.5 ${activo ? "bg-neutral-100 font-medium text-black" : "text-slate-600 hover:bg-slate-100"}`}>
            {item.texto}
          </Link>
        );
      })}
    </nav>
  );
}

/** Botón "Cerrar sesión": avisa a la API, borra la cookie y vuelve al login. */
export function BotonCerrarSesion() {
  const router = useRouter();

  async function cerrarSesion() {
    await api("/auth/logout", { method: "POST" }).catch(() => undefined);
    borrarSesion();
    router.replace("/login");
    router.refresh();
  }

  return (
    <button type="button" onClick={cerrarSesion} className="boton-secundario py-1">Cerrar sesión</button>
  );
}
