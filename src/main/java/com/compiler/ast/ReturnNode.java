
package com.compiler.ast;

public class ReturnNode extends ASTNode {

    private String value;
    private ExpressionNode expression;

    public ReturnNode(String value, int lineNumber) {
        super("Return", lineNumber);
        this.value = value;
        this.expression = null;
    }

    public String getValue() {
        return value;
    }

    public ExpressionNode getExpression() {
        return expression;
    }

    public void setExpression(ExpressionNode expression) {

        if (expression == null) {
            return;
        }

        if (this.expression != null) {

            if (this.expression == expression) {
                return;
            }

            throw new IllegalStateException(
                    "Return already has an expression"
            );
        }

        addChild(expression);
        this.expression = expression;
    }

    @Override
    public String getNodeInfo() {
        return "Return: " + (value == null ? "empty" : value);
    }
}
