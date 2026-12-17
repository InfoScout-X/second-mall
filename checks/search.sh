#!/bin/sh
set -eu
src=src/main/java/com/yufan/secondmall/item
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
set -- "${1:?compile or test}" PriceRange
if test -f "$src/query/ItemFilters.java"; then set -- "$@" ItemFilters; fi
if test -f "$src/query/ItemSearchQuery.java"; then set -- "$@" ItemSearchQuery; fi
mode=$1
shift
checks=
for name do checks="$checks checks/${name}Check.java"; done
javac -encoding UTF-8 -proc:none -d "$out" "$src/validation/ListingInput.java" "$src"/query/*.java $checks
if test "$mode" = test; then
    for name do java -cp "$out" "${name}Check"; done
fi
