#!/bin/bash

# =======================
# Usage:
#   ./deploy.sh start        => Restart network & deploy chaincode
#   ./deploy.sh update       => Only redeploy chaincode with new version
# =======================

# === Configuration ===
CHAINCODE_NAME=sludi-Chaincode
CHAINCODE_PATH=../asset-transfer-basic/chaincode-java/SLUDI-Chaincode
CHAINCODE_LANG=java
CHAINCODE_VERSION=${2:-1.0}  # Default to 1.0 unless passed as second argument
CHANNEL_NAME=sludi-channel

MODE=$1

if [ "$MODE" == "start" ]; then
  echo "🔁 Shutting down existing network..."
  ../../../../test-network/network.sh down

  echo "🚀 Starting network and creating channel..."
  ../../../../test-network/network.sh up createChannel -c $CHANNEL_NAME -ca
fi

if [ "$MODE" == "update" ] || [ "$MODE" == "start" ]; then
  echo "📦 Deploying chaincode '$CHAINCODE_NAME' version $CHAINCODE_VERSION..."
  ../../../../test-network/network.sh deployCC \
    -ccn $CHAINCODE_NAME \
    -ccp $CHAINCODE_PATH \
    -ccl $CHAINCODE_LANG \
    -ccv $CHAINCODE_VERSION \
    -c $CHANNEL_NAME

  echo "✅ Chaincode '$CHAINCODE_NAME' version $CHAINCODE_VERSION deployed successfully."

  # === Run Docker monitor check after success message ===
  echo "🔍 Running Fabric containers health check..."
  ../../../../test-network/monitordocker.sh fabric_test
  if [ $? -ne 0 ]; then
    echo "❌ Error: Fabric test failed. Check docker logs for details."
    exit 1
  fi
fi
