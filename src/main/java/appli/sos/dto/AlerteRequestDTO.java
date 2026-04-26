package appli.sos.dto;

import lombok.Data;
import java.util.UUID;

/**
 * DTO pour le signalement d'une alerte.
 */
@Data
public class AlerteRequestDTO {
    private String type;
    private String description;
    private Double latitude;
    private Double longitude;
    private UUID citoyenId;
}
