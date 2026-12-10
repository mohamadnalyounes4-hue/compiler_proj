
package com.compiler.ast;

import java.util.ArrayList;
import java.util.List;

public class InterfaceNode extends ASTNode {

    private String interfaceName;
    private List<String> modifiers;
    private List<String> typeParameters;
    private List<String> extendedInterfaces;

    public InterfaceNode(String interfaceName, int lineNumber) {
        super("Interface", lineNumber);

        this.interfaceName = interfaceName;
        this.modifiers = new ArrayList<>();
        this.typeParameters = new ArrayList<>();
        this.extendedInterfaces = new ArrayList<>();
    }

    public String getInterfaceName() {
        return interfaceName;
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

    public List<String> getTypeParameters() {
        return List.copyOf(typeParameters);
    }

    public void addTypeParameter(String typeParameter) {
        if (typeParameter != null
                && !typeParameter.isBlank()
                && !typeParameters.contains(typeParameter)) {

            typeParameters.add(typeParameter);
        }
    }

    public List<String> getExtendedInterfaces() {
        return List.copyOf(extendedInterfaces);
    }

    public void addExtendedInterface(String interfaceType) {
        if (interfaceType != null
                && !interfaceType.isBlank()
                && !extendedInterfaces.contains(interfaceType)) {

            extendedInterfaces.add(interfaceType);
        }
    }

    public void addAnnotation(AnnotationNode annotation) {
        addChild(annotation);
    }

    public void addMethod(MethodNode method) {
        addChild(method);
    }

    public void addField(FieldNode field) {
        addChild(field);
    }

    public void addNestedType(ASTNode nestedType) {
        addChild(nestedType);
    }

    public List<ASTNode> getAnnotations() {
        return getChildrenByType(AnnotationNode.class);
    }

    public List<ASTNode> getMethods() {
        return getChildrenByType(MethodNode.class);
    }

    public List<ASTNode> getFields() {
        return getChildrenByType(FieldNode.class);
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
        return "Interface: " + interfaceName;
    }
}
