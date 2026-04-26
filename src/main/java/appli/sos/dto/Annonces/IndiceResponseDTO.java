package appli.sos.dto.Annonces;

import appli.sos.model.Indice;
import appli.sos.model.IndiceStatut;
import appli.sos.model.Media;
import lombok.Builder;
import lombok.Data;
import org.locationtech.jts.geom.Point;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Data
@Builder
public class IndiceResponseDTO {
    private UUID id;
    private String texte;
    private String photoPreuve;
    private Point localisation;
    private IndiceStatut statut;
    private OffsetDateTime createdAt;
    private List<String> mediaUrls;
    private List<String> quartierNames;

    public static IndiceResponseDTO fromEntity(Indice entity, List<String> quartierNames) {
        return IndiceResponseDTO.builder()
                .id(entity.getId())
                .texte(entity.getTexte())
                .photoPreuve(entity.getPhotoPreuve())
                .localisation(entity.getLocalisation())
                .statut(entity.getStatut())
                .createdAt(entity.getCreatedAt())
                .mediaUrls(entity.getMedias() == null ? List.of() : 
                        entity.getMedias().stream().map(Media::getUrl).collect(Collectors.toList()))
                .quartierNames(quartierNames)
                .build();
    }
}
