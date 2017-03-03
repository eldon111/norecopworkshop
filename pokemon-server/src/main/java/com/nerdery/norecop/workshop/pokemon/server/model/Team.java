package com.nerdery.norecop.workshop.pokemon.server.model;

import java.util.List;

public class Team {
    private String trainer;
    private List<Pokemon> party;
    private int totalCapturePoints = 0;

    public Team(String trainer, List<Pokemon> party) {
        this.trainer = trainer;
        this.party = party;

        for(Pokemon pokemon : party) totalCapturePoints += pokemon.getCapturePoints();
    }

    public String getTrainer() {
        return trainer;
    }

    public void setTrainer(String trainer) {
        this.trainer = trainer;
    }

    public List<Pokemon> getParty() {
        return party;
    }

    public void setParty(List<Pokemon> party) {
        this.party = party;
    }

    public Integer getTotalCapturePoints() {
        return totalCapturePoints;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Team team = (Team) o;

        if (!trainer.equals(team.trainer)) return false;
        return party.equals(team.party);
    }

    @Override
    public int hashCode() {
        int result = trainer.hashCode();
        result = 31 * result + party.hashCode();
        return result;
    }
}
