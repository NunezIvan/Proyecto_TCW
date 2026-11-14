package pe.edu.unmsm.sayana.hubidentity.web;

import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import pe.edu.unmsm.sayana.hubidentity.dto.DashboardAnalyticsResponse;
import pe.edu.unmsm.sayana.hubidentity.dto.DashboardSummaryResponse;
import pe.edu.unmsm.sayana.hubidentity.service.DashboardAnalyticsService;
import pe.edu.unmsm.sayana.hubidentity.service.DashboardService;

@RestController
@RequestMapping("/api/hub/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;
    private final DashboardAnalyticsService analyticsService;

    @GetMapping("/summary")
    @PreAuthorize("@permisos.puedeDashboard(authentication)")
    public DashboardSummaryResponse resumen(
            @RequestParam(required = false) LocalDate desde,
            @RequestParam(required = false) LocalDate hasta,
            @RequestParam(required = false) String facultad,
            Authentication authentication) {
        LocalDate fin = hasta == null ? LocalDate.now() : hasta;
        LocalDate inicio = desde == null ? fin.minusDays(30) : desde;
        return dashboardService.resumen((Long) authentication.getPrincipal(), inicio, fin, facultad);
    }

    @GetMapping("/analytics")
    @PreAuthorize("@permisos.puedeDashboard(authentication)")
    public DashboardAnalyticsResponse analytics(
            @RequestParam(required = false) LocalDate desde,
            @RequestParam(required = false) LocalDate hasta,
            @RequestParam(required = false) String facultad,
            Authentication authentication) {
        LocalDate fin = hasta == null ? LocalDate.now() : hasta;
        LocalDate inicio = desde == null ? fin.minusDays(30) : desde;
        return analyticsService.resumen((Long) authentication.getPrincipal(), inicio, fin, facultad);
    }
}
