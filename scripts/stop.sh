#!/bin/bash

# =======================
# Usage:
#   ./stop.sh    => Shutdown test-network and remove containers
# =======================

echo "🛑 Stopping Hyperledger Fabric test-network..."

# Navigate to test-network folder and bring it down
../../../../test-network/network.sh down

# clean dangling chaincode containers & images
echo "🧹 Cleaning up dangling Docker resources..."
docker rm -f $(docker ps -aq --filter "name=dev-peer") 2>/dev/null || true
docker rmi -f $(docker images dev-peer* -q) 2>/dev/null || true

echo "✅ Test-network stopped and cleaned up."
