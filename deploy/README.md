# QuickTix CI/CD & Production Deployment Guide

Pipeline architecture:
`GitHub` -> `Jenkins (Test, Build & Push ARM64)` -> `Docker Hub` -> `Ansible -> Oracle Cloud ARM VM (Docker Compose + In-VM MySQL/Mongo/Redis)` -> `DuckDNS + Nginx + Let's Encrypt HTTPS`

---

## 1. Oracle Cloud VM & Network Setup (`130.210.16.68`)
1. VM: `quicktix-production` (`VM.Standard.A1.Flex`, 2 OCPUs, 12 GB RAM, Ubuntu 24.04 ARM64).
2. In **Oracle Cloud Console -> Networking -> Virtual Cloud Networks -> Subnet -> Default Security List**, ensure **Ingress Rules** allow:
   - `TCP 22` (SSH)
   - `TCP 80` (HTTP — needed for Let's Encrypt ACME challenge & HTTP->HTTPS redirect)
   - `TCP 443` (HTTPS)
3. In **DuckDNS** (`https://www.duckdns.org`), point your subdomain (e.g., `quicktix-app.duckdns.org`) to `130.210.16.68` and copy your DuckDNS token.

---

## 2. One-Time VM Provisioning with Ansible
Copy the example files locally (the real files are gitignored):
```bash
cp deploy/ansible/inventory.ini.example deploy/ansible/inventory.ini
cp deploy/ansible/group_vars/all.yml.example deploy/ansible/group_vars/all.yml
```
Fill in `130.210.16.68`, your SSH key path, `duckdns_subdomain`, `duckdns_token`, and `certbot_email`, then run:
```bash
ANSIBLE_CONFIG=deploy/ansible/ansible.cfg \
  ansible-playbook -i deploy/ansible/inventory.ini deploy/ansible/provision.yml
```
This installs Docker, Docker Compose, Nginx, and Certbot, opens ports `22`/`80`/`443` in UFW + Oracle `iptables`, schedules DuckDNS updates every 5 minutes, configures the Nginx reverse proxy (`templates/quicktix.nginx.conf.j2`), and provisions a Let's Encrypt SSL certificate for `https://<subdomain>.duckdns.org`.

---

## 3. Jenkins Setup
Install Docker (with `buildx`), JDK 17/21, Node.js, and Ansible on the Jenkins agent, then create these Jenkins credentials:
1. **`dockerhub-creds`** (*Username with password*): Your Docker Hub username and Access Token.
2. **`oracle-vm-ssh`** (*SSH Username with private key*): Username `ubuntu` and the Oracle VM private SSH key.
3. **`quicktix-prod-env`** (*Secret file*): A filled-in copy of `deploy/.env.prod.example` containing your in-VM DB passwords (`MYSQL_ROOT_PASSWORD`, `MONGO_PASSWORD`, `REDIS_PASSWORD`), `JWT_SECRET`, TMDB, Cloudinary, and Razorpay secrets.

> **ARM64 Note:** Since `130.210.16.68` is `aarch64` (`linux/arm64`), if Jenkins runs on an `x86_64` (`amd64`) machine, enable `TARGET_PLATFORM=linux/arm64` (default in `Jenkinsfile`) with QEMU/buildx (`docker run --privileged --rm tonistiigi/binfmt --install arm64`).

---

## 4. Routing & Databases Summary (Oracle VM)
| Path / Service | Target |
| :--- | :--- |
| `/auth/**`, `/movies/**`, `/cities/**`, `/genres/**`, `/languages/**`, `/admin/tmdb/**` | `127.0.0.1:8081` (`platform-service`) |
| `/theatres/**`, `/screens/**`, `/owners/**`, `/api/shows/**`, `/layouts/**`, `/seats/**`, `/seat-availability/**`, `/api/show-seat/**`, `/ws/**` | `127.0.0.1:8083` (`theatre-operations-service`) |
| `/bookings/**`, `/payments/**` | `127.0.0.1:8089` (`ticketing-service`) |
| `/` | `127.0.0.1:3000` (`frontend`) |
| MySQL (`3306`), MongoDB (`27017`), Redis (`6379`) | Internal `quicktix-net` Docker bridge only (not exposed publicly) |
