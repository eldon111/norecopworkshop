## Workshop Instructions

Edit `pokemon-client/src/main/resources/application.properties`, set `player.name` to your desired user name (alpha lower case only, no spaces or punctuation please). In subsequent commands, go ahead and replace `yourusername` with the user name you've chosen here.

*NOTE* Commands after this point should be executed in the pokemon-client directory!

Log into artifacts.nerderylabs.com. When prompted, use your Nerdery LDAP credentials:

```
docker login artifacts.nerderylabs.com:5000
```

Build your Pokemon client and publish to Nerdery artifacts server:
```
./gradlew buildDocker -P author=yourusername -P publish=true
```

Build deploy script to docker image (only need to do this the first time):
```
docker build -t poke-deploy deploy/
```

Run deploy script:
```
docker run -e "AUTHOR=yourusername" poke-deploy
```

Your Pokemon client should now be running on the server and catching Pokemon. From here, make any edits to your logic you'd like, then repeat the client build and deploy script steps to send the latest version up.

## (Optional) Upgrading your Pokemon Client

If you've modified your Pokemon Client and would like to deploy the latest version, perform the following steps to upgrade your service:

Edit `pokemon-client/gradle.properties`, set `version` to the latest version number for your application `(e.x. version=0.0.2)`

Run the `poke-deploy` script and specify the new version number:
```
docker run -e "AUTHOR=yourusername" -e "VERSION=yourversion" poke-deploy
```

Win!

## Local development and testing

Run rabbit:

```
~/norecopworkshop $ docker-compose up rabbit
```

Start Service (Requires docker-compose or other local rabbit instance):

```
~/norecopworkshop/pokemon-server $ gradle bootRun
```

Run Unit Tests:

```
~/norecopworkshop/pokemon-server $ gradle test
```

Run Integration Tests (Requires docker-compose or other local rabbit instance):

```
~/norecopworkshop/pokemon-server $ gradle intTest
```

##Using the security features

Registration: You can manually register and validate via the registration and validate endpoints.

```
curl localhost:8080/register/{userName}
```

In this case, userName is your chosen username, and the endpoint will return a new UUID in any case, giving to clue to the user whether it was created or not.

You can validate your registration with the validate endpoint

```
curl localhost:8080/validate/{userName}/{key}
```

This will return a 200 response with body "valid" if the key corresponds to user, and a 413 with body "invalid" if they key does not correspond.

If you wish not to use the registration endpoint, you may simply provide a key in your client,
* If you wish not to use security at all, you may simply continue to use null for the value of key in your client.  This is not recommended as it will leave you vulnerable to attacks from other players.
* If your client provides a key and there is no key registered for your username, the key will be registered for the user.  You may use any string as a key and no format restrictions are enforced by the API.
* If the user has an existing key, and there is no provided key in the thrown pokeball event or the keys do not match, the pokemon will not be captured.
* If the user has an existing key, the pokemon will only be captured if the key provided matches the existing key with the thrown pokeball event.
* If you forget your key you will have to use a new user.  Attempting to brute force keys from the API
is not recommended, but attempting to guess UUIDs might be a good way to spend your time if you are
sufficiently bored and have infinite time.
