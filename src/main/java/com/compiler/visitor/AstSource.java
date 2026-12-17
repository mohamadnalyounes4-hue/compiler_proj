package com.compiler.visitor;

import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.misc.Interval;

final class AstSource {
    private AstSource() {
    }

    static int lineOf(ParserRuleContext context) {
        if (context == null || context.getStart() == null || context.getStart().getLine() < 1) {
            throw new IllegalArgumentException("Parser context has no valid start line");
        }
        return context.getStart().getLine();
    }

    /** Includes skipped whitespace between the rule's first and last tokens. */
    static String originalText(ParserRuleContext context) {
        Token start = context.getStart();
        Token stop = context.getStop();
        if (start == null || stop == null || start.getStartIndex() < 0
                || stop.getStopIndex() < start.getStartIndex()) {
            return context.getText();
        }
        CharStream input = start.getInputStream();
        return input == null ? context.getText()
                : input.getText(Interval.of(start.getStartIndex(), stop.getStopIndex()));
    }
}
