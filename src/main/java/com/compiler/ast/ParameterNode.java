
package com.compiler.ast;

import java.util.ArrayList;
import java.util.List;

public class ParameterNode extends ASTNode {

    private String parameterName;
    private String parameterType;
    private List<String> modifiers;
    private boolean varargs;
    private int arrayDimensions;

    public ParameterNode(
            String parameterName,
            String parameterType,
            int lineNumber) {

        super("Parameter", lineNumber);

        this.parameterName = parameterName;
        this.parameterType = parameterType;
        this.modifiers = new ArrayList<>();
        this.varargs = false;
        this.arrayDimensions = 0;
    }

    public String getParameterName() {
        return parameterName;
    }

    public String getParameterType() {
        return parameterType;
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

    public boolean isVarargs() {
        return varargs;
    }

    public void setVarargs(boolean varargs) {
        this.varargs = varargs;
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

    public void addAnnotation(AnnotationNode annotation) {
        addChild(annotation);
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

        String type = parameterType
                + "[]".repeat(arrayDimensions);

        if (varargs) {
            type += "...";
        }

        return "Parameter: " + type + " " + parameterName;
    }
}
