package com.compiler.personfive;

import com.compiler.Main;
import com.compiler.analysis.ControllerTemplateRelationship;
import com.compiler.analysis.Diagnostic;
import com.compiler.analysis.RelationshipAnalysisResult;
import com.compiler.analysis.RelationshipAnalyzer;
import com.compiler.ast.ProgramNode;
import com.compiler.ast.HtmlDocumentNode;
import com.compiler.visitor.AstParsers;
import com.compiler.visitor.ParsedProjectAst;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Checks printing and relationship diagnostics against parser-produced ASTs. */
public final class PersonFiveIntegrationTest {
    private PersonFiveIntegrationTest() {
    }

    public static void main(String[] args) throws Exception {
        Path fixtures = Path.of(Objects.requireNonNull(
                PersonFiveIntegrationTest.class.getResource("/fixtures")).toURI());
        ParsedProjectAst project = AstParsers.parseProject(fixtures);
        RelationshipAnalyzer analyzer = new RelationshipAnalyzer(fixtures.resolve("templates"));

        RelationshipAnalysisResult valid = analyzer.analyze(project);
        check(valid.isValid(), "three fixture relationships are valid: " + valid.formatLines());
        equal(3, valid.getRelationships().size(), "fixture relationship count");
        equal(List.of("products"), view(valid, "products").getTemplateVariables(),
                "th:each alias is local, not a model attribute");
        equal(List.of("product"), view(valid, "add-product").getTemplateVariables(),
                "th:object selection fields are not model attributes");
        equal(List.of("product"), view(valid, "product-details").getTemplateVariables(),
                "details model variable");

        ProgramNode noModelAttribute = AstParsers.parseJava(
                "@Controller class MissingModel { @GetMapping(\"/products\") "
                        + "String list() { return \"products\"; } }");
        RelationshipAnalysisResult missingVariable = analyzer.analyze(new ParsedProjectAst(
                Map.of(Path.of("java", "MissingModel.java"), noModelAttribute),
                project.htmlFiles(), Map.of()));
        check(!missingVariable.isValid(), "missing model attribute must fail");
        equal(List.of("products"), view(missingVariable, "products").getMissingModelAttributes(),
                "only the collection is missing, not the loop alias");
        Diagnostic missing = diagnostic(missingVariable, "MODEL_ATTRIBUTE_MISSING");
        equal(11, missing.getLineNumber(), "diagnostic points to template line");

        ProgramNode missingView = AstParsers.parseJava(
                "@Controller class MissingView { @GetMapping(\"/missing\") "
                        + "String show() { return \"does-not-exist\"; } }");
        RelationshipAnalysisResult missingTemplate = analyzer.analyze(missingView);
        check(!missingTemplate.isValid(), "missing template must fail");
        diagnostic(missingTemplate, "TEMPLATE_NOT_FOUND");

        ProgramNode branches = AstParsers.parseJava(
                "@Controller class Branches { @GetMapping(\"/branch\") "
                        + "String show(Model model) { model.addAttribute(\"products\", products); "
                        + "model.addAttribute(\"product\", product); "
                        + "if (flag) return \"products\"; else return \"product-details\"; } }");
        RelationshipAnalysisResult twoViews = analyzer.analyze(branches);
        check(twoViews.isValid(), "both return branches resolve: " + twoViews.formatLines());
        equal(2, twoViews.getRelationships().size(), "two possible template returns");

        ProgramNode compoundExpression = AstParsers.parseJava(
                "@Controller class Combined { @GetMapping(\"/logic\") "
                        + "String show(Model model) { model.addAttribute(\"products\", products); "
                        + "return \"logic\"; } }");
        HtmlDocumentNode logicPage = AstParsers.parseHtml(
                "<html><p th:text=\"${products and user.active}\">Result</p>"
                        + "<a th:href=\"@{/products}\">Open</a>"
                        + "<span th:text=\"#{title}\">Title</span></html>");
        RelationshipAnalysisResult missingSecondVariable = analyzer.analyze(new ParsedProjectAst(
                Map.of(Path.of("java", "Combined.java"), compoundExpression),
                Map.of(Path.of("templates", "logic.html"), logicPage), Map.of()));
        equal(List.of("user"), view(missingSecondVariable, "logic").getMissingModelAttributes(),
                "all variables in a Thymeleaf expression are checked; message and link keys are ignored");

        ProgramNode classMapping = AstParsers.parseJava(
                "@Controller @RequestMapping(\"/products\") class Forms { "
                        + "@GetMapping(\"/add\") String form(@ModelAttribute(\"product\") Product product) "
                        + "{ return \"add-product\"; } "
                        + "@PostMapping(\"/save\") String save(Product product) "
                        + "{ return \"redirect:/products\"; } }");
        RelationshipAnalysisResult forms = analyzer.analyze(classMapping);
        check(forms.isValid(), "form model parameter and redirect: " + forms.formatLines());
        equal(1, forms.getRelationships().size(), "redirect does not need a template");
        equal("/products/add", forms.getRelationships().get(0).getMappingPath(),
                "class-level and method-level mappings combine");

        ProgramNode restController = AstParsers.parseJava(
                "@RestController class ProductApi { @GetMapping(\"/api/products\") "
                        + "String list() { return \"products\"; } }");
        RelationshipAnalysisResult restResult = analyzer.analyze(restController);
        equal(1, restResult.getRelationships().size(), "RestController relationship");
        equal("/api/products", restResult.getRelationships().get(0).getMappingPath(),
                "RestController mapping path");

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        ByteArrayOutputStream errors = new ByteArrayOutputStream();
        int status = Main.run(new String[]{fixtures.toString()},
                new PrintStream(output, true, StandardCharsets.UTF_8),
                new PrintStream(errors, true, StandardCharsets.UTF_8));
        equal(0, status, "project report status");
        String report = output.toString(StandardCharsets.UTF_8);
        check(report.contains("AST: java"), "report prints Java AST");
        check(report.contains("AST: templates"), "report prints HTML ASTs");
        check(report.contains("AST: styles"), "report prints CSS AST");
        check(report.contains("RELATION ProductController.list"),
                "report prints controller/template relationship");

        System.out.println("Person five integration checks passed");
    }

    private static ControllerTemplateRelationship view(RelationshipAnalysisResult result, String name) {
        return result.getRelationships().stream()
                .filter(relationship -> name.equals(relationship.getTemplateName()))
                .findFirst().orElseThrow(() -> new AssertionError("Missing view " + name));
    }

    private static Diagnostic diagnostic(RelationshipAnalysisResult result, String code) {
        return result.getDiagnostics().stream().filter(item -> item.getCode().equals(code))
                .findFirst().orElseThrow(() -> new AssertionError("Missing diagnostic " + code));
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
