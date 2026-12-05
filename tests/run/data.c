/* chars and strings, arrays, structs, unions, enums, globals */
fun void print(char*);
fun void printi(int);

struct Point { int x; int y; }
struct Rect { Point lo; Point hi; char tag; }
union Value { int i; char c; }
enum Color { RED, GREEN = 5, BLUE }

fun void show(int v) {
  printi(v);
  print(" ");
}

/* print one character with print(): a two-byte string */
var char[2] buf;
fun void printc(char c) {
  buf[0] = c;
  buf[1] = '\0';
  print(buf);
}

fun int square(int v) {
  return v * v;
}

var int g = square(7);          /* a global initialized by a call */
var Point origin = {3, 4};
var int[3][4] grid;
var char[6] word = {'h', 'e', 'l', 'l', 'o', '\0'};

/* strings are arrays of bytes */
fun int length(char* s) {
  var int n = 0;
  while (s[n] != '\0')
    n++;
  return n;
}

fun int area(Rect* r) {
  return (r->hi.x - r->lo.x) * (r->hi.y - r->lo.y);
}

fun void move(Point* p, int dx, int dy) {
  p->x += dx;
  p->y += dy;
}

fun int main() {
  var int i;
  var int j;
  var Rect r = {{1, 2}, {5, 10}, 'R'};
  var Point p;
  var Point q;
  var Point[3] pts;
  var Value v;
  var char c = 'A';
  var char* s = "compiler";

  show(g);                      /* 49 */
  show(origin.x + origin.y);    /* 7 */
  show(length(s));              /* 8 */
  show(length(word));           /* 5 */
  printc(s[0]); printc(word[1]); printc(c); print(" ");   /* ceA */
  word[0] = 'j';
  print(word); print(" ");      /* jello */
  print("\n");

  for (i = 0; i < 3; i++)
    for (j = 0; j < 4; j++)
      grid[i][j] = i * 10 + j;
  show(grid[2][3]);             /* 23 */
  show(grid[1][0] + grid[0][2]);   /* 12 */

  show(area(&r));               /* 4 * 8 = 32 */
  printc(r.tag); print(" ");    /* R */
  p.x = 1; p.y = 2;
  move(&p, 10, 20);
  show(p.x); show(p.y);         /* 11 22 */
  q = p;                        /* struct copy */
  q.x = 0;
  show(p.x); show(q.y);         /* 11 22 */
  for (i = 0; i < 3; i++) {
    pts[i].x = i;
    pts[i].y = i * i;
  }
  show(pts[2].x + pts[2].y);    /* 6 */
  print("\n");

  v.i = 65;
  printc(v.c); print(" ");      /* A: union members overlap */
  show(RED); show(GREEN); show(BLUE);   /* 0 5 6 */
  show(sizeof(int)); show(sizeof(char)); show(sizeof(Point));  /* 4 1 8 */
  print("\n");
  return 0;
}
