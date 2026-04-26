package appli.sos.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MediaRequestDTO {
    private String url;
    private String type; // e.g. 'IMAGE', 'VIDEO', 'AUDIO'
}
