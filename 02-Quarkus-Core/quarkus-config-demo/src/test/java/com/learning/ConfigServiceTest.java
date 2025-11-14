package com.learning;

import com.learning.service.ConfigService;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for ConfigService
 */
@QuarkusTest
public class ConfigServiceTest {

    @Inject
    ConfigService configService;

    @Test
    public void testIsFeatureEnabled() {
        assertTrue(configService.isFeatureEnabled("authentication"));
        assertFalse(configService.isFeatureEnabled("caching"));
        assertTrue(configService.isFeatureEnabled("metrics"));
        assertFalse(configService.isFeatureEnabled("unknown"));
    }

    @Test
    public void testGetApplicationInfo() {
        String info = configService.getApplicationInfo();

        assertNotNull(info);
        assertTrue(info.contains("Quarkus Configuration Demo"));
        assertTrue(info.contains("1.0.0"));
    }

    @Test
    public void testValidateConfiguration() {
        boolean isValid = configService.validateConfiguration();
        assertTrue(isValid);
    }
}
