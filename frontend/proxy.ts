import { NextResponse } from "next/server";
import type { NextRequest } from "next/server";
import { COOKIE_SESION, leerSesion } from "./lib/sesion";

/**
 * CU001 - Control de acceso a las pantallas: se ejecuta en el servidor antes de renderizar.
 * Sin sesión se va al login; si el tipo de usuario no corresponde a la pantalla, se lo lleva a la suya.
 */
export function proxy(request: NextRequest) {
  const sesion = leerSesion(request.cookies.get(COOKIE_SESION)?.value);
  const esCuestionario = request.nextUrl.pathname.startsWith("/cuestionario");

  if (!sesion) {
    return NextResponse.redirect(new URL("/login", request.url));
  }
  if (esCuestionario && sesion.tipoAcceso !== "CANDIDATO") {
    return NextResponse.redirect(new URL("/menu", request.url));
  }
  if (!esCuestionario && sesion.tipoAcceso !== "CONSULTOR") {
    return NextResponse.redirect(new URL("/cuestionario", request.url));
  }
  return NextResponse.next();
}

export const config = {
  // Pantallas del consultor (grupo (consultor)) y del candidato. El login queda libre.
  matcher: [
    "/menu",
    "/preguntas/:path*",
    "/opciones/:path*",
    "/competencias/:path*",
    "/puestos/:path*",
    "/candidatos/:path*",
    "/evaluaciones/:path*",
    "/orden-merito/:path*",
    "/cuestionario/:path*",
  ],
};
