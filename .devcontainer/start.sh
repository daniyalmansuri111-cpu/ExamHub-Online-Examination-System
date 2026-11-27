#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/../Django-MongoDB"
if [ ! -x .venv/bin/python ] || [ ! -f .env ]; then
  bash ../.devcontainer/setup.sh
fi
if [ -f /tmp/examhub-demo.pid ] && kill -0 "$(cat /tmp/examhub-demo.pid)" 2>/dev/null; then
  exit 0
fi
.venv/bin/python seed_demo.py
nohup .venv/bin/python manage.py runserver 0.0.0.0:8000 --noreload >/tmp/examhub-demo.log 2>&1 </dev/null &
echo $! >/tmp/examhub-demo.pid
for i in $(seq 1 30); do
  if curl -fsS http://127.0.0.1:8000/health/ >/dev/null 2>&1; then
    echo "ExamHub ready on port 8000"
    exit 0
  fi
  sleep 1
done
cat /tmp/examhub-demo.log
exit 1
