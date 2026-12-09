
package com.compiler.ast;

public class ReturnNode extends ASTNode {

    private String value;
    private ExpressionNode expression;

    public ReturnNode(String value, int lineNumber) {
        super("Return", lineNumber);
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public ExpressionNode getExpression() {
        return expression;
    }

    public void setExpression(ExpressionNode expression) {
        this.expression = expression;
        addChild(expression);
    }

    @Override
    public String getNodeInfo() {
        return "Return: " + (value == null ? "empty" : value);
    }
}
