package com.compiler.visitor;

import com.compiler.analysis.RelationshipAnalysisResult;
import com.compiler.analysis.RelationshipAnalyzer;
import com.compiler.ast.ASTNode;
import com.compiler.ast.ClassNode;
import com.compiler.ast.CssDeclarationNode;
import com.compiler.ast.CssDocumentNode;
import com.compiler.ast.CssRuleNode;
import com.compiler.ast.ExpressionNode;
import com.compiler.ast.HtmlAttributeNode;
import com.compiler.ast.HtmlDocumentNode;
import com.compiler.ast.HtmlElementNode;
import com.compiler.ast.HtmlTextNode;
import com.compiler.ast.LocalVariableDeclarationNode;
import com.compiler.ast.MethodNode;
import com.compiler.ast.ProgramNode;
import com.compiler.ast.ThymeleafDocumentNode;
import com.compiler.ast.ThymeleafExpressionNode;
import com.compiler.ast.VariableDeclaratorNode;
import com.compiler.printing.ASTPrinter;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Complete visitor handoff check using the project's Java, HTML, and CSS fixtures. */
public final class VisitorEndToEndTest {
    private VisitorEndToEndTest() {
    }

    public static void main(String[] args) throws Exception {
        checkExpressionTree();
        checkThymeleaf();
        checkProjectFiles();
        checkInvalidInput();
        System.out.println("Visitor end-to-end checks passed");
    }

    private static void checkExpressionTree() {
        ProgramNode program = AstParsers.parseJava(String.join("\n",
                "class Expressions {",
                "  int run() {",
                "    int x = 1 + 2 * 3;",
                "    x = (x > 3 ? -x : x);",
                "    service.call(\"a\", new Item(4));",
                "    return x;",
                "  }",
                "}"));
        MethodNode method = type(type(program.getChildren().get(0), ClassNode.class)
                .getChildren().get(0), MethodNode.class);
        LocalVariableDeclarationNode local = type(method.getBody().getStatements().get(0),
                LocalVariableDeclarationNode.class);
        VariableDeclaratorNode declarator = local.getDeclarators().get(0);
        ExpressionNode addition = declarator.getInitialExpression();
        equal("Binary:+", addition.getExpressionType(), "addition root");
        equal("1+2*3", addition.getExpression(), "expression text");
        equal("Literal", type(addition.getChildren().get(0), ExpressionNode.class)
                .getExpressionType(), "left literal");
        ExpressionNode multiplication = type(addition.getChildren().get(1), ExpressionNode.class);
        equal("Binary:*", multiplication.getExpressionType(), "multiplication precedence");
        equal(3, addition.getLineNumber(), "expression line");

        ExpressionNode assignment = type(method.getBody().getStatements().get(1), ExpressionNode.class);
        equal("Assignment:=", assignment.getExpressionType(), "assignment");
        ExpressionNode grouped = type(assignment.getChildren().get(1), ExpressionNode.class);
        equal("Group", grouped.getExpressionType(), "parenthesized expression");
        ExpressionNode conditional = type(grouped.getChildren().get(0), ExpressionNode.class);
        equal("Conditional", conditional.getExpressionType(), "conditional expression");
        equal(3, conditional.getChildren().size(), "conditional operands");
        equal("Unary:-", type(conditional.getChildren().get(1), ExpressionNode.class)
                .getExpressionType(), "unary expression");

        ExpressionNode call = type(method.getBody().getStatements().get(2), ExpressionNode.class);
        equal("Call", call.getExpressionType(), "call expression");
        equal(3, call.getChildren().size(), "receiver and two arguments");
        equal("MemberAccess", type(call.getChildren().get(0), ExpressionNode.class)
                .getExpressionType(), "member access");
        equal("New:Item", type(call.getChildren().get(2), ExpressionNode.class)
                .getExpressionType(), "new expression");
        AstIntegrity.requireTree(program);

        ProgramNode operators = AstParsers.parseJava(
                "class Operators { void run() { x += 2; boolean b = x > 0 && flag != false || other; x++; } }");
        MethodNode operatorMethod = type(type(operators.getChildren().get(0), ClassNode.class)
                .getChildren().get(0), MethodNode.class);
        equal("Assignment:+=", type(operatorMethod.getBody().getStatements().get(0),
                ExpressionNode.class).getExpressionType(), "compound assignment");
        LocalVariableDeclarationNode booleanLocal = type(operatorMethod.getBody().getStatements().get(1),
                LocalVariableDeclarationNode.class);
        ExpressionNode logicalOr = booleanLocal.getDeclarators().get(0).getInitialExpression();
        equal("Binary:||", logicalOr.getExpressionType(), "logical OR");
        ExpressionNode logicalAnd = type(logicalOr.getChildren().get(0), ExpressionNode.class);
        equal("Binary:&&", logicalAnd.getExpressionType(), "logical AND precedence");
        equal("Binary:!=", type(logicalAnd.getChildren().get(1), ExpressionNode.class)
                .getExpressionType(), "equality expression");
        equal("Postfix:++", type(operatorMethod.getBody().getStatements().get(2),
                ExpressionNode.class).getExpressionType(), "postfix update");
        AstIntegrity.requireTree(operators);
    }

