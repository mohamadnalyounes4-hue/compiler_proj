
package com.compiler.ast;

import java.util.ArrayList;
import java.util.List;

public class ConstructorNode extends ASTNode {

    private String constructorName;

    private List<String> modifiers;
    private List<String> thrownExceptions;
    private List<ParameterNode> parameters;

    private boolean hasBody;
    private BlockNode body;

    public ConstructorNode(String constructorName, int lineNumber) {

        super("Constructor", lineNumber);

        this.constructorName = constructorName;

        this.modifiers = new ArrayList<>();
        this.thrownExceptions = new ArrayList<>();
        this.parameters = new ArrayList<>();

        this.hasBody = false;
        this.body = null;
    }

    public String getConstructorName() {
        return constructorName;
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
                    "Constructor already has a body"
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
        return "Constructor: " + constructorName;
    }
}
