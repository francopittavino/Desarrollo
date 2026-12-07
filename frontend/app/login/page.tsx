"use client";

import { Suspense, useEffect, useState } from "react";
import { useRouter, useSearchParams } from "next/navigation";
import Alerta from "@/components/Alerta";
import { api, mensajeDeError } from "@/lib/api";
import { borrarSesion, guardarSesion } from "@/lib/sesion";
import { useSesion } from "@/lib/useSesion";
import type { Sesion, TipoAcceso } from "@/lib/tipos";

const TIPOS_DOC = ["DNI", "LE", "LC", "PP"];

/** CU001 - Autenticar usuario: ingreso del consultor (LDAP) o del candidato (documento + clave). */
export default function LoginPage() {
  // useSearchParams requiere un límite de Suspense en las páginas prerenderizadas
  return (
    <Suspense>
      <FormularioLogin />
    </Suspense>
  );
}

function FormularioLogin() {
  const router = useRouter();
  const sesion = useSesion();
  const sesionVencida = useSearchParams().has("vencida");
  const [tipo, setTipo] = useState<TipoAcceso>("CONSULTOR");
  const [usuario, setUsuario] = useState("");
  const [password, setPassword] = useState("");
  const [tipoDoc, setTipoDoc] = useState("DNI");
  const [nroDoc, setNroDoc] = useState("");
  const [clave, setClave] = useState("");
  const [faltantes, setFaltantes] = useState<string[]>([]);
  const [error, setError] = useState<{ message: string; errores: string[] } | null>(null);
  const [ocultarAviso, setOcultarAviso] = useState(false);
  const [enviando, setEnviando] = useState(false);

  useEffect(() => {
    // La API rechazó el token (sesión vencida): se borra la cookie para no volver a entrar con él.
    if (sesionVencida) borrarSesion();
  }, [sesionVencida]);

  useEffect(() => {
    // Si ya hay una sesión abierta (y vigente), se va directo a su pantalla.
    if (sesion && !sesionVencida) router.replace(sesion.tipoAcceso === "CONSULTOR" ? "/menu" : "/cuestionario");
  }, [sesion, sesionVencida, router]);

  function cambiarTipo(nuevo: TipoAcceso) {
    setTipo(nuevo);
    setError(null);
    setFaltantes([]);
  }

  async function ingresar(e: React.FormEvent) {
    e.preventDefault();
    setError(null);
    setOcultarAviso(true);

    // Validación de campos obligatorios antes de enviar
    const vacios =
      tipo === "CONSULTOR"
        ? [!usuario.trim() && "usuario", !password && "password"]
        : [!nroDoc.trim() && "nroDoc", !clave.trim() && "clave"];
    const lista = vacios.filter(Boolean) as string[];
    setFaltantes(lista);
    if (lista.length > 0) return;

    setEnviando(true);
    try {
      const body =
        tipo === "CONSULTOR"
          ? { tipoAcceso: tipo, usuario: usuario.trim(), password }
          : { tipoAcceso: tipo, tipoDoc, nroDoc: nroDoc.trim(), clave: clave.trim() };
      const sesion = await api<Sesion>("/auth/login", { body });
      guardarSesion(sesion);
      router.replace(sesion.tipoAcceso === "CONSULTOR" ? "/menu" : "/cuestionario");
    } catch (err) {
      setError(mensajeDeError(err));
      setPassword("");
      setClave("");
    } finally {
      setEnviando(false);
    }
  }

  const claseCampo = (nombre: string) => `campo ${faltantes.includes(nombre) ? "campo-error" : ""}`;
  const ayuda = (nombre: string) =>
    faltantes.includes(nombre) && <p className="ayuda-error">Este campo es obligatorio</p>;

  return (
    <main className="flex flex-1 items-center justify-center p-6">
      <div className="w-full max-w-md">
        <div className="mb-6 text-center">
          <h1 className="text-3xl font-bold text-blue-800">Capit@l Humano</h1>
          <p className="text-sm text-slate-500">Evaluación de candidatos por competencias</p>
        </div>

        <div className="tarjeta">
          <div className="mb-6 grid grid-cols-2 rounded-md bg-slate-100 p-1 text-sm font-medium" role="tablist">
            {(["CONSULTOR", "CANDIDATO"] as TipoAcceso[]).map((t) => (
              <button
                key={t}
                type="button"
                role="tab"
                aria-selected={tipo === t}
                onClick={() => cambiarTipo(t)}
                className={`rounded py-2 transition ${tipo === t ? "bg-white text-blue-800 shadow-sm" : "text-slate-500"}`}
              >
                {t === "CONSULTOR" ? "Consultor" : "Candidato"}
              </button>
            ))}
          </div>

          {sesionVencida && !ocultarAviso && <Alerta tipo="aviso" mensaje="Su sesión finalizó. Ingrese nuevamente." />}
          {error && <Alerta tipo="error" mensaje={error.message} errores={error.errores} />}

          <form onSubmit={ingresar} noValidate className="space-y-4">
            {tipo === "CONSULTOR" ? (
              <>
                <div>
                  <label htmlFor="usuario" className="etiqueta">Usuario</label>
                  <input id="usuario" className={claseCampo("usuario")} value={usuario} maxLength={20}
                    autoComplete="username" autoFocus onChange={(e) => setUsuario(e.target.value)} />
                  {ayuda("usuario")}
                </div>
                <div>
                  <label htmlFor="password" className="etiqueta">Contraseña</label>
                  <input id="password" key="password" type="password" className={claseCampo("password")} value={password} maxLength={30}
                    autoComplete="current-password" onChange={(e) => setPassword(e.target.value)} />
                  {ayuda("password")}
                </div>
              </>
            ) : (
              <>
                <div className="grid grid-cols-3 gap-3">
                  <div>
                    <label htmlFor="tipoDoc" className="etiqueta">Tipo doc.</label>
                    <select id="tipoDoc" className="campo" value={tipoDoc} onChange={(e) => setTipoDoc(e.target.value)}>
                      {TIPOS_DOC.map((t) => <option key={t}>{t}</option>)}
                    </select>
                  </div>
                  <div className="col-span-2">
                    <label htmlFor="nroDoc" className="etiqueta">Nro. documento</label>
                    <input id="nroDoc" key="nroDoc" autoComplete="off" className={claseCampo("nroDoc")} value={nroDoc} maxLength={20}
                      autoFocus onChange={(e) => setNroDoc(e.target.value)} />
                    {ayuda("nroDoc")}
                  </div>
                </div>
                <div>
                  <label htmlFor="clave" className="etiqueta">Clave de ingreso</label>
                  <input id="clave" key="clave" type="password" autoComplete="off" className={claseCampo("clave")} value={clave} maxLength={8}
                    onChange={(e) => setClave(e.target.value)} />
                  {ayuda("clave")}
                </div>
              </>
            )}
            <button type="submit" className="boton w-full" disabled={enviando}>
              {enviando ? "Ingresando..." : "Ingresar"}
            </button>
          </form>
        </div>
      </div>
    </main>
  );
}
