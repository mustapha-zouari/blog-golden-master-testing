#!/usr/bin/env bash
set -euo pipefail

APP_NAME="blog-golden-master-testing"
CONTAINER_NAME="${APP_NAME}-app"
BRANCH=""
DETACHED=false
PORT="${PORT:-8080}"

for arg in "$@"; do
    case "$arg" in
        -d | --detached)
            DETACHED=true
            ;;
        legacy | refactored | refactored-failed)
            BRANCH="$arg"
            ;;
        -h | --help)
            echo "Usage: ./startup.sh [-d|--detached] [legacy|refactored|refactored-failed]"
            exit 0
            ;;
        *)
            echo "Unknown argument: $arg"
            echo "Usage: ./startup.sh [-d|--detached] [legacy|refactored|refactored-failed]"
            exit 1
            ;;
    esac
done

CURRENT_BRANCH="$(git branch --show-current)"

if [[ -z "$CURRENT_BRANCH" ]]; then
    echo "Cannot detect the current Git branch."
    exit 1
fi

if [[ -z "$BRANCH" ]]; then
    BRANCH="$CURRENT_BRANCH"
fi

if [[ "$BRANCH" != "legacy" && "$BRANCH" != "refactored" && "$BRANCH" != "refactored-failed" ]]; then
    echo "Usage: ./startup.sh [-d|--detached] [legacy|refactored|refactored-failed]"
    exit 1
fi

if [[ "$BRANCH" != "$CURRENT_BRANCH" && -n "$(git status --porcelain)" ]]; then
    echo "Cannot switch branch while the working tree has uncommitted changes."
    echo "Commit, stash, or discard local changes first."
    exit 1
fi

if [[ "$BRANCH" != "$CURRENT_BRANCH" ]]; then
    git checkout "$BRANCH"
fi

IMAGE_NAME="${APP_NAME}:${BRANCH}"

docker build -t "$IMAGE_NAME" .

if docker ps -a --format '{{.Names}}' | grep -Fxq "$CONTAINER_NAME"; then
    docker rm -f "$CONTAINER_NAME" >/dev/null
fi

if [[ "$DETACHED" == true ]]; then
    docker run -d \
        --name "$CONTAINER_NAME" \
        -p "${PORT}:8080" \
        "$IMAGE_NAME" >/dev/null

    echo "Started ${APP_NAME} on branch '${BRANCH}' in detached mode."
    echo "Invoicing base URL: http://localhost:${PORT}/invoicing/api"
    echo "Order management base URL: http://localhost:${PORT}/order-management/api"
    echo "Logs: docker logs -f ${CONTAINER_NAME}"
    echo "Stop: ./stop.sh"
else
    echo "Starting ${APP_NAME} on branch '${BRANCH}' in foreground mode."
    echo "Invoicing base URL: http://localhost:${PORT}/invoicing/api"
    echo "Order management base URL: http://localhost:${PORT}/order-management/api"
    echo "Press Ctrl+C to stop, or run ./stop.sh from another terminal."

    docker run --rm \
        --name "$CONTAINER_NAME" \
        -p "${PORT}:8080" \
        "$IMAGE_NAME"
fi
