package com.compiler.ast;

import java.util.List;

public final class ThymeleafExpressionNode extends ASTNode {
    public enum Kind { VARIABLE, SELECTION, LINK, MESSAGE }

    private final Kind kind;
    private final String rawExpression;
    private final String content;

    public ThymeleafExpressionNode(Kind kind, String rawExpression,
                                   String content, int lineNumber) {
        super("ThymeleafExpression", lineNumber);
        this.kind = kind;
        this.rawExpression = rawExpression;
        this.content = content;
    }

    public Kind getKind() {
        return kind;
    }

    public String getRawExpression() {
        return rawExpression;
    }

    public String getContent() {
        return content;
    }

    public void addNestedExpression(ThymeleafExpressionNode expression) {
        addChild(expression);
    }

    public List<ThymeleafExpressionNode> getNestedExpressions() {
        return getChildren().stream().map(ThymeleafExpressionNode.class::cast).toList();
    }

    @Override
    public String getNodeInfo() {
        return "Thymeleaf " + kind + ": " + rawExpression;
    }
}
