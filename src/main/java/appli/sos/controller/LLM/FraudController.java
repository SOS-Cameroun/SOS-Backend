package appli.sos.controller.LLM;

import appli.sos.dto.LLM.FraudLogEntry;
import appli.sos.service.LLM.LLMService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/fraud")
@RequiredArgsConstructor
@Tag(name = "Fraud Controller", description = "Endpoints pour le suivi et l'analyse des fraudes")
public class FraudController {

    private final LLMService llmService;

    @Operation(summary = "Lister les logs de fraude", description = "Récupère une liste paginée de logs de fraude, avec filtre optionnel par étiquette")
    @ApiResponse(responseCode = "200", description = "Liste récupérée avec succès")
    @GetMapping("/logs")
    public ResponseEntity<FraudLogEntry[]> getLogs(
            @Parameter(description = "Filtre optionnel par étiquette (ex: FRAUD, SUSPICIOUS)")
            @RequestParam(required = false) String label,
            @Parameter(description = "Nombre maximum de résultats à retourner")
            @RequestParam(defaultValue = "50") Integer limit,
            @Parameter(description = "Nombre de résultats à sauter pour la pagination")
            @RequestParam(defaultValue = "0") Integer offset) {
        return ResponseEntity.ok(llmService.getFraudLogs(label, limit, offset));
    }

    @Operation(summary = "Détail d'un log de fraude", description = "Récupère les informations détaillées d'un log spécifique par son identifiant")
    @ApiResponse(responseCode = "200", description = "Log trouvé")
    @GetMapping("/logs/{id}")
    public ResponseEntity<FraudLogEntry> getLog(
            @Parameter(description = "Identifiant unique du log de fraude", required = true)
            @PathVariable String id) {
        return ResponseEntity.ok(llmService.getFraudLog(id));
    }

    @Operation(summary = "Résoudre un log de fraude", description = "Marque un log de fraude comme étant traité ou résolu")
    @ApiResponse(responseCode = "200", description = "Log résolu avec succès")
    @PatchMapping("/logs/{id}/resolve")
    public ResponseEntity<Void> resolveLog(
            @Parameter(description = "Identifiant unique du log de fraude à résoudre", required = true)
            @PathVariable String id) {
        llmService.resolveFraudLog(id);
        return ResponseEntity.ok().build();
    }

    @Operation(summary = "Statistiques de fraude", description = "Récupère des statistiques globales sur les incidents de fraude détectés")
    @ApiResponse(responseCode = "200", description = "Statistiques récupérées avec succès")
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        return ResponseEntity.ok(llmService.getFraudStats());
    }
}
