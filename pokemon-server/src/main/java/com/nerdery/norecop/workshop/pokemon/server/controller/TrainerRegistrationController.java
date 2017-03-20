package com.nerdery.norecop.workshop.pokemon.server.controller;

import com.nerdery.norecop.workshop.pokemon.server.service.PlayerKeyCacheService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;

import javax.xml.ws.Response;
import java.util.UUID;

@Controller
public class TrainerRegistrationController {

    @Autowired
    private PlayerKeyCacheService playerKeyCacheService;

    @RequestMapping(method= RequestMethod.GET, path = "register/{trainerName}")
    public ResponseEntity<String> register(@PathVariable("trainerName") final String trainerName) {
        String key = UUID.randomUUID().toString();
        playerKeyCacheService.register(trainerName, key);
        return new ResponseEntity<String>(key, HttpStatus.OK);
    }

    @RequestMapping(method = RequestMethod.GET, path = "validate/{trainerName}/{key}")
    public ResponseEntity<String> validate(@PathVariable("trainerName") final String trainerName, @PathVariable("key") final String key) {
        if(playerKeyCacheService.isValid(trainerName, key)) {
            return new ResponseEntity<>("valid", HttpStatus.OK);
        } else {
            return new ResponseEntity<>("invalid", HttpStatus.FORBIDDEN);
        }
    }
}
