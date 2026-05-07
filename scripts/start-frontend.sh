#!/bin/bash
set -e

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
FRONTEND_DIR="$(dirname "$SCRIPT_DIR")/frontend"

echo "=== Sentinel Bot — Frontend ==="
echo "Node: $(node --version)"

cd "$FRONTEND_DIR"

# Install deps if node_modules missing
if [ ! -d "node_modules" ]; then
  echo "Installing dependencies..."
  npm install --silent
fi

echo "Starting frontend on http://localhost:3000 ..."
exec npx vite --port 3000
