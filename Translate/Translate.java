package Translate;
import Symbol.Symbol;
import Tree.BINOP;
import Tree.CJUMP;
import Temp.Temp;
import Temp.Label;

// Translation of C to intermediate code.
//
// Conventions used by Semant when it calls these methods:
//  - A scalar l-value (int, char, pointer) is either a TEMP (a variable kept
//    in a register) or a MEM whose size is 1 for char and 4 otherwise.
//  - An aggregate (array or struct) is always represented by its address.
//    That makes arrays decay to pointers for free, and member access and
//    subscripting are just address arithmetic.
//  - C has no nested functions, so there is no static link: a function's
//    frame formals are exactly its parameters.
public class Translate {
  public Frame.Frame frame;
  public Translate(Frame.Frame f) {
    frame = f;
  }
  private Frag frags;

  private void addFrag(Frag frag) {
    frag.next = frags;
    frags = frag;
  }

  // a function body: run the statements, then fall into the label that
  // every return statement jumps to
  public void procEntryExit(Level level, Exp body, Label done) {
    Tree.Stm stm = SEQ(body == null ? null : body.unNx(), LABEL(done));
    ProcFrag frag = new ProcFrag(level.frame.procEntryExit1(stm), level.frame);
    addFrag(frag);
  }

  public Frag getResult() {
    return frags;
  }

  // ---------------------------------------------------------------------
  // small helpers for building trees

  private static Tree.Exp CONST(int value) {
    return new Tree.CONST(value);
  }
  private static Tree.Exp NAME(Label label) {
    return new Tree.NAME(label);
  }
  private static Tree.Exp TEMP(Temp temp) {
    return new Tree.TEMP(temp);
  }
  private static Tree.Exp BINOP(int binop, Tree.Exp left, Tree.Exp right) {
    return new Tree.BINOP(binop, left, right);
  }
  private static Tree.Exp MEM(Tree.Exp exp, int size) {
    return new Tree.MEM(exp, size);
  }
  private static Tree.Exp CALL(Tree.Exp func, Tree.ExpList args) {
    return new Tree.CALL(func, args);
  }
  private static Tree.Exp ESEQ(Tree.Stm stm, Tree.Exp exp) {
    if (stm == null)
      return exp;
    return new Tree.ESEQ(stm, exp);
  }

  private static Tree.Stm MOVE(Tree.Exp dst, Tree.Exp src) {
    return new Tree.MOVE(dst, src);
  }
  private static Tree.Stm UEXP(Tree.Exp exp) {
    return new Tree.UEXP(exp);
  }
  private static Tree.Stm JUMP(Label target) {
    return new Tree.JUMP(target);
  }
  private static Tree.Stm SEQ(Tree.Stm left, Tree.Stm right) {
    if (left == null)
      return right;
    if (right == null)
      return left;
    return new Tree.SEQ(left, right);
  }
  private static Tree.Stm LABEL(Label label) {
    return new Tree.LABEL(label);
  }

  private static Tree.ExpList ExpList(Tree.Exp head, Tree.ExpList tail) {
    return new Tree.ExpList(head, tail);
  }
  private static Tree.ExpList ExpList(ExpList exp) {
    if (exp == null)
      return null;
    return ExpList(exp.head.unEx(), ExpList(exp.tail));
  }

  // a + c, folding constants so that a[3] or s.f on a frame variable
  // becomes a single MEM(+ FP CONST)
  private static Tree.Exp plus(Tree.Exp a, int c) {
    if (c == 0)
      return a;
    if (a instanceof Tree.CONST)
      return CONST(((Tree.CONST)a).value + c);
    if (a instanceof Tree.BINOP) {
      Tree.BINOP b = (Tree.BINOP)a;
      if (b.binop == BINOP.PLUS && b.right instanceof Tree.CONST)
        return BINOP(BINOP.PLUS, b.left,
                     CONST(((Tree.CONST)b.right).value + c));
    }
    return BINOP(BINOP.PLUS, a, CONST(c));
  }

  // e * c for pointer arithmetic
  private static Tree.Exp times(Tree.Exp e, int c) {
    if (c == 1)
      return e;
    if (e instanceof Tree.CONST)
      return CONST(((Tree.CONST)e).value * c);
    return BINOP(BINOP.MUL, e, CONST(c));
  }

  // ---------------------------------------------------------------------
  // expressions

  public Exp Error() {
    return new Ex(CONST(0));
  }

  public Exp IntExp(int value) {
    return new Ex(CONST(value));
  }

