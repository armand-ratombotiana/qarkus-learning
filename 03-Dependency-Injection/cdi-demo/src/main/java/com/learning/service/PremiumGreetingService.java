package com.learning.service;

import com.learning.qualifier.Premium;
import jakarta.enterprise.context.ApplicationScoped;
import org.jboss.logging.Logger;

/**
 * Premium greeting service with custom qualifier
 */
@Premium
@ApplicationScoped
public class PremiumGreetingService implements GreetingService {

    private static final Logger LOG = Logger.getLogger(PremiumGreetingService.class);

    @Override
    public String greet(String name) {
        LOG.debugf("Premium greeting for: %s", name);
        return "Welcome, esteemed " + name + "! We're honored to serve you.";
    }
}
