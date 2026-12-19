#!/usr/bin/env bash
# Signs app/src/main/assets/dictionary.json so the app only accepts updates
# published by the owner of the signing key.
#
# The private key lives OUTSIDE the repository (never commit it):
#   KEY="${ZEMEN_SIGNING_KEY:-$HOME/.zemen-signing/dictionary-key.pem}"
#
# Run after rebuilding the dictionary:   tools/sign_dictionary.sh
set -euo pipefail
cd "$(dirname "$0")/.."

KEY="${ZEMEN_SIGNING_KEY:-$HOME/.zemen-signing/dictionary-key.pem}"
DICT="app/src/main/assets/dictionary.json"

if [ ! -f "$KEY" ]; then
    echo "Signing key not found at $KEY" >&2
    exit 1
fi
if [ ! -f "$DICT" ]; then
    echo "Dictionary not found at $DICT" >&2
    exit 1
fi

tmp="$(mktemp)"
openssl dgst -sha256 -sign "$KEY" -out "$tmp" "$DICT"
base64 -w0 "$tmp" > "$DICT.sig"
rm -f "$tmp"
echo "Signed $DICT -> $DICT.sig"
