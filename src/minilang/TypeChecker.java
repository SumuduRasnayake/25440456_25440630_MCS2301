package minilang;

import java.util.HashMap;
import java.util.Map;

/**
 * Type checker (Task 3) - TO BE WRITTEN. Follow your attribute grammar: env is
 * the inherited attribute, the returned type is the synthesised attribute.
 * Throw MiniLangException.type(message) for type errors.
 *
 * Our implementation follows the attribute grammar (report Appendix A).
 *   env  - inherited attribute: the types of the variables and functions in scope,
 *          passed down from parent to child (extended by let and let fun).
 *   type - synthesised attribute: the value returned by typeOf, computed from
 *          the children's types.
 * Types are int, bool and int -> int (functions take one int and return an int).
 */
public final class TypeChecker {
    public static final String INT = "int", BOOL = "bool", FUN = "int -> int";

    private TypeChecker() {}

    public static String typeOf(Ast node, Map<String, String> env) {
        // TODO: one case per node type (a switch over the sealed Ast types works well)
        // (Java 17 has no pattern matching in switch, so the cases are an instanceof chain.)
        // Num: type = int;  Bool: type = bool
        if (node instanceof Ast.Num) return INT;
        if (node instanceof Ast.Bool) return BOOL;

        // Var: type = env(x); x must be declared and must not be a function
        if (node instanceof Ast.Var v) {
            String t = env.get(v.name());
            if (t == null) throw MiniLangException.type("undeclared variable '" + v.name() + "'");
            if (t.equals(FUN))
                throw MiniLangException.type("function '" + v.name() + "' used as a value; call it as " + v.name() + "(e)");
            return t;
        }

        if (node instanceof Ast.BinOp b) return binOp(b, env);

        // not e: e.type = bool; type = bool
        if (node instanceof Ast.Not n) {
            expectType(typeOf(n.expr(), env), BOOL, "operand of 'not'");
            return BOOL;
        }

        // -e (variant 0/5): e.type = int; type = int
        if (node instanceof Ast.Neg n) {
            expectType(typeOf(n.expr(), env), INT, "operand of unary '-'");
            return INT;
        }

        // let x = e1 in e2: e1.env = env; e2.env = env[x -> e1.type]; type = e2.type
        if (node instanceof Ast.Let l) {
            String t1 = typeOf(l.value(), env);
            return typeOf(l.body(), extend(env, l.name(), t1));
        }

        // if c then a else b: c.type = bool; a.type = b.type; type = a.type
        if (node instanceof Ast.If i) {
            expectType(typeOf(i.cond(), env), BOOL, "condition of 'if'");
            String ta = typeOf(i.thenBranch(), env);
            String tb = typeOf(i.elseBranch(), env);
            if (!ta.equals(tb))
                throw MiniLangException.type("branches of 'if' have different types: then is " + ta + ", else is " + tb);
            return ta;
        }

        // let fun f(x) = body in rest:
        //   body.env = env[x -> int] (f itself is not visible: no recursion); body.type = int
        //   rest.env = env[f -> int -> int]; type = rest.type
        if (node instanceof Ast.FunDef f) {
            String tBody = typeOf(f.body(), extend(env, f.param(), INT));
            if (!tBody.equals(INT))
                throw MiniLangException.type("body of function '" + f.name() + "' has type " + tBody + ", expected int");
            return typeOf(f.rest(), extend(env, f.name(), FUN));
        }

        // f(e): env(f) = int -> int; e.type = int; type = int
        if (node instanceof Ast.Call c) {
            String tf = env.get(c.name());
            if (tf == null) throw MiniLangException.type("undeclared function '" + c.name() + "'");
            if (!tf.equals(FUN))
                throw MiniLangException.type("'" + c.name() + "' has type " + tf + " and is not a function");
            String targ = typeOf(c.arg(), env);
            if (!targ.equals(INT))
                throw MiniLangException.type("argument of function '" + c.name() + "' has type " + targ + ", expected int");
            return INT;
        }

        throw MiniLangException.type("unsupported construct " + node.sexp());
    }

    /** Binary operators: arithmetic int x int -> int, comparison int x int -> bool, logic bool x bool -> bool. */
    private static String binOp(Ast.BinOp b, Map<String, String> env) {
        String tl = typeOf(b.left(), env);
        String tr = typeOf(b.right(), env);
        String op = b.op();
        switch (op) {
            case "+", "-", "*", "/", "^", "%" -> {
                expectType(tl, INT, "left operand of '" + op + "'");
                expectType(tr, INT, "right operand of '" + op + "'");
                return INT;
            }
            case "<", "==" -> {
                expectType(tl, INT, "left operand of '" + op + "'");
                expectType(tr, INT, "right operand of '" + op + "'");
                return BOOL;
            }
            case "and", "or" -> {
                expectType(tl, BOOL, "left operand of '" + op + "'");
                expectType(tr, BOOL, "right operand of '" + op + "'");
                return BOOL;
            }
            default -> throw MiniLangException.type("unknown operator '" + op + "'");
        }
    }

    private static void expectType(String actual, String expected, String what) {
        if (!actual.equals(expected))
            throw MiniLangException.type(what + " has type " + actual + ", expected " + expected);
    }

    /** env[x -> t]: a new environment; the parent's is left unchanged. */
    private static Map<String, String> extend(Map<String, String> env, String name, String type) {
        Map<String, String> copy = new HashMap<>(env);
        copy.put(name, type);
        return copy;
    }

    public static String check(Ast node) { return typeOf(node, Map.of()); }
}
