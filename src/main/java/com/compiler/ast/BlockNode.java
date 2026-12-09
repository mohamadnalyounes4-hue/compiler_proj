package com.compiler.ast;

public class BlockNode extends ASTNode {

    public BlockNode(int lineNumber) {
        super("Block", lineNumber);
    }

    public void addStatement(ASTNode statement) {
        addChild(statement);
    }

    @Override
    public String getNodeInfo() {
        return "Block";
    }
}