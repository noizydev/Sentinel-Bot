#!/bin/bash
set -e

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
BOT_DIR="$(dirname "$SCRIPT_DIR")/bot"

echo "=== Sentinel Bot — Discord.js Bot ==="
echo "Node: $(node --version)"

cd "$BOT_DIR"

if [ ! -f ".env" ]; then
  echo "ERROR: $BOT_DIR/.env not found"
  echo "  Create it from .env.example and set DISCORD_BOT_TOKEN"
  exit 1
fi

# Check token is set
source .env
if [ "$DISCORD_BOT_TOKEN" = "CHANGE_ME" ] || [ -z "$DISCORD_BOT_TOKEN" ]; then
  echo "ERROR: DISCORD_BOT_TOKEN is not set in bot/.env"
  exit 1
fi

# Install deps if missing
if [ ! -d "node_modules" ]; then
  echo "Installing dependencies..."
  npm install --silent
fi

echo "Starting Discord bot..."
exec npx ts-node src/index.ts
