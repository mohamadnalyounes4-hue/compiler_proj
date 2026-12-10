package com.compiler.ast;

public class ContinueNode extends ASTNode {

    public ContinueNode(int lineNumber) {
        super("Continue", lineNumber);
    }

    @Override
    public String getNodeInfo() {
        return "Continue";
    }
}
