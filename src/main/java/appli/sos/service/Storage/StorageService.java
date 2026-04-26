package appli.sos.service.Storage;

import org.springframework.http.codec.multipart.FilePart;
import reactor.core.publisher.Mono;

/**
 * Interface pour le service de stockage de fichiers.
 */
public interface StorageService {
    /**
     * Télécharge un fichier vers le stockage cloud.
     * @param filePart Le fichier à télécharger.
     * @return L'URL du fichier téléchargé.
     */
    Mono<String> uploadFile(FilePart filePart);
}
