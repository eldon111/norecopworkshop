##Pokemon service

Run rabbit:

```
~/norecopworkshop $ docker-compose up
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

Build and Publish pokemon-client

```
~/norecopworkshop/pokemon-client $ gradle buildDocker -P author=MrBurns -P publish=true
```

Deploy pokemon-client to Rancher

One-time build of deploy script:

```
docker build -t poke-deploy deploy/
```

Publish new app version to Rancher:

```
docker run poke-deploy
```
