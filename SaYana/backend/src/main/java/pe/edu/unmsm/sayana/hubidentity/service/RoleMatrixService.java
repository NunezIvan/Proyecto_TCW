package pe.edu.unmsm.sayana.hubidentity.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import pe.edu.unmsm.sayana.hubidentity.dto.RoleMatrixResponse;
import pe.edu.unmsm.sayana.hubidentity.dto.RoleMatrixResponse.CapacidadDefinicion;
import pe.edu.unmsm.sayana.hubidentity.dto.RoleMatrixResponse.RolDefinicion;

@Service
public class RoleMatrixService {

    private static final List<RolDefinicion> ROLES = List.of(
            new RolDefinicion("SOLICITANTE", "Solicitante", "Facultad propia / externo",
                    "Compra servicios, solicita trámites y usa espacios; solo ve sus propios registros."),
            new RolDefinicion("TECNICO", "Técnico", "Por facultad",
                    "Atiende la bandeja operativa de su unidad: revisa requisitos y atiende incidencias."),
            new RolDefinicion("SUPERVISOR", "Supervisor", "Por facultad",
                    "Supervisa la atención, asigna y deriva expedientes, y aprueba reservas de su facultad."),
            new RolDefinicion("ADMINISTRADOR_ACOTADO", "Administrador acotado", "Su facultad",
                    "Gestiona usuarios, precios y mantenimiento de la facultad donde tiene el rol."),
            new RolDefinicion("ADMINISTRADOR_GLOBAL", "Administrador global", "Ecosistema",
                    "Administra todas las facultades, catálogos y configuración global."));

    public RoleMatrixResponse matriz() {
        return new RoleMatrixResponse(ROLES, List.of(
                capacidad("COMPRAR_KATU", "Comprar en Katu",
                        "Usar catálogo, carrito, ticket, pago y comprobante.",
                        niveles("SI", "SI", "SI", "SI", "SI")),
                capacidad("SOLICITAR_KIPU", "Solicitar en Kipu",
                        "Crear expedientes, adjuntar requisitos y corregir observaciones.",
                        niveles("SI", "SI", "SI", "SI", "SI")),
                capacidad("REVISAR_KIPU", "Revisar Kipu",
                        "Tomar solicitudes de la unidad y revisar requisitos y documentos.",
                        niveles("NO", "SI", "SI", "SI", "SI")),
                capacidad("ASIGNAR_KIPU", "Asignar Kipu",
                        "Asignar un expediente a personal de la unidad.",
                        niveles("NO", "NO", "SI", "SI", "SI")),
                capacidad("DERIVAR_KIPU", "Derivar Kipu",
                        "Enviar el expediente al siguiente paso de la ruta de la facultad.",
                        niveles("NO", "NO", "SI", "SI", "SI")),
                capacidad("DEVOLVER_KIPU", "Devolver Kipu",
                        "Regresar el expediente al paso anterior con una nota.",
                        niveles("NO", "NO", "SI", "SI", "SI")),
                capacidad("ATENDER_KANCHA", "Atender Kancha",
                        "Gestionar incidencias y reservas de la facultad.",
                        niveles("NO", "SI", "SI", "SI", "SI")),
                capacidad("APROBAR_RESERVAS", "Aprobar reservas",
                        "Aprobar o rechazar solicitudes de espacios.",
                        niveles("NO", "NO", "SI", "SI", "SI")),
                capacidad("MANTENER_KANCHA", "Mantener Kancha",
                        "Administrar espacios, tarifas y categorías.",
                        niveles("NO", "NO", "LECTURA", "SI", "SI")),
                capacidad("MANTENER_KIPU", "Mantener Kipu",
                        "Administrar trámites, rutas, requisitos y pagos.",
                        niveles("NO", "NO", "LECTURA", "SI", "SI")),
                capacidad("MANTENER_KATU", "Mantener Katu",
                        "Administrar catálogo y precios de la facultad.",
                        niveles("NO", "NO", "LECTURA", "PRECIOS", "SI")),
                capacidad("GESTIONAR_USUARIOS", "Gestionar usuarios",
                        "Crear, editar, activar y asignar ámbitos por facultad.",
                        niveles("NO", "NO", "NO", "FACULTAD", "GLOBAL")),
                capacidad("VER_DASHBOARD", "Ver dashboard",
                        "Consultar indicadores y gráficos del ecosistema.",
                        niveles("NO", "NO", "FACULTAD", "FACULTAD", "GLOBAL")),
                capacidad("CONFIGURACION_GLOBAL", "Configuración global",
                        "Roles, facultades, tipos de documento y catálogos maestros.",
                        niveles("NO", "NO", "NO", "NO", "SI"))));
    }

    private CapacidadDefinicion capacidad(String codigo, String nombre, String descripcion,
                                          Map<String, String> niveles) {
        return new CapacidadDefinicion(codigo, nombre, descripcion, niveles);
    }

    private Map<String, String> niveles(String solicitante, String tecnico, String supervisor,
                                        String adminAcotado, String adminGlobal) {
        Map<String, String> mapa = new LinkedHashMap<>();
        mapa.put("SOLICITANTE", solicitante);
        mapa.put("TECNICO", tecnico);
        mapa.put("SUPERVISOR", supervisor);
        mapa.put("ADMINISTRADOR_ACOTADO", adminAcotado);
        mapa.put("ADMINISTRADOR_GLOBAL", adminGlobal);
        return mapa;
    }
}
