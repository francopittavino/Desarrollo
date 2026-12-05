import { borrarSesion, obtenerSesion } from "./sesion";

export const API_URL = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080/api";

/** Error devuelto por la API: ErrorResponse { message, errores } del GlobalExceptionHandler. */
export class ApiError extends Error {
  constructor(
    message: string,
    public status: number,
    public errores: string[] = [],
  ) {
    super(message);
  }
}

type Opciones = {
  method?: "GET" | "POST" | "PUT" | "DELETE";
  body?: unknown;
  query?: Record<string, string | number | undefined | null | (string | number)[]>;
};

function armarUrl(ruta: string, query?: Opciones["query"]) {
  const url = new URL(API_URL + ruta);
  Object.entries(query ?? {}).forEach(([clave, valor]) => {
    if (Array.isArray(valor)) valor.forEach((v) => url.searchParams.append(clave, String(v)));
    else if (valor !== undefined && valor !== null && valor !== "") url.searchParams.set(clave, String(valor));
  });
  return url.toString();
}

async function enviar(ruta: string, opciones: Opciones & { formData?: FormData } = {}): Promise<Response> {
  const headers: Record<string, string> = {};
  const sesion = obtenerSesion();
  if (sesion) headers.Authorization = `Bearer ${sesion.token}`;
  if (opciones.body !== undefined) headers["Content-Type"] = "application/json";

  let respuesta: Response;
  try {
    respuesta = await fetch(armarUrl(ruta, opciones.query), {
      method: opciones.method ?? (opciones.body !== undefined || opciones.formData ? "POST" : "GET"),
      headers,
      body: opciones.formData ?? (opciones.body !== undefined ? JSON.stringify(opciones.body) : undefined),
    });
  } catch {
    throw new ApiError("No se pudo conectar con el servidor. Verifique que la API esté en ejecución.", 0);
  }

  if (!respuesta.ok) {
    const datos = await respuesta.json().catch(() => ({}));
    // Sesión vencida o inexistente: se limpia y se vuelve al login (salvo en el propio login).
    if (respuesta.status === 401 && !ruta.startsWith("/auth/login")) {
      borrarSesion();
      // Este módulo no es un componente (no puede usar useRouter): se fuerza una navegación completa.
      // eslint-disable-next-line @next/next/no-location-assign-relative-destination
      if (typeof window !== "undefined") window.location.href = "/login?vencida=1";
    }
    throw new ApiError(datos.message ?? `Error ${respuesta.status}`, respuesta.status, datos.errores ?? []);
  }
  return respuesta;
}

/** Llama a la API y devuelve el JSON de la respuesta (o undefined si es 204). */
export async function api<T>(ruta: string, opciones: Opciones = {}): Promise<T> {
  const respuesta = await enviar(ruta, opciones);
  return (respuesta.status === 204 ? undefined : await respuesta.json()) as T;
}

/** Envía un formulario multipart (CU006: archivo CSV). */
export async function apiArchivo<T>(ruta: string, formData: FormData): Promise<T> {
  const respuesta = await enviar(ruta, { formData });
  return (await respuesta.json()) as T;
}

/** Descarga un archivo binario autenticado (CU025: Excel de claves) y lo guarda en el equipo. */
export async function descargar(ruta: string, nombrePorDefecto: string) {
  const respuesta = await enviar(ruta);
  const disposicion = respuesta.headers.get("Content-Disposition") ?? "";
  const nombre = decodeURIComponent(/filename\*=UTF-8''([^;]+)/.exec(disposicion)?.[1] ?? nombrePorDefecto);
  const url = URL.createObjectURL(await respuesta.blob());
  const enlace = document.createElement("a");
  enlace.href = url;
  enlace.download = nombre;
  enlace.click();
  URL.revokeObjectURL(url);
}

/** Convierte cualquier error en un texto para mostrar al usuario. */
export function mensajeDeError(error: unknown): { message: string; errores: string[] } {
  if (error instanceof ApiError) return { message: error.message, errores: error.errores };
  return { message: "Ocurrió un error inesperado", errores: [] };
}
