NORECOP Pokemon Client - Gotta Catch 'Em All!
=============================================

This client is a queue consumer that reacts to Pokemon sightings. The default behavior is to throw
a Pokeball at (and capture) any Pokemon sighted.

# Preparing to Capture Pokemon

Two files affect the user associated to a given instance of this application, which must be set before
deploying your image.

## gradle.properties

Add a line to the end of the file:

```
author=<username>
```

## application.properties

Modify the line for the `player.name` property:

```
player.name=<username>
```

# Test Your Application

The application should arrive in a functional state, but you can test any changes by invoking Gradle:

```
gradle test
```

# Push Your Application to the Nerdery Repository

```bash
$ gradle buildDocker
```

(Make sure that `publish=true` in your `gradle.properties`)
