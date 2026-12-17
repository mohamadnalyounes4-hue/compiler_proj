package com.compiler.visitor;

import com.compiler.ast.ASTNode;
import com.compiler.ast.AnnotationNode;
import com.compiler.ast.BlockNode;
import com.compiler.ast.BreakNode;
import com.compiler.ast.ClassNode;
import com.compiler.ast.ConstructorNode;
import com.compiler.ast.ContinueNode;
import com.compiler.ast.DoWhileNode;
import com.compiler.ast.EnumNode;
import com.compiler.ast.ExpressionNode;
import com.compiler.ast.FieldNode;
import com.compiler.ast.ForNode;
import com.compiler.ast.IfNode;
import com.compiler.ast.ImportNode;
import com.compiler.ast.InterfaceNode;
import com.compiler.ast.LocalVariableDeclarationNode;
import com.compiler.ast.MethodNode;
import com.compiler.ast.PackageNode;
import com.compiler.ast.ParameterNode;
import com.compiler.ast.ProgramNode;
import com.compiler.ast.ReturnNode;
import com.compiler.ast.ThrowNode;
import com.compiler.ast.VariableDeclaratorNode;
import com.compiler.ast.WhileNode;
import com.compiler.grammar.JavaParser;
import com.compiler.grammar.JavaParserBaseVisitor;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.Token;
import org.antlr.v4.runtime.tree.TerminalNode;

import java.util.List;

/**
 * Converts the Java grammar's declarations, statements, and expressions into AST nodes.
 */
public class JavaAstVisitor extends JavaParserBaseVisitor<ASTNode> {

    /** Returns the one-based source line where this parser rule begins. */
    protected final int lineOf(ParserRuleContext context) {
        if (context == null) {
            throw new IllegalArgumentException("Parser context cannot be null");
        }

        Token start = context.getStart();
        if (start == null || start.getLine() < 1) {
            throw new IllegalArgumentException("Parser context has no valid start line");
        }

        return start.getLine();
    }

    @Override
    public ProgramNode visitCompilationUnit(JavaParser.CompilationUnitContext ctx) {
        int line = ctx.getStart().getType() == Token.EOF ? 1 : lineOf(ctx);
        ProgramNode program = new ProgramNode(line);
        if (ctx.packageDeclaration() != null) {
            program.setPackage((PackageNode) visit(ctx.packageDeclaration()));
        }
        for (JavaParser.ImportDeclarationContext declaration : ctx.importDeclaration()) {
            program.addImport((ImportNode) visit(declaration));
        }
        for (JavaParser.TypeDeclarationContext declaration : ctx.typeDeclaration()) {
            program.addType(visit(declaration));
        }
        return program;
    }

    @Override
    public PackageNode visitPackageDeclaration(JavaParser.PackageDeclarationContext ctx) {
        return new PackageNode(ctx.qualifiedName().getText(), lineOf(ctx));
    }

    @Override
    public ImportNode visitImportDeclaration(JavaParser.ImportDeclarationContext ctx) {
        return new ImportNode(
                ctx.qualifiedName().getText(),
                ctx.STATIC() != null,
                ctx.MULTIPLY() != null,
                lineOf(ctx));
    }

    @Override
    public ASTNode visitTypeDeclaration(JavaParser.TypeDeclarationContext ctx) {
        if (ctx.classDeclaration() != null) {
            return classNode(ctx.classDeclaration(), ctx.annotation(), ctx.modifier());
        }
        if (ctx.interfaceDeclaration() != null) {
            return interfaceNode(ctx.interfaceDeclaration(), ctx.annotation(), ctx.modifier());
        }
        return enumNode(ctx.enumDeclaration(), ctx.annotation(), ctx.modifier());
    }

    @Override
    public ClassNode visitClassDeclaration(JavaParser.ClassDeclarationContext ctx) {
        return classNode(ctx, List.of(), List.of());
    }

