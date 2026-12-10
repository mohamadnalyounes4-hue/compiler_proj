
package com.compiler.ast;

import java.util.ArrayList;
import java.util.List;

public class MethodNode extends ASTNode {

    private String methodName;
    private String returnType;

    private List<String> modifiers;
    private List<String> typeParameters;
    private List<String> thrownExceptions;
    private List<ParameterNode> parameters;

    private int returnArrayDimensions;
    private boolean hasBody;
    private BlockNode body;

    public MethodNode(
            String methodName,
            String returnType,
            int lineNumber) {

        super("Method", lineNumber);

        this.methodName = methodName;
        this.returnType = returnType;

        this.modifiers = new ArrayList<>();
        this.typeParameters = new ArrayList<>();
        this.thrownExceptions = new ArrayList<>();
        this.parameters = new ArrayList<>();

        this.returnArrayDimensions = 0;
        this.hasBody = false;
        this.body = null;
    }

    public String getMethodName() {
        return methodName;
    }

    public String getReturnType() {
        return returnType;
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

    public void addTypeParameter(String typeParameter) {

        if (typeParameter != null
                && !typeParameter.isBlank()
                && !typeParameters.contains(typeParameter)) {

            typeParameters.add(typeParameter);
        }
    }

    public List<String> getTypeParameters() {
        return List.copyOf(typeParameters);
    }

    public void addThrownException(String exceptionType) {

        if (exceptionType != null
                && !exceptionType.isBlank()
                && !thrownExceptions.contains(exceptionType)) {

            thrownExceptions.add(exceptionType);
        }
    }

    public List<String> getThrownExceptions() {
        return List.copyOf(thrownExceptions);
    }

    public void setReturnArrayDimensions(int dimensions) {

        if (dimensions < 0) {
            throw new IllegalArgumentException(
                    "Return array dimensions cannot be negative"
            );
        }

        this.returnArrayDimensions = dimensions;
    }

    public int getReturnArrayDimensions() {
        return returnArrayDimensions;
    }

    public void addAnnotation(AnnotationNode annotation) {
        addChild(annotation);
    }

    public void addParameter(ParameterNode parameter) {

        if (parameter == null
                || parameters.contains(parameter)) {
            return;
        }

        addChild(parameter);
        parameters.add(parameter);
    }

    public List<ParameterNode> getParameters() {
        return List.copyOf(parameters);
    }

    public void setBody(BlockNode body) {

        if (body == null) {
            return;
        }

        if (this.body != null) {

            if (this.body == body) {
                return;
            }

            throw new IllegalStateException(
                    "Method already has a body"
            );
        }

        addChild(body);

        this.body = body;
        this.hasBody = true;
    }

    public BlockNode getBody() {
        return body;
    }

    public boolean hasBody() {
        return hasBody;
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

        return "Method: " + methodName
                + ", Return Type: " + returnType
                + "[]".repeat(returnArrayDimensions);
    }
}
