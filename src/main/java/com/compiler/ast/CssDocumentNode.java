package com.compiler.ast;

import java.util.List;

public final class CssDocumentNode extends ASTNode {
    public CssDocumentNode(int lineNumber) {
        super("CssDocument", lineNumber);
    }

    public void addRule(CssRuleNode rule) {
        addChild(rule);
    }

    public List<CssRuleNode> getRules() {
        return getChildren().stream().map(CssRuleNode.class::cast).toList();
    }

    @Override
    public String getNodeInfo() {
        return "CSS document";
    }
}
