#!/bin/bash
# ============================================================
# Oracle Cloud Free Tier — Spring Boot Auto-Deploy Script
# Run this ONCE on your fresh Oracle VM as:
#   chmod +x deploy.sh && sudo ./deploy.sh
# ============================================================

set -e
APP_NAME="product-listing"
APP_DIR="/opt/$APP_NAME"
JAR_NAME="app.jar"
SERVICE_FILE="/etc/systemd/system/$APP_NAME.service"

echo "============================================"
echo " Product Listing — Oracle Cloud Setup"
echo "============================================"

# ── 1. System update ──────────────────────────────────────
echo "[1/6] Updating system packages..."
dnf update -y -q

# ── 2. Install Java 17 ────────────────────────────────────
echo "[2/6] Installing Java 17..."
dnf install -y java-17-openjdk java-17-openjdk-devel -q
java -version

# ── 3. Install Maven ──────────────────────────────────────
echo "[3/6] Installing Maven..."
dnf install -y maven -q
mvn -version

# ── 4. Build the JAR ──────────────────────────────────────
echo "[4/6] Building Spring Boot JAR..."
mkdir -p $APP_DIR
cp -r . $APP_DIR/source
cd $APP_DIR/source
mvn clean package -DskipTests -q
cp target/*.jar $APP_DIR/$JAR_NAME
echo "JAR built → $APP_DIR/$JAR_NAME"

# ── 5. Open firewall port 8080 ────────────────────────────
echo "[5/6] Opening firewall port 8080..."
firewall-cmd --permanent --add-port=8080/tcp
firewall-cmd --reload

# ── 6. Create systemd service (auto-start on reboot) ──────
echo "[6/6] Creating systemd service..."
cat > $SERVICE_FILE << SERVICE
[Unit]
Description=Product Listing Spring Boot App
After=network.target

[Service]
Type=simple
User=root
WorkingDirectory=$APP_DIR
ExecStart=/usr/bin/java -jar $APP_DIR/$JAR_NAME --server.port=8080
Restart=on-failure
RestartSec=10
StandardOutput=journal
StandardError=journal
SyslogIdentifier=$APP_NAME

[Install]
WantedBy=multi-user.target
SERVICE

systemctl daemon-reload
systemctl enable $APP_NAME
systemctl start $APP_NAME

echo ""
echo "============================================"
echo " ✅ Deployment complete!"
echo " App running at: http://$(curl -s ifconfig.me):8080"
echo " Check logs: journalctl -u $APP_NAME -f"
echo " Stop app:   systemctl stop $APP_NAME"
echo " Restart:    systemctl restart $APP_NAME"
echo "============================================"
