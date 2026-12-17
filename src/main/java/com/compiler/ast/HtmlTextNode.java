package com.compiler.ast;

public final class HtmlTextNode extends ASTNode {
    private final String text;

    public HtmlTextNode(String text, int lineNumber) {
        super("HtmlText", lineNumber);
        this.text = text;
    }

    public String getText() {
        return text;
    }

    public void addExpression(ThymeleafExpressionNode expression) {
        addChild(expression);
    }

    @Override
    public String getNodeInfo() {
        return "HTML text: " + text.strip();
    }
}
