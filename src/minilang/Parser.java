package minilang;

import java.util.List;

/**
 * Recursive-descent parser (Task 2) - TO BE WRITTEN.
 * The helpers handle the token stream and produce parse errors in the
 * required format. Write one parse method per nonterminal of your grammar.
 *
 * Our variant, d1 = 6, d2 = 0:
 *   ^ is right-associative (d1 even),
 *   construct A = modulo  e1 % e2  (same level and associativity as * /),
 *   construct B = unary minus  -e  (tighter than * /, looser than ^).
 *
 * One method per nonterminal of grammar.ebnf. The left-recursive rules
 * OrExpr, AndExpr, AddExpr and MulExpr are rewritten as loops
 *   A = A op B | B   becomes   A = B { op B }
 * and the loop builds the tree to the left, which keeps them left-associative.
 * PowExpr is right-recursive (Atom [ '^' PowExpr ]), which makes ^ right-associative.
 * CmpExpr has at most one comparison operator, so comparisons are non-associative.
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

    /** Added: a parse error at the current token, naming what was expected (used when no expression starts here). */
    MiniLangException error(String expected) {
        Token t = peek();
        return MiniLangException.parse(t.line(), t.col(), expected);
    }

    // ---- grammar ----

    /** Program = Expr EOF */
    Ast parseProgram() {
        Ast node = parseExpr();
        expect("EOF", null);       // the whole input must be one expression
        return node;
    }

    /**
     * Expr = 'let' IDENT '=' Expr 'in' Expr
     *      | 'let' 'fun' IDENT '(' IDENT ')' '=' Expr 'in' Expr
     *      | 'if' Expr 'then' Expr 'else' Expr
     *      | OrExpr
     */
    Ast parseExpr() {
        // TODO: implement your grammar, starting from the lowest-precedence level.
        if (match("KEYWORD", "let")) {
            if (match("KEYWORD", "fun")) {
                String name = expect("IDENT", null).value();
                expect("OP", "(");
                String param = expect("IDENT", null).value();
                expect("OP", ")");
                expect("OP", "=");
                Ast body = parseExpr();
                expect("KEYWORD", "in");
                Ast rest = parseExpr();
                return new Ast.FunDef(name, param, body, rest);
            }
            String name = expect("IDENT", null).value();
            expect("OP", "=");
            Ast value = parseExpr();
            expect("KEYWORD", "in");
            Ast body = parseExpr();
            return new Ast.Let(name, value, body);
        }
        if (match("KEYWORD", "if")) {
            Ast cond = parseExpr();
            expect("KEYWORD", "then");
            Ast thenBranch = parseExpr();
            expect("KEYWORD", "else");
            Ast elseBranch = parseExpr();
            return new Ast.If(cond, thenBranch, elseBranch);
        }
        return parseOr();
    }

    /** OrExpr = AndExpr { 'or' AndExpr }   (was: OrExpr = OrExpr 'or' AndExpr | AndExpr) */
    Ast parseOr() {
        Ast left = parseAnd();
        while (match("KEYWORD", "or")) left = new Ast.BinOp("or", left, parseAnd());
        return left;
    }

    /** AndExpr = NotExpr { 'and' NotExpr }   (was: AndExpr = AndExpr 'and' NotExpr | NotExpr) */
    Ast parseAnd() {
        Ast left = parseNot();
        while (match("KEYWORD", "and")) left = new Ast.BinOp("and", left, parseNot());
        return left;
    }

    /** NotExpr = 'not' NotExpr | CmpExpr */
    Ast parseNot() {
        if (match("KEYWORD", "not")) return new Ast.Not(parseNot());
        return parseCmp();
    }

    /** CmpExpr = AddExpr [ ('<' | '==') AddExpr ]   (non-associative: at most one operator) */
    Ast parseCmp() {
        Ast left = parseAdd();
        if (check("OP", "<") || check("OP", "==")) {
            String op = advance().value();
            return new Ast.BinOp(op, left, parseAdd());
        }
        return left;
    }

    /** AddExpr = MulExpr { ('+' | '-') MulExpr }   (was: AddExpr = AddExpr ('+'|'-') MulExpr | MulExpr) */
    Ast parseAdd() {
        Ast left = parseMul();
        while (check("OP", "+") || check("OP", "-")) {
            String op = advance().value();
            left = new Ast.BinOp(op, left, parseMul());
        }
        return left;
    }

    /** MulExpr = UnaryExpr { ('*' | '/' | '%') UnaryExpr }   (was: MulExpr = MulExpr ('*'|'/'|'%') UnaryExpr | UnaryExpr) */
    Ast parseMul() {
        Ast left = parseUnary();
        while (check("OP", "*") || check("OP", "/") || check("OP", "%")) {
            String op = advance().value();
            left = new Ast.BinOp(op, left, parseUnary());
        }
        return left;
    }

    /** UnaryExpr = '-' UnaryExpr | PowExpr */
    Ast parseUnary() {
        if (match("OP", "-")) return new Ast.Neg(parseUnary());
        return parsePow();
    }

    /** PowExpr = Atom [ '^' PowExpr ]   (right recursion gives right associativity) */
    Ast parsePow() {
        Ast base = parseAtom();
        if (match("OP", "^")) return new Ast.BinOp("^", base, parsePow());
        return base;
    }

    /** Atom = INT | 'true' | 'false' | IDENT | IDENT '(' Expr ')' | '(' Expr ')' */
    Ast parseAtom() {
        Token t = peek();
        if (t.kind().equals("INT")) {
            advance();
            try {
                return new Ast.Num(Integer.parseInt(t.value()));
            } catch (NumberFormatException e) {
                throw MiniLangException.parse(t.line(), t.col(), "an integer in the 32-bit range");
            }
        }
        if (match("KEYWORD", "true")) return new Ast.Bool(true);
        if (match("KEYWORD", "false")) return new Ast.Bool(false);
        if (t.kind().equals("IDENT")) {
            advance();
            if (match("OP", "(")) {
                Ast arg = parseExpr();
                expect("OP", ")");
                return new Ast.Call(t.value(), arg);
            }
            return new Ast.Var(t.value());
        }
        if (match("OP", "(")) {
            Ast inner = parseExpr();
            expect("OP", ")");
            return inner;
        }
        throw error("expression");
    }
}
