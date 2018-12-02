package com.tnt.skipper.config;

import com.tnt.skipper.model.BaseModel;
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
        basePackageClasses = {BaseModel.class, Jsr310JpaConverters.class}
)
public class SkipperPostgresConfig {
}
