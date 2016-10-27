#!/usr/bin/env python

import sys, getopt, os
import requests
import json
import time

rancher_host_ip = os.environ["RANCHER_HOST_IP"]

print("RANCHER_HOST_IP: " + rancher_host_ip)

author = os.environ["AUTHOR"]

print("AUTHOR: " + author)

# TODO: Query the Nexus registry to see if the author's service image exists

# Get Rancher Environment ID

rancher_environment_name = 'NORECOP-Workshop'

rancher_environments_url = 'http://{ip}:8080{path}'.format(ip=rancher_host_ip,path='/v1/environments?name=' + rancher_environment_name)

print("Rancher Environment URL: " + rancher_environments_url)

try:
	r = requests.get(rancher_environments_url)
	json_response = r.json()
	rancher_environment_id = json_response['data'][0]['id']
except IndexError:
	print("Environment '{env_name}' not found!".format(env_name=rancher_environment_name))
	sys.exit()

print("Rancher Environment ID: " + rancher_environment_id)

# Get Rancher Service ID

rancher_service_name = "poke-client-{author}".format(author=author)

rancher_poke_client_image_name = "{registry}:{port}/{name}:{version}-{author}".format(registry='artifacts.nerderylabs.com',port=5000,name='poke-client',version='0.0.1',author=author)

print("Service Image Name: " + rancher_poke_client_image_name)

rancher_service_url = 'http://{ip}:8080{path}'.format(ip=rancher_host_ip,path='/v1/projects/1a5/services')

print("Rancher Service URL: " + rancher_service_url)

rancher_service_search_url = 'http://{ip}:8080{path}?{query}'.format(ip=rancher_host_ip,path='/v1/projects/1a5/services',query='name=' + rancher_service_name)

print("Rancher Service Search URL: " + rancher_service_search_url)

print("Looking for service named " + rancher_service_name)

service_found = False

try:
	r = requests.get(rancher_service_search_url)
	json_response = r.json()
	rancher_service_id = json_response['data'][0]['id']
	print("Service '{service}' found.").format(service=rancher_service_name)
	print("Rancher Service ID: " + rancher_service_id)
	service_found = True
except IndexError:
	print("Service '{service}' not found.").format(service=rancher_service_name)

url = rancher_service_url
	
# If service found, upgrade it
if (service_found):
	print("Upgrading service '{service}'").format(service=rancher_service_name)

	# Upgrade

	url = rancher_service_url + "/{service_id}?action={action}".format(service_id=rancher_service_id,action='upgrade')

	headers = {
		'Content-Type': 'application/json',
	}

	payload = {
		"inServiceStrategy": {
			"launchConfig": {
				"imageUuid": "docker:{image_name}".format(image_name=rancher_poke_client_image_name)
			}
		}
	}

	r = requests.post(url, headers=headers, data=json.dumps(payload))

	# Finish Upgrade

	url = rancher_service_url + "/{service_id}?action={action}".format(service_id=rancher_service_id,action='finishupgrade')

	print ('Waiting for services to upgrade...')

	while True:
		try:
			r = requests.post(url)
			json_response = r.json()
			response_status = json_response['status']
			print('.')
			time.sleep(1)
		except:
			break

# Otherwise, create it
else:
	print("Creating service '{service}'").format(service=rancher_service_name)

	headers = {
		'Content-Type': 'application/json',
	}

	payload = {
		"description": author + "'s poke-client",
		"environmentId": rancher_environment_id,
		"launchConfig": {
	  		"imageUuid": "docker:{image_name}".format(image_name=rancher_poke_client_image_name)
		},
		"name": "poke-client-{author}".format(author=author),
		"scale": 1,
		"startOnCreate": True
	}

	r = requests.post(url, headers=headers, data=json.dumps(payload))

print("Deploy Complete!")