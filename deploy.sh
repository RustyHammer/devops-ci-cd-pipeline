#!/usr/bin/env bash
# Script de deploiement execute sur l'instance EC2
# Usage: ./deploy.sh <image_name>
# Exemple: ./deploy.sh rustyhammer/java-app:1.0.3-42

set -euo pipefail

IMAGE=$1

if [ -z "$IMAGE" ]; then
    echo "Erreur: nom de l'image manquant"
    echo "Usage: $0 <image_name>"
    exit 1
fi

echo "Deploiement de l'image: $IMAGE"

# Exporter l'image pour docker-compose
export IMAGE

# Arreter les anciens containers et demarrer les nouveaux
docker-compose -f docker-compose.yaml down
docker-compose -f docker-compose.yaml up --detach

echo "Deploiement reussi!"
docker-compose ps
