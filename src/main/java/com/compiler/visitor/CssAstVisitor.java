package com.compiler.visitor;

import com.compiler.ast.ASTNode;
import com.compiler.ast.CssDeclarationNode;
import com.compiler.ast.CssDocumentNode;
import com.compiler.ast.CssRuleNode;
import com.compiler.ast.CssSelectorNode;
import com.compiler.generated.CSSParser;
import com.compiler.generated.CSSParserBaseVisitor;
import org.antlr.v4.runtime.Token;

/** Converts CSS rules into selector and declaration nodes. */
public final class CssAstVisitor extends CSSParserBaseVisitor<ASTNode> {
    @Override
    public CssDocumentNode visitCssDocument(CSSParser.CssDocumentContext ctx) {
        int line = ctx.getStart().getType() == Token.EOF ? 1 : AstSource.lineOf(ctx);
        CssDocumentNode document = new CssDocumentNode(line);
        for (CSSParser.CssRuleContext rule : ctx.cssRule()) {
            document.addRule((CssRuleNode) visit(rule));
        }
        return document;
    }

    @Override
    public CssRuleNode visitCssRule(CSSParser.CssRuleContext ctx) {
        CssRuleNode rule = new CssRuleNode(AstSource.lineOf(ctx));
        for (CSSParser.SelectorContext selector : ctx.selectorList().selector()) {
            rule.addSelector((CssSelectorNode) visit(selector));
        }
        for (CSSParser.DeclarationContext declaration : ctx.declaration()) {
            rule.addDeclaration((CssDeclarationNode) visit(declaration));
        }
        return rule;
    }

    @Override
    public CssSelectorNode visitSelector(CSSParser.SelectorContext ctx) {
        return new CssSelectorNode(AstSource.originalText(ctx), AstSource.lineOf(ctx));
    }

    @Override
    public CssDeclarationNode visitDeclaration(CSSParser.DeclarationContext ctx) {
        return new CssDeclarationNode(ctx.IDENTIFIER().getText(),
                AstSource.originalText(ctx.cssValue()), AstSource.lineOf(ctx));
    }
}
