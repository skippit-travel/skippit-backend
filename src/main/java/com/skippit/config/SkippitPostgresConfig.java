package com.skippit.config;

import com.skippit.feature.messaging.MessagingPackage;
import com.skippit.model.ModelPackage;
import com.skippit.nausys.NausysPackage;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.convert.threeten.Jsr310JpaConverters;

@Configuration
@EntityScan(
        basePackageClasses = { ModelPackage.class, Jsr310JpaConverters.class, MessagingPackage.class, NausysPackage.class }
)
public class SkippitPostgresConfig {
}
