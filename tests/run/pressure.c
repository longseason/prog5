/* many values live at the same time */
fun void print(char*);
fun void printi(int);

fun int many(int a) {
  var int v1 = a + 1;   var int v2 = a + 2;   var int v3 = a + 3;
  var int v4 = a + 4;   var int v5 = a + 5;   var int v6 = a + 6;
  var int v7 = a + 7;   var int v8 = a + 8;   var int v9 = a + 9;
  var int v10 = a + 10; var int v11 = a + 11; var int v12 = a + 12;
  var int v13 = a + 13; var int v14 = a + 14; var int v15 = a + 15;
  var int v16 = a + 16; var int v17 = a + 17; var int v18 = a + 18;
  var int v19 = a + 19; var int v20 = a + 20;
  return v1 + v2 + v3 + v4 + v5 + v6 + v7 + v8 + v9 + v10
       + v11 + v12 + v13 + v14 + v15 + v16 + v17 + v18 + v19 + v20;
}

fun int main() {
  printi(many(0));    /* 210 */
  print("\n");
  return 0;
}
