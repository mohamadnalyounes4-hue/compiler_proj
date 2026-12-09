package com.compiler.ast;

import java.util.ArrayList;
import java.util.List;

public class MethodNode extends ASTNode {

    private String methodName;
    private String returnType;
    private List<String> modifiers;

    public MethodNode(
            String methodName,
            String returnType,
            int lineNumber) {

        super("Method", lineNumber);

        this.methodName = methodName;
        this.returnType = returnType;
        this.modifiers = new ArrayList<>();
    }

    public String getMethodName() {
        return methodName;
    }

    public String getReturnType() {
        return returnType;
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

    public void addParameter(ParameterNode parameter) {
        addChild(parameter);
    }

    public void setBody(BlockNode body) {
        addChild(body);
    }

    @Override
    public String getNodeInfo() {
        return "Method: " + methodName + ", Return Type: " + returnType;
    }
}
