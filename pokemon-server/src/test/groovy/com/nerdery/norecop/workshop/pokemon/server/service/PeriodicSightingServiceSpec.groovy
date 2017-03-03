package com.nerdery.norecop.workshop.pokemon.server.service

import com.google.common.cache.Cache
import com.google.common.cache.CacheBuilder
import com.nerdery.norecop.workshop.pokemon.server.model.CoordinateSystem
import com.nerdery.norecop.workshop.pokemon.server.model.Location
import com.nerdery.norecop.workshop.pokemon.server.model.PokemonSighting
import com.nerdery.norecop.workshop.pokemon.server.rabbit.PokemonSightingSender
import com.nerdery.norecop.workshop.pokemon.server.test.RegistryHelper
import spock.lang.Specification

class PeriodicSightingServiceSpec extends Specification {
    def sender = Mock(PokemonSightingSender)

    def "initialize service and cancel after generating one Pokemon"() {
        setup:
        def cache = newCache()
        def service = configureService(sender, cache, 10000)

        when:
        service.start()
        Thread.sleep(100L)
        service.stop()

        then:
        cache.size() == 1L
        1 * sender.sendPokemon(_)
    }

    private static Cache<Location, PokemonSighting> newCache() {
        return CacheBuilder.newBuilder().build()
    }

    private static PeriodicSightingService configureService(final PokemonSightingSender sender,
                                                            final Cache<Location, PokemonSighting> cache,
                                                            final int millis) {
        return new PeriodicSightingService(
                RegistryHelper.REGISTRY,
                new CoordinateSystem(100, 100),
                new SightingCacheService(cache),
                new CaptureCacheService(),
                sender,
                new PeriodicSightingService.Configuration(true, millis, 0)
        )
    }
}