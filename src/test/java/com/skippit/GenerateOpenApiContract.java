package com.skippit;

import com.braintreegateway.Result;
import com.skippit.common.ValidationsDto;
import com.skippit.product.ProductTeaserResponse;
import com.skippit.product.ProductType;
import com.skippit.security.model.AuthUser;
import com.skippit.security.model.AuthenticationError;
import com.skippit.security.model.AuthenticationResponse;
import com.skippit.security.model.jwt.JWTToken;
import com.skippit.security.utils.CurrentUser;
import com.skippit.skipper.SkipperTeaserResponse;
import com.skippit.storage.DocDto;
import com.skippit.storage.FileDto;
import com.skippit.storage.IFileDto;
import com.skippit.storage.ImageDto;
import com.skippit.yacht.YachtTeaserResponse;
import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.core.jackson.ModelResolver;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.ObjectSchema;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.media.StringSchema;
import org.junit.jupiter.api.Test;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springdoc.core.utils.SpringDocUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "springdoc.writer-with-order-by-keys=true",
        "springdoc.writer-with-default-pretty-printer=true",
        "springdoc.default-produces-media-type=application/json",
        "springdoc.default-flat-param-object=true",
})
@AutoConfigureMockMvc(addFilters = false)
class GenerateOpenApiContract {
    static {
        ModelResolver.enumsAsRef = true;
        SpringDocUtils.getConfig()
                .addAnnotationsToIgnore(CurrentUser.class)
                .addSimpleTypesForParameterObject(AuthUser.class)
                .replaceWithSchema(Result.class, new ObjectSchema());
    }

    @Autowired
    private MockMvc mockMvc;

    @Test
    void generate() throws Exception {
        String contract = mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString(StandardCharsets.UTF_8);
        Files.writeString(Path.of("openapi.json"), contract + "\n");
    }

    @TestConfiguration
    static class Contract {
        @Bean
        OpenApiCustomizer contractCustomizer() {
            return openApi -> {
                openApi.info(new Info().title("Skippit API").version("1")).setServers(null);
                openApi.getPaths().values().forEach(path -> path.readOperations().forEach(operation -> operation.setOperationId(null)));

                addSchemas(openApi, ValidationsDto.class);
                addOneOf(openApi, AuthenticationResponse.class, JWTToken.class, AuthenticationError.class);
                addOneOf(openApi, ProductTeaserResponse.class, SkipperTeaserResponse.class, YachtTeaserResponse.class);
                addOneOf(openApi, IFileDto.class, ImageDto.class, DocDto.class, FileDto.class);
                openApi.getComponents().getSchemas().get("SliceMessageResponse").required(List.of("content", "last"));
                setProductType(openApi, SkipperTeaserResponse.class, ProductType.SKIPPER);
                setProductType(openApi, YachtTeaserResponse.class, ProductType.YACHT);
            };
        }

        private void addSchemas(OpenAPI openApi, Class<?>... types) {
            var schemas = openApi.getComponents().getSchemas();
            Stream.of(types).forEach(type -> ModelConverters.getInstance(true).readAll(type).forEach(schemas::putIfAbsent));
        }

        private void addOneOf(OpenAPI openApi, Class<?> parent, Class<?>... children) {
            addSchemas(openApi, children);
            List<Schema> references = Stream.of(children)
                    .<Schema>map(child -> new Schema<>().$ref(child.getSimpleName()))
                    .toList();
            openApi.getComponents().getSchemas().put(parent.getSimpleName(), new Schema<>().oneOf(references));
        }

        private void setProductType(OpenAPI openApi, Class<?> product, ProductType type) {
            openApi.getComponents().getSchemas().get(product.getSimpleName())
                    .addProperty("type", new StringSchema()._const(type.name()));
        }
    }
}
