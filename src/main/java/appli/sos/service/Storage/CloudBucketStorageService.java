package appli.sos.service.Storage;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.codec.multipart.FilePart;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.UUID;

/**
 * Implémentation du stockage via Supabase Storage.
 */
@Service
@Slf4j
public class CloudBucketStorageService implements StorageService {

    private final WebClient webClient;
    private final String supabaseUrl;
    private final String supabaseKey;
    private final String bucketName;

    public CloudBucketStorageService(
            WebClient.Builder webClientBuilder,
            @Value("${supabase.url}") String supabaseUrl,
            @Value("${supabase.key}") String supabaseKey,
            @Value("${supabase.bucket:sos-media}") String bucketName) {
        this.supabaseUrl = supabaseUrl;
        this.supabaseKey = supabaseKey;
        this.bucketName = bucketName;
        this.webClient = webClientBuilder.baseUrl(supabaseUrl).build();
    }

    @Override
    public Mono<String> uploadFile(FilePart filePart) {
        String filename = UUID.randomUUID() + "_" + filePart.filename();
        String uploadPath = "/storage/v1/object/" + bucketName + "/" + filename;
        String publicUrl = supabaseUrl + "/storage/v1/object/public/" + bucketName + "/" + filename;

        return webClient.post()
                .uri(uploadPath)
                .header("Authorization", "Bearer " + supabaseKey)
                .header("apikey", supabaseKey)
                .contentType(filePart.headers().getContentType() != null ? 
                             filePart.headers().getContentType() : MediaType.APPLICATION_OCTET_STREAM)
                .body(filePart.content(), org.springframework.core.io.buffer.DataBuffer.class)
                .retrieve()
                .bodyToMono(String.class)
                .doOnSuccess(res -> log.info("Fichier {} uploadé avec succès sur Supabase", filename))
                .thenReturn(publicUrl);
    }
}
