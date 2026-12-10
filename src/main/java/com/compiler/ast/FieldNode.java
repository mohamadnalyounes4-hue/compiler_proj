
package com.compiler.ast;

import java.util.ArrayList;
import java.util.List;

public class FieldNode extends ASTNode {

    private String fieldName;
    private String fieldType;
    private String initialValue;
    private ExpressionNode initialExpression;

    private List<String> modifiers;
    private List<VariableDeclaratorNode> declarators;

    public FieldNode(
            String fieldName,
            String fieldType,
            String initialValue,
            int lineNumber) {

        super("Field", lineNumber);

        this.fieldName = fieldName;
        this.fieldType = fieldType;
        this.initialValue = initialValue;

        this.initialExpression = null;

        this.modifiers = new ArrayList<>();
        this.declarators = new ArrayList<>();
    }

    public String getFieldName() {
        return fieldName;
    }

    public String getFieldType() {
        return fieldType;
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
                    "Field already has an initial expression"
            );
        }

        addChild(initialExpression);
        this.initialExpression = initialExpression;
    }

    public void addModifier(String modifier) {

        if (modifier != null
                && !modifier.isBlank()
                && !modifiers.contains(modifier)) {

            modifiers.add(modifier);
        }
    }

    public List<String> getModifiers() {
        return List.copyOf(modifiers);
    }

    public void addAnnotation(AnnotationNode annotation) {
        addChild(annotation);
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

    public List<ASTNode> getAnnotations() {

        List<ASTNode> result = new ArrayList<>();

        for (ASTNode child : getChildren()) {
            if (child instanceof AnnotationNode) {
                result.add(child);
            }
        }

        return List.copyOf(result);
    }

    @Override
    public String getNodeInfo() {
        return "Field: " + fieldType + " " + fieldName;
    }
}
