#!/bin/bash

# =======================
# Usage:
#   ./deploy.sh start        => Restart network & deploy chaincode
#   ./deploy.sh update 2.0   => Deploy only new version (2.0)
# =======================

CHAINCODE_NAME="sludiChaincode"
CHAINCODE_PATH="../asset-transfer-basic/chaincode-java/SLUDI-Chaincode"
CHAINCODE_LANG="java"
CHAINCODE_VERSION=${2:-1.0}
CHANNEL_NAME="sludi-channel"
SEQUENCE=1   # << FIX: sequence must be integer

MODE=$1

# Disable external chaincode builders
export CORE_CHAINCODE_EXTERNALBUILDERS="[]"
export FABRIC_LOGGING_SPEC=INFO
echo "externalBuilders: []" > /tmp/external-builders-disable.yaml
export CORE_CHAINCODE_BUILDER_CONFIG=/tmp/external-builders-disable.yaml

if [ "$MODE" == "start" ]; then
  echo "🔁 Shutting down existing network..."
  ../../../../test-network/network.sh down

  echo "🚀 Starting network and creating channel '$CHANNEL_NAME'..."
  ../../../../test-network/network.sh up createChannel -c $CHANNEL_NAME -ca
fi

if [ "$MODE" == "update" ] || [ "$MODE" == "start" ]; then
  echo "📦 Deploying Java chaincode '$CHAINCODE_NAME' version $CHAINCODE_VERSION..."

  ../../../../test-network/network.sh deployCC \
    -ccn "$CHAINCODE_NAME" \
    -ccp "$CHAINCODE_PATH" \
    -ccl "$CHAINCODE_LANG" \
    -ccv "$CHAINCODE_VERSION" \
    -ccs "$SEQUENCE" \
    -c "$CHANNEL_NAME"

  echo "✅ Chaincode '$CHAINCODE_NAME' v$CHAINCODE_VERSION deployed successfully."
fi
