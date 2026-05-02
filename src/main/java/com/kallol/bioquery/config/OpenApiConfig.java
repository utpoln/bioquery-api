package com.kallol.bioquery.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI bioQueryOpenAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("BioQuery API")
                .description("REST API for querying protein-disease associations derived from " +
                             "UniProt, DisGeNET, OMIM, and MalaCards. Built as part of the " +
                             "VisFlow 2.0 biomedical workflow infrastructure.")
                .version("1.0.0")
                .contact(new Contact()
                    .name("Kallol Naha")
                    .url("https://kallolnaha.me")
                    .email("naha7197@vandals.uidaho.edu"))
                .license(new License().name("MIT")));
    }
}
