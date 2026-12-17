package com.compiler.personfive;

import com.compiler.analysis.ControllerTemplateRelationship;
import com.compiler.analysis.RelationshipAnalysisResult;
import com.compiler.analysis.RelationshipAnalyzer;
import com.compiler.ast.AnnotationNode;
import com.compiler.ast.BlockNode;
import com.compiler.ast.ClassNode;
import com.compiler.ast.ExpressionNode;
import com.compiler.ast.MethodNode;
import com.compiler.ast.ProgramNode;
import com.compiler.ast.ReturnNode;

import java.nio.file.Files;
import java.nio.file.Path;

/** Executable smoke test for Controller-to-Thymeleaf relationship analysis. */
public final class RelationshipAnalyzerTest {

    private RelationshipAnalyzerTest() {
    }

    public static void main(String[] args) throws Exception {
        Path templateDirectory = Files.createTempDirectory("compiler-templates-");
        Files.writeString(
                templateDirectory.resolve("products.html"),
                "<html><body><div th:text=\"${products}\">Products</div></body></html>");

        ProgramNode program = new ProgramNode(1);
        ClassNode controller = new ClassNode("ProductController", 3);
        controller.addAnnotation(new AnnotationNode("Controller", null, 3));

        MethodNode method = new MethodNode("getProducts", "String", 6);
        method.addAnnotation(new AnnotationNode("GetMapping", "\"/products\"", 5));
        BlockNode body = new BlockNode(6);
        body.addStatement(new ExpressionNode(
                "model.addAttribute(\"products\", products)",
                7));
        body.addStatement(new ReturnNode("\"products\"", 8));
        method.setBody(body);
        controller.addMethod(method);
        program.addClass(controller);

        RelationshipAnalysisResult result =
                new RelationshipAnalyzer(templateDirectory).analyze(program);

        if (!result.isValid()) {
            throw new AssertionError("Expected valid relationship: " + result.formatLines());
        }

        if (result.getRelationships().size() != 1) {
            throw new AssertionError("Expected one relationship");
        }

        ControllerTemplateRelationship relationship = result.getRelationships().get(0);
        requireEquals("ProductController", relationship.getControllerName());
        requireEquals("getProducts", relationship.getMethodName());
        requireEquals("/products", relationship.getMappingPath());
        requireEquals("products", relationship.getTemplateName());
        requireEquals(true, relationship.isTemplateExists());
        requireEquals(1, relationship.getModelAttributes().size());
        requireEquals(1, relationship.getTemplateVariables().size());
        requireEquals(0, relationship.getMissingModelAttributes().size());

        System.out.println(relationship);
        System.out.println("Relationship analyzer test passed");
    }

    private static void requireEquals(Object expected, Object actual) {
        if (!expected.equals(actual)) {
            throw new AssertionError(
                    "Expected " + expected + " but found " + actual);
        }
    }
}
