#!/bin/sh
set -eu
base=src/main/java/com/yufan/secondmall
extra=
case "$2" in
  conflict) src=common/exception/StateTransitionException; check=ConflictCheck; extra=$base/common/exception/BizException.java ;;
  registration) src=user/validation/RegistrationInput; check=RegistrationCheck ;;
  itemstate) src=item/manager/ItemTransitions; check=ItemStateCheck ;;
  idempotency) src=common/idempotency/IdempotentGuard; check=GuardCheck ;;
  *) exit 2 ;;
esac
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
javac --release 17 -proc:none -encoding UTF-8 -d "$out" $extra "$base/$src.java" "checks/$check.java"
case "$1" in
  compile) ;;
  test) java -cp "$out" "$check" ;;
  mysql) java -cp "$out:$3" "$check" mysql ;;
  *) exit 2 ;;
esac
