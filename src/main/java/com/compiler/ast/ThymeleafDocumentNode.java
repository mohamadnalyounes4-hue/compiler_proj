package com.compiler.ast;

import java.util.List;

/** Root when Thymeleaf expressions are parsed without an HTML document. */
public final class ThymeleafDocumentNode extends ASTNode {
    public ThymeleafDocumentNode(int lineNumber) {
        super("ThymeleafDocument", lineNumber);
    }

    public void addExpression(ThymeleafExpressionNode expression) {
        addChild(expression);
    }

    public List<ThymeleafExpressionNode> getExpressions() {
        return getChildren().stream().map(ThymeleafExpressionNode.class::cast).toList();
    }

    @Override
    public String getNodeInfo() {
        return "Thymeleaf expressions";
    }
}
