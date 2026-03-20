# ☁️ Oracle Cloud Free Tier — Deployment Guide
## Product Listing (Spring Boot + Thymeleaf)

**Permanently free. No spin-down. Full root access.**

---

## Step 1 — Create Oracle Cloud Account

1. Go to **https://cloud.oracle.com** → Sign Up
2. Use a real email + credit/debit card *(only for identity verification — you will NOT be charged)*
3. Choose **"Always Free"** resources throughout

---

## Step 2 — Create a Free VM Instance

1. Login → **Compute → Instances → Create Instance**
2. Configure:

| Setting | Value |
|---------|-------|
| Name | `product-listing-vm` |
| Image | **Oracle Linux 8** (default) |
| Shape | **VM.Standard.A1.Flex** (Always Free — ARM) or **VM.Standard.E2.1.Micro** |
| OCPU | 1 (free) |
| Memory | 6 GB (free on A1) |
| Boot Volume | 47 GB (free) |

3. **SSH Keys** — click "Generate SSH Key Pair" → **Download both keys**
   - Save `ssh-key-XXXX.key` (private key) safely on your machine
4. Click **Create**
5. Wait ~2 minutes for the VM to show **Running**
6. Copy the **Public IP address** (e.g. `129.153.xx.xx`)

---

## Step 3 — Open Port 8080 in Oracle Firewall (Security List)

Oracle has TWO firewalls — you must open BOTH:

### A) Oracle Security List (cloud firewall)
1. Click your VM → **Subnet** link → **Security List** → **Add Ingress Rule**
2. Add:

| Field | Value |
|-------|-------|
| Source CIDR | `0.0.0.0/0` |
| Protocol | TCP |
| Destination Port | `8080` |

3. Click **Add Ingress Rules**

### B) Optional — also add port 80 for Nginx (recommended)
Same steps, port `80` instead.

---

## Step 4 — SSH Into Your VM

```bash
# Fix key permissions (required on Mac/Linux)
chmod 400 ssh-key-XXXX.key

# Connect (replace with your actual IP)
ssh -i ssh-key-XXXX.key opc@129.153.xx.xx
```

On Windows use **PuTTY** or **Windows Terminal**.

---

## Step 5 — Upload Project Files

### Option A — Upload via SCP (from your machine)
```bash
# Upload the entire project folder
scp -i ssh-key-XXXX.key -r ./product-listing-oracle opc@129.153.xx.xx:~/

# Then SSH in:
ssh -i ssh-key-XXXX.key opc@129.153.xx.xx
cd ~/product-listing-oracle
```

### Option B — Clone from GitHub (recommended for future updates)
```bash
# SSH in first, then:
sudo dnf install git -y
git clone https://github.com/koala1123421-arch/product-listing.git
cd product-listing
```

---

## Step 6 — Run the Deploy Script

```bash
# Make scripts executable
chmod +x deploy.sh update.sh

# Run the full setup (installs Java, Maven, builds JAR, sets up systemd)
sudo ./deploy.sh
```

This will:
- Install Java 17 + Maven
- Build the Spring Boot JAR
- Open firewall port 8080
- Register the app as a **systemd service** (auto-starts on reboot)
- Start the app

---

## Step 7 — Access Your App

Open in browser:
```
http://YOUR_ORACLE_IP:8080
```

e.g. `http://129.153.xx.xx:8080`

---

## Step 8 (Optional) — Set Up Nginx on Port 80

```bash
# Install Nginx
sudo dnf install nginx -y

# Copy config
sudo cp nginx.conf /etc/nginx/conf.d/product-listing.conf

# Enable and start
sudo systemctl enable --now nginx

# Open port 80 in OS firewall
sudo firewall-cmd --permanent --add-service=http
sudo firewall-cmd --reload
```

Now your app is accessible at:
```
http://YOUR_ORACLE_IP        ← port 80 (no port number needed!)
```

---

## Useful Commands

```bash
# View live logs
journalctl -u product-listing -f

# Check status
systemctl status product-listing

# Restart app
sudo systemctl restart product-listing

# Stop app
sudo systemctl stop product-listing

# Redeploy after code changes
sudo ./update.sh
```

---

## Summary

| Feature | Value |
|---------|-------|
| VM | Oracle Linux 8, 1 OCPU, 6 GB RAM |
| Cost | **Permanently FREE** |
| Spin-down | **Never** — always running |
| Auto-restart | ✅ systemd restarts on crash/reboot |
| App URL | `http://YOUR_IP:8080` |
| With Nginx | `http://YOUR_IP` |
