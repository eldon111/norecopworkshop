Login: docker login norecop-registry.nerderylabs.com:5000

Publish:
	`gradle buildDocker`
	`docker images | grep poke-client`
	`docker tag [imageId] norecop-registry.nerderylabs.com:5000/poke-client:0.0.1`
	`docker push norecop-registry.nerderylabs.com:5000/poke-client:0.0.1`

