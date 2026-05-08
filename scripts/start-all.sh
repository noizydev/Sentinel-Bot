#!/bin/bash
# Start all Sentinel Bot services in parallel (background processes)

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"

echo ""
echo "╔═══════════════════════════════════════╗"
echo "║     SENTINEL BOT — Starting Up        ║"
echo "╚═══════════════════════════════════════╝"
echo ""

# Kill anything already on ports 8080 and 3000
echo "[0/3] Stopping existing processes on ports 8080 and 3000..."
fuser -k 8080/tcp 2>/dev/null && echo "  Killed port 8080" || echo "  Port 8080 was free"
fuser -k 3000/tcp 2>/dev/null && echo "  Killed port 3000" || echo "  Port 3000 was free"
sleep 1

# Ensure MySQL is running
echo "[1/3] Checking MySQL..."
if ! service mysql status > /dev/null 2>&1; then
  echo "MySQL not running. Starting..."
  sudo service mysql start
fi
echo "  ✓ MySQL running"

# Start backend (in background, log to file)
echo "[2/3] Starting backend (http://localhost:8080)..."
nohup bash "$SCRIPT_DIR/start-backend.sh" > /tmp/sentinel-backend.log 2>&1 &
BACKEND_PID=$!
echo "  PID: $BACKEND_PID  (logs: /tmp/sentinel-backend.log)"

# Wait for backend to be ready
echo "  Waiting for backend..."
for i in {1..30}; do
  if curl -s http://localhost:8080/auth/login > /dev/null 2>&1; then
    echo "  ✓ Backend ready"
    break
  fi
  sleep 2
done

# Start frontend (in background)
echo "[3/3] Starting frontend (http://localhost:3000)..."
nohup bash "$SCRIPT_DIR/start-frontend.sh" > /tmp/sentinel-frontend.log 2>&1 &
FRONTEND_PID=$!
echo "  PID: $FRONTEND_PID  (logs: /tmp/sentinel-frontend.log)"

echo ""
echo "═══════════════════════════════════════"
echo "  Backend:  http://localhost:8080"
echo "  Frontend: http://localhost:3000"
echo ""
echo "  Logs:"
echo "    tail -f /tmp/sentinel-backend.log"
echo "    tail -f /tmp/sentinel-frontend.log"
echo ""
echo "  Stop all: kill $BACKEND_PID $FRONTEND_PID"
echo "═══════════════════════════════════════"
echo ""
echo "NOTE: Set DISCORD_CLIENT_ID and DISCORD_CLIENT_SECRET in"
echo "  backend/.env before using Discord OAuth2 login."
echo ""
