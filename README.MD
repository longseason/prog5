# Group F: Abdul Chattha, Jonathan Martinez, and Jalen White

## Status
The compiler is finished. It goes all the way from C source to MIPS assembly
that runs on SPIM. The bubble sort demo (`tests/bubblesort.c`) and the test
programs in `tests/run/` all compile and give the right output.

## How to run it
The register allocator comes from the chap11 binaries, so set
`export PROG=chap11` first.

    make
    java Main.Main tests/bubblesort.c
    spim -exception_file /classes/cs4351/cs4351_bau/pub/exceptions.s -file tests/bubblesort.s

For `test.c`, `Main.Main` writes the assembly to `test.s` and every
intermediate stage (IR trees, canonical trees, instructions, register
allocation) to `test.debug`.
`tests/bubblesort_errors.c` is bubble sort with four type errors in it.
`tests/demo.c` is the short program from the video.
`sh tests/run/run.sh /classes/cs4351/cs4351_bau/pub/exceptions.s` runs all the tests and checks their output.
`tests/runtime.s` is a small stand-in for the course's `exceptions.s` that we
used for testing off of classes.

## Design decisions
- **Escape analysis:** yes. `FindEscape` marks variables whose address is
  taken; those go in the frame, along with arrays and structs. Everything else
  gets a register.
- **Static link:** no. C has no nested functions, so a function's formals are
  just its parameters.
- **Globals:** static storage, like string constants. Each global is a labeled
  block in `.data` (`G_name`), read and written by label (new access class
  `InGlobal`). `tigermain` runs the global initializers, then calls `main`.
- **Intermediate code changes:**
  - `MEM` has a size: 1 byte for `char`, 4 for everything else.
  - Arrays and structs are represented by their address, so array names decay
    to pointers and `a[i]`, `s.f`, `p->f` are just address math.
  - Added `MOD` for `%`.
- **Instruction selection changes:**
  - `lb`/`sb` for chars; globals loaded and stored by label; `rem` for `%`.
  - `addu`/`subu`/`mul`, so overflow doesn't trap.
  - No shift for division by a power of 2, since C rounds negatives toward
    zero.
  - Args past the 4th go on the stack, and the 4 MIPS arg slots are always
    reserved.
- **Frame:** we merged our frame with the provided chap11 one. `$ra` and the
  callee-saved registers are saved in the frame because the allocator can't
  spill. `Main` now calls `procEntryExit2`.
- **Labels and runtime:** C functions are labeled `C_name` (`C_main`), since
  `exceptions.s` already has a `main` and opcodes like `move` aren't legal
  labels. `exceptions.s` has `print` but no `printi`, so `Main` adds a small
  `_printi` to every `.s` file.

## What doesn't work
- **No spilling.** The provided register allocator can't spill. We keep at
  most 12 variables per function in registers and put the rest in the frame,
  which handles normal code (we tested 30 variables), but one huge expression
  could still run out of registers.
- **Struct parameters.** Structs are passed by address, so changing a struct
  parameter changes the caller's struct.
- **No runtime checks.** No array bounds or null pointer checks, same as C.

## Team contribution
### Intermediate code and instruction selection - Jonathan
I did the translation to intermediate code, the instruction selection, and got
everything running on SPIM, with the assistance of Claude. I also wrote the
bubble sort demo and the tests. AI was helpful mostly for debugging things that
only broke once the code actually ran, like char stores turning into word
stores after canonicalization.

### ?? - ??

### ?? - ??