  // string literals go in the .data segment; equal literals share a label
  private java.util.Hashtable strings = new java.util.Hashtable();
  public Exp StringExp(String lit) {
    String u = lit.intern();
    Label lab = (Label)strings.get(u);
    if (lab == null) {
      lab = new Label();
      strings.put(u, lab);
      addFrag(new DataFrag(frame.string(lab, u)));
    }
    return new Ex(NAME(lab));
  }

  // A global variable: a labeled block of words in the .data segment.
  public Access allocGlobal(Level globals, Symbol name, int words) {
    Label lab = new Label("G_" + name);
    addFrag(new DataFrag(frame.global(lab, words)));
    return new Access(globals, frame.allocGlobal(lab));
  }

  // A variable. Without a static link the access is always relative to the
  // frame pointer of the current function (or, for a global, to its label).
  //   size:      1 for char, 4 otherwise
  //   aggregate: arrays and structs evaluate to their address
  public Exp SimpleVar(Access access, int size, boolean aggregate) {
    Tree.Exp e = access.acc.exp(TEMP(access.home.frame.FP()));
    if (e instanceof Tree.MEM) {
      Tree.Exp addr = ((Tree.MEM)e).exp;
      if (aggregate)
        return new Ex(addr);
      return new Ex(MEM(addr, size));
    }
    return new Ex(e);                    // a variable kept in a register
  }

  // *p, and the common tail of p[i], s.f and p->f
  public Exp Deref(Exp address, int size, boolean aggregate) {
    if (aggregate)
      return new Ex(address.unEx());
    return new Ex(MEM(address.unEx(), size));
  }

  // &lvalue: the address of a MEM. (FindEscape puts every variable whose
  // address is taken in memory, so the l-value is never a TEMP.)
  public Exp AddressOf(Exp lvalue) {
    Tree.Exp e = lvalue.unEx();
    if (e instanceof Tree.MEM)
      return new Ex(((Tree.MEM)e).exp);
    if (e instanceof Tree.ESEQ && ((Tree.ESEQ)e).exp instanceof Tree.MEM)
      return new Ex(ESEQ(((Tree.ESEQ)e).stm, ((Tree.MEM)((Tree.ESEQ)e).exp).exp));
    return new Ex(e);
  }

  // a[i] and p[i]: base address plus the scaled index
  public Exp SubscriptExp(Exp base, Exp index, int elemBytes, int size,
                          boolean aggregate) {
    Tree.Exp i = index.unEx();
    Tree.Exp addr;
    if (i instanceof Tree.CONST)
      addr = plus(base.unEx(), ((Tree.CONST)i).value * elemBytes);
    else
      addr = BINOP(BINOP.PLUS, base.unEx(), times(i, elemBytes));
    return Deref(new Ex(addr), size, aggregate);
  }

  // s.f and p->f: the struct's address plus the field's offset
  public Exp MemberExp(Exp structAddress, int offset, int size,
                       boolean aggregate) {
    return Deref(new Ex(plus(structAddress.unEx(), offset)), size, aggregate);
  }

  // arithmetic, shift and bitwise operators (op is a Tree.BINOP code)
  public Exp BinOp(int op, Exp left, Exp right) {
    return new Ex(BINOP(op, left.unEx(), right.unEx()));
  }

  // pointer + int and pointer - int scale the int by the element size
  public Exp PointerArith(int op, Exp pointer, Exp offset, int elemBytes) {
    return new Ex(BINOP(op, pointer.unEx(), times(offset.unEx(), elemBytes)));
  }

  // pointer - pointer is the number of elements between them
  public Exp PointerDiff(Exp left, Exp right, int elemBytes) {
    Tree.Exp diff = BINOP(BINOP.MINUS, left.unEx(), right.unEx());
    if (elemBytes == 1)
      return new Ex(diff);
    return new Ex(BINOP(BINOP.DIV, diff, CONST(elemBytes)));
  }

  // comparisons (relop is a Tree.CJUMP code)
  public Exp RelOp(int relop, Exp left, Exp right) {
    return new RelCx(relop, left.unEx(), right.unEx());
  }

  // a && b: if a is false, the whole thing is false without evaluating b
  public Exp And(final Exp left, final Exp right) {
    return new Cx() {
      Tree.Stm unCx(Label t, Label f) {
        Label z = new Label();
        return SEQ(left.unCx(z, f), SEQ(LABEL(z), right.unCx(t, f)));
      }
    };
  }

