package appli.sos.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("SOS Cameroun Backend API")
                        .version("1.0")
                        .description("Documentation de l'API pour l'application SOS Cameroun")
                        .contact(new Contact()
                                .name("Equipe SOS")
                                .email("contact@sos-cameroun.com")));
    }
}
