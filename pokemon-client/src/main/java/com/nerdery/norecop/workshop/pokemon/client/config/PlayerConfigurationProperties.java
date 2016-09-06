package com.nerdery.norecop.workshop.pokemon.client.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "player")
public class PlayerConfigurationProperties {
    private String name;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String playerQueueName() {
        return "queue." + getName();
    }
}
