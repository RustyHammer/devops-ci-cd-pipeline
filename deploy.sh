#!/usr/bin/env bash
# Deployment script executed on the EC2 instance
# Usage: ./deploy.sh <image_name>
# Example: ./deploy.sh rustyhammer/java-app:1.0.3-42

set -euo pipefail

IMAGE=$1

if [ -z "$IMAGE" ]; then
    echo "Error: image name missing"
    echo "Usage: $0 <image_name>"
    exit 1
fi

echo "Deploying image: $IMAGE"

# Export the image for docker-compose
export IMAGE

# Stop old containers and start new ones
docker-compose -f docker-compose.yaml down
docker-compose -f docker-compose.yaml up --detach

echo "Deployment successful!"
docker-compose ps
