package com.compiler.ast;

import java.util.ArrayList;
import java.util.List;

public class ClassNode extends ASTNode {

    private String className;
    private String superClass;
    private List<String> interfaces;
    private List<String> modifiers;

    public ClassNode(String className, int lineNumber) {
        super("Class", lineNumber);

        this.className = className;
        this.interfaces = new ArrayList<>();
        this.modifiers = new ArrayList<>();
    }
    public ClassNode(
            String className,
            String superClass,
            List<String> interfaces,
            int lineNumber) {

        this(className, lineNumber);

        this.superClass = superClass;

        if (interfaces != null) {
            this.interfaces.addAll(interfaces);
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
        if (interfaceName != null) {
            interfaces.add(interfaceName);
        }
    }

    public List<String> getInterfaces() {
        return List.copyOf(interfaces);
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

    public void addField(FieldNode field) {
        addChild(field);
    }

    public void addMethod(MethodNode method) {
        addChild(method);
    }

    public void addConstructor(ConstructorNode constructor) {
        addChild(constructor);
    }

    @Override
    public String getNodeInfo() {
        return "Class: " + className;
    }
}
