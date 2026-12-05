/* Bubble sort -- the demo program for the final project */

fun void print(char*);
fun void printi(int);

var int[10] data = {64, 34, 25, 12, 22, 11, 90, 5, -3, 47};
var int n = 10;

fun void swap(int* a, int* b) {
  var int t = *a;
  *a = *b;
  *b = t;
}

fun void bubbleSort(int[] a, int len) {
  var int i;
  var int j;
  var int swapped;
  for (i = 0; i < len - 1; i++) {
    swapped = 0;
    for (j = 0; j < len - 1 - i; j++) {
      if (a[j] > a[j + 1]) {
        swap(&a[j], &a[j + 1]);
        swapped = 1;
      }
    }
    if (!swapped)
      break;
  }
}

fun void printArray(int[] a, int len) {
  var int i;
  for (i = 0; i < len; i++) {
    printi(a[i]);
    print(" ");
  }
  print("\n");
}

fun int main() {
  print("before: ");
  printArray(data, n);
  bubbleSort(data, n);
  print("after:  ");
  printArray(data, n);
  return 0;
}
