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
