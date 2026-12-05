/* functions: recursion, forward references, many arguments, escaping parameters */
fun void print(char*);
fun void printi(int);

fun void show(int v) {
  printi(v);
  print(" ");
}

fun int fact(int n) {
  if (n <= 1) return 1;
  return n * fact(n - 1);
}

fun int fib(int n) {
  return n < 2 ? n : fib(n - 1) + fib(n - 2);
}

/* called before it is defined */
fun int isEven(int n) {
  if (n == 0) return 1;
  return isOdd(n - 1);
}

fun int isOdd(int n) {
  if (n == 0) return 0;
  return isEven(n - 1);
}

/* more than four arguments: the rest go on the stack */
fun int seven(int a, int b, int c, int d, int e, int f, int g) {
  return a + 2*b + 3*c + 4*d + 5*e + 6*f + 7*g;
}

/* a parameter whose address is taken lives in memory */
fun void set(int* p, int v) {
  *p = v;
}

fun int escapes(int a, int b) {
  set(&a, a + 10);
  set(&b, b * 2);
  return a + b;
}

/* a call in an argument, and arguments that are calls */
fun int add(int a, int b) {
  return a + b;
}

fun int main() {
  show(fact(10));               /* 3628800 */
  show(fib(15));                /* 610 */
  show(isEven(10));             /* 1 */
  show(isOdd(7));               /* 1 */
  show(seven(1, 2, 3, 4, 5, 6, 7));   /* 1+4+9+16+25+36+49 = 140 */
  show(escapes(1, 5));          /* 11 + 10 = 21 */
  show(add(add(1, 2), add(fact(3), seven(1,1,1,1,1,1,1))));  /* 3 + 6 + 28 = 37 */
  print("\n");
  return 0;
}
