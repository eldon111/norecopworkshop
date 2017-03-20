package com.nerdery.norecop.workshop.pokemon.server.service

import com.nerdery.norecop.workshop.pokemon.server.model.PokeballThrow
import spock.lang.Specification

class PlayerKeyCacheServiceSpec extends Specification {
    def playerKeyCacheService = new PlayerKeyCacheService()

    def "validate a throw with no key if there is no registered key"() {
        given:
        def pokeballThrow = new PokeballThrow(null, "player", 0, null)

        when:
        def result1 = playerKeyCacheService.validate(pokeballThrow)
        def result2 = playerKeyCacheService.validate(pokeballThrow)

        then:
        result1
        result2
    }

    def "validate a throw with no key, then register a key, disallow a throw with no key, disallow a throw with a different key, and allow a throw with the same key"() {
        given:
        def pokeballThrowNoKey = new PokeballThrow(null, "player1", 0, null)
        def pokeballThrowKey1 = new PokeballThrow(null, "player1", 0, "key1")
        def pokeballThrowKey2 = new PokeballThrow(null, "player1", 0, "key2")

        when:
        def result1 = playerKeyCacheService.validate(pokeballThrowNoKey)
        def result2 = playerKeyCacheService.validate(pokeballThrowKey1)
        def result3 = playerKeyCacheService.validate(pokeballThrowKey2)
        def result4 = playerKeyCacheService.validate(pokeballThrowKey1)

        then:
        result1
        result2
        !result3
        result4
    }

    def "validate a throw with no key, then register a key, disallow a throw with no key, disallow a throw with a different key, and allow a throw with the same key for two players"() {
        given:
        def pokeballThrowNoKeya = new PokeballThrow(null, "player2a", 0, null)
        def pokeballThrowKey1a = new PokeballThrow(null, "player2a", 0, "key1")
        def pokeballThrowKey2a = new PokeballThrow(null, "player2a", 0, "key2")

        def pokeballThrowNoKeyb = new PokeballThrow(null, "player2b", 0, null)
        def pokeballThrowKey1b = new PokeballThrow(null, "player2b", 0, "key2")
        def pokeballThrowKey2b = new PokeballThrow(null, "player2b", 0, "key1")


        when:
        def result1a = playerKeyCacheService.validate(pokeballThrowNoKeya)
        def result1b = playerKeyCacheService.validate(pokeballThrowNoKeyb)
        def result2a = playerKeyCacheService.validate(pokeballThrowKey1a)
        def result2b = playerKeyCacheService.validate(pokeballThrowKey1b)
        def result3a = playerKeyCacheService.validate(pokeballThrowKey2a)
        def result4a = playerKeyCacheService.validate(pokeballThrowKey1a)
        def result3b = playerKeyCacheService.validate(pokeballThrowKey2b)
        def result4b = playerKeyCacheService.validate(pokeballThrowKey1b)


        then:
        result1a
        result2a
        !result3a
        result4a
        result1b
        result2b
        !result3b
        result4b
    }

    def "register a new uers, and return a key, register again, and return a separate key, the first key should be valid and the second key should not be"() {
        given:
        def trainerName = "trainer1"
        def key1 = "key1"
        def key2 = "key2"


        when:
        def isValidNull = playerKeyCacheService.isValid(trainerName, null)
        def isValid1 = playerKeyCacheService.isValid(trainerName, "anything")
        def registration1 = playerKeyCacheService.register(trainerName, key1)
        def registration2 = playerKeyCacheService.register(trainerName, key2)
        def isValid2 = playerKeyCacheService.isValid(trainerName, key1)
        def isValid3 = playerKeyCacheService.isValid(trainerName, key2)

        then:
        isValidNull
        !isValid1
        registration1
        !registration2
        isValid2
        !isValid3
    }

    def "allow a user to with anonymous access, then register, and disallow anonymous access or access with different keys"() {
        given:
        def trainerName = "trainer2"
        def key1 = "key1"
        def key2 = "key2"

        when:
        def anonymousAccess = playerKeyCacheService.validate(trainerName, null)
        def registration = playerKeyCacheService.register(trainerName, key1)
        def anonymousAccess2 = playerKeyCacheService.validate(trainerName, null)
        def accessKey1 = playerKeyCacheService.validate(trainerName, key1)
        def accessKey2 = playerKeyCacheService.validate(trainerName, key2)

        then:
        anonymousAccess
        registration
        !anonymousAccess2
        accessKey1
        !accessKey2
    }
}
