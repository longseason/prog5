#!/bin/sh
# Compiles every program in this directory, runs it on SPIM and compares the
# output with the .expected file.  Usage, from the project directory:
#     sh tests/run/run.sh [exceptions.s]
# The default runtime is tests/runtime.s; on classes pass the course's
# exceptions.s instead.
RUNTIME=${1:-tests/runtime.s}
pass=0; fail=0
for c in tests/run/*.c tests/bubblesort.c tests/demo.c; do
  base=${c%.c}
  java Main.Main $c || { echo "FAIL (compile) $c"; fail=$((fail+1)); continue; }
  timeout 10 spim -exception_file $RUNTIME -file $base.s > $base.out 2>&1
  # SPIM prints a note with a garbled file name about the runtime's own main
  # label before the program runs, so only the end of the output is compared
  if [ -f $base.expected ]; then
    tail -c $(wc -c < $base.expected) $base.out > $base.out.tail
    mv $base.out.tail $base.out
  fi
  if [ ! -f $base.expected ] || cmp -s $base.out $base.expected; then
    echo "ok   $c"; pass=$((pass+1))
  else
    echo "FAIL $c"; diff $base.expected $base.out | head -10; fail=$((fail+1))
  fi
done
echo "$pass passed, $fail failed"
