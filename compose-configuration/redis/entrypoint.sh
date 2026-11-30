#!/bin/sh
set -eu

redis-server "$@" &
redis_server_pid=$!

shutdown_redis() {
  kill -TERM "$redis_server_pid" 2>/dev/null || true
  wait "$redis_server_pid" 2>/dev/null || true
}
trap shutdown_redis TERM INT

until redis-cli ping 2>/dev/null | grep -q PONG; do
  if ! kill -0 "$redis_server_pid" 2>/dev/null; then
    exit 1
  fi
  sleep 0.2
done

redis-cli -x FUNCTION LOAD REPLACE < /opt/redis/counter_operations.lua

wait "$redis_server_pid"
