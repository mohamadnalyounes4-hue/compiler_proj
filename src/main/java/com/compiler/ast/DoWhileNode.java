
package com.compiler.ast;

public class DoWhileNode extends ASTNode {

    private String condition;
    private ExpressionNode conditionExpression;
    private ASTNode body;

    public DoWhileNode(String condition, int lineNumber) {
        super("DoWhile", lineNumber);

        this.condition = condition;
        this.conditionExpression = null;
        this.body = null;
    }

    public String getCondition() {
        return condition;
    }

    public ExpressionNode getConditionExpression() {
        return conditionExpression;
    }

    public void setConditionExpression(
            ExpressionNode conditionExpression) {

        if (conditionExpression == null) {
            return;
        }

        if (this.conditionExpression != null) {

            if (this.conditionExpression == conditionExpression) {
                return;
            }

            throw new IllegalStateException(
                    "DoWhile already has a condition expression"
            );
        }

        addChild(conditionExpression);
        this.conditionExpression = conditionExpression;
    }

    public ASTNode getBody() {
        return body;
    }

    public void setBody(ASTNode body) {

        if (body == null) {
            return;
        }

        if (this.body != null) {

            if (this.body == body) {
                return;
            }

            throw new IllegalStateException(
                    "DoWhile already has a body"
            );
        }

        addChild(body);
        this.body = body;
    }

    @Override
    public String getNodeInfo() {
        return "DoWhile: " + condition;
    }
}
