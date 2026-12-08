package com.skippit.config;

import com.skippit.SkippitBackendApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.convert.threeten.Jsr310JpaConverters;

@Configuration
@EntityScan(
        basePackageClasses = { SkippitBackendApplication.class, Jsr310JpaConverters.class }
)
public class SkippitPostgresConfig {
}
