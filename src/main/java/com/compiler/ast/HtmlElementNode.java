package com.compiler.ast;

import java.util.List;

public final class HtmlElementNode extends ASTNode {
    private final String tagName;
    private final boolean selfClosing;

    public HtmlElementNode(String tagName, boolean selfClosing, int lineNumber) {
        super("HtmlElement", lineNumber);
        this.tagName = tagName;
        this.selfClosing = selfClosing;
    }

    public String getTagName() {
        return tagName;
    }

    public boolean isSelfClosing() {
        return selfClosing;
    }

    public void addAttribute(HtmlAttributeNode attribute) {
        addChild(attribute);
    }

    public void addContent(ASTNode content) {
        addChild(content);
    }

    public List<HtmlAttributeNode> getAttributes() {
        return getChildren().stream().filter(HtmlAttributeNode.class::isInstance)
                .map(HtmlAttributeNode.class::cast).toList();
    }

    public List<ASTNode> getContent() {
        return getChildren().stream().filter(node -> !(node instanceof HtmlAttributeNode)).toList();
    }

    @Override
    public String getNodeInfo() {
        return "HTML element: <" + tagName + (selfClosing ? "/>" : ">");
    }
}
