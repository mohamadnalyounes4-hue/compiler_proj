package com.compiler.visitor;

import com.compiler.ast.ASTNode;

import java.util.IdentityHashMap;

/** Checks ownership, source lines, and cycles before an AST is handed to consumers. */
public final class AstIntegrity {
    private AstIntegrity() {
    }

    public static void requireTree(ASTNode root) {
        if (root == null || root.getParent() != null) {
            throw new IllegalArgumentException("AST root must exist and have no parent");
        }
        walk(root, new IdentityHashMap<>());
    }

    private static void walk(ASTNode node, IdentityHashMap<ASTNode, Boolean> seen) {
        if (seen.put(node, Boolean.TRUE) != null) {
            throw new IllegalStateException("AST node is repeated or forms a cycle");
        }
        if (node.getLineNumber() < 1) {
            throw new IllegalStateException("AST node has an invalid source line: " + node.getNodeName());
        }
        for (ASTNode child : node.getChildren()) {
            if (child == null || child.getParent() != node) {
                throw new IllegalStateException("AST child has an invalid parent");
            }
            walk(child, seen);
        }
    }
}
