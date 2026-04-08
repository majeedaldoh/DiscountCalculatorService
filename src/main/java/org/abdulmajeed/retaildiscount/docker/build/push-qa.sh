#!/bin/bash
set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

IMAGE_NAME="retail-discount-service"
QA_REGISTRY="qa.registry.example.com"   # change to your QA registry

read -rp "Enter image tag to push to QA registry (e.g. 1.0.0): " IMAGE_TAG

if [ -z "${IMAGE_TAG}" ]; then
  echo "Tag cannot be empty."
  exit 1
fi

# Ensure the image is built first
echo "Building image..."
bash "${SCRIPT_DIR}/build.sh"

FULL_TAG="${QA_REGISTRY}/${IMAGE_NAME}:${IMAGE_TAG}"

echo "Tagging as ${FULL_TAG}..."
docker tag "${IMAGE_NAME}:latest" "${FULL_TAG}"

echo "Pushing to QA registry..."
docker push "${FULL_TAG}"

echo "Successfully pushed ${FULL_TAG} to QA registry."
