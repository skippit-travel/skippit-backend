package com.tnt.skipper;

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
public class SkipperBackendApplication extends SpringBootServletInitializer {

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        return application.sources(SkipperBackendApplication.class);
    }

    public static void main(String[] args) {
        SpringApplication.run(SkipperBackendApplication.class, args);
    }
}
