package appli.sos.controller.Annonces;

import appli.sos.dto.Annonces.AnnonceRequestDTO;
import appli.sos.dto.Annonces.AnnonceResponseDTO;
import appli.sos.dto.Annonces.IndiceResponseDTO;
import appli.sos.model.Quartier;
import appli.sos.repository.QuartierRepository;
import appli.sos.service.Annonces.AnnonceService;
import appli.sos.service.Annonces.IndiceService;
import appli.sos.utils.GeoUtils;
import lombok.RequiredArgsConstructor;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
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
 * Controlleur pour la gestion des annonces (WebFlux).
 *
 * Workflow :
 *   POST /api/annonces/admin                → Créer annonce (brouillon, publiee=false)
 *   POST /api/annonces/admin/{id}/medias    → Uploader médias (≥1 obligatoire, publie l'annonce)
 *   GET  /api/annonces                      → Lire les annonces publiées
 *   DELETE /api/annonces/admin/{id}         → Retirer une annonce
 */
@RestController
@RequestMapping("/api/annonces")
@RequiredArgsConstructor
@Tag(name = "Annonces", description = "Gestion des annonces d'autorité par l'administration")
public class AnnonceController {

    private final AnnonceService annonceService;
    private final IndiceService indiceService;
    private final QuartierRepository quartierRepository;

    /**
     * UC30 : Lecture des annonces publiées.
     */
    @GetMapping
    @Operation(summary = "Lister les annonces", description = "Récupère uniquement les annonces publiées (celles ayant déjà des médias).")
    public Flux<AnnonceResponseDTO> getAnnonces() {
        return annonceService.getToutesAnnonces();
    }

    /**
     * UC70 — Étape 1 : Création de l'annonce (brouillon).
     * Envoyer un JSON pur, sans fichiers.
     */
    @PostMapping(value = "/admin", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(
        summary = "Créer une annonce (Etape 1)",
        description = "Crée une annonce en mode brouillon. Elle ne sera visible qu'après l'ajout obligatoire de médias via l'étape 2.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Annonce créée en brouillon"),
            @ApiResponse(responseCode = "400", description = "Données invalides")
        }
    )
    public Mono<ResponseEntity<AnnonceResponseDTO>> publierAnnonce(
            @RequestBody AnnonceRequestDTO request) {

        return annonceService.publierAnnonce(request)
                .map(annonce -> {
                    List<Quartier> quartiers = quartierRepository.findAll();
                    List<String> quartierNames = GeoUtils.findIntersectingQuartiers(annonce.getZone(), quartiers);
                    return ResponseEntity.ok(AnnonceResponseDTO.fromEntity(annonce, quartierNames));
                });
    }

    /**
     * UC70 — Étape 2 : Upload des médias (obligatoire) et publication de l'annonce.
     * Au moins un fichier est requis, sinon 400 Bad Request.
     */
    @PostMapping(value = "/admin/{id}/medias", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(
        summary = "Ajouter des médias et publier (Etape 2)",
        description = "Téléverse les médias pour une annonce et la rend visible au public. Au moins un fichier est requis.",
        responses = {
            @ApiResponse(responseCode = "200", description = "Annonce publiée avec succès"),
            @ApiResponse(responseCode = "400", description = "Aucun fichier n'a été fourni"),
            @ApiResponse(responseCode = "404", description = "Annonce non trouvée")
        }
    )
    public Mono<ResponseEntity<AnnonceResponseDTO>> ajouterMedias(
            @Parameter(description = "ID de l'annonce") @PathVariable UUID id,
            @RequestPart("files") Flux<FilePart> files) {

        return annonceService.ajouterMediasAnnonce(id, files)
                .map(annonce -> {
                    List<Quartier> quartiers = quartierRepository.findAll();
                    List<String> quartierNames = GeoUtils.findIntersectingQuartiers(annonce.getZone(), quartiers);
                    return ResponseEntity.ok(AnnonceResponseDTO.fromEntity(annonce, quartierNames));
                })
                .onErrorResume(IllegalArgumentException.class, e ->
                        Mono.just(ResponseEntity.badRequest().<AnnonceResponseDTO>build()));
    }

    /**
     * UC72 : Retrait d'une annonce.
     */
    @DeleteMapping("/admin/{id}")
    @Operation(summary = "Retirer une annonce", description = "Supprime définitivement une annonce de la base de données.")
    public Mono<ResponseEntity<Void>> retirerAnnonce(
            @Parameter(description = "ID de l'annonce") @PathVariable UUID id) {
        return annonceService.retirerAnnonce(id)
                .then(Mono.just(ResponseEntity.noContent().<Void>build()));
    }

    /**
     * Liste les indices liés à une annonce.
     */
    @GetMapping("/{id}/indices")
    @Operation(summary = "Lister les indices d'une annonce", description = "Récupère tous les indices (témoignages) liés directement à cette annonce.")
    public Flux<IndiceResponseDTO> getIndicesByAnnonce(@PathVariable UUID id) {
        return indiceService.getAllIndices(id);
    }
}
