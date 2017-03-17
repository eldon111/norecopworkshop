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