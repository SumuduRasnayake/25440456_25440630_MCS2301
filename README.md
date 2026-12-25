# MiniLang - group 25440456_25440630 (MCS2301)

| Member | Index number |
|---|---|
| _Full name 1_ | 25440456 |
| _Full name 2_ | 25440630 |

Video (unlisted): _YouTube URL_

## Variant

d1 = 6 (last digit of the smaller index number, 25440456), d2 = 0 (last digit of the larger, 25440630).

- Rule 1: d1 is even, so `^` is right-associative: `2 ^ 3 ^ 2` = 512.
- Construct A (d1 = 6): modulo `e1 % e2`, at the level of `* /`, left-associative, int x int -> int. AST `(% a b)`.
- Construct B (d2 = 0): unary minus `-e`, tighter than `* /` and looser than `^` (`-2 ^ 2` = -4), int -> int. AST `(neg e)`.

Test sentences (Task 1): `2 ^ 3 ^ 2 - 4 - 1 * 6`, `- 2 ^ 2 * 3`, `7 % 3 * 2 + 1`.

## Build and run

Java 17 or later; Python 3.10 or later for the test runner.

    sh build.sh                     # javac --release 17 -d out $(find src -name '*.java')
                                    # jar --create --file minilang.jar --main-class minilang.Main -C out .
    java -jar minilang.jar ast   tests/06_pow_right_assoc.ml
    java -jar minilang.jar check tests/06_pow_right_assoc.ml
    java -jar minilang.jar run   tests/11_scope_rebind.ml --scope=static
    java -jar minilang.jar run   tests/11_scope_rebind.ml --scope=dynamic
    python run_tests.py             # every test in tests/ (public tests in tests/public); writes results.txt

## Files

| File | Contents |
|---|---|
| `grammar.ebnf` | Task 1 grammar (precedence and associativity encoded in the rules) |
| `parse_tree.txt` | Parse trees of the three test sentences, one per line |
| `variant.txt` | d1 and d2 |
| `src/minilang/Parser.java` | Recursive-descent parser (Task 2) |
| `src/minilang/TypeChecker.java` | Type checker following the attribute grammar (Task 3) |
| `src/minilang/Interpreter.java` | Interpreter with static and dynamic scoping (Task 4) |
| `tests/` | Our test programs 06-17; `tests/public/` holds the five public tests |
| `results.txt` | Output of `python run_tests.py` |

---

# MiniLang starter kit (Java)

MCS2301 Principles of Programming Languages. Java 17, no external dependencies. The test runner needs Python 3.10 or later.

## What is provided

| File | Contents |
|---|---|
| `src/minilang/Main.java` | Command-line entry point (`run`, `ast`, `check`), already in the required format |
| `src/minilang/Lexer.java`, `Token.java` | Complete lexer with line:column positions and `#` comments |
| `src/minilang/Ast.java` | AST node records; `sexp()` prints the required S-expression |
| `src/minilang/MiniLangException.java` | Builds the required one-line PARSE / TYPE / RUNTIME ERROR messages |
| `src/minilang/Parser.java` | Parser skeleton with token helpers (`peek`, `match`, `expect`); **you write the grammar methods** |
| `src/minilang/TypeChecker.java` | **To be written** (Task 3) |
| `src/minilang/Interpreter.java` | **To be written** (Task 4) |
| `build.sh` | Builds `minilang.jar` |
| `run_tests.py` | Test runner; also writes `results.txt` |
| `tests/public/` | The five public test programs |

You may extend or replace any of these files.

## Build

    sh build.sh

which runs

    javac --release 17 -d out $(find src -name '*.java')
    jar --create --file minilang.jar --main-class minilang.Main -C out .

## Commands

    java -jar minilang.jar ast FILE
    java -jar minilang.jar check FILE
    java -jar minilang.jar run FILE --scope=static
    java -jar minilang.jar run FILE --scope=dynamic

Until you implement a part, the command prints `NOT IMPLEMENTED: ...`.

## Writing test programs

Put the expected output in comments at the top of each `.ml` file, one line per command:

    # expect ast: (+ 1 (* 2 3))
    # expect check: OK
    # expect static: 7
    # expect dynamic: 7
    1 + 2 * 3

Keys are `ast`, `check`, `static` and `dynamic`. For errors, the expected text only has to be the start of the output, so `# expect check: TYPE ERROR` accepts any type-error message, and `# expect ast: PARSE ERROR at 3:11` accepts any wording of the expected token. Comment lines count when line numbers are reported.

## Running the tests

    python run_tests.py                 # uses java -jar minilang.jar, every .ml file under tests/
    python run_tests.py tests/public    # one folder only

The runner prints PASS or FAIL for each expectation and writes every command and its actual output to `results.txt`, which you submit in your repository.

## Variant notes

Your group implements two extra constructs (A from d1, B from d2; see the assignment sheet). The lexer already produces the tokens for every variant (`%`, `<=`, `!=`, `,` and `-`). The words `xor` and `max` come out as `IDENT` tokens; add the one you need to `VARIANT_KEYWORDS` in `Lexer.java` if you want it treated as a keyword. `Neg` and `Max` nodes are provided for variants 0/5 and 2/7; the other variants use `BinOp`.
