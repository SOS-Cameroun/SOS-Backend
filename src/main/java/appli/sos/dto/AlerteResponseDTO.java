package appli.sos.dto;

import appli.sos.model.Alerte;
import lombok.Builder;
import lombok.Data;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Data
@Builder
public class AlerteResponseDTO {
    private UUID id;
    private String type;
    private String description;
    private String statut;
    private OffsetDateTime createdAt;
    private List<MediaRequestDTO> medias;
    private List<String> quartiers;

    public static AlerteResponseDTO fromEntity(Alerte alerte, List<String> quartiers) {
        return AlerteResponseDTO.builder()
                .id(alerte.getId())
                .type(alerte.getType())
                .description(alerte.getDescription())
                .statut(alerte.getStatut())
                .createdAt(alerte.getCreatedAt())
                .quartiers(quartiers)
                .medias(alerte.getMedias() == null ? null : alerte.getMedias().stream()
                        .map(m -> new MediaRequestDTO(m.getUrl(), m.getType()))
                        .collect(Collectors.toList()))
                .build();
    }
}
