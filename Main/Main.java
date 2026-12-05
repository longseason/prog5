package Main;

class Main {

  static Frame.Frame frame = new Mips.MipsFrame();

  static Assem.InstrList codegen(Frame.Frame f, Tree.StmList stms) {
    Assem.InstrList first = null, last = null;
    for (Tree.StmList s = stms; s != null; s = s.tail) {
      Assem.InstrList i = f.codegen(s.head);
      // some statements need no instructions, e.g. an expression statement
      // whose value is already in a register
      if (i == null)
        continue;
      if (last == null)
        first = last = i;
      else
        last.tail = i;
      while (last.tail != null)
        last = last.tail;
    }
    return first;
  }


  // The assembly code goes to out (test.s), which SPIM can load. The
  // intermediate code at each stage, the selected instructions and the
  // register allocation go to debug (test.debug).
  static void emitProc(java.io.PrintWriter out, java.io.PrintWriter debug,
                       Translate.ProcFrag f) {
    Temp.TempMap tempmap = new Temp.CombineMap(f.frame, new Temp.DefaultMap());
    Tree.Print print = new Tree.Print(debug, tempmap);
    debug.println("PROCEDURE " + f.frame.name);
    Assem.InstrList instrs = null;
    if (f.body != null) {
      debug.println("# Before canonicalization: ");
      print.prStm(f.body);
      debug.println("# After canonicalization: ");
      Tree.StmList stms = Canon.Canon.linearize(f.body);
      print.prStmList(stms);
      debug.println("# Basic Blocks: ");
      Canon.BasicBlocks b = new Canon.BasicBlocks(stms);
      for(Canon.StmListList l = b.blocks; l!=null; l=l.tail) {
	debug.println("#");
	print.prStmList(l.head);
      }
      print.prStm(new Tree.LABEL(b.done));
      debug.println("# Trace Scheduled: ");
      Tree.StmList traced = (new Canon.TraceSchedule(b)).stms;
      print.prStmList(traced);
      // procEntryExit2 marks the return value and callee-saved registers
      // as live at the end, so the register allocator keeps them
      instrs = f.frame.procEntryExit2(codegen(f.frame, traced));
    }
    debug.println("# Instructions: ");
    for(Assem.InstrList p = instrs; p != null; p = p.tail)
      debug.println(p.head.format(tempmap));
    RegAlloc.RegAlloc alloc = new RegAlloc.RegAlloc(f.frame, instrs);
    alloc.show(debug, tempmap);
    debug.println("# Code: ");
    tempmap = new Temp.CombineMap(alloc, new Temp.DefaultMap());
    Frame.Proc proc = f.frame.procEntryExit3(alloc.instrs());
    out.println(proc.prologue);
    for (Assem.InstrList p = proc.body; p != null; p = p.tail)
      out.println(p.head.format(tempmap));
    out.println(proc.epilogue);
    debug.println("END " + f.frame.name);
    debug.flush();
    out.flush();
  }

  public static void main(String args[]) throws java.io.IOException {
    for (int i = 0; i < args.length; ++i) {
      String src = args[i];
      if (src.endsWith(".c")) {
	if (args.length > 1)
	  System.out.println("***Compiling: " + src);
	Parse.Parse parse = new Parse.Parse(src);
	String base = src.substring(0, src.lastIndexOf(".c"));
	String dst = base + ".s";
	Translate.Translate translate = new Translate.Translate(frame);
	Semant.Semant semant = new Semant.Semant(translate, parse.errorMsg);
	Translate.Frag frags = semant.transProg(parse.absyn);
	if (!parse.errorMsg.anyErrors) {
	  java.io.PrintWriter out =
	    new java.io.PrintWriter(new java.io.FileOutputStream(dst));
	  java.io.PrintWriter debug =
	    new java.io.PrintWriter(new java.io.FileOutputStream(base + ".debug"));
	  for(Translate.Frag f = frags; f!=null; f=f.next)
	    if (f instanceof Translate.ProcFrag)
	      emitProc(out, debug, (Translate.ProcFrag)f);
	    else if (f instanceof Translate.DataFrag)
	      out.println(((Translate.DataFrag)f).data);
	  // the course's exceptions.s has print but not printi, so printi is
	  // added to every program (syscall 1 prints the integer in $a0)
	  out.println("\t.text\n_printi:\n\tli $v0 1\n\tsyscall\n\tj $ra");
	  out.close();
	  debug.close();
	}
      } else
	System.err.println
	  ("File extension is not \".c\": ignoring " + src);
    }
  }

}

class NullOutputStream extends java.io.OutputStream {
  public void write(int b) {}
}
