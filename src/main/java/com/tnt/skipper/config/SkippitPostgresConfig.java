package com.tnt.skipper.config;

import com.tnt.skipper.feature.messaging.MessagingPackage;
import com.tnt.skipper.model.ModelPackage;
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
