import json
import requests

# BACKEND_URL = "https://backend-production-ef5e96c5.up.railway.app"
BACKEND_URL = "http://localhost:8080"
FRONTEND_URL = "https://sayana-frontend.vercel.app"
PASSWORD_DEMO = "Sayana2026"

resultados = {
    "dast_headers": {},
    "control_acceso": []
}


def login(email: str, password: str = PASSWORD_DEMO) -> str:
    resp = requests.post(
        f"{BACKEND_URL}/api/hub/auth/login",
        json={"correo": email, "password": password},
        timeout=15,
    )
    resp.raise_for_status()
    return resp.json()["token"]


def verificar_cabeceras():
    print("\n=== DAST: VERIFICACIÓN DE CABECERAS DE SEGURIDAD ===")
    for nombre, url in [("Frontend (Vercel)", FRONTEND_URL), ("Backend (Railway)", f"{BACKEND_URL}/actuator/health")]:
        r = requests.get(url, headers={"Origin": "https://sitio-malicioso.evil"}, timeout=15)
        h = {k.lower(): v for k, v in r.headers.items()}

        analisis = {
            "url": url,
            "status": r.status_code,
            "strict-transport-security": h.get("strict-transport-security", "AUSENTE"),
            "x-content-type-options": h.get("x-content-type-options", "AUSENTE"),
            "x-frame-options": h.get("x-frame-options", "AUSENTE"),
            "access-control-allow-origin (con Origin malicioso)": h.get("access-control-allow-origin", "BLOQUEADO/AUSENTE"),
        }
        resultados["dast_headers"][nombre] = analisis
        print(f"\n[{nombre}]")
        for k, v in analisis.items():
            print(f"  {k}: {v}")


def registrar_caso(id_caso, descripcion, status_obtenido, esperado, detalle=""):
    ok = status_obtenido in esperado
    estado = "PASS" if ok else "FAIL"
    print(f"[{estado}] {id_caso} - {descripcion} | HTTP {status_obtenido} (esperado: {esperado})")
    if detalle:
        print(f"       Detalle: {detalle[:180]}")
    resultados["control_acceso"].append({
        "id": id_caso,
        "descripcion": descripcion,
        "http_status": status_obtenido,
        "esperado": list(esperado),
        "resultado": estado,
        "detalle": detalle[:300],
    })


def ejecutar_pruebas_acceso():
    print("\n=== PRUEBAS DE CONTROL DE ACCESO (SEC-01 a SEC-04) ===")

    # Obtener tokens válidos
    token_alumno = login("alumno@unmsm.edu.pe")
    token_admin_fisi = login("admin.fisi@unmsm.edu.pe")

    # ---------------------------------------------------------
    # SEC-01: Token Expirado o Manipulado -> GET /api/hub/profile
    # ---------------------------------------------------------
    partes = token_alumno.split(".")
    token_manipulado = f"{partes[0]}.{partes[1]}.firma_invalida_manipulada123"
    r1 = requests.get(
        f"{BACKEND_URL}/api/hub/profile",
        headers={"Authorization": f"Bearer {token_manipulado}"},
        timeout=15,
    )
    registrar_caso("SEC-01", "Token JWT manipulado en /api/hub/profile", r1.status_code, {401}, r1.text)

    # ---------------------------------------------------------
    # SEC-02: Escalamiento Horizontal de Facultad (admin.fisi -> F0601)
    # ---------------------------------------------------------
    # 2a) Prueba exacta del plan: PUT /api/katu/admin/servicios/{id} 
    r2_serv = requests.put(
        f"{BACKEND_URL}/api/katu/admin/servicios/1",
        headers={"Authorization": f"Bearer {token_admin_fisi}"},
        json={
            "codigo": "TEST-SEC",
            "nombre": "Intento Bypass",
            "tipo": "SERVICIO",
            "categoriaId": 1,
            "precioInterno": 1.0,
            "precioExterno": 1.0,
        },
        timeout=15,
    )
    registrar_caso(
        "SEC-02a",
        "Admin acotado (F0620) intenta PUT /api/katu/admin/servicios/1",
        r2_serv.status_code,
        {403},
        r2_serv.text,
    )

    # 2b) Prueba adicional de ámbito en precios para Medicina (F0601)
    r2_precio = requests.post(
        f"{BACKEND_URL}/api/katu/admin/precios",
        headers={"Authorization": f"Bearer {token_admin_fisi}"},
        json={"servicioId": 1, "facultadCodigo": "F0601", "precio": 1.0},
        timeout=15,
    )
    registrar_caso(
        "SEC-02b",
        "Admin acotado (F0620) intenta modificar tarifa de Medicina (F0601)",
        r2_precio.status_code,
        {403},
        r2_precio.text,
    )

    # ---------------------------------------------------------
    # SEC-03: Manipulación de Rol por Solicitante -> GET /api/kipu/bandeja
    # ---------------------------------------------------------
    r3 = requests.get(
        f"{BACKEND_URL}/api/kipu/bandeja",
        headers={"Authorization": f"Bearer {token_alumno}"},
        timeout=15,
    )
    registrar_caso("SEC-03", "Solicitante intenta acceder a /api/kipu/bandeja", r3.status_code, {403}, r3.text)

    # ---------------------------------------------------------
    # SEC-04: Carga de Archivos Maliciosos en Kipu (.exe / doble extensión)
    # ---------------------------------------------------------
    # Buscar una solicitud existente del alumno para obtener solicitud_id y requisito_id reales
    sols = requests.get(
        f"{BACKEND_URL}/api/kipu/solicitudes",
        headers={"Authorization": f"Bearer {token_alumno}"},
        timeout=15,
    ).json()

    solicitud_id, requisito_id = None, None
    lista_sols = sols if isinstance(sols, list) else sols.get("contenido", sols.get("items", []))
    for s in lista_sols:
        det = requests.get(
            f"{BACKEND_URL}/api/kipu/solicitudes/{s['id']}",
            headers={"Authorization": f"Bearer {token_alumno}"},
            timeout=15,
        ).json()
        reqs = det.get("requisitos", [])
        if reqs:
            solicitud_id = s["id"]
            requisito_id = reqs[0]["id"]
            break

    if solicitud_id and requisito_id:
        # Payload con cabecera MZ (ejecutable Windows) disfrazado con doble extensión
        fake_exe = b"MZ\x90\x00\x03\x00\x00\x00\x04\x00\x00\x00\xff\xff"
        r4 = requests.post(
            f"{BACKEND_URL}/api/kipu/solicitudes/{solicitud_id}/requisitos/{requisito_id}/archivo",
            headers={"Authorization": f"Bearer {token_alumno}"},
            files={"archivo": ("documento.pdf.exe", fake_exe, "application/pdf")},
            timeout=15,
        )
        registrar_caso(
            "SEC-04",
            f"Carga de archivo malicioso (documento.pdf.exe) en solicitud {solicitud_id}",
            r4.status_code,
            {400, 415, 422},
            r4.text,
        )
    else:
        print("[SKIP] SEC-04 - El alumno no tiene solicitudes con requisitos. Crea una solicitud en Kipu primero.")


if __name__ == "__main__":
    verificar_cabeceras()
    ejecutar_pruebas_acceso()
    with open("evidencia_sec_dast.json", "w", encoding="utf-8") as f:
        json.dump(resultados, f, indent=2, ensure_ascii=False)
    print("\nResultados guardados en evidencia_sec_dast.json")
