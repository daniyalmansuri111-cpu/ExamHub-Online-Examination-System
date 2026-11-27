#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/../Django-MongoDB"
python -m venv .venv
.venv/bin/python -m pip install -r requirements.txt
if [ ! -f .env ]; then
  umask 077
  printf 'DEBUG=True\nMONGODB_URI=mongodb://mongo:27017/\nMONGODB_DATABASE=examhub_demo\nSECRET_KEY=%s\n' "$(.venv/bin/python -c 'import secrets; print(secrets.token_urlsafe(48))')" > .env
fi
.venv/bin/python manage.py check
.venv/bin/python seed_demo.py
