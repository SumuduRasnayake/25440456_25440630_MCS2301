# MiniLang - group 25440456_25440630 (MCS2301)

| Member | Index number |
|---|---|
| HMGML Kumari | 25440456 |
| RMSN. Rasnayake | 25440630 |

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

## Commands for each test

    java -jar minilang.jar ast tests/06_pow_right_assoc.ml
    java -jar minilang.jar check tests/06_pow_right_assoc.ml
    java -jar minilang.jar run tests/06_pow_right_assoc.ml --scope=static
    java -jar minilang.jar run tests/06_pow_right_assoc.ml --scope=dynamic
    java -jar minilang.jar ast tests/07_unary_minus.ml
    java -jar minilang.jar check tests/07_unary_minus.ml
    java -jar minilang.jar run tests/07_unary_minus.ml --scope=static
    java -jar minilang.jar run tests/07_unary_minus.ml --scope=dynamic
    java -jar minilang.jar ast tests/08_modulo.ml
    java -jar minilang.jar check tests/08_modulo.ml
    java -jar minilang.jar run tests/08_modulo.ml --scope=static
    java -jar minilang.jar run tests/08_modulo.ml --scope=dynamic
    java -jar minilang.jar ast tests/09_negative_div_mod.ml
    java -jar minilang.jar check tests/09_negative_div_mod.ml
    java -jar minilang.jar run tests/09_negative_div_mod.ml --scope=static
    java -jar minilang.jar run tests/09_negative_div_mod.ml --scope=dynamic
    java -jar minilang.jar ast tests/10_bool_with_variants.ml
    java -jar minilang.jar check tests/10_bool_with_variants.ml
    java -jar minilang.jar run tests/10_bool_with_variants.ml --scope=static
    java -jar minilang.jar run tests/10_bool_with_variants.ml --scope=dynamic
    java -jar minilang.jar ast tests/11_scope_rebind.ml
    java -jar minilang.jar check tests/11_scope_rebind.ml
    java -jar minilang.jar run tests/11_scope_rebind.ml --scope=static
    java -jar minilang.jar run tests/11_scope_rebind.ml --scope=dynamic
    java -jar minilang.jar ast tests/12_scope_param_shadow.ml
    java -jar minilang.jar check tests/12_scope_param_shadow.ml
    java -jar minilang.jar run tests/12_scope_param_shadow.ml --scope=static
    java -jar minilang.jar run tests/12_scope_param_shadow.ml --scope=dynamic
    java -jar minilang.jar ast tests/13_type_error_bool_arg.ml
    java -jar minilang.jar check tests/13_type_error_bool_arg.ml
    java -jar minilang.jar ast tests/14_type_error_neg_bool.ml
    java -jar minilang.jar check tests/14_type_error_neg_bool.ml
    java -jar minilang.jar ast tests/15_runtime_mod_zero.ml
    java -jar minilang.jar check tests/15_runtime_mod_zero.ml
    java -jar minilang.jar run tests/15_runtime_mod_zero.ml --scope=static
    java -jar minilang.jar run tests/15_runtime_mod_zero.ml --scope=dynamic
    java -jar minilang.jar ast tests/16_parse_error_comparison_chain.ml
    java -jar minilang.jar ast tests/17_parse_error_missing_operand.ml
    java -jar minilang.jar ast tests/public/01_arithmetic.ml
    java -jar minilang.jar check tests/public/01_arithmetic.ml
    java -jar minilang.jar run tests/public/01_arithmetic.ml --scope=static
    java -jar minilang.jar run tests/public/01_arithmetic.ml --scope=dynamic
    java -jar minilang.jar ast tests/public/02_let_if.ml
    java -jar minilang.jar check tests/public/02_let_if.ml
    java -jar minilang.jar run tests/public/02_let_if.ml --scope=static
    java -jar minilang.jar run tests/public/02_let_if.ml --scope=dynamic
    java -jar minilang.jar ast tests/public/03_scoping.ml
    java -jar minilang.jar check tests/public/03_scoping.ml
    java -jar minilang.jar run tests/public/03_scoping.ml --scope=static
    java -jar minilang.jar run tests/public/03_scoping.ml --scope=dynamic
    java -jar minilang.jar ast tests/public/04_type_error.ml
    java -jar minilang.jar check tests/public/04_type_error.ml
    java -jar minilang.jar ast tests/public/05_parse_error.ml
