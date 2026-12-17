package com.compiler.ast;

import java.util.List;

/** Root of one HTML or Thymeleaf template file. */
public final class HtmlDocumentNode extends ASTNode {
    public HtmlDocumentNode(int lineNumber) {
        super("HtmlDocument", lineNumber);
    }

    public void addContent(ASTNode content) {
        addChild(content);
    }

    public List<ASTNode> getContent() {
        return getChildren();
    }

    @Override
    public String getNodeInfo() {
        return "HTML document";
    }
}
