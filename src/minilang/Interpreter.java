package minilang;

import java.util.Map;

/**
 * Interpreter (Task 4) - TO BE WRITTEN. scope is "static" or "dynamic".
 * Throw MiniLangException.runtime(message) for run-time errors.
 * Integer division rounds toward zero (Java's / already does), so (0 - 7) / 2 is -3.
 * A negative exponent in ^ is a run-time error. Values stay within the int range.
 */
public final class Interpreter {
    private Interpreter() {}

    public static Object evaluate(Ast node, Map<String, Object> env, String scope) {
        // TODO: under static scoping a function value must remember its defining
        // environment (a closure); under dynamic scoping the body is evaluated
        // in the environment at the call.
        throw new UnsupportedOperationException("interpreter not implemented yet");
    }

    /** Print values as required: 7, true or false. */
    public static String formatValue(Object v) { return String.valueOf(v); }
}