    private static void checkThymeleaf() {
        ThymeleafDocumentNode document = AstParsers.parseThymeleaf(
                "${product.name} *{price} @{/products/add} #{title}");
        equal(4, document.getExpressions().size(), "four Thymeleaf forms");
        equal(List.of(ThymeleafExpressionNode.Kind.VARIABLE,
                        ThymeleafExpressionNode.Kind.SELECTION,
                        ThymeleafExpressionNode.Kind.LINK,
                        ThymeleafExpressionNode.Kind.MESSAGE),
                document.getExpressions().stream().map(ThymeleafExpressionNode::getKind).toList(),
                "Thymeleaf expression kinds");
        equal("product.name", document.getExpressions().get(0).getContent(),
                "Thymeleaf variable content");
        ThymeleafDocumentNode multiline = AstParsers.parseThymeleaf("${first}\n*{second}");
        equal(1, multiline.getExpressions().get(0).getLineNumber(), "first expression line");
        equal(2, multiline.getExpressions().get(1).getLineNumber(), "second expression line");
        AstIntegrity.requireTree(document);
    }

    private static void checkProjectFiles() throws Exception {
        Path fixtures = Path.of(Objects.requireNonNull(
                VisitorEndToEndTest.class.getResource("/fixtures")).toURI());
        ParsedProjectAst project = AstParsers.parseProject(fixtures);
        equal(1, project.javaFiles().size(), "Java fixture count");
        equal(3, project.htmlFiles().size(), "template fixture count");
        equal(1, project.cssFiles().size(), "CSS fixture count");
        equal(5, project.allRoots().size(), "handoff root count");
        for (ASTNode root : project.allRoots()) {
            AstIntegrity.requireTree(root);
        }

        HtmlDocumentNode products = project.htmlFiles().get(Path.of("templates", "products.html"));
        List<HtmlElementNode> elements = collect(products, HtmlElementNode.class);
        check(elements.stream().anyMatch(element -> element.getTagName().equals("li")),
                "nested HTML element");
        check(collect(products, HtmlTextNode.class).stream()
                .anyMatch(node -> node.getText().contains("Add product")), "HTML text");
        HtmlAttributeNode each = attribute(products, "th:each", "product : ${products}");
        equal(ThymeleafExpressionNode.Kind.VARIABLE,
                each.getExpressions().get(0).getKind(), "each variable type");
        equal("products", each.getExpressions().get(0).getContent(), "each variable");
        HtmlAttributeNode complexLink = attribute(products, "th:href",
                "@{/products/{id}(id=${product.id})}");
        ThymeleafExpressionNode link = complexLink.getExpressions().get(0);
        equal(ThymeleafExpressionNode.Kind.LINK, link.getKind(), "link kind");
        equal("product.id", link.getNestedExpressions().get(0).getContent(),
                "nested link variable");
        equal(12, complexLink.getLineNumber(), "HTML attribute line");
        equal(12, link.getLineNumber(), "embedded link line");
        equal(12, link.getNestedExpressions().get(0).getLineNumber(),
                "nested link variable line");

        HtmlDocumentNode add = project.htmlFiles().get(Path.of("templates", "add-product.html"));
        equal("product", attribute(add, "th:object", "${product}")
                .getExpressions().get(0).getContent(), "form object");
        equal(ThymeleafExpressionNode.Kind.SELECTION,
                attribute(add, "th:field", "*{name}").getExpressions().get(0).getKind(),
                "form field");
        HtmlDocumentNode details = project.htmlFiles().get(
                Path.of("templates", "product-details.html"));
        equal("product.description", attribute(details, "th:text", "${product.description}")
                .getExpressions().get(0).getContent(), "details variable");

        CssDocumentNode css = project.cssFiles().get(Path.of("styles", "products.css"));
        equal(2, css.getRules().size(), "CSS rules");
        CssRuleNode firstRule = css.getRules().get(0);
        equal(List.of("body", ".product-card"),
                firstRule.getSelectors().stream().map(node -> node.getSelector().strip()).toList(),
                "CSS selectors");
        equal(2, firstRule.getDeclarations().size(), "CSS declarations");
        CssDeclarationNode margin = firstRule.getDeclarations().get(1);
        equal("margin", margin.getProperty(), "CSS property");
        equal("10px 20px", margin.getValue(), "CSS value preserves spaces");
        equal(4, margin.getLineNumber(), "CSS declaration line");

        ASTPrinter printer = new ASTPrinter();
        check(printer.print(products).contains("HtmlElement"), "person five can print HTML AST");
        check(printer.print(css).contains("CssDeclaration"), "person five can print CSS AST");
        ProgramNode javaRoot = project.javaFiles().values().iterator().next();
        RelationshipAnalysisResult relationships = new RelationshipAnalyzer(
                fixtures.resolve("templates")).analyze(javaRoot);
        equal(3, relationships.getRelationships().size(), "controller-template relationships");
        check(relationships.getRelationships().stream().allMatch(
                relationship -> relationship.isTemplateExists()), "all templates exist");
    }

