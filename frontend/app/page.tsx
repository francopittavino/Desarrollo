import { redirect } from "next/navigation";

// La pantalla inicial del sistema es el ingreso (CU001).
export default function Inicio() {
  redirect("/login");
}
