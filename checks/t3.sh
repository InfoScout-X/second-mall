#!/bin/sh
set -eu
base=src/main/java/com/yufan/secondmall
case "$2" in
  itemstate) src=item/manager/ItemTransitions; check=ItemStateCheck ;;
  idempotency) src=common/idempotency/IdempotentGuard; check=GuardCheck ;;
  *) exit 2 ;;
esac
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
javac --release 17 -proc:none -encoding UTF-8 -d "$out" "$base/$src.java" "checks/$check.java"
case "$1" in
  compile) ;;
  test) java -cp "$out" "$check" ;;
  mysql) java -cp "$out:$3" "$check" mysql ;;
  *) exit 2 ;;
esac
