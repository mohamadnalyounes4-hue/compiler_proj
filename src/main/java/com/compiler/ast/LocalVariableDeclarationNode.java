
package com.compiler.ast;

import java.util.ArrayList;
import java.util.List;

public class LocalVariableDeclarationNode extends ASTNode {

    private String variableName;
    private String variableType;
    private String initialValue;
    private ExpressionNode initialExpression;

    private List<VariableDeclaratorNode> declarators;

    public LocalVariableDeclarationNode(
            String variableName,
            String variableType,
            String initialValue,
            int lineNumber) {

        super("LocalVariableDeclaration", lineNumber);

        this.variableName = variableName;
        this.variableType = variableType;
        this.initialValue = initialValue;

        this.initialExpression = null;
        this.declarators = new ArrayList<>();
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

        if (initialExpression == null) {
            return;
        }

        if (this.initialExpression != null) {

            if (this.initialExpression == initialExpression) {
                return;
            }

            throw new IllegalStateException(
                    "Local variable already has an initial expression"
            );
        }

        addChild(initialExpression);
        this.initialExpression = initialExpression;
    }

    public void addDeclarator(VariableDeclaratorNode declarator) {

        if (declarator == null
                || declarators.contains(declarator)) {
            return;
        }

        addChild(declarator);
        declarators.add(declarator);
    }

    public List<VariableDeclaratorNode> getDeclarators() {
        return List.copyOf(declarators);
    }

    @Override
    public String getNodeInfo() {
        return "Local Variable: " + variableType + " " + variableName;
    }
}
