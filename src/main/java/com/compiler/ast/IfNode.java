
package com.compiler.ast;

public class IfNode extends ASTNode {

    private String condition;
    private ExpressionNode conditionExpression;
    private ASTNode thenBranch;
    private ASTNode elseBranch;

    public IfNode(String condition, int lineNumber) {
        super("If", lineNumber);
        this.condition = condition;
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
                    "If already has a condition expression"
            );
        }

        addChild(conditionExpression);
        this.conditionExpression = conditionExpression;
    }

    public ASTNode getThenBranch() {
        return thenBranch;
    }

    public void setThenBranch(ASTNode thenBranch) {

        if (thenBranch == null) {
            return;
        }

        if (this.thenBranch != null) {

            if (this.thenBranch == thenBranch) {
                return;
            }

            throw new IllegalStateException(
                    "If already has a then branch"
            );
        }

        addChild(thenBranch);
        this.thenBranch = thenBranch;
    }

    public ASTNode getElseBranch() {
        return elseBranch;
    }

    public void setElseBranch(ASTNode elseBranch) {

        if (elseBranch == null) {
            return;
        }

        if (this.elseBranch != null) {

            if (this.elseBranch == elseBranch) {
                return;
            }

            throw new IllegalStateException(
                    "If already has an else branch"
            );
        }

        addChild(elseBranch);
        this.elseBranch = elseBranch;
    }

    @Override
    public String getNodeInfo() {
        return "If: " + condition;
    }
}
