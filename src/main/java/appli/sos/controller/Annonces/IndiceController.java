package appli.sos.controller.Annonces;

import appli.sos.dto.Annonces.IndiceRequestDTO;
import appli.sos.dto.Annonces.IndiceResponseDTO;
import appli.sos.model.IndiceStatut;
import appli.sos.model.Quartier;
import appli.sos.repository.QuartierRepository;
import appli.sos.service.Annonces.IndiceService;
import appli.sos.utils.GeoUtils;
import lombok.RequiredArgsConstructor;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.web.bind.annotation.*;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.UUID;

/**
 * Controlleur pour la gestion des indices (WebFlux).
 *
 * Workflow :
 *   POST  /api/indices                   → Créer un indice (JSON pur, sans médias)
 *   POST  /api/indices/{id}/medias       → Ajouter des médias (optionnel)
 *   PATCH /api/indices/admin/{id}/statut → Modérer un indice
 *   GET   /api/indices/admin/en-attente  → Lister les indices en attente
 */
@RestController
@RequestMapping("/api/indices")
@RequiredArgsConstructor
@Tag(name = "Indices", description = "Gestion des indices partagés par les citoyens")
public class IndiceController {

    private final IndiceService indiceService;
    private final QuartierRepository quartierRepository;

    /**
     * Liste tous les indices avec filtrage optionnel par annonce.
     * Quelque soit l'état (PENDING, APPROVED, REJECTED).
     */
    @GetMapping
    @Operation(
        summary = "Lister les indices (tous)", 
        description = "Récupère tous les indices partagés. Peut être filtré par annonceId."
    )
    public Flux<IndiceResponseDTO> getAllIndices(
            @Parameter(description = "ID de l'annonce pour filtrer") 
            @RequestParam(required = false) UUID annonceId) {
        return indiceService.getAllIndices(annonceId);
    }

    /**
     * UC31 — Étape 1 : Partage d'un indice (JSON pur, sans médias).
     */
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(
        summary = "Partager un indice (Etape 1)",
        description = "Crée un indice à partir d'un objet JSON. La localisation peut être définie par coordonnées GPS ou par nom de quartier.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Indice créé avec succès"),
            @ApiResponse(responseCode = "400", description = "Données invalides ou quartier non trouvé")
        }
    )
    public Mono<ResponseEntity<IndiceResponseDTO>> partagerIndice(
            @RequestBody IndiceRequestDTO request) {

        return indiceService.partagerIndice(request)
                .map(indice -> {
                    List<Quartier> quartiers = quartierRepository.findAll();
                    List<String> quartierNames = GeoUtils.findIntersectingQuartiers(indice.getLocalisation(), quartiers);
                    return ResponseEntity.ok(IndiceResponseDTO.fromEntity(indice, quartierNames));
                });
    }

    /**
     * UC31 — Étape 2 : Ajout de médias à un indice existant (optionnel).
     * Les fichiers absents ou vides sont ignorés silencieusement.
     */
    @PostMapping(value = "/{id}/medias", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(
        summary = "Ajouter des médias à un indice (Etape 2)",
        description = "Téléverse des fichiers multimédias pour un indice existant. Cette étape est optionnelle pour les indices.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Médias ajoutés avec succès"),
            @ApiResponse(responseCode = "404", description = "Indice non trouvé")
        }
    )
    public Mono<ResponseEntity<IndiceResponseDTO>> ajouterMedias(
            @Parameter(description = "ID de l'indice") @PathVariable UUID id,
            @RequestPart(value = "files", required = false) Flux<FilePart> files) {

        Flux<FilePart> safeFiles = files == null ? Flux.empty() : files;

        return indiceService.ajouterMediasIndice(id, safeFiles)
                .map(indice -> {
                    List<Quartier> quartiers = quartierRepository.findAll();
                    List<String> quartierNames = GeoUtils.findIntersectingQuartiers(indice.getLocalisation(), quartiers);
                    return ResponseEntity.ok(IndiceResponseDTO.fromEntity(indice, quartierNames));
                });
    }

    /**
     * UC71 : Modération d'un indice (Admin).
     */
    @PatchMapping("/admin/{id}/statut")
    @Operation(summary = "Modérer un indice", description = "Permet à un administrateur de valider ou refuser un indice.")
    public Mono<ResponseEntity<IndiceResponseDTO>> modererIndice(
            @Parameter(description = "ID de l'indice") @PathVariable UUID id,
            @Parameter(description = "Nouveau statut de l'indice") @RequestParam IndiceStatut statut) {

        return indiceService.modererIndice(id, statut)
                .map(indice -> {
                    List<Quartier> quartiers = quartierRepository.findAll();
                    List<String> quartierNames = GeoUtils.findIntersectingQuartiers(indice.getLocalisation(), quartiers);
                    return ResponseEntity.ok(IndiceResponseDTO.fromEntity(indice, quartierNames));
                });
    }


    /**
     * Alias pour lister les indices par annonce.
     */
    @GetMapping("/annonce/{annonceId}")
    @Operation(summary = "Lister les indices par annonce", description = "Récupère tous les indices (témoignages) liés directement à une annonce spécifique.")
    public Flux<IndiceResponseDTO> getByAnnonce(@PathVariable UUID annonceId) {
        return indiceService.getAllIndices(annonceId);
    }
}
