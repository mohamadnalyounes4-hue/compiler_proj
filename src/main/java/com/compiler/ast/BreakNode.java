package com.compiler.ast;

public class BreakNode extends ASTNode {

    public BreakNode(int lineNumber) {
        super("Break", lineNumber);
    }

    @Override
    public String getNodeInfo() {
        return "Break";
    }
}
