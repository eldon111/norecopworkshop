package com.nerdery.norecop.workshop.pokemon.server;

import com.nerdery.norecop.workshop.pokemon.server.model.Pokemon;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.security.SecureRandom;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

/**
 * Helper class that loads Pokemon definitions into memory based on provided files.
 */
public class PokemonRegistry {
    private static final Logger LOG = LoggerFactory.getLogger(PokemonRegistry.class);
    private static final SecureRandom RANDOM = new SecureRandom();

    private final Set<PokemonSpecification> specifications;
    private final PokemonSpecification[] selector;

    private int totalFrequencyWeight = 0;

    private PokemonRegistry(final Set<PokemonSpecification> specifications) {
        this.specifications = specifications;
        selector = new PokemonSpecification[specifications.size()];
        specifications.toArray(selector);

        for(PokemonSpecification pokemon : selector) {
            totalFrequencyWeight += pokemon.frequency;
        }
    }

    /**
     * Select a random Pokemon with a randomized CP value.
     *
     * @return A random Pokemon.
     */
    public Pokemon randomPokemon() {
        return generatePokemonFromSpecification(select());
    }

    /**
     * Generate a randomized Pokemon of the specified name. No Pokemon will be produced if the registry does not
     * contain a definition of the given Pokemon.
     *
     * @param name The name of the Pokemon to generate.
     * @return The new Pokemon.
     */
    public Optional<Pokemon> randomPokemon(final String name) {
        return specifications.stream()
                .filter(p -> p.getName().equals(name))
                .findFirst()
                .map(this::generatePokemonFromSpecification);
    }

    /**
     * Get the complete set of specifications.
     *
     * @return The list of loaded Pokemon specifications.
     */
    public Set<PokemonSpecification> getLoadedPokemon() {
        return specifications;
    }

    private Pokemon generatePokemonFromSpecification(final PokemonSpecification specification) {
        return new Pokemon(specification.id, specification.getName(), determineCapturePoints(specification), specification.getType());
    }

    private PokemonSpecification select() {
        int weightSoFar = 0;
        int randomWeight = RANDOM.nextInt(totalFrequencyWeight);

        for(PokemonSpecification pokemon : selector) {
            weightSoFar += pokemon.frequency;
            if(randomWeight <= weightSoFar) return pokemon;
        }

        return selector[selector.length - 1];
    }

    private int determineCapturePoints(final PokemonSpecification specification) {
        return RANDOM.nextInt(specification.getMaximumCapturePoints() - specification.getMinimumCapturePoints()) + specification.getMinimumCapturePoints();
    }

    /**
     * Helper creator function that loads Pokemon specifications from a file and produce a new Registry.
     *
     * @param resource The resource to load.
     * @return The new PokemonRegistry.
     */
    public static PokemonRegistry fromResource(final String resource) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(PokemonRegistry.class.getClassLoader().getResourceAsStream(resource)))) {
            final Set<PokemonSpecification> specifications = new HashSet<>();

            int id = 1;
            String line;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    final PokemonSpecification specification = parseLine(id, line.trim());
                    if (specification != null) {
                        specifications.add(specification);
                    }
                    id += 1;
                }
            }

            return new PokemonRegistry(specifications);
        } catch (final IOException e) {
            LOG.error("Failed to load Pokemon Registry!");
            throw new IllegalStateException("Failed to load Pokemon Registry!", e);
        }
    }

    public static PokemonRegistry fromSpecifications(final Set<PokemonSpecification> specifications) {
        return new PokemonRegistry(specifications);
    }

    private static PokemonSpecification parseLine(final int id, final String line) {
        final String[] splits = line.split(",");
        if (splits.length == 5) {
            return new PokemonSpecification(
                    id,
                    splits[0],
                    Integer.parseInt(splits[1]),
                    Integer.parseInt(splits[2]),
                    Integer.parseInt(splits[3]),
                    splits[4]
            );
        }

        return null;
    }

    public static class PokemonSpecification {
        private final int id;
        private final String name;
        private final int minimumCapturePoints;
        private final int maximumCapturePoints;
        private final int frequency;
        private final String type;

        public PokemonSpecification(final int id,
                                    final String name,
                                    final int minimumCapturePoints,
                                    final int maximumCapturePoints,
                                    final int frequency,
                                    final String type) {
            this.id = id;
            this.name = name;
            this.minimumCapturePoints = minimumCapturePoints;
            this.maximumCapturePoints = maximumCapturePoints;
            this.frequency = frequency;
            this.type = type;
        }

        public int getId() {
            return id;
        }

        String getName() {
            return name;
        }

        int getMinimumCapturePoints() {
            return minimumCapturePoints;
        }

        int getMaximumCapturePoints() {
            return maximumCapturePoints;
        }

        int getFrequency() {
            return frequency;
        }

        String getType() {
          return type;
        }

        public boolean equals(Object other) {
            if (other != null && other instanceof PokemonSpecification) {
                final PokemonSpecification specification = (PokemonSpecification) other;
                return new EqualsBuilder()
                        .append(id, specification.id)
                        .append(name, specification.name)
                        .append(minimumCapturePoints, specification.minimumCapturePoints)
                        .append(maximumCapturePoints, specification.maximumCapturePoints)
                        .append(frequency, specification.frequency)
                        .isEquals();
            }

            return false;
        }

        public int hashCode() {
            return new HashCodeBuilder()
                    .append(id)
                    .append(name)
                    .append(minimumCapturePoints)
                    .append(maximumCapturePoints)
                    .append(frequency).toHashCode();
        }
    }
}
