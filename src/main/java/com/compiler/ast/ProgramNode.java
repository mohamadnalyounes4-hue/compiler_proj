package com.compiler.ast;

public class ProgramNode extends ASTNode {

    public ProgramNode(int lineNumber) {
        super("Program", lineNumber);
    }

    public void setPackage(PackageNode packageNode) {
        addChild(packageNode);
    }

    public void addImport(ImportNode importNode) {
        addChild(importNode);
    }

    public void addClass(ClassNode classNode) {
        addChild(classNode);
    }

    @Override
    public String getNodeInfo() {
        return "Program";
    }
}
