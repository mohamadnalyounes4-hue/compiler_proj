package com.compiler.visitor;

import com.compiler.ast.ASTNode;
import com.compiler.ast.ThymeleafDocumentNode;
import com.compiler.ast.ThymeleafExpressionNode;
import com.compiler.generated.ThymeleafLexer;
import com.compiler.generated.ThymeleafParser;
import com.compiler.generated.ThymeleafParserBaseVisitor;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;

import java.util.ArrayList;
import java.util.List;

/** Visitor for the four expression forms supported by the Thymeleaf grammar. */
public final class ThymeleafAstVisitor extends ThymeleafParserBaseVisitor<ASTNode> {
    private final int baseLine;

    public ThymeleafAstVisitor() {
        this(1);
    }

    private ThymeleafAstVisitor(int baseLine) {
        this.baseLine = baseLine;
    }

    @Override
    public ThymeleafDocumentNode visitThymeleafDocument(ThymeleafParser.ThymeleafDocumentContext ctx) {
        int line = ctx.getStart().getType() == Token.EOF ? baseLine : lineOf(ctx);
        ThymeleafDocumentNode document = new ThymeleafDocumentNode(line);
        for (ThymeleafParser.ExpressionContext expression : ctx.expression()) {
            document.addExpression((ThymeleafExpressionNode) visit(expression));
        }
        return document;
    }

    @Override
    public ThymeleafExpressionNode visitExpression(ThymeleafParser.ExpressionContext ctx) {
        if (ctx.variableExpression() != null) {
            return (ThymeleafExpressionNode) visit(ctx.variableExpression());
        }
        if (ctx.selectionExpression() != null) {
            return (ThymeleafExpressionNode) visit(ctx.selectionExpression());
        }
        if (ctx.linkExpression() != null) {
            return (ThymeleafExpressionNode) visit(ctx.linkExpression());
        }
        return (ThymeleafExpressionNode) visit(ctx.messageExpression());
    }

    @Override
    public ThymeleafExpressionNode visitVariableExpression(ThymeleafParser.VariableExpressionContext ctx) {
        return expression(ThymeleafExpressionNode.Kind.VARIABLE, ctx, ctx.expressionContent());
    }

    @Override
    public ThymeleafExpressionNode visitSelectionExpression(ThymeleafParser.SelectionExpressionContext ctx) {
        return expression(ThymeleafExpressionNode.Kind.SELECTION, ctx, ctx.expressionContent());
    }

    @Override
    public ThymeleafExpressionNode visitLinkExpression(ThymeleafParser.LinkExpressionContext ctx) {
        return expression(ThymeleafExpressionNode.Kind.LINK, ctx, ctx.expressionContent());
    }

    @Override
    public ThymeleafExpressionNode visitMessageExpression(ThymeleafParser.MessageExpressionContext ctx) {
        return expression(ThymeleafExpressionNode.Kind.MESSAGE, ctx, ctx.expressionContent());
    }

    private ThymeleafExpressionNode expression(ThymeleafExpressionNode.Kind kind,
                                                ParserRuleContext context,
                                                ThymeleafParser.ExpressionContentContext content) {
        return new ThymeleafExpressionNode(kind, AstSource.originalText(context),
                AstSource.originalText(content), lineOf(context));
    }

    private int lineOf(ParserRuleContext context) {
        return baseLine + AstSource.lineOf(context) - 1;
    }

    /** Finds Thymeleaf expressions inside an HTML attribute or text token. */
    public static List<ThymeleafExpressionNode> parseEmbedded(String text, int baseLine) {
        List<ThymeleafExpressionNode> found = new ArrayList<>();
        for (int i = 0; i + 1 < text.length(); i++) {
            char sigil = text.charAt(i);
            if (text.charAt(i + 1) != '{' || "$*@#".indexOf(sigil) < 0) {
                continue;
            }
            int end = closingBrace(text, i + 1);
            if (end < 0) {
                continue;
            }
            String raw = text.substring(i, end + 1);
            int expressionLine = lineAt(text, baseLine, i);
            ThymeleafExpressionNode node = parseSingle(raw, expressionLine);
            if (node == null) {
                node = new ThymeleafExpressionNode(kindOf(sigil), raw,
                        raw.substring(2, raw.length() - 1), expressionLine);
            }
            String interior = raw.substring(2, raw.length() - 1);
            for (ThymeleafExpressionNode nested
                    : parseEmbedded(interior, lineAt(text, baseLine, i + 2))) {
                node.addNestedExpression(nested);
            }
            found.add(node);
            i = end;
        }
        return List.copyOf(found);
    }

    private static ThymeleafExpressionNode parseSingle(String raw, int line) {
        ThymeleafLexer lexer = new ThymeleafLexer(CharStreams.fromString(raw));
        ThymeleafParser parser = new ThymeleafParser(new CommonTokenStream(lexer));
        SyntaxErrorCollector errors = new SyntaxErrorCollector();
        lexer.removeErrorListeners();
        lexer.addErrorListener(errors);
        parser.removeErrorListeners();
        parser.addErrorListener(errors);
        ThymeleafParser.ThymeleafDocumentContext document = parser.thymeleafDocument();
        if (errors.hasErrors() || document.expression().size() != 1) {
            return null;
        }
        return (ThymeleafExpressionNode) new ThymeleafAstVisitor(line)
                .visit(document.expression(0));
    }

    private static ThymeleafExpressionNode.Kind kindOf(char sigil) {
        return switch (sigil) {
            case '$' -> ThymeleafExpressionNode.Kind.VARIABLE;
            case '*' -> ThymeleafExpressionNode.Kind.SELECTION;
            case '@' -> ThymeleafExpressionNode.Kind.LINK;
            case '#' -> ThymeleafExpressionNode.Kind.MESSAGE;
            default -> throw new IllegalArgumentException("Unknown Thymeleaf expression type");
        };
    }

    private static int closingBrace(String text, int opening) {
        int depth = 1;
        char quote = 0;
        for (int i = opening + 1; i < text.length(); i++) {
            char character = text.charAt(i);
            if (quote != 0) {
                if (character == quote && (i == 0 || text.charAt(i - 1) != '\\')) {
                    quote = 0;
                }
            } else if (character == '\'' || character == '"') {
                quote = character;
            } else if (character == '{') {
                depth++;
            } else if (character == '}' && --depth == 0) {
                return i;
            }
        }
        return -1;
    }

    private static int lineAt(String text, int baseLine, int offset) {
        int line = baseLine;
        for (int i = 0; i < offset; i++) {
            if (text.charAt(i) == '\n') {
                line++;
            }
        }
        return line;
    }
}