    private ClassNode classNode(JavaParser.ClassDeclarationContext ctx,
                                List<JavaParser.AnnotationContext> annotations,
                                List<JavaParser.ModifierContext> modifiers) {
        ClassNode node = new ClassNode(ctx.IDENTIFIER().getText(), lineOf(ctx));
        if (ctx.typeType() != null) {
            node.setSuperClass(ctx.typeType().getText());
        }
        if (ctx.typeList() != null) {
            for (JavaParser.TypeTypeContext type : ctx.typeList().typeType()) {
                node.addInterface(type.getText());
            }
        }
        if (ctx.typeParameters() != null) {
            for (TerminalNode parameter : ctx.typeParameters().IDENTIFIER()) {
                node.addTypeParameter(parameter.getText());
            }
        }
        addTypeMetadata(node, annotations, modifiers);
        addMembers(node, ctx.classBody().classMember());
        return node;
    }

    @Override
    public InterfaceNode visitInterfaceDeclaration(JavaParser.InterfaceDeclarationContext ctx) {
        return interfaceNode(ctx, List.of(), List.of());
    }

    private InterfaceNode interfaceNode(JavaParser.InterfaceDeclarationContext ctx,
                                        List<JavaParser.AnnotationContext> annotations,
                                        List<JavaParser.ModifierContext> modifiers) {
        InterfaceNode node = new InterfaceNode(ctx.IDENTIFIER().getText(), lineOf(ctx));
        if (ctx.typeList() != null) {
            for (JavaParser.TypeTypeContext type : ctx.typeList().typeType()) {
                node.addExtendedInterface(type.getText());
            }
        }
        if (ctx.typeParameters() != null) {
            for (TerminalNode parameter : ctx.typeParameters().IDENTIFIER()) {
                node.addTypeParameter(parameter.getText());
            }
        }
        addTypeMetadata(node, annotations, modifiers);
        addMembers(node, ctx.interfaceBody().classMember());
        return node;
    }

    @Override
    public EnumNode visitEnumDeclaration(JavaParser.EnumDeclarationContext ctx) {
        return enumNode(ctx, List.of(), List.of());
    }

    private EnumNode enumNode(JavaParser.EnumDeclarationContext ctx,
                              List<JavaParser.AnnotationContext> annotations,
                              List<JavaParser.ModifierContext> modifiers) {
        EnumNode node = new EnumNode(ctx.IDENTIFIER().getText(), lineOf(ctx));
        addTypeMetadata(node, annotations, modifiers);
        addMembers(node, ctx.classBody().classMember());
        return node;
    }

    private void addTypeMetadata(ASTNode owner,
                                 List<JavaParser.AnnotationContext> annotations,
                                 List<JavaParser.ModifierContext> modifiers) {
        for (JavaParser.AnnotationContext annotation : annotations) {
            owner.addChild(visit(annotation));
        }
        for (JavaParser.ModifierContext modifier : modifiers) {
            addModifier(owner, modifier.getText());
        }
    }

    private void addMembers(ASTNode owner, List<JavaParser.ClassMemberContext> members) {
        for (JavaParser.ClassMemberContext member : members) {
            owner.addChild(visit(member));
        }
    }

    @Override
    public ASTNode visitClassMember(JavaParser.ClassMemberContext ctx) {
        if (ctx.fieldDeclaration() != null) {
            return visit(ctx.fieldDeclaration());
        }
        if (ctx.methodDeclaration() != null) {
            return visit(ctx.methodDeclaration());
        }
        if (ctx.constructorDeclaration() != null) {
            return visit(ctx.constructorDeclaration());
        }
        if (ctx.classDeclaration() != null) {
            return visit(ctx.classDeclaration());
        }
        if (ctx.interfaceDeclaration() != null) {
            return visit(ctx.interfaceDeclaration());
        }
        return null; // A standalone semicolon has no semantic member.
    }

