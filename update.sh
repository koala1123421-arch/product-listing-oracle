#!/bin/bash
# ============================================================
# Run this to redeploy after pushing code changes:
#   sudo ./update.sh
# ============================================================

set -e
APP_NAME="product-listing"
APP_DIR="/opt/$APP_NAME"

echo "Stopping service..."
systemctl stop $APP_NAME

echo "Rebuilding JAR..."
cd $APP_DIR/source
git pull origin main          # pulls latest from GitHub
mvn clean package -DskipTests -q
cp target/*.jar $APP_DIR/app.jar

echo "Restarting service..."
systemctl start $APP_NAME
systemctl status $APP_NAME --no-pager

echo "✅ Update complete! Logs: journalctl -u $APP_NAME -f"
