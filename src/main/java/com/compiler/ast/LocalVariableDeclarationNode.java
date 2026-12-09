package com.compiler.ast;

public class LocalVariableDeclarationNode extends ASTNode {

    private String variableName;
    private String variableType;
    private String initialValue;
    private ExpressionNode initialExpression;

    public LocalVariableDeclarationNode(
            String variableName,
            String variableType,
            String initialValue,
            int lineNumber) {

        super("LocalVariableDeclaration", lineNumber);

        this.variableName = variableName;
        this.variableType = variableType;
        this.initialValue = initialValue;
    }

    public String getVariableName() {
        return variableName;
    }

    public String getVariableType() {
        return variableType;
    }

    public String getInitialValue() {
        return initialValue;
    }

    public ExpressionNode getInitialExpression() {
        return initialExpression;
    }

    public void setInitialExpression(ExpressionNode initialExpression) {
        this.initialExpression = initialExpression;
        addChild(initialExpression);
    }

    @Override
    public String getNodeInfo() {
        return "Local Variable: " + variableType + " " + variableName;
    }
}
