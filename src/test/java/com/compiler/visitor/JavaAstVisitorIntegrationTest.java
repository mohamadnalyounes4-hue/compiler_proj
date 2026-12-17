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
import com.compiler.ast.ParameterNode;
import com.compiler.ast.ProgramNode;
import com.compiler.ast.ReturnNode;
import com.compiler.ast.ThrowNode;
import com.compiler.ast.VariableDeclaratorNode;
import com.compiler.ast.WhileNode;
import com.compiler.grammar.JavaLexer;
import com.compiler.grammar.JavaParser;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;

import java.util.List;

/** End-to-end checks for checklist tasks 04-10; run main after test-compile. */
public final class JavaAstVisitorIntegrationTest {

    private JavaAstVisitorIntegrationTest() {
    }

    public static void main(String[] args) {
        ProgramNode empty = parse("");
        checkEquals(1, empty.getLineNumber(), "empty file root line");
        checkEquals(0, empty.getChildren().size(), "empty file children");

        String source = String.join("\n",
                "package demo.web;",
                "import static java.util.Collections.*;",
                "import java.util.List;",
                "@Controller",
                "public class ProductController<T> extends BaseController implements One, Two {",
                "  @Autowired private String[] names = \"a\", more[];",
                "  public ProductController(@RequestParam String id) throws RuntimeException { this.id = id; }",
                "  @GetMapping(\"/products\")",
                "  public String products(Model model) throws Exception {",
                "    int count = 1, total = 2;",
                "    model.addAttribute(\"products\", products);",
                "    if (count > 0) { return \"products\"; } else { return \"empty\"; }",
                "    while (count > 0) count--;",
                "    do count++; while (count < 2);",
                "    for (int i = 0; i < 2; i++) { if (i == 1) break; else continue; }",
                "    throw new RuntimeException(\"x\");",
                "  }",
                "  class Nested {}",
                "  interface Inner {}",
                "}",
                "public interface Service<T> extends One, Two {",
                "  String label();",
                "}",
                "public enum Kind { private int code; }");

        ProgramNode root = parse(source);
        checkEquals(6, root.getChildren().size(), "root child count");
        checkEquals("demo.web", root.getPackage().getPackageName(), "package");
        ImportNode staticImport = type(root.getChildren().get(1), ImportNode.class);
        checkEquals("java.util.Collections", staticImport.getImportName(), "static import name");
        check(staticImport.isStatic() && staticImport.isWildcard(), "static wildcard import flags");
        ImportNode normalImport = type(root.getChildren().get(2), ImportNode.class);
        checkEquals("java.util.List", normalImport.getImportName(), "normal import name");
        check(!normalImport.isStatic() && !normalImport.isWildcard(), "normal import flags");

        ClassNode controller = type(root.getChildren().get(3), ClassNode.class);
        checkEquals("ProductController", controller.getClassName(), "class name");
        checkEquals(5, controller.getLineNumber(), "class line");
        checkEquals("BaseController", controller.getSuperClass(), "superclass");
        checkEquals(List.of("One", "Two"), controller.getInterfaces(), "implemented interfaces");
        checkEquals(List.of("T"), controller.getTypeParameters(), "class type parameters");
        checkEquals(List.of("public"), controller.getModifiers(), "class modifiers");
        checkEquals("Controller", type(controller.getChildren().get(0), AnnotationNode.class)
                .getAnnotationName(), "class annotation");

        FieldNode field = type(controller.getChildren().get(1), FieldNode.class);
        checkEquals(6, field.getLineNumber(), "field line");
        checkEquals("String[]", field.getFieldType(), "field type");
        checkEquals(List.of("private"), field.getModifiers(), "field modifiers");
        checkEquals("Autowired", type(field.getChildren().get(0), AnnotationNode.class)
                .getAnnotationName(), "field annotation");
        checkEquals(2, field.getDeclarators().size(), "multiple field declarators");
        VariableDeclaratorNode firstField = field.getDeclarators().get(0);
        checkEquals("names", firstField.getVariableName(), "first field name");
        checkEquals("\"a\"", firstField.getInitialValue(), "field initializer text");
        checkEquals("\"a\"", firstField.getInitialExpression().getExpression(),
                "field initializer node");
        checkEquals(1, field.getDeclarators().get(1).getArrayDimensions(), "second field dimensions");

        ConstructorNode constructor = type(controller.getChildren().get(2), ConstructorNode.class);
        checkEquals(7, constructor.getLineNumber(), "constructor line");
        checkEquals(List.of("public"), constructor.getModifiers(), "constructor modifiers");
        checkEquals(List.of("RuntimeException"), constructor.getThrownExceptions(),
                "constructor throws");
        check(constructor.hasBody(), "constructor body");
        checkEquals(1, constructor.getParameters().size(), "constructor parameter count");
        ParameterNode id = constructor.getParameters().get(0);
        checkEquals("id", id.getParameterName(), "constructor parameter name");
        checkEquals("RequestParam", type(id.getChildren().get(0), AnnotationNode.class)
                .getAnnotationName(), "parameter annotation");
        type(constructor.getBody().getStatements().get(0), ExpressionNode.class);

        MethodNode method = type(controller.getChildren().get(3), MethodNode.class);
        checkEquals("products", method.getMethodName(), "method name");
        checkEquals("String", method.getReturnType(), "return type");
        checkEquals(List.of("public"), method.getModifiers(), "method modifiers");
        checkEquals(List.of("Exception"), method.getThrownExceptions(), "method throws");
        checkEquals("model", method.getParameters().get(0).getParameterName(), "method parameter");
        AnnotationNode mapping = type(method.getAnnotations().get(0), AnnotationNode.class);
        checkEquals("GetMapping", mapping.getAnnotationName(), "method annotation");
        checkEquals("\"/products\"", mapping.getArguments(), "annotation argument");
        check(method.hasBody(), "method body");

        BlockNode body = method.getBody();
        checkEquals(7, body.getStatements().size(), "method statement count");
        LocalVariableDeclarationNode locals = type(body.getStatements().get(0),
                LocalVariableDeclarationNode.class);
        checkEquals(10, locals.getLineNumber(), "local declaration line");
        checkEquals(2, locals.getDeclarators().size(), "multiple local variables");
        checkEquals("2", locals.getDeclarators().get(1).getInitialValue(), "second local value");
        ExpressionNode call = type(body.getStatements().get(1), ExpressionNode.class);
        checkEquals("model.addAttribute(\"products\",products)", call.getExpression(),
                "expression statement");

        IfNode conditional = type(body.getStatements().get(2), IfNode.class);
        checkEquals(12, conditional.getLineNumber(), "if line");
        checkEquals("count>0", conditional.getConditionExpression().getExpression(),
                "if condition");
        ReturnNode thenReturn = type(type(conditional.getThenBranch(), BlockNode.class)
                .getStatements().get(0), ReturnNode.class);
        checkEquals("\"products\"", thenReturn.getValue(), "then return");
        checkEquals("\"empty\"", type(type(conditional.getElseBranch(), BlockNode.class)
                .getStatements().get(0), ReturnNode.class).getValue(), "else return");

        WhileNode loop = type(body.getStatements().get(3), WhileNode.class);
        checkEquals("count>0", loop.getConditionExpression().getExpression(), "while condition");
        type(loop.getBody(), ExpressionNode.class);
        DoWhileNode doLoop = type(body.getStatements().get(4), DoWhileNode.class);
        checkEquals("count<2", doLoop.getConditionExpression().getExpression(), "do condition");
        type(doLoop.getBody(), ExpressionNode.class);

        ForNode forLoop = type(body.getStatements().get(5), ForNode.class);
        checkEquals("i", forLoop.getInitialization().getVariableName(), "for initialization");
        checkEquals("i<2", forLoop.getCondition().getExpression(), "for condition");
        checkEquals("i++", forLoop.getUpdates().get(0).getExpression(), "for update");
        IfNode innerIf = type(type(forLoop.getBody(), BlockNode.class)
                .getStatements().get(0), IfNode.class);
        type(innerIf.getThenBranch(), BreakNode.class);
        type(innerIf.getElseBranch(), ContinueNode.class);
        ThrowNode thrown = type(body.getStatements().get(6), ThrowNode.class);
        checkEquals("newRuntimeException(\"x\")", thrown.getExpression().getExpression(),
                "throw expression");

        ClassNode nestedClass = type(controller.getChildren().get(4), ClassNode.class);
        checkEquals("Nested", nestedClass.getClassName(), "nested class");
        InterfaceNode nestedInterface = type(controller.getChildren().get(5), InterfaceNode.class);
        checkEquals("Inner", nestedInterface.getInterfaceName(), "nested interface");

        InterfaceNode service = type(root.getChildren().get(4), InterfaceNode.class);
        checkEquals(21, service.getLineNumber(), "interface line");
        checkEquals(List.of("One", "Two"), service.getExtendedInterfaces(),
                "extended interfaces");
        checkEquals(List.of("T"), service.getTypeParameters(), "interface type parameters");
        check(!type(service.getChildren().get(0), MethodNode.class).hasBody(),
                "abstract method has no body");
        EnumNode kind = type(root.getChildren().get(5), EnumNode.class);
        checkEquals("Kind", kind.getEnumName(), "enum name");
        checkEquals(List.of("public"), kind.getModifiers(), "enum modifiers");
        type(kind.getChildren().get(0), FieldNode.class);

        verifyParents(root);

        ProgramNode edge = parse(String.join("\n",
                "class Edge {",
                "  void sample(final String... values) {",
                "    @Deprecated int n = 1;",
                "    { return; }",
                "    if (true) ;",
                "    for (;; ) ;",
                "    while (false) ;",
                "    do ; while (false);",
                "    ;",
                "  }",
                "  String names()[];",
                "}"));
        ClassNode edgeClass = type(edge.getChildren().get(0), ClassNode.class);
        MethodNode sample = type(edgeClass.getChildren().get(0), MethodNode.class);
        checkEquals(List.of("final"), sample.getParameters().get(0).getModifiers(),
                "parameter modifier");
        check(sample.getParameters().get(0).isVarargs(), "varargs parameter");
        BlockNode sampleBody = sample.getBody();
        checkEquals(6, sampleBody.getStatements().size(), "empty statement is omitted");
        LocalVariableDeclarationNode annotatedLocal = type(sampleBody.getStatements().get(0),
                LocalVariableDeclarationNode.class);
        checkEquals("Deprecated", type(annotatedLocal.getChildren().get(0), AnnotationNode.class)
                .getAnnotationName(), "local annotation order");
        checkEquals("n", type(annotatedLocal.getChildren().get(1), VariableDeclaratorNode.class)
                .getVariableName(), "local declarator order");
        ReturnNode emptyReturn = type(type(sampleBody.getStatements().get(1), BlockNode.class)
                .getStatements().get(0), ReturnNode.class);
        checkEquals(null, emptyReturn.getValue(), "empty return");
        IfNode emptyIf = type(sampleBody.getStatements().get(2), IfNode.class);
        checkEquals(0, type(emptyIf.getThenBranch(), BlockNode.class).getStatements().size(),
                "empty if body");
        ForNode emptyFor = type(sampleBody.getStatements().get(3), ForNode.class);
        checkEquals(null, emptyFor.getInitialization(), "empty for initialization");
        checkEquals(null, emptyFor.getCondition(), "empty for condition");
        checkEquals(0, emptyFor.getUpdates().size(), "empty for updates");
        type(emptyFor.getBody(), BlockNode.class);
        type(type(sampleBody.getStatements().get(4), WhileNode.class).getBody(), BlockNode.class);
        type(type(sampleBody.getStatements().get(5), DoWhileNode.class).getBody(), BlockNode.class);
        MethodNode oldStyleArrayReturn = type(edgeClass.getChildren().get(1), MethodNode.class);
        checkEquals(1, oldStyleArrayReturn.getReturnArrayDimensions(), "return array dimensions");
        check(!oldStyleArrayReturn.hasBody(), "declaration-only method");
        verifyParents(edge);

        System.out.println("JavaAstVisitor checklist tasks 04-10 passed");
    }

    private static ProgramNode parse(String source) {
        JavaParser parser = new JavaParser(new CommonTokenStream(
                new JavaLexer(CharStreams.fromString(source))));
        JavaParser.CompilationUnitContext unit = parser.compilationUnit();
        checkEquals(0, parser.getNumberOfSyntaxErrors(), "parser errors");
        return (ProgramNode) new JavaAstVisitor().visit(unit);
    }

    private static void verifyParents(ASTNode parent) {
        for (ASTNode child : parent.getChildren()) {
            check(child.getParent() == parent, "parent link for " + child.getNodeName());
            verifyParents(child);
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

    private static void checkEquals(Object expected, Object actual, String label) {
        if (!java.util.Objects.equals(expected, actual)) {
            throw new AssertionError(label + ": expected " + expected + ", got " + actual);
        }
    }
}
