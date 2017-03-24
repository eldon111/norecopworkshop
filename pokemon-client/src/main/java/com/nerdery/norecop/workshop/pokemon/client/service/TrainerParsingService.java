package com.nerdery.norecop.workshop.pokemon.client.service;

import com.nerdery.norecop.workshop.pokemon.client.model.Pokemon;
import com.nerdery.norecop.workshop.pokemon.client.model.Trainer;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TrainerParsingService {

    private static Pattern rowPattern = Pattern.compile("<tr>.*?</tr>");
    private static Pattern playerPattern = Pattern.compile("<td class=\"name\">([^<]+).*?</td>");
    private static Pattern pokePattern = Pattern.compile("<div class=\"pname\">([^<]+).*?<div class=\"pscore\">([^<]+)");

    List<Trainer> parse(String html) {
        List<Trainer> trainers = new ArrayList<>();

        Matcher rowMatcher = rowPattern.matcher(html);
        while (rowMatcher.find()) {
            String trainer = rowMatcher.group();

            Matcher playerMatcher = playerPattern.matcher(trainer);
            if (playerMatcher.find()) {
                trainers.add(new Trainer(playerMatcher.group(1), parsePokemon(trainer)));
            }
        }

        return trainers;
    }

    private List<Pokemon> parsePokemon(String trainer) {
        List<Pokemon> pokemon = new ArrayList<>();
        Matcher pokeMatcher = pokePattern.matcher(trainer);
        while (pokeMatcher.find()) {
            pokemon.add(new Pokemon(pokeMatcher.group(1), Integer.parseInt(pokeMatcher.group(2)), "unknown"));
        }
        return pokemon;
    }
}
