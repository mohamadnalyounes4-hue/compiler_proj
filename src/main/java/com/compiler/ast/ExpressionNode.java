package com.compiler.ast;

public class ExpressionNode extends ASTNode {

    private String expression;

    public ExpressionNode(String expression, int lineNumber) {
        super("Expression", lineNumber);
        this.expression = expression;
    }

    public String getExpression() {
        return expression;
    }

    @Override
    public String getNodeInfo() {
        return "Expression: " + expression;
    }
}
