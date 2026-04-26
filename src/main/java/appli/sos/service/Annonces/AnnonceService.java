package appli.sos.service.Annonces;

import appli.sos.dto.Annonces.AnnonceRequestDTO;
import appli.sos.dto.Annonces.AnnonceResponseDTO;
import appli.sos.model.Annonce;
import appli.sos.model.Autorite;
import appli.sos.model.Media;
import appli.sos.model.Quartier;
import appli.sos.repository.AnnonceRepository;
import appli.sos.repository.AutoriteRepository;
import appli.sos.repository.MediaRepository;
import appli.sos.repository.QuartierRepository;
import appli.sos.service.Storage.StorageService;
import appli.sos.utils.GeoUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryCollection;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service pour la gestion des annonces publiques.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AnnonceService {

    private final AnnonceRepository annonceRepository;
    private final AutoriteRepository autoriteRepository;
    private final MediaRepository mediaRepository;
    private final QuartierRepository quartierRepository;
    private final StorageService storageService;
    private final GeometryFactory geometryFactory = new GeometryFactory(new PrecisionModel(), 4326);

    /**
     * UC70 — Étape 1 : Crée une annonce (brouillon).
     * La zone est calculée à partir de l'union des quartiers fournis.
     */
    @Transactional
    public Mono<Annonce> publierAnnonce(AnnonceRequestDTO request) {
        return Mono.fromCallable(() -> {
            Autorite autorite = autoriteRepository.findById(request.getAutoriteId())
                    .orElseThrow(() -> new RuntimeException("Autorite non trouvee"));

            List<Quartier> selectedQuartiers = quartierRepository.findByNomIn(request.getQuartierNoms());
            if (selectedQuartiers.isEmpty()) {
                throw new RuntimeException("Aucun quartier valide n'a été trouvé : " + request.getQuartierNoms());
            }

            // Calcul de l'union des zones des quartiers
            List<Geometry> geometries = selectedQuartiers.stream()
                    .map(Quartier::getZone)
                    .filter(g -> g != null)
                    .collect(Collectors.toList());

            if (geometries.isEmpty()) {
                throw new RuntimeException("Les quartiers sélectionnés n'ont pas de zone géométrique définie.");
            }

            Geometry combinedZone;
            if (geometries.size() == 1) {
                combinedZone = geometries.get(0);
            } else {
                GeometryCollection collection = geometryFactory.createGeometryCollection(geometries.toArray(new Geometry[0]));
                combinedZone = collection.union();
            }

            // S'assurer que le résultat est un Polygone ou MultiPolygone (PostGIS column type compatibility)
            if (!(combinedZone instanceof org.locationtech.jts.geom.Polygon) && !(combinedZone instanceof org.locationtech.jts.geom.MultiPolygon)) {
                 // Fallback simple : enveloppe convexe si l'union est complexe
                 combinedZone = combinedZone.convexHull();
            }

            Annonce annonce = Annonce.builder()
                    .titre(request.getTitre())
                    .contenu(request.getContenu())
                    .zone((org.locationtech.jts.geom.Polygon) (combinedZone instanceof org.locationtech.jts.geom.Polygon ? combinedZone : combinedZone.getEnvelope())) 
                    // Note: If result is MultiPolygon, JTS convexHull/envelope might return Polygon.
                    .autorite(autorite)
                    .publiee(false)
                    .build();
            
            // Correction simplification : On force le type Polygon pour la BD JPA si nécessaire
            if (combinedZone instanceof org.locationtech.jts.geom.Polygon) {
                annonce.setZone((org.locationtech.jts.geom.Polygon) combinedZone);
            } else {
                annonce.setZone((org.locationtech.jts.geom.Polygon) combinedZone.convexHull());
            }

            return annonceRepository.save(annonce);
        }).subscribeOn(Schedulers.boundedElastic());
    }

    /**
     * Upload les médias d'une annonce et la publie (publiee = true).
     */
    @Transactional
    public Mono<Annonce> ajouterMediasAnnonce(UUID annonceId, Flux<FilePart> files) {
        return files.filter(f -> f.filename() != null && !f.filename().isEmpty())
                .collectList()
                .flatMap(fileList -> {
                    if (fileList.isEmpty()) {
                        return Mono.error(new IllegalArgumentException(
                                "Au moins un média est obligatoire pour publier une annonce"));
                    }

                    return Mono.fromCallable(() ->
                            annonceRepository.findById(annonceId)
                                    .orElseThrow(() -> new RuntimeException("Annonce non trouvée"))
                    ).subscribeOn(Schedulers.boundedElastic())
                    .flatMap(annonce ->
                            Flux.fromIterable(fileList)
                                    .flatMap(file -> storageService.uploadFile(file)
                                            .map(url -> Media.builder()
                                                    .url(url)
                                                    .type(detectType(file.filename()))
                                                    .annonce(annonce)
                                                    .build()))
                                    .collectList()
                                    .flatMap(medias -> Mono.fromCallable(() -> {
                                        mediaRepository.saveAll(medias);
                                        annonce.setMedias(medias);
                                        annonce.setPubliee(true);

                                        List<UUID> citizenIds = annonceRepository.findCitizenIdsInZone(annonce.getZone());
                                        log.info("Annonce publiée. {} citoyens à notifier dans la zone.", citizenIds.size());

                                        return annonceRepository.save(annonce);
                                    }).subscribeOn(Schedulers.boundedElastic()))
                    );
                });
    }

    public Flux<AnnonceResponseDTO> getToutesAnnonces() {
        return Flux.defer(() -> {
            List<Annonce> annonces = annonceRepository.findByPublieeTrue();
            List<Quartier> quartiers = quartierRepository.findAll();

            return Flux.fromIterable(annonces)
                    .map(a -> {
                        List<String> names = GeoUtils.findIntersectingQuartiers(a.getZone(), quartiers);
                        return AnnonceResponseDTO.fromEntity(a, names);
                    });
        }).subscribeOn(Schedulers.boundedElastic());
    }

    @Transactional
    public Mono<Void> retirerAnnonce(UUID id) {
        return Mono.fromRunnable(() -> annonceRepository.deleteById(id))
                .subscribeOn(Schedulers.boundedElastic())
                .then();
    }

    private String detectType(String filename) {
        String ext = filename.toLowerCase();
        if (ext.endsWith(".jpg") || ext.endsWith(".jpeg") || ext.endsWith(".png")) return "IMAGE";
        if (ext.endsWith(".mp4") || ext.endsWith(".mov")) return "VIDEO";
        if (ext.endsWith(".mp3") || ext.endsWith(".wav")) return "AUDIO";
        return "OTHER";
    }
}
