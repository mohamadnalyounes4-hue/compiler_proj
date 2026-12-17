package com.compiler.printing;

import com.compiler.ast.ASTNode;

/**
 * Prints an AST using the parent/child relationships stored by ASTNode.
 */
public final class ASTPrinter {

    private final String indentation;

    public ASTPrinter() {
        this("  ");
    }

    public ASTPrinter(String indentation) {
        if (indentation == null || indentation.isEmpty()) {
            throw new IllegalArgumentException("Indentation cannot be empty");
        }

        this.indentation = indentation;
    }

    public String print(ASTNode root) {
        if (root == null) {
            return "(empty AST)" + System.lineSeparator();
        }

        StringBuilder output = new StringBuilder();
        appendNode(root, output, 0);
        return output.toString();
    }

    private void appendNode(ASTNode node, StringBuilder output, int depth) {
        output.append(indentation.repeat(depth))
                .append(node.getNodeName())
                .append(" { ")
                .append(node.getNodeInfo())
                .append(", line=")
                .append(node.getLineNumber())
                .append(" }")
                .append(System.lineSeparator());

        for (ASTNode child : node.getChildren()) {
            appendNode(child, output, depth + 1);
        }
    }
}
