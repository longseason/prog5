package Tree;
import Temp.Temp;
import Temp.Label;

// C has l-values of different sizes, so a memory access records how many
// bytes it reads or writes: 1 for char, 4 (one word) for everything else.
public class MEM extends Exp {
  public Exp exp;
  public int size;
  public MEM(Exp e) {this(e, 4);}
  public MEM(Exp e, int s) {exp=e; size=s;}
  public ExpList kids() {return new ExpList(exp,null);}
  public Exp build(ExpList kids) {
    return new MEM(kids.head, size);
  }
}
