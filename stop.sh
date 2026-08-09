#!/usr/bin/env bash
set -euo pipefail

CONTAINER_NAME="blog-golden-master-testing-app"

if docker ps -a --format '{{.Names}}' | grep -Fxq "$CONTAINER_NAME"; then
    docker rm -f "$CONTAINER_NAME" >/dev/null
    echo "Stopped ${CONTAINER_NAME}."
else
    echo "No running container named ${CONTAINER_NAME}."
fi
