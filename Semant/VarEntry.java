package Semant;

public class VarEntry extends Entry {
  Translate.Access access;
  public Types.Type ty;
  // the value of an enum constant (null for a real variable)
  Integer constant;
  // a parameter: a struct parameter holds the address of the caller's struct
  boolean isParam = false;
  VarEntry(Types.Type t) {
    ty = t;
  }
  VarEntry(Translate.Access a, Types.Type t) {
    access = a;
    ty = t;
  }
}
