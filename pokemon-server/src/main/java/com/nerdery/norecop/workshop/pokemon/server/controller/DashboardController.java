package com.nerdery.norecop.workshop.pokemon.server.controller;

import com.nerdery.norecop.workshop.pokemon.server.model.Team;
import com.nerdery.norecop.workshop.pokemon.server.service.CaptureCacheService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import static org.springframework.web.bind.annotation.RequestMethod.GET;

@Controller
public class DashboardController {
    @Autowired
    private CaptureCacheService captureCacheService;

    @RequestMapping(method=GET, path="/")
    public String index(Model model) {
        addTeamsToModel(model);

        return "index";
    }

    @RequestMapping(method=GET, path="/teams")
    public String teams(Model model) {
        addTeamsToModel(model);

        return "teams";
    }

    private void addTeamsToModel(Model model) {
        List<Team> teams = new ArrayList<>();

        for(String trainer : captureCacheService.getAllTrainers()) {
            teams.add(new Team(trainer, captureCacheService.getPokemonForTrainer(trainer)));
        }

        teams.sort(Comparator.comparing(Team::getTotalCapturePoints).reversed());

        model.addAttribute("teams", teams);
    }
}
