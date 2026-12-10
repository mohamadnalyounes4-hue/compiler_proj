
package com.compiler.ast;

public class VariableDeclaratorNode extends ASTNode {

    private String variableName;
    private int arrayDimensions;
    private String initialValue;
    private ExpressionNode initialExpression;

    public VariableDeclaratorNode(
            String variableName,
            int lineNumber) {

        super("VariableDeclarator", lineNumber);

        this.variableName = variableName;
        this.arrayDimensions = 0;
        this.initialValue = null;
        this.initialExpression = null;
    }

    public String getVariableName() {
        return variableName;
    }

    public int getArrayDimensions() {
        return arrayDimensions;
    }

    public void addArrayDimension() {
        arrayDimensions++;
    }

    public void setArrayDimensions(int arrayDimensions) {

        if (arrayDimensions < 0) {
            throw new IllegalArgumentException(
                    "Array dimensions cannot be negative"
            );
        }

        this.arrayDimensions = arrayDimensions;
    }

    public String getInitialValue() {
        return initialValue;
    }

    public void setInitialValue(String initialValue) {
        this.initialValue = initialValue;
    }

    public ExpressionNode getInitialExpression() {
        return initialExpression;
    }

    public void setInitialExpression(ExpressionNode initialExpression) {

        if (initialExpression == null) {
            return;
        }

        if (this.initialExpression != null) {

            if (this.initialExpression == initialExpression) {
                return;
            }

            throw new IllegalStateException(
                    "Variable already has an initial expression"
            );
        }

        addChild(initialExpression);
        this.initialExpression = initialExpression;
    }

    @Override
    public String getNodeInfo() {

        return "Variable: " + variableName
                + "[]".repeat(arrayDimensions);
    }
}
