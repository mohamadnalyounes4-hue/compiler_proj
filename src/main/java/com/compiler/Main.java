
package com.compiler;

import com.compiler.grammar.JavaLexer;
import com.compiler.grammar.JavaParser;

import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.tree.ParseTree;

import java.nio.file.Path;

public class Main {

    static class ErrorCounter extends BaseErrorListener {
        int count = 0;

        @Override
        public void syntaxError(
                Recognizer<?, ?> recognizer,
                Object offendingSymbol,
                int line,
                int charPositionInLine,
                String msg,
                RecognitionException e) {
            count++;
        }
    }

    public static void main(String[] args) throws Exception {

        // 1. Read Java source file
        Path path = Path.of(
                "src/test/resources/samples/java/ProductController.java"
        );

        CharStream input = CharStreams.fromPath(path);

        // 2. Lexer
        JavaLexer lexer = new JavaLexer(input);

        ErrorCounter lexerErrors = new ErrorCounter();

        lexer.removeErrorListeners();
        lexer.addErrorListener(lexerErrors);

        CommonTokenStream tokens = new CommonTokenStream(lexer);

        tokens.fill();

        System.out.println("========== TOKENS ==========");

        for (Token token : tokens.getTokens()) {

            String type = JavaLexer.VOCABULARY
                    .getSymbolicName(token.getType());

            System.out.println(
                    type + " -> " + token.getText()
            );
        }

        // 3. Parser
        JavaParser parser = new JavaParser(tokens);

        System.out.println("\n========== PARSE TREE ==========");

        ParseTree tree = parser.compilationUnit();

        System.out.println(tree.toStringTree(parser));

        // 4. Check errors
        System.out.println("\n========== ERRORS ==========");

        System.out.println(
                "Lexer errors: " + lexerErrors.count
        );

        System.out.println(
                "Parser errors: " + parser.getNumberOfSyntaxErrors()
        );
    }
}