/* Bubble sort with type errors, to show that they are reported */

fun void print(char*);
fun void printi(int);

var int[10] data = {64, 34, 25, 12, 22, 11, 90, 5, -3, 47};

fun void bubbleSort(int[] a, int len) {
  var int i;
  var int j;
  var char letter = 65;          /* an int is not a char */
  for (i = 0; i < len - 1; i++) {
    for (j = 0; j < len - 1 - i; j++) {
      if (a[j] > a[j + 1]) {
        swap(&a[j], &a[j + 1]);  /* swap is not declared */
      }
    }
  }
  return 0;                      /* a void function cannot return a value */
}

fun int main() {
  bubbleSort(data, "ten");       /* a string is not an int */
  return 0;
}
