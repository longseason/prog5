/* Short program for the demo video. Each line in main uses one of the
   changes we made to the intermediate code or instruction selection. */
fun void print(char*);
fun void printi(int);

struct Point { int x; int y; }

var int calls = 0;
var char[6] word = {'h', 'e', 'l', 'l', 'o', '\0'};

fun int sum6(int a, int b, int c, int d, int e, int f) {
  calls++;
  return a + b + c + d + e + f;
}

fun int main() {
  var int a = 17;
  var int n = -7;
  var Point p = {3, 4};
  var int[5] nums = {10, 20, 30, 40, 50};

  word[0] = 'j';                    /* one byte: sb */
  print(word); print("\n");         /* jello */
  printi(a % 5); print(" ");        /* 2: MOD becomes rem */
  printi(n / 2); print("\n");       /* -3: div, not a shift */
  printi(nums[2] + p.y); print(" ");          /* 34: address math */
  printi(sum6(1, 2, 3, 4, 5, 6)); print(" "); /* 21: 5th and 6th args on the stack */
  printi(calls); print("\n");                 /* 1: global, by label */
  return 0;
}
