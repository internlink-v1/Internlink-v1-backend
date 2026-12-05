package com.internlink.core.infrastructure.config;

import com.internlink.core.shared.time.AppTime;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

/** M12: Clock theo giờ Việt Nam, inject được để test logic phụ thuộc thời gian. */
@Configuration
public class TimeConfig {
    @Bean
    public Clock clock() {
        return Clock.system(AppTime.ZONE);
    }
}
