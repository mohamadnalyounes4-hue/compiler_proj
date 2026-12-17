package com.compiler.visitor;

import com.compiler.ast.ASTNode;
import com.compiler.ast.HtmlAttributeNode;
import com.compiler.ast.HtmlDocumentNode;
import com.compiler.ast.HtmlElementNode;
import com.compiler.ast.HtmlTextNode;
import com.compiler.generated.HTMLLexer;
import com.compiler.generated.HTMLParser;
import com.compiler.generated.HTMLParserBaseVisitor;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.TerminalNode;

/** Builds HTML nodes and attaches embedded Thymeleaf expressions to their hosts. */
public final class HtmlAstVisitor extends HTMLParserBaseVisitor<ASTNode> {
    @Override
    public HtmlDocumentNode visitHtmlDocument(HTMLParser.HtmlDocumentContext ctx) {
        int line = ctx.getStart().getType() == Token.EOF ? 1 : AstSource.lineOf(ctx);
        HtmlDocumentNode document = new HtmlDocumentNode(line);
        for (ParseTree child : ctx.children) {
            if (child instanceof HTMLParser.HtmlElementContext element) {
                document.addContent(visit(element));
            } else if (child instanceof TerminalNode terminal
                    && terminal.getSymbol().getType() == HTMLLexer.TEXT) {
                document.addContent(textNode(terminal));
            }
        }
        return document;
    }

    @Override
    public HtmlElementNode visitHtmlElement(HTMLParser.HtmlElementContext ctx) {
        if (ctx.selfClosingTag() != null) {
            HTMLParser.SelfClosingTagContext tag = ctx.selfClosingTag();
            HtmlElementNode element = new HtmlElementNode(
                    tag.ATTRIBUTE_NAME().getText(), true, AstSource.lineOf(ctx));
            for (HTMLParser.AttributeContext attribute : tag.attribute()) {
                element.addAttribute((HtmlAttributeNode) visit(attribute));
            }
            return element;
        }

        HTMLParser.OpenTagContext open = ctx.openTag();
        String tagName = open.ATTRIBUTE_NAME().getText();
        String closingName = ctx.closeTag().ATTRIBUTE_NAME().getText();
        if (!tagName.equalsIgnoreCase(closingName)) {
            throw new IllegalArgumentException("HTML closing tag </" + closingName
                    + "> does not match <" + tagName + "> at line " + AstSource.lineOf(ctx));
        }
        HtmlElementNode element = new HtmlElementNode(tagName, false, AstSource.lineOf(ctx));
        for (HTMLParser.AttributeContext attribute : open.attribute()) {
            element.addAttribute((HtmlAttributeNode) visit(attribute));
        }
        for (HTMLParser.HtmlContentContext content : ctx.htmlContent()) {
            element.addContent(visit(content));
        }
        return element;
    }

    @Override
    public ASTNode visitHtmlContent(HTMLParser.HtmlContentContext ctx) {
        if (ctx.htmlElement() != null) {
            return visit(ctx.htmlElement());
        }
        return textNode(ctx.TEXT());
    }

    @Override
    public HtmlAttributeNode visitAttribute(HTMLParser.AttributeContext ctx) {
        String quoted = ctx.STRING_VALUE() == null ? null : ctx.STRING_VALUE().getText();
        String value = quoted == null ? null : quoted.substring(1, quoted.length() - 1);
        HtmlAttributeNode attribute = new HtmlAttributeNode(
                ctx.ATTRIBUTE_NAME().getText(), value, AstSource.lineOf(ctx));
        if (value != null) {
            for (var expression : ThymeleafAstVisitor.parseEmbedded(value, AstSource.lineOf(ctx))) {
                attribute.addExpression(expression);
            }
        }
        return attribute;
    }

    private HtmlTextNode textNode(TerminalNode token) {
        String value = token.getText();
        HtmlTextNode node = new HtmlTextNode(value, token.getSymbol().getLine());
        for (var expression : ThymeleafAstVisitor.parseEmbedded(value, token.getSymbol().getLine())) {
            node.addExpression(expression);
        }
        return node;
    }
}
