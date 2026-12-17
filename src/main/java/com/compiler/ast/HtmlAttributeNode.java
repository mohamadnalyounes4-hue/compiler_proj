package com.compiler.ast;

import java.util.List;

public final class HtmlAttributeNode extends ASTNode {
    private final String name;
    private final String value;

    /** A null value means a boolean attribute without an equals sign. */
    public HtmlAttributeNode(String name, String value, int lineNumber) {
        super("HtmlAttribute", lineNumber);
        this.name = name;
        this.value = value;
    }

    public String getName() {
        return name;
    }

    public String getValue() {
        return value;
    }

    public void addExpression(ThymeleafExpressionNode expression) {
        addChild(expression);
    }

    public List<ThymeleafExpressionNode> getExpressions() {
        return getChildren().stream().map(ThymeleafExpressionNode.class::cast).toList();
    }

    @Override
    public String getNodeInfo() {
        return "HTML attribute: " + name + (value == null ? "" : "=" + value);
    }
}
