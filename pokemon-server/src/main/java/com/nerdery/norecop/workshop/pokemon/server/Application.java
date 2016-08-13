
package com.nerdery.norecop.workshop.pokemon.server;

import java.util.Arrays;

import org.apache.log4j.Logger;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class Application implements CommandLineRunner {
    private static final Logger LOG = Logger.getLogger(Application.class);

    @Autowired
    public PokemonSendService sendService;

    @Bean
    public PokemonSendService pokemonSendService() {
        return new PokemonSendService();
    }

    public static void main(String[] args) {
        ApplicationContext ctx = SpringApplication.run(Application.class, args);

        LOG.info("Application Beans");
        String[] beanNames = ctx.getBeanDefinitionNames();
        Arrays.sort(beanNames);
        for (String beanName : beanNames) {
            LOG.info(beanName);
        }
    }

    @Override
    public void run(String... args) throws Exception {
        while(true) {
            Thread.sleep(3000);
            sendService.sendPokemon();
        }
    }
}
