package minilang;

import java.util.HashMap;
import java.util.Map;

/**
 * Interpreter (Task 4) - TO BE WRITTEN. scope is "static" or "dynamic".
 * Throw MiniLangException.runtime(message) for run-time errors.
 * Integer division rounds toward zero (Java's / already does), so (0 - 7) / 2 is -3.
 * A negative exponent in ^ is a run-time error. Values stay within the int range.
 *
 * Our implementation is a big-step interpreter (report Appendix B).
 * Values are Integer, Boolean or Closure. An environment maps names to values;
 * extending it makes a copy, so an environment captured by a closure never changes.
 *
 *   static scoping:  a function value remembers its defining environment (a closure),
 *                    and its body is evaluated in that environment plus the parameter.
 *   dynamic scoping: the body is evaluated in the environment at the call plus the parameter.
 *
 * Integer division and % round toward zero (Java's / and % already do this), so
 * (0 - 7) / 2 = -3 and (0 - 7) % 2 = -1. Division or modulo by zero, and a negative
 * exponent in ^, are run-time errors.
 */
public final class Interpreter {
    private Interpreter() {}

    /** A function value. defEnv is the environment where the function was defined. */
    public record Closure(String name, String param, Ast body, Map<String, Object> defEnv) {}

    public static Object evaluate(Ast node, Map<String, Object> env, String scope) {
        // TODO: under static scoping a function value must remember its defining
        // environment (a closure); under dynamic scoping the body is evaluated
        // in the environment at the call.
        if (node instanceof Ast.Num n) return n.value();
        if (node instanceof Ast.Bool b) return b.value();

        if (node instanceof Ast.Var v) {
            Object value = env.get(v.name());
            if (value == null) throw MiniLangException.runtime("unbound variable '" + v.name() + "'");
            return value;
        }

        if (node instanceof Ast.BinOp b) return binOp(b, env, scope);

        if (node instanceof Ast.Not n) return !asBool(evaluate(n.expr(), env, scope), "operand of 'not'");

        // -e: evaluate e to an integer n, the result is -n
        if (node instanceof Ast.Neg n) return -asInt(evaluate(n.expr(), env, scope), "operand of unary '-'");

        // env |- e1 => v1    env[x -> v1] |- e2 => v2
        // -------------------------------------------
        //       env |- let x = e1 in e2 => v2
        if (node instanceof Ast.Let l) {
            Object v1 = evaluate(l.value(), env, scope);
            return evaluate(l.body(), extend(env, l.name(), v1), scope);
        }

        // env |- c => true   env |- a => v        env |- c => false   env |- b => v
        // ----------------------------------      ----------------------------------
        //  env |- if c then a else b => v           env |- if c then a else b => v
        if (node instanceof Ast.If i) {
            boolean cond = asBool(evaluate(i.cond(), env, scope), "condition of 'if'");
            return evaluate(cond ? i.thenBranch() : i.elseBranch(), env, scope);
        }

        // env[f -> <x, body, env>] |- rest => v
        // -----------------------------------------
        // env |- let fun f(x) = body in rest => v
        if (node instanceof Ast.FunDef f) {
            Closure closure = new Closure(f.name(), f.param(), f.body(), env);
            return evaluate(f.rest(), extend(env, f.name(), closure), scope);
        }

        // static:  env(f) = <x, body, env'>   env |- e => v   env'[x -> v] |- body => r
        // dynamic: env(f) = <x, body, env'>   env |- e => v   env [x -> v] |- body => r
        //          --------------------------------------------------------------------
        //                                 env |- f(e) => r
        if (node instanceof Ast.Call c) {
            Object fv = env.get(c.name());
            if (!(fv instanceof Closure closure))
                throw MiniLangException.runtime("'" + c.name() + "' is not a function in this environment");
            Object arg = evaluate(c.arg(), env, scope);
            Map<String, Object> base = scope.equals("dynamic") ? env : closure.defEnv();
            Object result = evaluate(closure.body(), extend(base, closure.param(), arg), scope);
            asInt(result, "result of function '" + c.name() + "'");
            return result;
        }

        throw MiniLangException.runtime("unsupported construct " + node.sexp());
    }

    private static Object binOp(Ast.BinOp b, Map<String, Object> env, String scope) {
        String op = b.op();
        // and / or short-circuit: the right operand is evaluated only when it decides the result
        if (op.equals("and")) {
            if (!asBool(evaluate(b.left(), env, scope), "left operand of 'and'")) return false;
            return asBool(evaluate(b.right(), env, scope), "right operand of 'and'");
        }
        if (op.equals("or")) {
            if (asBool(evaluate(b.left(), env, scope), "left operand of 'or'")) return true;
            return asBool(evaluate(b.right(), env, scope), "right operand of 'or'");
        }

        int l = asInt(evaluate(b.left(), env, scope), "left operand of '" + op + "'");
        int r = asInt(evaluate(b.right(), env, scope), "right operand of '" + op + "'");
        return switch (op) {
            case "+" -> l + r;
            case "-" -> l - r;
            case "*" -> l * r;
            case "/" -> {
                if (r == 0) throw MiniLangException.runtime("division by zero");
                yield l / r;
            }
            case "%" -> {
                if (r == 0) throw MiniLangException.runtime("modulo by zero");
                yield l % r;
            }
            case "^" -> power(l, r);
            case "<" -> l < r;
            case "==" -> l == r;
            default -> throw MiniLangException.runtime("unknown operator '" + op + "'");
        };
    }

    private static int power(int base, int exp) {
        if (exp < 0) throw MiniLangException.runtime("negative exponent " + exp + " in '^'");
        int result = 1;
        for (int i = 0; i < exp; i++) result *= base;
        return result;
    }

    // The type checker works on the static environment. Under dynamic scoping a free
    // variable of a function body can be bound to a value of another type at the call,
    // so these checks turn that case into a clear run-time error.
    private static int asInt(Object v, String what) {
        if (v instanceof Integer i) return i;
        throw MiniLangException.runtime(what + " is " + describe(v) + ", expected an int");
    }

    private static boolean asBool(Object v, String what) {
        if (v instanceof Boolean b) return b;
        throw MiniLangException.runtime(what + " is " + describe(v) + ", expected a bool");
    }

    private static String describe(Object v) {
        if (v instanceof Closure c) return "the function '" + c.name() + "'";
        return (v instanceof Boolean ? "the bool " : "the int ") + v;
    }

    private static Map<String, Object> extend(Map<String, Object> env, String name, Object value) {
        Map<String, Object> copy = new HashMap<>(env);
        copy.put(name, value);
        return copy;
    }

    /** Print values as required: 7, true or false. */
    public static String formatValue(Object v) { return String.valueOf(v); }
}
