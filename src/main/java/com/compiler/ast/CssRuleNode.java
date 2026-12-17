package com.compiler.ast;

import java.util.List;

public final class CssRuleNode extends ASTNode {
    public CssRuleNode(int lineNumber) {
        super("CssRule", lineNumber);
    }

    public void addSelector(CssSelectorNode selector) {
        addChild(selector);
    }

    public void addDeclaration(CssDeclarationNode declaration) {
        addChild(declaration);
    }

    public List<CssSelectorNode> getSelectors() {
        return getChildren().stream().filter(CssSelectorNode.class::isInstance)
                .map(CssSelectorNode.class::cast).toList();
    }

    public List<CssDeclarationNode> getDeclarations() {
        return getChildren().stream().filter(CssDeclarationNode.class::isInstance)
                .map(CssDeclarationNode.class::cast).toList();
    }

    @Override
    public String getNodeInfo() {
        return "CSS rule";
    }
}
