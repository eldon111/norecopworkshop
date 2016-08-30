package com.nerdery.norecop.workshop.pokemon.server.test

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule

public final class JsonHelper {
    public static final ObjectMapper OBJECT_MAPPER = createObjectMapper()

    private static ObjectMapper createObjectMapper() {
        def om = new ObjectMapper()
        om.registerModule(new JavaTimeModule())
        return om
    }
}
