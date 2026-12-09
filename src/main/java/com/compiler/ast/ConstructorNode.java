package com.compiler.ast;

import java.util.ArrayList;
import java.util.List;

public class ConstructorNode extends ASTNode {

    private String constructorName;
    private List<String> modifiers;

    public ConstructorNode(String constructorName, int lineNumber) {
        super("Constructor", lineNumber);

        this.constructorName = constructorName;
        this.modifiers = new ArrayList<>();
    }

    public String getConstructorName() {
        return constructorName;
    }

    public void addModifier(String modifier) {
        if (modifier != null) {
            modifiers.add(modifier);
        }
    }

    public List<String> getModifiers() {
        return List.copyOf(modifiers);
    }

    public void addParameter(ParameterNode parameter) {
        addChild(parameter);
    }

    public void setBody(BlockNode body) {
        addChild(body);
    }

    @Override
    public String getNodeInfo() {
        return "Constructor: " + constructorName;
    }
}
