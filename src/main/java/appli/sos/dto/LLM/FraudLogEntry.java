package appli.sos.dto.LLM;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "Entrée détaillée dans le journal de détection de fraude")
public class FraudLogEntry implements Serializable {
    @Schema(description = "Identifiant unique du log")
    private String id;
    
    @Schema(description = "Horodatage de la détection")
    private String timestamp;
    
    @Schema(description = "Texte de l'alerte associée")
    private String alert_text;
    
    @Schema(description = "Empreinte numérique (hash) de l'image")
    private String image_hash;
    
    @Schema(description = "Chemin d'accès au fichier image")
    private String image_path;
    
    @Schema(description = "Description générée de l'image")
    private String description_image;
    
    @Schema(description = "Score de fiabilité calculé (0-100)")
    private Integer score_fiabilite;
    
    @Schema(description = "Étiquette de classification", example = "FRAUDE")
    private String label;
    
    @Schema(description = "Raison motivant la classification")
    private String raison;
    
    @Schema(description = "Lieu déclaré par l'utilisateur")
    private String lieu_declare;
    
    @Schema(description = "Lieu détecté via analyse (métadonnées ou visuel)")
    private String lieu_detecte;
    
    @Schema(description = "Adresse IP source de l'alerte")
    private String ip_source;
    
    @Schema(description = "Indique si l'incident de fraude a été résolu")
    private boolean resolved;
}
