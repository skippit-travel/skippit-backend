package com.skippit;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

/**
 *
 * @author Thanos Tourikas
 *
 */
@SpringBootApplication
@ConfigurationPropertiesScan
//@EnableSpringDataWebSupport(pageSerializationMode = VIA_DTO)
public class SkippitBackendApplication extends SpringBootServletInitializer {

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        return application.sources(SkippitBackendApplication.class);
    }

    public static void main(String[] args) {
        SpringApplication.run(SkippitBackendApplication.class, args);
    }
}
