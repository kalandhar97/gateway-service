#!/usr/bin/env bash
# Build gateway-service container image locally.
# Usage: ./scripts/docker-build.sh [tag]
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
TAG="${1:-gateway-service:local}"

cd "$ROOT"
docker build -f Dockerfile -t "$TAG" .
echo "Built $TAG"
