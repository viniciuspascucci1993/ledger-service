package com.viniciuspascucci.ledger.config;

import io.swagger.v3.core.converter.AnnotatedType;
import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.ProblemDetail;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI ledgerOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Ledger Service API")
                .version("v1")
                .description("""
                        Razão contábil com partidas dobradas. Todo lançamento precisa \
                        estar equilibrado (débitos = créditos). Operações de escrita \
                        exigem o header Idempotency-Key."""));
    }

    @Bean
    OpenApiCustomizer errosComboProblemDetail() {
        Schema<?> problemDetail = ModelConverters.getInstance()
                .resolveAsResolvedSchema(new AnnotatedType(ProblemDetail.class)).schema;

        return openApi -> openApi.getPaths().values().forEach(path ->
                path.readOperations().forEach(operation ->
                        operation.getResponses().forEach((codigo, resposta) -> {
                            if (codigo.startsWith("4")) {
                                resposta.setContent(new Content().addMediaType(
                                        "application/problem+json",
                                        new MediaType().schema(problemDetail)
                                ));
                            }
                        })));
    }
}
