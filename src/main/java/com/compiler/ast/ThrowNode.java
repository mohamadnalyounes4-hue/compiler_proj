
package com.compiler.ast;

public class ThrowNode extends ASTNode {

    private ExpressionNode expression;

    public ThrowNode(int lineNumber) {
        super("Throw", lineNumber);
        this.expression = null;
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
                    "Throw already has an expression"
            );
        }

        addChild(expression);
        this.expression = expression;
    }

    @Override
    public String getNodeInfo() {
        return "Throw";
    }
}
