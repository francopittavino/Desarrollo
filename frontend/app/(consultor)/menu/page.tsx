import Link from "next/link";

const OPCIONES = [
  { href: "/preguntas", titulo: "Gestionar preguntas", detalle: "Buscar, dar de alta, modificar y dar de baja preguntas", cu: "CU020 - CU023" },
  { href: "/opciones", titulo: "Opciones de respuesta", detalle: "Buscar y dar de alta opciones de respuesta", cu: "CU024 / CU029" },
  { href: "/competencias", titulo: "Competencias y factores", detalle: "Dar de alta competencias y sus factores", cu: "CU013 / CU017" },
  { href: "/puestos", titulo: "Puestos", detalle: "Buscar puestos y dar de alta un puesto con sus competencias", cu: "CU008 / CU009" },
  { href: "/candidatos/importar", titulo: "Importar candidatos", detalle: "Cargar candidatos desde un archivo CSV", cu: "CU006" },
  { href: "/evaluaciones/nueva", titulo: "Evaluar candidatos", detalle: "Generar claves y cuestionarios para un puesto", cu: "CU025" },
  { href: "/orden-merito", titulo: "Emitir orden de mérito", detalle: "Ranking de candidatos evaluados para un puesto", cu: "CU028" },
];

/** Menú principal del consultor. */
export default function MenuPage() {
  return (
    <>
      <h1 className="titulo">Menú principal</h1>
      <p className="subtitulo">Seleccione la operación que desea realizar.</p>
      <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
        {OPCIONES.map((o) => (
          <Link key={o.href} href={o.href} className="tarjeta block transition hover:border-blue-300 hover:shadow-md">
            <p className="mb-1 text-xs font-medium text-blue-700">{o.cu}</p>
            <h2 className="mb-1 font-semibold text-slate-800">{o.titulo}</h2>
            <p className="text-sm text-slate-500">{o.detalle}</p>
          </Link>
        ))}
      </div>
    </>
  );
}
