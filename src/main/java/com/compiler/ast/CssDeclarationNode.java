package com.compiler.ast;

public final class CssDeclarationNode extends ASTNode {
    private final String property;
    private final String value;

    public CssDeclarationNode(String property, String value, int lineNumber) {
        super("CssDeclaration", lineNumber);
        this.property = property;
        this.value = value;
    }

    public String getProperty() {
        return property;
    }

    public String getValue() {
        return value;
    }

    @Override
    public String getNodeInfo() {
        return "CSS declaration: " + property + ": " + value;
    }
}
