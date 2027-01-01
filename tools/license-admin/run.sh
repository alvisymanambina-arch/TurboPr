#!/usr/bin/env bash
set -euo pipefail

PROJECT_ROOT="$(cd -- "$(dirname -- "$0")/../.." && pwd)"
BUILD_DIR="/tmp/turbopr-license-admin"

mkdir -p "$BUILD_DIR"
javac -d "$BUILD_DIR" \
  "$PROJECT_ROOT/app/src/main/java/mg/turbobot/license/LicenseCodec.java" \
  "$PROJECT_ROOT/tools/license-admin/LicenseAdmin.java" \
  "$PROJECT_ROOT/tools/license-admin/LicenseAdminWindow.java"
java -cp "$BUILD_DIR" LicenseAdmin gui
