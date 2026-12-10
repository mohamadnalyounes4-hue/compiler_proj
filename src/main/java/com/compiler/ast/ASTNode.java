
package com.compiler.ast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class ASTNode {

    protected String nodeName;
    protected int lineNumber;
    protected List<ASTNode> children;
    protected ASTNode parent;

    public ASTNode(String nodeName, int lineNumber) {
        this.nodeName = nodeName;
        this.lineNumber = lineNumber;
        this.children = new ArrayList<>();
        this.parent = null;
    }

    public String getNodeName() {
        return nodeName;
    }

    public int getLineNumber() {
        return lineNumber;
    }

    public ASTNode getParent() {
        return parent;
    }

    public List<ASTNode> getChildren() {
        return Collections.unmodifiableList(children);
    }

    public void addChild(ASTNode child) {

        if (child == null) {
            return;
        }

        // Prevent adding the same node as its own child
        if (child == this) {
            throw new IllegalArgumentException(
                    "A node cannot be its own child"
            );
        }

        // Prevent creating cycles in the AST
        ASTNode current = this;

        while (current != null) {

            if (current == child) {
                throw new IllegalArgumentException(
                        "Adding this child would create a cycle in AST"
                );
            }

            current = current.parent;
        }

        // Prevent assigning one node to multiple parents
        if (child.parent != null) {
            throw new IllegalArgumentException(
                    "This node already has a parent"
            );
        }

        children.add(child);
        child.parent = this;
    }

    public abstract String getNodeInfo();
}
