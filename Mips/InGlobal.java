package Mips;
import Temp.Label;

// a global variable: a word (or block of words) in the .data segment,
// addressed by its label rather than by an offset from the frame pointer
class InGlobal extends Frame.Access {
  Label label;
  InGlobal(Label l) {
    label = l;
  }

  public String toString() {
    return label.toString();
  }

  public Tree.Exp exp(Tree.Exp fp) {
    return new Tree.MEM(new Tree.NAME(label));
  }
}