    @Override
    public FieldNode visitFieldDeclaration(JavaParser.FieldDeclarationContext ctx) {
        JavaParser.VariableDeclaratorContext first = ctx.variableDeclarators().variableDeclarator(0);
        FieldNode node = new FieldNode(
                first.IDENTIFIER().getText(),
                ctx.typeType().getText(),
                expressionText(first.expression()),
                lineOf(ctx));
        for (JavaParser.AnnotationContext annotation : ctx.annotation()) {
            node.addAnnotation((AnnotationNode) visit(annotation));
        }
        for (JavaParser.ModifierContext modifier : ctx.modifier()) {
            node.addModifier(modifier.getText());
        }
        for (JavaParser.VariableDeclaratorContext declarator : ctx.variableDeclarators().variableDeclarator()) {
            node.addDeclarator((VariableDeclaratorNode) visit(declarator));
        }
        return node;
    }

    @Override
    public VariableDeclaratorNode visitVariableDeclarator(JavaParser.VariableDeclaratorContext ctx) {
        VariableDeclaratorNode node = new VariableDeclaratorNode(ctx.IDENTIFIER().getText(), lineOf(ctx));
        node.setArrayDimensions(ctx.arraySuffix().size());
        if (ctx.expression() != null) {
            node.setInitialValue(ctx.expression().getText());
            node.setInitialExpression((ExpressionNode) visit(ctx.expression()));
        }
        return node;
    }

    @Override
    public MethodNode visitMethodDeclaration(JavaParser.MethodDeclarationContext ctx) {
        MethodNode node = new MethodNode(
                ctx.IDENTIFIER().getText(), ctx.typeTypeOrVoid().getText(), lineOf(ctx));
        node.setReturnArrayDimensions(ctx.arraySuffix().size());
        for (JavaParser.AnnotationContext annotation : ctx.annotation()) {
            node.addAnnotation((AnnotationNode) visit(annotation));
        }
        for (JavaParser.ModifierContext modifier : ctx.modifier()) {
            node.addModifier(modifier.getText());
        }
        if (ctx.typeParameters() != null) {
            for (TerminalNode parameter : ctx.typeParameters().IDENTIFIER()) {
                node.addTypeParameter(parameter.getText());
            }
        }
        if (ctx.typeList() != null) {
            for (JavaParser.TypeTypeContext type : ctx.typeList().typeType()) {
                node.addThrownException(type.getText());
            }
        }
        addParameters(node, ctx.parameterList());
        if (ctx.methodBody().block() != null) {
            node.setBody((BlockNode) visit(ctx.methodBody().block()));
        }
        return node;
    }

    @Override
    public ConstructorNode visitConstructorDeclaration(JavaParser.ConstructorDeclarationContext ctx) {
        ConstructorNode node = new ConstructorNode(ctx.IDENTIFIER().getText(), lineOf(ctx));
        for (JavaParser.AnnotationContext annotation : ctx.annotation()) {
            node.addAnnotation((AnnotationNode) visit(annotation));
        }
        for (JavaParser.ModifierContext modifier : ctx.modifier()) {
            node.addModifier(modifier.getText());
        }
        if (ctx.typeList() != null) {
            for (JavaParser.TypeTypeContext type : ctx.typeList().typeType()) {
                node.addThrownException(type.getText());
            }
        }
        addParameters(node, ctx.parameterList());
        if (ctx.methodBody().block() != null) {
            node.setBody((BlockNode) visit(ctx.methodBody().block()));
        }
        return node;
    }

    private void addParameters(ASTNode owner, JavaParser.ParameterListContext list) {
        if (list == null) {
            return;
        }
        for (JavaParser.ParameterContext parameter : list.parameter()) {
            ParameterNode node = (ParameterNode) visit(parameter);
            if (owner instanceof MethodNode method) {
                method.addParameter(node);
            } else if (owner instanceof ConstructorNode constructor) {
                constructor.addParameter(node);
            }
        }
    }

    @Override
    public ParameterNode visitParameter(JavaParser.ParameterContext ctx) {
        ParameterNode node = new ParameterNode(
                ctx.IDENTIFIER().getText(), ctx.typeType().getText(), lineOf(ctx));
        node.setVarargs(ctx.ELLIPSIS() != null);
        node.setArrayDimensions(ctx.arraySuffix().size());
        for (JavaParser.AnnotationContext annotation : ctx.annotation()) {
            node.addAnnotation((AnnotationNode) visit(annotation));
        }
        for (JavaParser.ModifierContext modifier : ctx.modifier()) {
            node.addModifier(modifier.getText());
        }
        return node;
    }

