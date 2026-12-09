package com.compiler.ast;

import java.util.ArrayList;
import java.util.List;

public class FieldNode extends ASTNode {

    private String fieldName;
    private String fieldType;
    private String initialValue;
    private ExpressionNode initialExpression;
    private List<String> modifiers;

    public FieldNode(
            String fieldName,
            String fieldType,
            String initialValue,
            int lineNumber) {

        super("Field", lineNumber);

        this.fieldName = fieldName;
        this.fieldType = fieldType;
        this.initialValue = initialValue;
        this.modifiers = new ArrayList<>();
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
        this.initialExpression = initialExpression;
        addChild(initialExpression);
    }

    public void addModifier(String modifier) {
        if (modifier != null) {
            modifiers.add(modifier);
        }
    }

    public List<String> getModifiers() {
        return List.copyOf(modifiers);
    }
    public void addAnnotation(AnnotationNode annotation) {
        addChild(annotation);
    }

    @Override
    public String getNodeInfo() {
        return "Field: " + fieldType + " " + fieldName;
    }
}