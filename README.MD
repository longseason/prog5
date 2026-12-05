# Group F: Abdul Chattha, Jonathan Martinez, and Jalen White

## What is implemented
The compiler is complete from C source to running MIPS code:
type checking, translation to intermediate code, canonicalization, instruction
selection, and register allocation. The generated `.s` files run on SPIM.
The bubble sort demo program (`tests/bubblesort.c`) and the test programs in
`tests/run/` compile and produce the expected output.

## Building and running
The register allocator comes from the Tiger binaries in `chap11`, so `PROG`
must be `chap11` for both building and running:

    export PROG=chap11        (in .profile, then log in again)
    make
    java Main.Main tests/bubblesort.c
    spim -exception_file exceptions.s -file tests/bubblesort.s

`java Main.Main test.c` writes two files:
- `test.s`: the finished assembly code, ready for SPIM.
- `test.debug`: every stage for every function. That includes the
  intermediate code before canonicalization, after canonicalization, the
  basic blocks, the trace, the selected instructions, and the register
  allocation.

`java Translate.Main test.c` prints the intermediate code, and
`java Semant.Main test.c` only type-checks, as before.

To run all the tests and compare the output with the expected output:

    sh tests/run/run.sh exceptions.s

`tests/runtime.s` is a small stand-in for the course's `exceptions.s`, for
running the code on a machine that does not have the course files. It has the
same interface: `__start` calls `tigermain`, and the library functions are
`_print`, `_printi`, and so on. On classes, use the course's `exceptions.s`.

## Design decisions

### Where are variables allocated?
- **Globals** are in static storage, like string constants. Each global is a
  labeled block in the `.data` segment (`G_name: .space N`) and is read and
  written directly by its label (`lw $t0 G_x`, `sw $t0 G_x`). This is a new
  access class, `Mips.InGlobal`. Global initializers are run by `tigermain`
  before it calls `main`.
- **Locals and parameters** are in a register (a new temporary) unless they
  escape. Then they are in the frame, at a negative offset from the frame
  pointer for locals and in the caller's argument area for parameters.
- A variable **escapes** when its address is taken with `&` (found by
  `FindEscape`), when it is an array or a struct, or when the function already
  has 12 variables in registers. The provided register allocator cannot spill,
  so this limit leaves enough registers for the temporaries of expressions.
  With it, a function with 30 local variables still compiles and runs.

### Escape analysis, static link, and the entry point
- **Escape analysis:** yes. `FindEscape` marks every variable and parameter
  whose address is taken.
- **Static link:** no. C has no nested functions, so a function's frame
  formals are exactly its parameters. Calls pass only the arguments, and
  variables are always reached through the current frame pointer.
- **Entry point:** the runtime's `exceptions.s` calls `tigermain`, so the
  compiler still generates a `tigermain` function. It runs the global
  initializers and then calls the C function `main`.

### Changes to the intermediate code
- **Sized memory accesses.** `Tree.MEM` has a size: 1 byte for a `char`, 4 for
  everything else (int, pointers). Canonicalization keeps the size when it
  rebuilds trees (`MEM.build` and `MOVE.build`).
- **Arrays and structs are their address.** An aggregate is represented by
  its address, so an array name decays to a pointer, and `a[i]`, `s.f` and
  `p->f` are address arithmetic followed by a `MEM` of the element's size.
  Constant offsets are folded, so `s.f` on a frame variable is a single
  `MEM(+ FP CONST)`.
- **Packed characters.** A `char` array is packed one byte per element, so
  string literals and `char` arrays can be indexed and passed to `print` the
  same way.
- **New operator.** `Tree.BINOP.MOD` was added for `%`. `>>` on `int` is an
  arithmetic shift.
- **Statements:**
  - `if` without `else` jumps over the then part.
  - `while` tests at the top and `continue` jumps to the test.
  - `do`-`while` tests at the bottom and `continue` jumps to the test.
  - `for` (each of the three parts optional) has `continue` jump to the
    increment.
  - `break` jumps to the end of the innermost loop. `goto` and labels map
    each C label to a code label in its function.
  - `return` moves the value into `$v0` and jumps to the end of the function.
- **Expressions:**
  - `&&`, `||` and `!` are conditional (`Cx`) expressions, so they
    short-circuit.
  - `++`/`--` and compound assignments (`+=` etc.) compute the address of
    their l-value only once.
  - Struct assignment and struct initialization copy the struct a word at a
    time.
- **Calls:** a function defined in the program is called by its label. A
  function that is only declared with a prototype (e.g.
  `fun void printi(int);`) is a runtime library function, called as
  `_printi`.