    @Override
    public AnnotationNode visitAnnotation(JavaParser.AnnotationContext ctx) {
        if (ctx.springAnnotation() != null) {
            JavaParser.SpringAnnotationContext spring = ctx.springAnnotation();
            return new AnnotationNode(
                    spring.getStart().getText().substring(1),
                    annotationArgumentsText(spring.annotationArguments()),
                    lineOf(ctx));
        }
        return new AnnotationNode(
                ctx.qualifiedName().getText(),
                annotationArgumentsText(ctx.annotationArguments()),
                lineOf(ctx));
    }

    private String annotationArgumentsText(JavaParser.AnnotationArgumentsContext ctx) {
        if (ctx == null) {
            return null;
        }
        String text = ctx.getText();
        return text.length() <= 2 ? null : text.substring(1, text.length() - 1);
    }

    private void addModifier(ASTNode owner, String modifier) {
        if (owner instanceof ClassNode node) {
            node.addModifier(modifier);
        } else if (owner instanceof InterfaceNode node) {
            node.addModifier(modifier);
        } else if (owner instanceof EnumNode node) {
            node.addModifier(modifier);
        }
    }

    @Override
    public BlockNode visitBlock(JavaParser.BlockContext ctx) {
        BlockNode node = new BlockNode(lineOf(ctx));
        for (JavaParser.StatementContext statement : ctx.statement()) {
            node.addStatement(visit(statement));
        }
        return node;
    }

    @Override
    public ASTNode visitStatement(JavaParser.StatementContext ctx) {
        if (ctx.block() != null) {
            return visit(ctx.block());
        }
        if (ctx.RETURN() != null) {
            ReturnNode node = new ReturnNode(expressionText(ctx.expression()), lineOf(ctx));
            if (ctx.expression() != null) {
                node.setExpression((ExpressionNode) visit(ctx.expression()));
            }
            return node;
        }
        if (ctx.localVariableDeclaration() != null) {
            return visit(ctx.localVariableDeclaration());
        }
        if (ctx.IF() != null) {
            IfNode node = new IfNode(ctx.expression().getText(), lineOf(ctx));
            node.setConditionExpression((ExpressionNode) visit(ctx.expression()));
            node.setThenBranch(visitBody(ctx.statement(0)));
            if (ctx.ELSE() != null) {
                node.setElseBranch(visitBody(ctx.statement(1)));
            }
            return node;
        }
        if (ctx.WHILE() != null && ctx.DO() == null) {
            WhileNode node = new WhileNode(ctx.expression().getText(), lineOf(ctx));
            node.setConditionExpression((ExpressionNode) visit(ctx.expression()));
            node.setBody(visitBody(ctx.statement(0)));
            return node;
        }
        if (ctx.DO() != null) {
            DoWhileNode node = new DoWhileNode(ctx.expression().getText(), lineOf(ctx));
            node.setBody(visitBody(ctx.statement(0)));
            node.setConditionExpression((ExpressionNode) visit(ctx.expression()));
            return node;
        }
        if (ctx.FOR() != null) {
            ForNode node = new ForNode(lineOf(ctx));
            JavaParser.ForControlContext control = ctx.forControl();
            if (control.localVariableDeclarationNoSemi() != null) {
                node.setInitialization((LocalVariableDeclarationNode)
                        visit(control.localVariableDeclarationNoSemi()));
            }
            if (control.expression() != null) {
                node.setCondition((ExpressionNode) visit(control.expression()));
            }
            if (control.expressionList() != null) {
                for (JavaParser.ExpressionContext update : control.expressionList().expression()) {
                    node.addUpdate((ExpressionNode) visit(update));
                }
            }
            node.setBody(visitBody(ctx.statement(0)));
            return node;
        }
        if (ctx.BREAK() != null) {
            return new BreakNode(lineOf(ctx));
        }
        if (ctx.CONTINUE() != null) {
            return new ContinueNode(lineOf(ctx));
        }
        if (ctx.THROW() != null) {
            ThrowNode node = new ThrowNode(lineOf(ctx));
            node.setExpression((ExpressionNode) visit(ctx.expression()));
            return node;
        }
        if (ctx.expression() != null) {
            return visit(ctx.expression());
        }
        return null; // Empty statement.
    }

