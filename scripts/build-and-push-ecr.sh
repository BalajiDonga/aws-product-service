#!/usr/bin/env bash
set -euo pipefail

# Configuration (override via environment variables in CI)
: "${AWS_REGION:?Set AWS_REGION to the target region}"
: "${AWS_ACCOUNT_ID:?Set AWS_ACCOUNT_ID to the AWS account ID}"
ECR_REPOSITORY=${ECR_REPOSITORY:-product-service}
IMAGE_TAG=${IMAGE_TAG:-$(date -u +%Y%m%d%H%M%S)}
IMAGE_URI="${AWS_ACCOUNT_ID}.dkr.ecr.${AWS_REGION}.amazonaws.com/${ECR_REPOSITORY}:${IMAGE_TAG}"

echo "Building container image ${IMAGE_URI}"
docker build -t "${IMAGE_URI}" .

echo "Ensuring ECR repository ${ECR_REPOSITORY} exists"
aws ecr describe-repositories --repository-names "${ECR_REPOSITORY}" >/dev/null 2>&1 \
  || aws ecr create-repository --repository-name "${ECR_REPOSITORY}" >/dev/null

echo "Logging in to Amazon ECR"
aws ecr get-login-password --region "${AWS_REGION}" \
  | docker login --username AWS --password-stdin "${AWS_ACCOUNT_ID}.dkr.ecr.${AWS_REGION}.amazonaws.com"

echo "Pushing image to ${IMAGE_URI}"
docker push "${IMAGE_URI}"

echo "Image push complete: ${IMAGE_URI}"
