
package com.compiler.ast;

import java.util.ArrayList;
import java.util.List;

public class BlockNode extends ASTNode {

    public BlockNode(int lineNumber) {
        super("Block", lineNumber);
    }

    public void addStatement(ASTNode statement) {
        addChild(statement);
    }

    public List<ASTNode> getStatements() {
        return List.copyOf(getChildren());
    }

    @Override
    public String getNodeInfo() {
        return "Block";
    }
}
