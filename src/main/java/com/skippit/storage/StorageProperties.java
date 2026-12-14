package com.skippit.storage;

import jakarta.validation.constraints.NotBlank;
import org.springframework.validation.annotation.Validated;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Validated
@Getter
@Setter
@ConfigurationProperties("skippit.storage")
public class StorageProperties {
    private String endpoint;
    private String region = "us-east-1";
    @NotBlank
    private String bucket;
    private String privateBucket;
    private String accessKey;
    private String secretKey;
    private boolean pathStyle = true;
    @NotBlank
    private String publicUrl;
}