    private ASTNode visitBody(JavaParser.StatementContext ctx) {
        ASTNode body = visit(ctx);
        return body != null ? body : new BlockNode(lineOf(ctx));
    }

    @Override
    public LocalVariableDeclarationNode visitLocalVariableDeclaration(
            JavaParser.LocalVariableDeclarationContext ctx) {
        return localVariable(ctx.typeType(), ctx.variableDeclarators(), ctx.annotation(), lineOf(ctx));
    }

    @Override
    public LocalVariableDeclarationNode visitLocalVariableDeclarationNoSemi(
            JavaParser.LocalVariableDeclarationNoSemiContext ctx) {
        return localVariable(ctx.typeType(), ctx.variableDeclarators(), List.of(), lineOf(ctx));
    }

    private LocalVariableDeclarationNode localVariable(
            JavaParser.TypeTypeContext type,
            JavaParser.VariableDeclaratorsContext declarators,
            List<JavaParser.AnnotationContext> annotations,
            int line) {
        JavaParser.VariableDeclaratorContext first = declarators.variableDeclarator(0);
        LocalVariableDeclarationNode node = new LocalVariableDeclarationNode(
                first.IDENTIFIER().getText(), type.getText(), expressionText(first.expression()), line);
        for (JavaParser.AnnotationContext annotation : annotations) {
            node.addChild(visit(annotation));
        }
        for (JavaParser.VariableDeclaratorContext declarator : declarators.variableDeclarator()) {
            node.addDeclarator((VariableDeclaratorNode) visit(declarator));
        }
        return node;
    }

    @Override
    public ExpressionNode visitExpression(JavaParser.ExpressionContext ctx) {
        return (ExpressionNode) visit(ctx.assignmentExpression());
    }

    @Override
    public ExpressionNode visitAssignmentExpression(JavaParser.AssignmentExpressionContext ctx) {
        ExpressionNode left = (ExpressionNode) visit(ctx.conditionalExpression());
        if (ctx.assignmentExpression() == null) {
            return left;
        }
        ExpressionNode node = new ExpressionNode(ctx.getText(),
                "Assignment:" + ctx.assignmentOperator().getText(), lineOf(ctx));
        node.addOperand(left);
        node.addOperand((ExpressionNode) visit(ctx.assignmentExpression()));
        return node;
    }

    @Override
    public ExpressionNode visitConditionalExpression(JavaParser.ConditionalExpressionContext ctx) {
        ExpressionNode condition = (ExpressionNode) visit(ctx.logicalOrExpression());
        if (ctx.QUESTION() == null) {
            return condition;
        }
        ExpressionNode node = new ExpressionNode(ctx.getText(), "Conditional", lineOf(ctx));
        node.addOperand(condition);
        node.addOperand((ExpressionNode) visit(ctx.expression()));
        node.addOperand((ExpressionNode) visit(ctx.conditionalExpression()));
        return node;
    }

    @Override
    public ExpressionNode visitLogicalOrExpression(JavaParser.LogicalOrExpressionContext ctx) {
        return foldBinary(ctx, ctx.logicalAndExpression());
    }

    @Override
    public ExpressionNode visitLogicalAndExpression(JavaParser.LogicalAndExpressionContext ctx) {
        return foldBinary(ctx, ctx.equalityExpression());
    }

    @Override
    public ExpressionNode visitEqualityExpression(JavaParser.EqualityExpressionContext ctx) {
        return foldBinary(ctx, ctx.relationalExpression());
    }

    @Override
    public ExpressionNode visitRelationalExpression(JavaParser.RelationalExpressionContext ctx) {
        return foldBinary(ctx, ctx.additiveExpression());
    }

