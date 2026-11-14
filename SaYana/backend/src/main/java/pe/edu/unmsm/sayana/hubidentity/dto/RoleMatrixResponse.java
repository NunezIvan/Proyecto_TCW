package pe.edu.unmsm.sayana.hubidentity.dto;

import java.util.List;
import java.util.Map;

public record RoleMatrixResponse(
        List<RolDefinicion> roles,
        List<CapacidadDefinicion> capacidades) {

    public record RolDefinicion(String codigo, String nombre, String alcance, String descripcion) {
    }

    public record CapacidadDefinicion(String codigo, String nombre, String descripcion,
                                      Map<String, String> niveles) {
    }
}
