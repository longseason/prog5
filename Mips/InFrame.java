package Mips;

class InFrame extends Frame.Access {
  int offset;
  InFrame(int o) {
    offset = o;
  }

  public String toString() {
    return Integer.toString(offset);
  }

    // taken from skeleton code
    public Tree.Exp exp(Tree.Exp fp) {
    return new Tree.MEM
      (new Tree.BINOP(Tree.BINOP.PLUS, fp, new Tree.CONST(offset)));
  }
}
