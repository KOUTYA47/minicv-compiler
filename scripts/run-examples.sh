#!/usr/bin/env bash
# examples/*.c をコンパイルし，SEP3 のアセンブラとシミュレータで実行して
# examples/expected.tsv の出力と比べる．
# SEP3 のアセンブラとシミュレータはこのリポジトリには入れていない．
#   SEP3_ASM_JAR=sep3asm.jar SEP3_SIM_JAR=sep3simurator.jar scripts/run-examples.sh
set -euo pipefail
cd "$(dirname "$0")/.."

: "${SEP3_ASM_JAR:?SEP3_ASM_JAR を指定してください}"
: "${SEP3_SIM_JAR:?SEP3_SIM_JAR を指定してください}"

[ -f target/minicv.jar ] || mvn -q -B package -DskipTests
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
javac -d "$tmp" -cp "$SEP3_SIM_JAR" tools/sep3run/Sep3Run.java

pass=0
fail=0
while IFS=$'\t' read -r prog in expected; do
  [[ -z "$prog" || "$prog" == \#* ]] && continue
  f="$tmp/${prog%.c}"
  java -jar target/minicv.jar "examples/$prog" "$f.s" 2>/dev/null
  java -jar "$SEP3_ASM_JAR" -b "$f.s" > "$f.bin" 2>/dev/null
  # shellcheck disable=SC2086
  out=$(java -Djava.awt.headless=true -cp "$SEP3_SIM_JAR:$tmp" Sep3Run "$f.bin" $in | tr '\n' ' ' | sed 's/ $//')
  if [[ "$out" == "$expected" ]]; then
    pass=$((pass + 1))
    printf 'PASS  %-16s in=[%s] out=[%s]\n' "$prog" "$in" "$out"
  else
    fail=$((fail + 1))
    printf 'FAIL  %-16s in=[%s] expected=[%s] out=[%s]\n' "$prog" "$in" "$expected" "$out"
  fi
done < examples/expected.tsv

echo "---- $pass passed, $fail failed"
[[ $fail -eq 0 ]]
