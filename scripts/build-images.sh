#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"
IMAGE_TAG="${IMAGE_TAG:-local}"
./mvnw -B -DskipTests -pl libraries/common -am install
modules=(platform/configserver platform/eurekaserver services/accounts services/cards services/loans platform/gatewayserver platform/message)
for module in "${modules[@]}"; do
  echo "Building image for ${module}"
  ./mvnw -B -DskipTests -Dimage.tag="${IMAGE_TAG}" -pl "${module}" package jib:dockerBuild
done
echo "Built HarshBank images with tag: ${IMAGE_TAG}"
