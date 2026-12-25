package minilang;

import java.util.Map;

/**
 * Type checker (Task 3) - TO BE WRITTEN. Follow your attribute grammar: env is
 * the inherited attribute, the returned type is the synthesised attribute.
 * Throw MiniLangException.type(message) for type errors.
 */
public final class TypeChecker {
    public static final String INT = "int", BOOL = "bool", FUN = "int -> int";

    private TypeChecker() {}

    public static String typeOf(Ast node, Map<String, String> env) {
        // TODO: one case per node type (a switch over the sealed Ast types works well)
        throw new UnsupportedOperationException("type checker not implemented yet");
    }

    public static String check(Ast node) { return typeOf(node, Map.of()); }
}
