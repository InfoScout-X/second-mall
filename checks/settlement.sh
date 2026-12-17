#!/bin/sh
set -eu
src=src/main/java/com/yufan/secondmall
m=$src/trade/manager
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
mode=$1
target=$2
set -- "$src/common/exception/BizException.java" "$m/OrderTransitions.java" checks/TransitionCheck.java
case "$target" in
  settlement) set -- "$@" "$m/PaymentSettlement.java" "$src/trade/bo/OrderAmountBO.java" "$m/PaymentAmountVerifier.java" checks/SettlementDbCheck.java ;;
  transition) ;;
  *) exit 2 ;;
esac
javac --release 17 -encoding UTF-8 -proc:none -d "$out" "$@"
if [ "$mode" = test ]; then
    java -cp "$out" TransitionCheck
    if [ "$target" = settlement ]; then
        sh checks/amounts.sh test all
        java -cp "$out" SettlementDbCheck offline
    fi
fi
