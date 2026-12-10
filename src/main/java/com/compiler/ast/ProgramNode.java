
package com.compiler.ast;

public class ProgramNode extends ASTNode {

    private PackageNode packageNode;

    public ProgramNode(int lineNumber) {
        super("Program", lineNumber);
    }

    public void setPackage(PackageNode packageNode) {

        if (packageNode == null) {
            return;
        }

        if (this.packageNode != null) {
            throw new IllegalStateException(
                    "Program can have only one package declaration"
            );
        }

        addChild(packageNode);
        this.packageNode = packageNode;
    }

    public PackageNode getPackage() {
        return packageNode;
    }

    public void addImport(ImportNode importNode) {
        addChild(importNode);
    }

    public void addClass(ClassNode classNode) {
        addChild(classNode);
    }

    public void addInterface(InterfaceNode interfaceNode) {
        addChild(interfaceNode);
    }

    public void addEnum(EnumNode enumNode) {
        addChild(enumNode);
    }

    public void addType(ASTNode typeNode) {
        addChild(typeNode);
    }

    @Override
    public String getNodeInfo() {
        return "Program";
    }
}