### Changes to instruction selection (`Mips.Codegen`)
- **Loads and stores by size:** `lb`/`sb` for one byte, `lw`/`sw` for a word.
- **Globals:** loaded and stored directly by label.
- **Remainder:** `%` is `rem`.
- **Overflow:** arithmetic uses `addu`, `subu`, and `mul`. C integer overflow
  does not trap, while `add`, `sub`, and `mulo` would.
- **Division by a power of two** is no longer turned into a shift. C rounds a
  negative quotient toward zero (`-7 / 2` is `-3`), but `sra` rounds down.
- **Arguments:** the first four go in `$a0`-`$a3`. The rest go at `16($sp)`,
  `20($sp)`, ... Every function that makes a call reserves the four argument
  slots that MIPS requires, so a callee can store `$a0`-`$a3` there. The callee
  loads a stack parameter that it keeps in a register in its prologue.
- **Function names:** a function whose name is a MIPS instruction (e.g.
  `move`) gets the label `C_move`, because SPIM does not accept instruction
  names as labels.

### Frame (`Mips.MipsFrame`)
The frame from the activation record project was merged with the provided
`chap11` frame. Its additions are the register lists, `codegen`, and
`procEntryExit1`/`2`/`3`. `procEntryExit1` saves `$ra` and the callee-saved
registers in the frame, because the register allocator does not spill.
`procEntryExit3` keeps the frame size a multiple of 8. `Main` now calls
`procEntryExit2`, so the return value and the callee-saved registers are live
at the end of every function.

## What works
- **Type checking:** the type checker from the previous project, unchanged;
  type errors are reported as before.
- **Code generation:** for all expressions and statements in our dialect.
  That includes arithmetic, bitwise and shift operators, comparisons, `&&`,
  `||` and `!`, `?:`, the comma operator, assignment and compound
  assignment, and `++`/`--`.
- **Statements:** `if`/`else`, `while`, `do`/`while`, `for`, `break`,
  `continue`, `goto`, labels, and `return`.
- **Functions:** recursion, mutual recursion, calls before the definition, and
  more than four arguments.
- **Data:** pointers and `&`, arrays (including 2-D arrays and arrays passed to
  functions), `char` and strings, structs (`.`, `->`, struct copy), unions,
  enums, `sizeof`, and global and local initializers.

Tested in `tests/run/` (each `.c` has a matching `.expected` file):

| Test | What it covers |
|---|---|
| `arith.c` | Every operator, including short-circuit evaluation and negative `/` and `%` |
| `control.c` | Every statement, including nested loops, `continue` in each kind of loop, and `goto` |
| `funcs.c` | Recursion, forward references, a 7-argument function, escaping parameters, nested calls |
| `data.c` | Strings and `char` arrays, 2-D arrays, structs, struct pointers, struct copy, unions, enums, `sizeof`, a global initialized by a call |
| `pressure.c` | 20 local variables live at the same time |

## What does not work, and what would be needed
- **No spilling in the provided register allocator.** It prints "Spilling
  unimplemented" if one expression needs more than about 25 registers at once.
  Keeping only 12 variables per function in registers avoids this for normal
  code, but a very large single expression could still hit it. The fix would
  be a register allocator that spills (rewrite the program with loads and
  stores, then allocate again).
- **Structs passed by value** are passed by their address, so a function that
  changes a struct parameter changes the caller's struct. Real by-value
  passing would need the caller to copy the struct into the argument area
  (and returning a struct would need a hidden pointer parameter).
- **`char` in a register:** a `char` variable kept in a register holds the
  full value assigned to it. It is only cut to one byte when it is stored in
  memory.
- **No runtime checks.** Like C, there is no checking of array bounds or null
  pointers.
- **Nested functions** are accepted by the parser but cannot use the outer
  function's variables, because there is no static link.

## Team contribution
### Intermediate code and instruction selection - Jonathan
I did the translation to intermediate code and the instruction selection, with
the assistance of Claude:
- **Intermediate code:** I added the code generation to every expression,
  statement and declaration in `Semant`, and rewrote `Translate` for C (no
  static link, globals in static storage, sized memory accesses).
- **Instruction selection:** I adapted `Mips.Codegen` and merged the `chap11`
  frame into ours.
- **Running the code:** I got the compiler running end to end with the
  register allocator on SPIM, and wrote the bubble sort demo and the test
  programs in `tests/run/`.

I found AI tools helpful for tracking down the bugs that only showed up when
the code ran on SPIM. One was `char` stores becoming word stores after
canonicalization, and another was a provided `Main` that crashed on statements
that need no instructions.

### ?? - ??

### ?? - ??