  // a || b: if a is true, the whole thing is true without evaluating b
  public Exp Or(final Exp left, final Exp right) {
    return new Cx() {
      Tree.Stm unCx(Label t, Label f) {
        Label z = new Label();
        return SEQ(left.unCx(t, z), SEQ(LABEL(z), right.unCx(t, f)));
      }
    };
  }

  // !a just swaps the true and false targets
  public Exp Not(final Exp e) {
    return new Cx() {
      Tree.Stm unCx(Label t, Label f) {
        return e.unCx(f, t);
      }
    };
  }

  public Exp Neg(Exp e) {
    Tree.Exp x = e.unEx();
    if (x instanceof Tree.CONST)
      return new Ex(CONST(-((Tree.CONST)x).value));
    return new Ex(BINOP(BINOP.MINUS, CONST(0), x));
  }

  public Exp BitNot(Exp e) {
    return new Ex(BINOP(BINOP.XOR, e.unEx(), CONST(-1)));
  }

  // Splits an l-value so that its address is computed only once. Returns
  // the statement that computes the address (or null) and stores the
  // l-value to use for both the read and the write in lv[0].
  private static Tree.Stm once(Tree.Exp lvalue, Tree.Exp[] lv) {
    if (lvalue instanceof Tree.MEM) {
      Tree.MEM m = (Tree.MEM)lvalue;
      Tree.Exp addr = m.exp;
      if (addr instanceof Tree.TEMP || addr instanceof Tree.NAME
          || addr instanceof Tree.CONST
          || (addr instanceof Tree.BINOP
              && ((Tree.BINOP)addr).left instanceof Tree.TEMP
              && ((Tree.BINOP)addr).right instanceof Tree.CONST)) {
        lv[0] = m;                       // cheap and side-effect free
        return null;
      }
      Temp a = new Temp();
      lv[0] = MEM(TEMP(a), m.size);
      return MOVE(TEMP(a), addr);
    }
    lv[0] = lvalue;
    return null;
  }

  // lvalue = value; the value of the expression is the value assigned
  public Exp Assign(Exp lvalue, Exp value) {
    Tree.Exp[] lv = new Tree.Exp[1];
    Tree.Stm addr = once(lvalue.unEx(), lv);
    Temp t = new Temp();
    return new Ex(ESEQ(SEQ(addr, SEQ(MOVE(TEMP(t), value.unEx()),
                                     MOVE(lv[0], TEMP(t)))),
                       TEMP(t)));
  }

  // lvalue op= value (op is a Tree.BINOP code; scale is the element size
  // for pointer += and -=, 1 otherwise)
  public Exp AssignOp(int op, Exp lvalue, Exp value, int scale) {
    Tree.Exp[] lv = new Tree.Exp[1];
    Tree.Stm addr = once(lvalue.unEx(), lv);
    Temp t = new Temp();
    return new Ex(ESEQ(SEQ(addr,
                           SEQ(MOVE(TEMP(t), BINOP(op, lv[0],
                                                   times(value.unEx(), scale))),
                               MOVE(lv[0], TEMP(t)))),
                       TEMP(t)));
  }

  // ++x, --x, x++, x-- (delta is +/- the element size for pointers)
  public Exp IncDec(Exp lvalue, int delta, boolean post) {
    Tree.Exp[] lv = new Tree.Exp[1];
    Tree.Stm addr = once(lvalue.unEx(), lv);
    Temp old = new Temp();
    Temp t = new Temp();
    return new Ex(ESEQ(SEQ(addr,
                           SEQ(MOVE(TEMP(old), lv[0]),
                               SEQ(MOVE(TEMP(t), plus(TEMP(old), delta)),
                                   MOVE(lv[0], TEMP(t))))),
                       TEMP(post ? old : t)));
  }

  // struct assignment copies the struct one word at a time; the value of
  // the expression is the address of the destination
  public Exp StructCopy(Exp dst, Exp src, int words) {
    Temp d = new Temp();
    Temp s = new Temp();
    Tree.Stm stm = SEQ(MOVE(TEMP(d), dst.unEx()), MOVE(TEMP(s), src.unEx()));
    int w = frame.wordSize();
    for (int i = 0; i < words; i++)
      stm = SEQ(stm, MOVE(MEM(plus(TEMP(d), i * w), 4),
                          MEM(plus(TEMP(s), i * w), 4)));
    return new Ex(ESEQ(stm, TEMP(d)));
  }