    @Override
    public ExpressionNode visitAdditiveExpression(JavaParser.AdditiveExpressionContext ctx) {
        return foldBinary(ctx, ctx.multiplicativeExpression());
    }

    @Override
    public ExpressionNode visitMultiplicativeExpression(JavaParser.MultiplicativeExpressionContext ctx) {
        return foldBinary(ctx, ctx.unaryExpression());
    }

    private ExpressionNode foldBinary(ParserRuleContext context,
                                      List<? extends ParserRuleContext> operands) {
        ExpressionNode left = (ExpressionNode) visit(operands.get(0));
        for (int i = 1; i < operands.size(); i++) {
            String operator = context.getChild(2 * i - 1).getText();
            ExpressionNode right = (ExpressionNode) visit(operands.get(i));
            ExpressionNode combined = new ExpressionNode(
                    left.getExpression() + operator + right.getExpression(),
                    "Binary:" + operator,
                    left.getLineNumber());
            combined.addOperand(left);
            combined.addOperand(right);
            left = combined;
        }
        return left;
    }

    @Override
    public ExpressionNode visitUnaryExpression(JavaParser.UnaryExpressionContext ctx) {
        if (ctx.unaryExpression() == null) {
            return (ExpressionNode) visit(ctx.postfixExpression());
        }
        String operator = ctx.getChild(0).getText();
        ExpressionNode node = new ExpressionNode(ctx.getText(), "Unary:" + operator, lineOf(ctx));
        node.addOperand((ExpressionNode) visit(ctx.unaryExpression()));
        return node;
    }

    @Override
    public ExpressionNode visitPostfixExpression(JavaParser.PostfixExpressionContext ctx) {
        ExpressionNode current = (ExpressionNode) visit(ctx.primaryExpression());
        for (JavaParser.PostfixPartContext part : ctx.postfixPart()) {
            String text = current.getExpression() + part.getText();
            if (part.DOT() != null) {
                ExpressionNode access = new ExpressionNode(text, "MemberAccess", current.getLineNumber());
                access.addOperand(current);
                access.addOperand(new ExpressionNode(part.IDENTIFIER().getText(),
                        "Identifier", lineOf(part)));
                current = access;
            } else if (part.arguments() != null) {
                ExpressionNode call = new ExpressionNode(text, "Call", current.getLineNumber());
                call.addOperand(current);
                if (part.arguments().argumentList() != null) {
                    for (JavaParser.ExpressionContext argument
                            : part.arguments().argumentList().expression()) {
                        call.addOperand((ExpressionNode) visit(argument));
                    }
                }
                current = call;
            } else {
                ExpressionNode update = new ExpressionNode(text,
                        "Postfix:" + part.getText(), current.getLineNumber());
                update.addOperand(current);
                current = update;
            }
        }
        return current;
    }

    @Override
    public ExpressionNode visitPrimaryExpression(JavaParser.PrimaryExpressionContext ctx) {
        if (ctx.NEW() != null) {
            ExpressionNode node = new ExpressionNode(ctx.getText(),
                    "New:" + ctx.typeType().getText(), lineOf(ctx));
            if (ctx.arguments().argumentList() != null) {
                for (JavaParser.ExpressionContext argument
                        : ctx.arguments().argumentList().expression()) {
                    node.addOperand((ExpressionNode) visit(argument));
                }
            }
            return node;
        }
        if (ctx.expression() != null) {
            ExpressionNode node = new ExpressionNode(ctx.getText(), "Group", lineOf(ctx));
            node.addOperand((ExpressionNode) visit(ctx.expression()));
            return node;
        }
        String kind;
        if (ctx.IDENTIFIER() != null || ctx.qualifiedName() != null) {
            kind = "Identifier";
        } else if (ctx.THIS() != null) {
            kind = "This";
        } else if (ctx.SUPER() != null) {
            kind = "Super";
        } else {
            kind = "Literal";
        }
        return new ExpressionNode(ctx.getText(), kind, lineOf(ctx));
    }

    private String expressionText(JavaParser.ExpressionContext expression) {
        return expression == null ? null : expression.getText();
    }
}
