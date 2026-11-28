#!/usr/bin/env bash
set -euo pipefail
cd -- "$(dirname -- "${BASH_SOURCE[0]}")"

command -v docker >/dev/null 2>&1 || { echo 'Docker is required.' >&2; exit 1; }
docker info --format '{{.ServerVersion}}' >/dev/null

if [[ ! -e .env ]]; then
    app_password=$(od -An -N32 -tx1 /dev/urandom | tr -d ' \n')
    root_password=$(od -An -N32 -tx1 /dev/urandom | tr -d ' \n')
    [[ ${#app_password} -eq 64 && ${#root_password} -eq 64 ]] || { echo 'Credential generation failed.' >&2; exit 1; }
    (
        umask 077
        set -C
        printf 'MYSQL_USER=vipgolf\nMYSQL_PASSWORD=%s\nMYSQL_ROOT_PASSWORD=%s\n' "$app_password" "$root_password" > .env
    )
    echo 'Created local .env with generated database credentials.'
else
    echo 'Using existing .env without changes.'
fi

docker compose up --build -d
echo 'Containers started. Check startup with: docker compose logs -f vip-golf-app'
