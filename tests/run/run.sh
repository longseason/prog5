#!/bin/sh
# Compiles every program in this directory, runs it on SPIM and compares the
# output with the .expected file.  Usage, from the project directory:
#     sh tests/run/run.sh [exceptions.s]
# The default runtime is tests/runtime.s; on classes pass the course's
# exceptions.s instead. SPIM always prints a "Label is defined for the second
# time" line for the runtime's own main, so that line is ignored.
RUNTIME=${1:-tests/runtime.s}
pass=0; fail=0
for c in tests/run/*.c tests/bubblesort.c tests/demo.c; do
  base=${c%.c}
  java Main.Main $c || { echo "FAIL (compile) $c"; fail=$((fail+1)); continue; }
  timeout 10 spim -exception_file $RUNTIME -file $base.s 2>&1 | sed '1,/^Loaded:/d' |
    grep -v "^spim: (parser) Label is defined for the second time on line [0-9]* of file [^ ]*$" > $base.out
  if [ ! -f $base.expected ] || cmp -s $base.out $base.expected; then
    echo "ok   $c"; pass=$((pass+1))
  else
    echo "FAIL $c"; diff $base.expected $base.out | head -10; fail=$((fail+1))
  fi
done
echo "$pass passed, $fail failed"
