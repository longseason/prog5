/* every statement form */
fun void print(char*);
fun void printi(int);

fun void show(int v) {
  printi(v);
  print(" ");
}

fun int classify(int n) {
  if (n < 0)
    return -1;
  else if (n == 0)
    return 0;
  else
    return 1;
}

fun int main() {
  var int i;
  var int j;
  var int sum;

  show(classify(-5)); show(classify(0)); show(classify(7));
  print("\n");

  /* while with break */
  i = 0;
  while (1) {
    if (i == 4) break;
    show(i);
    i++;
  }
  print("\n");

  /* for with continue: odd numbers below 10 */
  for (i = 0; i < 10; i++) {
    if (i % 2 == 0) continue;
    show(i);
  }
  print("\n");

  /* do-while runs at least once */
  i = 100;
  do { show(i); i++; } while (i < 3);
  print("\n");

  /* nested loops: break only leaves the inner loop */
  sum = 0;
  for (i = 0; i < 4; i++)
    for (j = 0; j < 10; j++) {
      if (j > i) break;
      sum += j;
    }
  show(sum);                    /* 0+1+3+6 = 10 */

  /* do-while with continue goes to the test */
  i = 0; sum = 0;
  do {
    i++;
    if (i == 3) continue;
    sum += i;
  } while (i < 5);
  show(sum);                    /* 1+2+4+5 = 12 */

  /* for with missing parts */
  i = 0;
  for (;;) { i++; if (i >= 6) break; }
  show(i);                      /* 6 */

  /* goto and labels */
  i = 0;
again:
  i++;
  if (i < 3) goto again;
  show(i);                      /* 3 */
  goto done;
  show(999);
done:
  ;
  print("\n");
  return 0;
}
