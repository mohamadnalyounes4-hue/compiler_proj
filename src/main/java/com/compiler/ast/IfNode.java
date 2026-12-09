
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

    public void setConditionExpression(ExpressionNode conditionExpression) {
        this.conditionExpression = conditionExpression;
        addChild(conditionExpression);
    }

    public ASTNode getThenBranch() {
        return thenBranch;
    }

    public void setThenBranch(ASTNode thenBranch) {
        this.thenBranch = thenBranch;
        addChild(thenBranch);
    }

    public ASTNode getElseBranch() {
        return elseBranch;
    }

    public void setElseBranch(ASTNode elseBranch) {
        this.elseBranch = elseBranch;
        addChild(elseBranch);
    }

    @Override
    public String getNodeInfo() {
        return "If: " + condition;
    }
}
