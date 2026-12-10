
package com.compiler.ast;

import java.util.ArrayList;
import java.util.List;

public class EnumNode extends ASTNode {

    private String enumName;
    private List<String> modifiers;
    private List<String> implementedInterfaces;

    public EnumNode(String enumName, int lineNumber) {
        super("Enum", lineNumber);

        this.enumName = enumName;
        this.modifiers = new ArrayList<>();
        this.implementedInterfaces = new ArrayList<>();
    }

    public String getEnumName() {
        return enumName;
    }

    public List<String> getModifiers() {
        return List.copyOf(modifiers);
    }

    public void addModifier(String modifier) {
        if (modifier != null
                && !modifier.isBlank()
                && !modifiers.contains(modifier)) {

            modifiers.add(modifier);
        }
    }

    public List<String> getImplementedInterfaces() {
        return List.copyOf(implementedInterfaces);
    }

    public void addImplementedInterface(String interfaceType) {
        if (interfaceType != null
                && !interfaceType.isBlank()
                && !implementedInterfaces.contains(interfaceType)) {

            implementedInterfaces.add(interfaceType);
        }
    }

    public void addAnnotation(AnnotationNode annotation) {
        addChild(annotation);
    }

    public void addField(FieldNode field) {
        addChild(field);
    }

    public void addMethod(MethodNode method) {
        addChild(method);
    }

    public void addConstructor(ConstructorNode constructor) {
        addChild(constructor);
    }

    public void addNestedType(ASTNode nestedType) {
        addChild(nestedType);
    }

    public List<ASTNode> getAnnotations() {
        return getChildrenByType(AnnotationNode.class);
    }

    public List<ASTNode> getFields() {
        return getChildrenByType(FieldNode.class);
    }

    public List<ASTNode> getMethods() {
        return getChildrenByType(MethodNode.class);
    }

    public List<ASTNode> getConstructors() {
        return getChildrenByType(ConstructorNode.class);
    }

    public List<ASTNode> getNestedTypes() {

        List<ASTNode> result = new ArrayList<>();

        for (ASTNode child : getChildren()) {
            if (child instanceof ClassNode
                    || child instanceof InterfaceNode
                    || child instanceof EnumNode) {

                result.add(child);
            }
        }

        return List.copyOf(result);
    }

    private List<ASTNode> getChildrenByType(Class<?> type) {

        List<ASTNode> result = new ArrayList<>();

        for (ASTNode child : getChildren()) {
            if (type.isInstance(child)) {
                result.add(child);
            }
        }

        return List.copyOf(result);
    }

    @Override
    public String getNodeInfo() {
        return "Enum: " + enumName;
    }
}
