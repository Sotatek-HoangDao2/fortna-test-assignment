package com.sotatek.warehouse.config;

import com.sotatek.warehouse.domain.factory.ReservationFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class DomainConfig {

    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    public ReservationFactory reservationFactory(Clock clock) {
        return new ReservationFactory(clock);
    }
}
