package minilang;

import java.util.List;

/**
 * Recursive-descent parser (Task 2) - TO BE WRITTEN.
 * The helpers handle the token stream and produce parse errors in the
 * required format. Write one parse method per nonterminal of your grammar.
 */
public final class Parser {
    private final List<Token> tokens;
    private int pos = 0;

    public Parser(List<Token> tokens) { this.tokens = tokens; }

    public static Ast parse(String source) { return new Parser(Lexer.tokenize(source)).parseProgram(); }

    // ---- helpers ----

    Token peek() { return tokens.get(pos); }

    Token advance() {
        Token t = tokens.get(pos);
        if (!t.kind().equals("EOF")) pos++;
        return t;
    }

    boolean check(String kind, String value) { return peek().is(kind, value); }

    /** Consume the next token if it matches; return whether it did. */
    boolean match(String kind, String value) {
        if (check(kind, value)) { advance(); return true; }
        return false;
    }

    /** Consume the next token, or throw a parse error at its position. */
    Token expect(String kind, String value) {
        if (check(kind, value)) return advance();
        Token t = peek();
        throw MiniLangException.parse(t.line(), t.col(), value != null ? value : kind.toLowerCase());
    }

    // ---- grammar ----

    Ast parseProgram() {
        Ast node = parseExpr();
        expect("EOF", null);       // the whole input must be one expression
        return node;
    }

    Ast parseExpr() {
        // TODO: implement your grammar, starting from the lowest-precedence level.
        throw new UnsupportedOperationException("parser not implemented yet");
    }
}
