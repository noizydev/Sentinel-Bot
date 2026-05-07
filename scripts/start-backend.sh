#!/bin/bash
set -e

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
PROJECT_ROOT="$(dirname "$SCRIPT_DIR")"
BACKEND_DIR="$PROJECT_ROOT/backend"
ENV_FILE="$BACKEND_DIR/.env"

# Java + Maven setup
export JAVA_HOME="$HOME/.local/jdk"
export PATH="$JAVA_HOME/bin:$HOME/.local/maven/bin:$PATH"

echo "=== Sentinel Bot — Backend ==="
echo "Java: $(java -version 2>&1 | head -1)"
echo "Maven: $(mvn --version 2>&1 | head -1)"

# Load .env file
if [ -f "$ENV_FILE" ]; then
  export $(grep -v '^#' "$ENV_FILE" | grep -v '^$' | xargs)
  echo "Loaded env from $ENV_FILE"
else
  echo "WARNING: $ENV_FILE not found"
fi

# Check MySQL
echo "Checking MySQL..."
mysql -u "${DB_USERNAME:-sentinel}" -p"${DB_PASSWORD:-SentinelBot@2024}" sentinel_bot \
  -e "SELECT 'MySQL OK' AS status;" 2>/dev/null || {
  echo "ERROR: Cannot connect to MySQL. Make sure MySQL is running:"
  echo "  sudo service mysql start"
  exit 1
}

echo "Starting backend on http://localhost:8080 ..."
cd "$BACKEND_DIR"
mvn spring-boot:run -q \
  -Dspring-boot.run.jvmArguments="-DDISCORD_CLIENT_ID=${DISCORD_CLIENT_ID:-CHANGE_ME} -DDISCORD_CLIENT_SECRET=${DISCORD_CLIENT_SECRET:-CHANGE_ME}"
