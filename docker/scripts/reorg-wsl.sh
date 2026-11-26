#!/usr/bin/env bash
set -e
cd /home/zzb-ubuntu/campus-trade
mkdir -p docker/data docker/conf
shopt -s dotglob
mv data/* docker/data/
mv conf/* docker/conf/
rmdir data conf 2>/dev/null || true
echo "=== docker/data ==="
ls -la docker/data
echo "=== docker/conf ==="
ls -la docker/conf
echo "=== compose volume lines ==="
grep -n "volumes:" -A4 docker/docker-compose.yml | head -40
