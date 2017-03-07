#!/usr/bin/env python

import sys, getopt, os
import requests
import json
import time

rancher_url = os.environ["RANCHER_URL"]
rancher_env = os.environ["RANCHER_ENV"]
author = os.environ["AUTHOR"]
version = os.environ.get("VERSION", "0.0.1")
api_user = os.environ["API_USER"]
api_pass = os.environ["API_PASS"]

print("Rancher URL: " + rancher_url)
print("Rancher Environment: " + rancher_env)
print("Author: " + author)
print("Version: " + version)
print("API USER: " + api_user)
print("API PASS: " + api_pass)

# TODO: Query the Nexus registry to see if the author's service image exists

# Get Rancher Environment ID
rancher_environments_url = '{url}{path}'.format(url=rancher_url,path='/v1/environments?name=' + rancher_env)

print("Rancher Environment URL: " + rancher_environments_url)

try:
	r = requests.get(rancher_environments_url, auth=(api_user, api_pass))
	json_response = r.json()
	rancher_environment_id = json_response['data'][0]['id']
except IndexError:
	print("Environment '{env_name}' not found!".format(env_name=rancher_env))
	sys.exit()

print("Rancher Environment ID: " + rancher_environment_id)

rancher_service_url = '{url}{path}'.format(url=rancher_url,path='/v1/projects/1a5/services')

print("Rancher Service URL: " + rancher_service_url)

# Get Rancher Service ID

poke_client_service_name = "poke-client-{author}".format(author=author)

poke_client_image_name = "{registry}:{port}/{name}:{version}-{author}".format(registry='artifacts.nerderylabs.com',port=5000,name='poke-client',version=version,author=author)

print("Service Image Name: " + poke_client_image_name)

poke_client_service_search_url = '{url}{path}?{query}'.format(url=rancher_url,path='/v1/projects/1a5/services',query='name=' + poke_client_service_name)

print("Rancher Service Search URL: " + poke_client_service_search_url)

print("Looking for service named " + poke_client_service_name)

poke_client_service_found = False

try:
	r = requests.get(poke_client_service_search_url, auth=(api_user, api_pass))
	json_response = r.json()
	poke_client_service_id = json_response['data'][0]['id']

	print("Service '{service}' found.").format(service=poke_client_service_name)
	print("Rancher Service ID: " + poke_client_service_id)
	poke_client_service_found = True
except IndexError:
	print("Service '{service}' not found.").format(service=poke_client_service_name)

rabbit_service_name = "rabbit"

rabbit_service_search_url = '{url}{path}?{query}'.format(url=rancher_url,path='/v1/projects/1a5/services',query='name=' + rabbit_service_name)

print("Looking for service named " + rabbit_service_name)

rabbit_service_found = False

try:
	r = requests.get(rabbit_service_search_url, auth=(api_user, api_pass))
	json_response = r.json()
	rabbit_service_id = json_response['data'][0]['id']

	print("Service '{service}' found.").format(service=rabbit_service_name)
	print("Rancher Service ID: " + rabbit_service_id)
	rabbit_service_found = True
except IndexError:
	print("Service '{service}' not found.").format(service=rabbit_service_name)

url = rancher_service_url
	
# If service found, upgrade it
if (poke_client_service_found):
	print("Upgrading service '{service}'").format(service=poke_client_service_name)

	# Upgrade

	url = rancher_service_url + "/{service_id}?action={action}".format(service_id=poke_client_service_id,action='upgrade')

	headers = {
		'Content-Type': 'application/json',
	}

	payload = {
		"inServiceStrategy": {
			"launchConfig": {
				"imageUuid": "docker:{image_name}".format(image_name=poke_client_image_name),
		  		"labels": {
		  			"io.rancher.container.pull_image": "always"
		  		}
			}
		}
	}

	r = requests.post(url, headers=headers, data=json.dumps(payload), auth=(api_user, api_pass))

	# Finish Upgrade

	url = rancher_service_url + "/{service_id}?action={action}".format(service_id=poke_client_service_id,action='finishupgrade')

	print ('Waiting for services to upgrade...')

	loading_bar = "|/-\\"
	loading_index = 0

	while True:
		try:
			sys.stdout.write(loading_bar[loading_index % len(loading_bar)])
			loading_index += 1
			sys.stdout.flush()
			time.sleep(0.25)
			sys.stdout.write('\b')
			if(loading_index == 5):
				loading_index = 0
				r = requests.post(url, auth=(api_user, api_pass))
				json_response = r.json()
				response_status = json_response['status']
		except:
			break

# Otherwise, create it
else:
	print("Creating service '{service}'").format(service=poke_client_service_name)

	headers = {
		'Content-Type': 'application/json',
	}

	payload = {
		"description": author + "'s poke-client",
		"environmentId": rancher_environment_id,
		"launchConfig": {
	  		"imageUuid": "docker:{image_name}".format(image_name=poke_client_image_name),
	  		"labels": {
	  			"io.rancher.container.pull_image": "always"
	  		}
		},
		"name": "poke-client-{author}".format(author=author),
		"scale": 1,
		"startOnCreate": True
	}

	r = requests.post(url, headers=headers, data=json.dumps(payload), auth=(api_user, api_pass))
	json_response = r.json()

	print("Created service at: " + json_response['links']['self'])

	if rabbit_service_found:
		url = json_response['actions']['addservicelink']

		payload = {
			"serviceLink": {
				"name": "rabbit",
				"serviceId": rabbit_service_id
			}
		}

		r = requests.post(url, headers=headers, data=json.dumps(payload), auth=(api_user, api_pass))
	else:
		print("Unable to create service link; no rabbit service found.")

print("Deploy Complete!")