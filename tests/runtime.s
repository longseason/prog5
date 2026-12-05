# Minimal stand-in for the course's exceptions.s, for running the compiler's
# output on a machine without the course files. On classes, use the course's
# own exceptions.s instead:
#     spim -exception_file exceptions.s -file prog.s
# This file provides the same interface: __start calls tigermain, and the
# runtime library functions are named with a leading underscore.
#     spim -exception_file tests/runtime.s -file prog.s

	.text
	.globl __start
	.globl main
	.globl _print
	.globl _printi
	.globl _printc
	.globl _flush
	.globl _getchar
	.globl _ord
	.globl _chr
	.globl _not
	.globl _exit
	.globl _malloc
__start:
	jal main
	li $v0 10		# exit
	syscall

# exceptions.s has its own main, so the compiler can't use main as the label
# of the C main function (it uses C_main). tigermain calls C_main.
main:
	j tigermain

# void print(char *s): print a null-terminated string
_print:
	li $v0 4
	syscall
	j $ra

# void printi(int i): print an integer
_printi:
	li $v0 1
	syscall
	j $ra

# void printc(int c): print one character
_printc:
	li $v0 11
	syscall
	j $ra

# void flush(): output is not buffered
_flush:
	j $ra

# int getchar(): read one character
_getchar:
	li $v0 12
	syscall
	j $ra

# int ord(int c) and int chr(int i): characters are already ints
_ord:
_chr:
	move $v0 $a0
	j $ra

# int not(int i)
_not:
	seq $v0 $a0 $0
	j $ra

# void exit(int code)
_exit:
	li $v0 17
	syscall

# char *malloc(int bytes): heap memory from sbrk, word aligned
_malloc:
	addu $a0 $a0 3
	and $a0 $a0 -4
	li $v0 9
	syscall
	j $ra
