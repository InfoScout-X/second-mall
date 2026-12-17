#!/bin/sh
set -eu
mode=${1:?compile or test}
target=${2:?module or all}
root=src/main/java/com/yufan/secondmall
m=$root/trade/manager
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
case "$target" in
  pricing|payment|refund|all) ;;
  *) exit 2 ;;
esac
if [ "$target" = all ] && [ ! -f "$m/OrderAmountCalculator.java" ] &&
   [ ! -f "$m/PaymentAmountVerifier.java" ] && [ ! -f "$m/RefundAmountCalculator.java" ]; then
    for p in "$root/common/exception/BizException.java" "$root/trade/dto/OrderAmountDTO.java" "$root/trade/bo/OrderAmountBO.java"; do
        if [ -e "$p" ]; then echo "Incomplete order amount implementation"; exit 1; fi
    done
    exit 0
fi
set -- "$root/common/exception/BizException.java" "$root/trade/dto/OrderAmountDTO.java" "$root/trade/bo/OrderAmountBO.java" "$m/OrderAmountCalculator.java" checks/AmountChecks.java checks/PricingCheck.java
classes=PricingCheck
if [ "$target" = payment ] || [ -f "$m/PaymentAmountVerifier.java" ]; then
    set -- "$@" "$m/PaymentAmountVerifier.java" checks/PaymentCheck.java
    classes="$classes PaymentCheck"
fi
if [ "$target" = refund ] || [ -f "$m/RefundAmountCalculator.java" ]; then
    set -- "$@" "$m/RefundAmountCalculator.java" checks/RefundCheck.java
    classes="$classes RefundCheck"
fi
javac --release 17 -encoding UTF-8 -proc:none -d "$out" "$@"
if [ "$mode" = test ]; then
    for c in $classes; do java -cp "$out" "$c"; done
fi
