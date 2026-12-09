package com.compiler.ast;

public class ImportNode extends ASTNode {

    private String importName;

    public ImportNode(String importName, int lineNumber) {
        super("Import", lineNumber);
        this.importName = importName;
    }

    public String getImportName() {
        return importName;
    }

    @Override
    public String getNodeInfo() {
        return "Import: " + importName;
    }
}
