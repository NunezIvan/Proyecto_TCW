package pe.edu.unmsm.sayana.shared.resenas.dto;

import java.util.List;

public record ResenaResumenResponse(double promedio, long total, ResenaResponse miResena, List<ResenaResponse> resenas) {}
