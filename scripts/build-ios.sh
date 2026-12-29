#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
IOS_DIR="$ROOT_DIR/ios"
FRAMEWORKS_DIR="$IOS_DIR/Frameworks"

PROFILE="release"
CARGO_FLAGS="--release"
if [[ "${1:-}" == "--debug" ]]; then
  PROFILE="debug"
  CARGO_FLAGS=""
fi

export IPHONEOS_DEPLOYMENT_TARGET="${IPHONEOS_DEPLOYMENT_TARGET:-16.0}"

rustup target add aarch64-apple-ios aarch64-apple-ios-sim

echo "Building Rust core for iOS device (aarch64-apple-ios)..."
cargo build --locked --target aarch64-apple-ios --lib --no-default-features $CARGO_FLAGS

echo "Building Rust core for iOS simulator (aarch64-apple-ios-sim)..."
cargo build --locked --target aarch64-apple-ios-sim --lib --no-default-features $CARGO_FLAGS

mkdir -p "$FRAMEWORKS_DIR/device" "$FRAMEWORKS_DIR/sim"
cp "$ROOT_DIR/target/aarch64-apple-ios/$PROFILE/libndhvplay.a" "$FRAMEWORKS_DIR/device/libndhvplay.a"
cp "$ROOT_DIR/target/aarch64-apple-ios-sim/$PROFILE/libndhvplay.a" "$FRAMEWORKS_DIR/sim/libndhvplay.a"

if command -v xcodegen >/dev/null 2>&1; then
  echo "Generating Xcode project with XcodeGen..."
  (cd "$IOS_DIR" && xcodegen generate)
else
  echo "Warning: xcodegen not found. Install with 'brew install xcodegen' and run 'xcodegen generate' in ios/."
fi

echo "Done! Libraries placed in ios/Frameworks/{device,sim}/libndhvplay.a"
