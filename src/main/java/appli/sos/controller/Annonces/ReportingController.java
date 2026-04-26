package appli.sos.controller.Annonces;

import appli.sos.dto.Annonces.StatistiqueDTO;
import appli.sos.service.Annonces.ReportingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import reactor.core.publisher.Mono;

/**
 * Controlleur pour les statistiques et les rapports (WebFlux).
 */
@RestController
@RequestMapping("/api/admin/reporting")
@RequiredArgsConstructor
public class ReportingController {

    private final ReportingService reportingService;

    /**
     * UC80 : Agregation de requetes statistiques.
     */
    @GetMapping("/stats")
    public Mono<StatistiqueDTO> getStats() {
        return reportingService.getStatistiques();
    }

    /**
     * UC81 : Generateur PDF formel de rapport.
     */
    @GetMapping("/export/pdf")
    public Mono<ResponseEntity<byte[]>> exportPdf() {
        return reportingService.genererRapportAlertesPDF()
                .map(pdfContent -> ResponseEntity.ok()
                        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=rapport_alertes.pdf")
                        .contentType(MediaType.APPLICATION_PDF)
                        .body(pdfContent));
    }
}