    private static void checkInvalidInput() {
        expectInvalid(() -> AstParsers.parseJava("class Broken {"), "Java error");
        expectInvalid(() -> AstParsers.parseHtml("<a>text</b>"), "HTML closing tag");
        expectInvalid(() -> AstParsers.parseCss("body { color:; }"), "CSS error");
    }

    private static HtmlAttributeNode attribute(ASTNode root, String name, String value) {
        return collect(root, HtmlAttributeNode.class).stream()
                .filter(node -> node.getName().equals(name) && node.getValue().equals(value))
                .findFirst().orElseThrow(() -> new AssertionError("Missing attribute " + name));
    }

    private static <T> List<T> collect(ASTNode root, Class<T> type) {
        List<T> result = new ArrayList<>();
        if (type.isInstance(root)) {
            result.add(type.cast(root));
        }
        for (ASTNode child : root.getChildren()) {
            result.addAll(collect(child, type));
        }
        return result;
    }

    private static void expectInvalid(Runnable action, String label) {
        try {
            action.run();
            throw new AssertionError("Expected " + label);
        } catch (IllegalArgumentException expected) {
            // Syntax errors and mismatched tags are reported to callers.
        }
    }

    private static <T> T type(Object value, Class<T> expected) {
        if (!expected.isInstance(value)) {
            throw new AssertionError("Expected " + expected.getSimpleName() + ", got " + value);
        }
        return expected.cast(value);
    }

    private static void check(boolean condition, String label) {
        if (!condition) {
            throw new AssertionError(label);
        }
    }

    private static void equal(Object expected, Object actual, String label) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(label + ": expected " + expected + ", got " + actual);
        }
    }
}
