package com.compiler.ast;

public final class CssSelectorNode extends ASTNode {
    private final String selector;

    public CssSelectorNode(String selector, int lineNumber) {
        super("CssSelector", lineNumber);
        this.selector = selector;
    }

    public String getSelector() {
        return selector;
    }

    @Override
    public String getNodeInfo() {
        return "CSS selector: " + selector;
    }
}
