#!/bin/bash

ROOT=$(pwd)/..
mkdir -p "$ROOT/src/main/resources/"

KEYSTORE_PATH="$ROOT/src/main/resources/keystore.jks"
keytool -genkeypair \
  -alias testkey \
  -keyalg RSA \
  -keysize 2048 \
  -validity 365 \
  -keystore "$KEYSTORE_PATH" \
  -storepass password \
  -keypass password \
  -dname "CN=localhost, OU=Test, O=Test, L=City, ST=State, C=IN"

echo "info: keystore generated at $KEYSTORE_PATH"
