#!/usr/bin/env bash
set -e

cd -- "$(dirname -- "$0")"

if [[ -z ${DB_USER:-} ]]; then
    if ! IFS= read -r -p 'Usuario de MySQL: ' DB_USER || [[ -z $DB_USER ]]; then
        printf 'Introduce un usuario de MySQL para iniciar el backend.\n' >&2
        exit 1
    fi
fi

if [[ ! ${DB_PASSWORD+x} ]]; then
    if ! IFS= read -rs -p 'Contraseña de MySQL: ' DB_PASSWORD; then
        printf '\nNo se pudo leer la contraseña de MySQL.\n' >&2
        exit 1
    fi
    printf '\n'
fi

export DB_USER DB_PASSWORD
exec ./mvnw spring-boot:run "$@"
