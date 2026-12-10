package com.compiler.ast;

public class ImportNode extends ASTNode {

    private String importName;
    private boolean isStatic;
    private boolean isWildcard;

    public ImportNode(
            String importName,
            boolean isStatic,
            boolean isWildcard,
            int lineNumber) {

        super("Import", lineNumber);
        this.importName = importName;
        this.isStatic = isStatic;
        this.isWildcard = isWildcard;
    }
    public ImportNode(String importName, int lineNumber) {
        this(importName, false, false, lineNumber);
    }

    public String getImportName() {
        return importName;
    }

    public boolean isStatic() {
        return isStatic;
    }

    public boolean isWildcard() {
        return isWildcard;
    }

    @Override
    public String getNodeInfo() {
        return "Import: "
                + (isStatic ? "static " : "")
                + importName
                + (isWildcard ? ".*" : "");
    }
}
