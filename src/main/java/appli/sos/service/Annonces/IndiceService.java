package appli.sos.service.Annonces;

import appli.sos.model.Annonce;
import appli.sos.model.Indice;
import appli.sos.model.IndiceStatut;
import appli.sos.dto.Annonces.IndiceRequestDTO;
import appli.sos.dto.Annonces.IndiceResponseDTO;
import appli.sos.model.Citoyen;
import appli.sos.model.Media;
import appli.sos.model.Quartier;
import appli.sos.repository.IndiceRepository;
import appli.sos.repository.AnnonceRepository;
import appli.sos.repository.CitoyenRepository;
import appli.sos.repository.MediaRepository;
import appli.sos.repository.QuartierRepository;
import appli.sos.service.Storage.StorageService;
import appli.sos.utils.GeoUtils;
import lombok.RequiredArgsConstructor;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.PrecisionModel;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;
import java.util.UUID;

/**
 * Service pour la gestion des indices.
 */
@Service
@RequiredArgsConstructor
public class IndiceService {

    private final IndiceRepository indiceRepository;
    private final AnnonceRepository annonceRepository;
    private final CitoyenRepository citoyenRepository;
    private final MediaRepository mediaRepository;
    private final QuartierRepository quartierRepository;
    private final StorageService storageService;
    private final GeometryFactory geometryFactory = new GeometryFactory(new PrecisionModel(), 4326);

    /**
     * UC31 — Étape 1 : Crée un indice.
     * Résout la localisation soit via GPS, soit via le nom du quartier (centroid).
     */
    @Transactional
    public Mono<Indice> partagerIndice(IndiceRequestDTO request) {
        return Mono.fromCallable(() -> {
            Citoyen citoyen = citoyenRepository.findById(request.getCitoyenId())
                    .orElseThrow(() -> new RuntimeException("Citoyen non trouve"));

            Indice.IndiceBuilder builder = Indice.builder()
                    .texte(request.getTexte())
                    .statut(IndiceStatut.PENDING)
                    .citoyen(citoyen);

            if (request.getAnnonceId() != null) {
                Annonce annonce = annonceRepository.findById(request.getAnnonceId())
                        .orElseThrow(() -> new RuntimeException("Annonce non trouvee"));
                builder.annonce(annonce);
            }

            Point localisation;
            if (request.getLatitude() != null && request.getLongitude() != null) {
                localisation = geometryFactory.createPoint(new Coordinate(request.getLongitude(), request.getLatitude()));
            } else if (request.getQuartierNom() != null) {
                Quartier q = quartierRepository.findByNom(request.getQuartierNom())
                        .orElseThrow(() -> new RuntimeException("Quartier non trouvé : " + request.getQuartierNom()));
                
                if (q.getZone() == null) {
                    throw new RuntimeException("Le quartier sélectionné n'a pas de zone définie.");
                }
                localisation = q.getZone().getCentroid();
            } else {
                throw new RuntimeException("Veuillez fournir des coordonnées GPS ou un nom de quartier.");
            }

            builder.localisation(localisation);
            Indice indice = builder.build();

            return indiceRepository.save(indice);
        }).subscribeOn(Schedulers.boundedElastic());
    }

    /**
     * Upload des médias pour un indice existant.
     */
    @Transactional
    public Mono<Indice> ajouterMediasIndice(UUID indiceId, Flux<FilePart> files) {
        return Mono.fromCallable(() ->
                indiceRepository.findById(indiceId)
                        .orElseThrow(() -> new RuntimeException("Indice non trouvé"))
        ).subscribeOn(Schedulers.boundedElastic())
        .flatMap(indice ->
                files.filter(f -> f.filename() != null && !f.filename().isEmpty())
                        .flatMap(file -> storageService.uploadFile(file)
                                .map(url -> Media.builder()
                                        .url(url)
                                        .type(detectType(file.filename()))
                                        .indice(indice)
                                        .build()))
                        .collectList()
                        .flatMap(medias -> Mono.fromCallable(() -> {
                            if (!medias.isEmpty()) {
                                mediaRepository.saveAll(medias);
                                indice.setMedias(medias);
                            }
                            return indice;
                        }).subscribeOn(Schedulers.boundedElastic()))
        );
    }

    @Transactional
    public Mono<Indice> modererIndice(UUID id, IndiceStatut nouveauStatut) {
        return Mono.fromCallable(() -> {
            Indice indice = indiceRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Indice non trouve"));
            indice.setStatut(nouveauStatut);
            return indiceRepository.save(indice);
        }).subscribeOn(Schedulers.boundedElastic());
    }

    /**
     * Récupère tous les indices, avec filtre optionnel par annonce.
     * Quelque soit le statut (PENDING, APPROVED, REJECTED).
     */
    public Flux<IndiceResponseDTO> getAllIndices(UUID annonceId) {
        return Flux.defer(() -> {
            List<Indice> indices;
            if (annonceId != null) {
                indices = indiceRepository.findByAnnonceId(annonceId);
            } else {
                indices = indiceRepository.findAll();
            }
            List<Quartier> quartiers = quartierRepository.findAll();
            return Flux.fromIterable(indices)
                    .map(i -> {
                        List<String> names = GeoUtils.findIntersectingQuartiers(i.getLocalisation(), quartiers);
                        return IndiceResponseDTO.fromEntity(i, names);
                    });
        }).subscribeOn(Schedulers.boundedElastic());
    }

    /**
     * Récupère tous les indices liés à une annonce donnée.
     */

    public Flux<IndiceResponseDTO> getIndicesEnAttente() {
        return Flux.defer(() -> {
            List<Indice> indices = indiceRepository.findByStatut(IndiceStatut.PENDING);
            List<Quartier> quartiers = quartierRepository.findAll();

            return Flux.fromIterable(indices)
                    .map(i -> {
                        List<String> names = GeoUtils.findIntersectingQuartiers(i.getLocalisation(), quartiers);
                        return IndiceResponseDTO.fromEntity(i, names);
                    });
        }).subscribeOn(Schedulers.boundedElastic());
    }

    private String detectType(String filename) {
        String ext = filename.toLowerCase();
        if (ext.endsWith(".jpg") || ext.endsWith(".jpeg") || ext.endsWith(".png")) return "IMAGE";
        if (ext.endsWith(".mp4") || ext.endsWith(".mov")) return "VIDEO";
        if (ext.endsWith(".mp3") || ext.endsWith(".wav")) return "AUDIO";
        return "OTHER";
    }
}