  // test ? a : b
  public Exp CondExp(Exp test, Exp a, Exp b) {
    return new IfThenElseExp(test, a, b);
  }

  // a, b: evaluate a for its side effects, the value is b
  public Exp CommaExp(Exp a, Exp b) {
    Tree.Exp value = b.unEx();
    if (value == null)
      return new Nx(SEQ(a.unNx(), b.unNx()));
    return new Ex(ESEQ(a.unNx(), value));
  }

  // a call to a function defined in this program (no static link in C)
  public Exp CallExp(Level f, ExpList args) {
    return new Ex(CALL(NAME(f.frame.name), ExpList(args)));
  }

  // a call to a function that is only declared (a runtime library function)
  public Exp ExternalCall(Symbol f, ExpList args) {
    return new Ex(frame.externalCall(f.toString(), ExpList(args)));
  }

  // ---------------------------------------------------------------------
  // statements

  public Exp NoOp() {
    return new Nx(null);
  }

  // expression statement: evaluate for side effects only
  public Exp ExpStm(Exp e) {
    if (e == null)
      return new Nx(null);
    return new Nx(e.unNx());
  }

  // two statements in sequence
  public Exp Seq(Exp a, Exp b) {
    Tree.Stm s1 = a == null ? null : a.unNx();
    Tree.Stm s2 = b == null ? null : b.unNx();
    return new Nx(SEQ(s1, s2));
  }

  public Exp IfStm(Exp test, Exp thenStm, Exp elseStm) {
    if (elseStm == null) {
      Label t = new Label();
      Label done = new Label();
      return new Nx(SEQ(test.unCx(t, done),
                        SEQ(LABEL(t), SEQ(thenStm.unNx(), LABEL(done)))));
    }
    return new Nx(new IfThenElseExp(test, thenStm, elseStm).unNx());
  }

  // test at the top; continue jumps back to the test
  public Exp WhileStm(Exp test, Exp body, Label cont, Label done) {
    Label b = new Label();
    return new Nx(SEQ(LABEL(cont),
                      SEQ(test.unCx(b, done),
                          SEQ(LABEL(b),
                              SEQ(body.unNx(),
                                  SEQ(JUMP(cont), LABEL(done)))))));
  }

  // body first, then the test; continue jumps to the test
  public Exp DoWhileStm(Exp body, Exp test, Label cont, Label done) {
    Label top = new Label();
    return new Nx(SEQ(LABEL(top),
                      SEQ(body.unNx(),
                          SEQ(LABEL(cont),
                              SEQ(test.unCx(top, done), LABEL(done))))));
  }

  // for (init; test; incr) body -- any of the three may be missing;
  // continue jumps to the increment
  public Exp ForStm(Exp init, Exp test, Exp incr, Exp body,
                    Label cont, Label done) {
    Label top = new Label();
    Label b = new Label();
    Tree.Stm testStm = test == null ? null : test.unCx(b, done);
    return new Nx(SEQ(init == null ? null : init.unNx(),
                      SEQ(LABEL(top),
                          SEQ(testStm,
                              SEQ(LABEL(b),
                                  SEQ(body.unNx(),
                                      SEQ(LABEL(cont),
                                          SEQ(incr == null ? null : incr.unNx(),
                                              SEQ(JUMP(top), LABEL(done))))))))));
  }

  // break, continue and goto
  public Exp Jump(Label target) {
    return new Nx(JUMP(target));
  }

  // label: statement
  public Exp LabeledStm(Label label, Exp stm) {
    return new Nx(SEQ(LABEL(label), stm.unNx()));
  }

  // return puts the value in $v0 and jumps to the end of the function
  public Exp ReturnStm(Exp value, Label done) {
    if (value == null)
      return new Nx(JUMP(done));
    return new Nx(SEQ(MOVE(TEMP(frame.RV()), value.unEx()), JUMP(done)));
  }

  // store an initial value into an l-value
  public Exp Init(Exp lvalue, Exp value) {
    return new Nx(MOVE(lvalue.unEx(), value.unEx()));
  }

  // tigermain: the entry point that the runtime calls. It initializes the
  // globals and then calls the C function main.
  public void mainEntry(Level level, Exp globalInits, Level main) {
    Tree.Stm body = globalInits == null ? null : globalInits.unNx();
    if (main != null)
      body = SEQ(body, UEXP(CALL(NAME(main.frame.name), null)));
    Label done = new Label();
    procEntryExit(level, new Nx(body), done);
  }
}
