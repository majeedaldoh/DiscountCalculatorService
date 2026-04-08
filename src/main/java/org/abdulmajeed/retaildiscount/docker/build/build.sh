#!/bin/bash
set -e

# Resolve project root regardless of where this script is called from
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "${SCRIPT_DIR}/../../../../../../../.." && pwd)"

IMAGE_NAME="retail-discount-service"
DOCKERFILE="${SCRIPT_DIR}/../Dockerfile"

echo "Project root : ${PROJECT_ROOT}"
echo "Dockerfile   : ${DOCKERFILE}"
echo "Building Docker image '${IMAGE_NAME}:latest'..."

docker build -t "${IMAGE_NAME}:latest" -f "${DOCKERFILE}" "${PROJECT_ROOT}"

echo "Build successful: ${IMAGE_NAME}:latest"
