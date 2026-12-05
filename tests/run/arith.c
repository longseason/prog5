/* arithmetic, bitwise, assignment and logical operators */
fun void print(char*);
fun void printi(int);

var int calls = 0;

fun int bump(int v) {
  calls++;
  return v;
}

fun void show(int v) {
  printi(v);
  print(" ");
}

fun int main() {
  var int a = 17;
  var int b = 5;
  var int x;
  show(a + b * 2);          /* 27 */
  show((a + b) * 2);        /* 44 */
  show(a - b - 3);          /* 9 */
  show(a / b);              /* 3 */
  show(a % b);              /* 2 */
  show(-7 / 2);             /* -3: C rounds toward zero */
  show(-7 % 2);             /* -1 */
  show(a << 2);             /* 68 */
  show(-16 >> 2);           /* -4: >> on int is arithmetic */
  show(a & b);              /* 1 */
  show(a | b);              /* 21 */
  show(a ^ b);              /* 20 */
  show(~a);                 /* -18 */
  show(-a);                 /* -17 */
  show(a > b);              /* 1 */
  show(a == b);             /* 0 */
  show(!a);                 /* 0 */
  print("\n");
  x = 10;
  x += 5;  show(x);         /* 15 */
  x -= 3;  show(x);         /* 12 */
  x *= 4;  show(x);         /* 48 */
  x /= 5;  show(x);         /* 9 */
  x %= 4;  show(x);         /* 1 */
  x <<= 3; show(x);         /* 8 */
  x >>= 1; show(x);         /* 4 */
  x |= 3;  show(x);         /* 7 */
  x &= 5;  show(x);         /* 5 */
  x ^= 1;  show(x);         /* 4 */
  print("\n");
  show(x++);                /* 4 */
  show(x);                  /* 5 */
  show(++x);                /* 6 */
  show(x--);                /* 6 */
  show(--x);                /* 4 */
  a = b = 9;
  show(a); show(b);         /* 9 9 */
  print("\n");
  /* && and || only evaluate the right side when needed */
  calls = 0;
  if (bump(0) && bump(1)) show(100);
  if (bump(1) || bump(1)) show(200);    /* 200 */
  if (bump(1) && bump(0)) show(300);
  show(calls);                          /* 1 + 1 + 2 = 4 */
  show(a > 3 ? 1 : 2);                  /* 1 */
  show(a < 3 ? 1 : a < 10 ? 2 : 3);     /* 2 */
  x = (a = 1, a + 41);
  show(x);                              /* 42 */
  print("\n");
  return 0;
}
