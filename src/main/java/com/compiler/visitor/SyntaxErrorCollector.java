package com.compiler.visitor;

import org.antlr.v4.runtime.BaseErrorListener;
import org.antlr.v4.runtime.RecognitionException;
import org.antlr.v4.runtime.Recognizer;

import java.util.ArrayList;
import java.util.List;

final class SyntaxErrorCollector extends BaseErrorListener {
    private final List<String> errors = new ArrayList<>();

    @Override
    public void syntaxError(Recognizer<?, ?> recognizer, Object offendingSymbol,
                            int line, int charPositionInLine, String message,
                            RecognitionException exception) {
        errors.add("line " + line + ":" + charPositionInLine + " " + message);
    }

    boolean hasErrors() {
        return !errors.isEmpty();
    }

    void requireValid(String language) {
        if (hasErrors()) {
            throw new IllegalArgumentException(language + " syntax error: " + String.join("; ", errors));
        }
    }
}
