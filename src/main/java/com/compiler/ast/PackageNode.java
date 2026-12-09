package com.compiler.ast;

public class PackageNode extends ASTNode {

    private String packageName;

    public PackageNode(String packageName, int lineNumber) {
        super("Package", lineNumber);
        this.packageName = packageName;
    }

    public String getPackageName() {
        return packageName;
    }

    @Override
    public String getNodeInfo() {
        return "Package: " + packageName;
    }
}
