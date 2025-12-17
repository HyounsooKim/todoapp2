#!/usr/bin/env sh
# Minimal mvnw for *nix environments. On Windows, use mvnw.cmd.
BASEDIR=$(cd "$(dirname "$0")"; pwd -P)
exec "$BASEDIR/mvnw.cmd" "$@"
