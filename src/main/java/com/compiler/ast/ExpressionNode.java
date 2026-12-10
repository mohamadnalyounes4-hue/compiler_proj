
package com.compiler.ast;

public class ExpressionNode extends ASTNode {

    private String expression;
    private String expressionType;

    public ExpressionNode(String expression, int lineNumber) {
        super("Expression", lineNumber);
        this.expression = expression;
        this.expressionType = "General";
    }

    public ExpressionNode(
            String expression,
            String expressionType,
            int lineNumber) {

        super("Expression", lineNumber);
        this.expression = expression;
        this.expressionType = expressionType;
    }

    public String getExpression() {
        return expression;
    }

    public String getExpressionType() {
        return expressionType;
    }

    public void addOperand(ExpressionNode operand) {
        addChild(operand);
    }

    @Override
    public String getNodeInfo() {
        return "Expression: " + expression
                + ", Type: " + expressionType;
    }
}
