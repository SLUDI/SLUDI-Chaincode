# Hyperledger Fabric Java Chaincode - SLUDI

## Overview

This repository contains enterprise-grade Java chaincodes for Hyperledger Fabric networks of Sri Lanka Unique Digital Identity System. The project implements a modular architecture with proper separation of concerns, comprehensive testing, and CI/CD readiness.

## Features

- **Modular Chaincode Design**: Each business domain has its own chaincode package
- **Production-Ready**: Includes error handling, logging, and input validation
- **Comprehensive Testing**: Unit tests, integration tests, and code coverage
- **CI/CD Ready**: Gradle build system with checkstyle and quality gates

## Table of Contents

1. [Prerequisites](#prerequisites)
2. [Development Setup](#development-setup)

## Prerequisites

| Component       | Version  | Installation Guide                     |
|----------------|----------|----------------------------------------|
| Java JDK       | 21+      | [OpenJDK](https://openjdk.org/install/) |
| Gradle         | 8.14+    | [Gradle Installation](https://gradle.org/install/) |
| Docker         | 20.10+   | [Docker Docs](https://docs.docker.com/engine/install/) |
| Fabric Samples | 2.5+     | [Fabric Docs](https://hyperledger-fabric.readthedocs.io/en/latest/install.html) |

### 📦 Install Fabric Binaries

To download Hyperledger Fabric CLI tools and Docker images:

```bash
curl -sSL https://bit.ly/2ysbOFE | bash -s -- 2.5.0 1.5.6
```

- test-network directory should be at the same level of the project directory

## 🚀 Chaincode Deployment Script
The deploy.sh script is designed to simplify the deployment and iteration process of the chaincode (ETS-Chaincode) during development in test network.

### 📁 Script Location
```bash
scripts/deploy.sh
```
### 🔧 Script Modes
| Mode      | Description                                                                                                                                       |
| --------- | ------------------------------------------------------------------------------------------------------------------------------------------------- |
| `full`    | Brings down any existing network, starts a new one, creates the channel, and deploys the chaincode. Use this for initial setup or network resets. |
| `cc-only` | Skips network operations and only deploys the updated chaincode. Use this during development when updating the chaincode logic frequently.        |
### 📝 Usage
```bash
# Full network reset + deploy chaincode version 1.0
./deploy.sh start 1.0

# Only re-deploy updated chaincode as version 1.1 (no network restart)
./deploy.sh update 1.1
```
### ⚙️ Script Configuration

You can configure the chaincode parameters at the top of deploy.sh:
```bash
CHAINCODE_NAME=sludi-chaincode
CHAINCODE_PATH=../SLUDI-Chaincode/
CHAINCODE_LANG=java
CHANNEL_NAME=sludi-channel
```