package minilang;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

/**
 * java -jar minilang.jar run FILE --scope=static|dynamic
 * java -jar minilang.jar ast FILE
 * java -jar minilang.jar check FILE
 */

public final class Main {
    static final String USAGE = "usage: java -jar minilang.jar (run FILE --scope=static|dynamic | ast FILE | check FILE)";

    public static void main(String[] args) throws Exception {
        if (args.length < 2 || !(args[0].equals("run") || args[0].equals("ast") || args[0].equals("check"))) {
            System.out.println(USAGE);
            System.exit(2);
        }
        String command = args[0];
        String scope = "static";
        for (int i = 2; i < args.length; i++)
            if (args[i].startsWith("--scope=")) scope = args[i].substring("--scope=".length());
        if (!scope.equals("static") && !scope.equals("dynamic")) { System.out.println(USAGE); System.exit(2); }

        String source = null;
        try {
            source = Files.readString(Path.of(args[1]));
        } catch (java.io.IOException e) {
            System.out.println("ERROR: cannot read file " + args[1]);
            System.exit(2);
        }

        try {
            Ast tree = Parser.parse(source);
            switch (command) {
                case "ast" -> System.out.println(tree.sexp());
                case "check" -> { TypeChecker.check(tree); System.out.println("OK"); }
                default -> {
                    TypeChecker.check(tree);
                    try {
                        System.out.println(Interpreter.formatValue(Interpreter.evaluate(tree, Map.of(), scope)));
                    } catch (StackOverflowError e) {
                        throw MiniLangException.runtime("call depth exceeded (endless recursion)");
                    }
                }
            }
        } catch (MiniLangException e) {
            System.out.println(e.getMessage());
            System.exit(1);
        } catch (UnsupportedOperationException e) {
            System.out.println("NOT IMPLEMENTED: " + e.getMessage());
            System.exit(3);
        }
    }
}
