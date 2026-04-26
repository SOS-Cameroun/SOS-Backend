package appli.sos.dto.Annonces;

import appli.sos.model.Annonce;
import appli.sos.model.Media;
import lombok.Builder;
import lombok.Data;
import org.locationtech.jts.geom.Polygon;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Data
@Builder
public class AnnonceResponseDTO {
    private UUID id;
    private String titre;
    private String contenu;
    private Polygon zone;
    private OffsetDateTime createdAt;
    private List<String> mediaUrls;
    private List<String> quartierNames;

    public static AnnonceResponseDTO fromEntity(Annonce entity, List<String> quartierNames) {
        return AnnonceResponseDTO.builder()
                .id(entity.getId())
                .titre(entity.getTitre())
                .contenu(entity.getContenu())
                .zone(entity.getZone())
                .createdAt(entity.getCreatedAt())
                .mediaUrls(entity.getMedias() == null ? List.of() : 
                        entity.getMedias().stream().map(Media::getUrl).collect(Collectors.toList()))
                .quartierNames(quartierNames)
                .build();
    }
}
