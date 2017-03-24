############################################################
# Dockerfile to build the pokemon-client deploy tool
# Based on Python
#
# Required Environment Variables:
# - RANCHER_HOST_IP
# - AUTHOR
############################################################

# Set the base image to python
FROM python:2.7

# File Author / Maintainer
MAINTAINER rholt

# Environment Variables
ENV RANCHER_URL=https://rancher.nerderylabs.com
ENV RANCHER_ENV=NORECOP-Workshoip
ENV API_USER=A8C5EBE32200B66AB7FF
ENV API_PASS=TrLdAgXmaJheKo5gGqN4ajTrw1U7kicAvgnovfpe

# Copy the scripts folder inside the container
ADD /scripts /scripts

# Get pip to download and install requirements:
RUN pip install requests

# Set the default directory where CMD will execute
WORKDIR /scripts

# Set the default command to execute    
# when creating a new container
# i.e. using CherryPy to serve the application
CMD python deploy.py
