package com.lms.lms.config;

import com.lms.lms.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LmsHealthIndicator implements HealthIndicator {

    private final UserRepository userRepository;

    @Override
    public Health health() {
        try {
            // Check if database is accessible
            long userCount = userRepository.count();

            return Health.up()
                    .withDetail("database", "UP")
                    .withDetail("totalUsers", userCount)
                    .withDetail("status", "LMS is running smoothly")
                    .build();
        } catch (Exception e) {
            return Health.down()
                    .withDetail("database", "DOWN")
                    .withDetail("error", e.getMessage())
                    .build();
        }
    }
}