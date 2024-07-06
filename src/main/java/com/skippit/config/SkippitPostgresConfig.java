package com.skippit.config;

import com.skippit.feature.messaging.MessagingPackage;
import com.skippit.model.ModelPackage;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.convert.threeten.Jsr310JpaConverters;

/**
 *
 * @author TnT
 *
 */
@Configuration
@EntityScan(
        basePackageClasses = { ModelPackage.class, Jsr310JpaConverters.class, MessagingPackage.class }
)
public class SkippitPostgresConfig {
}
