#!/usr/bin/env bash
set -euo pipefail

# Fail closed on trusted builds rather than publishing a debug-signed APK.
: "${KEYSTORE_BASE64:?Missing RELEASE_KEYSTORE_BASE64 secret}"
: "${RELEASE_STORE_PASSWORD:?Missing RELEASE_STORE_PASSWORD secret}"
: "${RELEASE_KEY_PASSWORD:?Missing RELEASE_KEY_PASSWORD secret}"
: "${RUNNER_TEMP:?Missing runner temp directory}"
: "${GITHUB_ENV:?Missing GitHub environment file}"

umask 077
keystore="$RUNNER_TEMP/ehviewer-release.jks"
printf '%s' "$KEYSTORE_BASE64" | base64 --decode > "$keystore"

# Require precisely the existing signing store during the migration.
if [[ "$(git hash-object "$keystore")" != "a69b7d1cb9b34019f8e21c637ffaf737232018c2" ]]; then
    rm -f "$keystore"
    echo "Release keystore does not match the original signing store." >&2
    exit 1
fi

# Validate the store password and alias without printing key material.
keytool -list -keystore "$keystore" -storepass:env RELEASE_STORE_PASSWORD -alias key0 >/dev/null
printf 'RELEASE_KEYSTORE_PATH=%s\n' "$keystore" >> "$GITHUB_ENV"
