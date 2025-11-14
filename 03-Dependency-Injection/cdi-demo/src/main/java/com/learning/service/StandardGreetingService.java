package com.learning.service;

import jakarta.enterprise.context.ApplicationScoped;
import org.jboss.logging.Logger;

/**
 * Standard greeting service implementation
 */
@ApplicationScoped
public class StandardGreetingService implements GreetingService {

    private static final Logger LOG = Logger.getLogger(StandardGreetingService.class);

    @Override
    public String greet(String name) {
        LOG.debugf("Standard greeting for: %s", name);
        return "Hello, " + name;
    }
}
