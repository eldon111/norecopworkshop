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