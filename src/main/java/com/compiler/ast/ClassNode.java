
package com.compiler.ast;

import java.util.ArrayList;
import java.util.List;

public class ClassNode extends ASTNode {

    private String className;
    private String superClass;

    private List<String> interfaces;
    private List<String> modifiers;
    private List<String> typeParameters;

    public ClassNode(String className, int lineNumber) {
        super("Class", lineNumber);

        this.className = className;
        this.interfaces = new ArrayList<>();
        this.modifiers = new ArrayList<>();
        this.typeParameters = new ArrayList<>();
    }

    public ClassNode(
            String className,
            String superClass,
            List<String> interfaces,
            int lineNumber) {

        this(className, lineNumber);

        this.superClass = superClass;

        if (interfaces != null) {
            for (String interfaceName : interfaces) {
                addInterface(interfaceName);
            }
        }
    }

    public String getClassName() {
        return className;
    }

    public String getSuperClass() {
        return superClass;
    }

    public void setSuperClass(String superClass) {
        this.superClass = superClass;
    }

    public void addInterface(String interfaceName) {
        if (interfaceName != null
                && !interfaceName.isBlank()
                && !interfaces.contains(interfaceName)) {

            interfaces.add(interfaceName);
        }
    }

    public List<String> getInterfaces() {
        return List.copyOf(interfaces);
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
        return "Class: " + className;
    }
}
