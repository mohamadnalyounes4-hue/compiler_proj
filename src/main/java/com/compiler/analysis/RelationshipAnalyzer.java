package com.compiler.analysis;

import com.compiler.ast.ASTNode;
import com.compiler.ast.AnnotationNode;
import com.compiler.ast.ClassNode;
import com.compiler.ast.ExpressionNode;
import com.compiler.ast.HtmlAttributeNode;
import com.compiler.ast.HtmlDocumentNode;
import com.compiler.ast.HtmlElementNode;
import com.compiler.ast.MethodNode;
import com.compiler.ast.ParameterNode;
import com.compiler.ast.ProgramNode;
import com.compiler.ast.ReturnNode;
import com.compiler.ast.ThymeleafExpressionNode;
import com.compiler.visitor.AstParsers;
import com.compiler.visitor.ParsedProjectAst;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Checks controller-to-template relationships using Java and HTML ASTs. */
public final class RelationshipAnalyzer {

    private static final Set<String> MAPPING_ANNOTATIONS = Set.of(
            "GetMapping",
            "PostMapping",
            "PutMapping",
            "DeleteMapping",
            "PatchMapping",
            "RequestMapping");

    private static final Pattern QUOTED_TEXT = Pattern.compile(
            "\\\"([^\\\"]*)\\\"|'([^']*)'");

    private static final Pattern MODEL_ATTRIBUTE = Pattern.compile(
            "addAttribute\\s*\\(\\s*[\\\"]([^\\\"]+)[\\\"]|'([^']+)'" );

    private static final Set<String> EXPRESSION_KEYWORDS = Set.of(
            "and", "or", "not", "true", "false", "null");
    private static final Pattern EACH_ALIASES = Pattern.compile(
            "^\\s*([A-Za-z_$][A-Za-z0-9_$]*)(?:\\s*,\\s*([A-Za-z_$][A-Za-z0-9_$]*))?\\s*:");

    private final Path templateDirectory;
    private final Map<String, HtmlDocumentNode> parsedTemplates;

    public RelationshipAnalyzer() {
        this(Path.of("src", "main", "resources", "templates"));
    }

    public RelationshipAnalyzer(Path templateDirectory) {
        this(templateDirectory, Map.of());
    }

    private RelationshipAnalyzer(Path templateDirectory, Map<String, HtmlDocumentNode> parsedTemplates) {
        if (templateDirectory == null) {
            throw new IllegalArgumentException("Template directory cannot be null");
        }

        this.templateDirectory = templateDirectory;
        this.parsedTemplates = parsedTemplates;
    }

    /** Analyzes every Java AST using the HTML ASTs returned by the parser. */
    public RelationshipAnalysisResult analyze(ParsedProjectAst project) {
        if (project == null) {
            return analyze((ProgramNode) null);
        }
        Map<String, HtmlDocumentNode> templates = new LinkedHashMap<>();
        project.htmlFiles().forEach((path, ast) -> templates.putIfAbsent(templateName(path), ast));
        RelationshipAnalyzer analyzer = new RelationshipAnalyzer(templateDirectory, templates);
        List<ControllerTemplateRelationship> relationships = new ArrayList<>();
        List<Diagnostic> diagnostics = new ArrayList<>();
        for (ProgramNode program : project.javaFiles().values()) {
            RelationshipAnalysisResult result = analyzer.analyze(program);
            relationships.addAll(result.getRelationships());
            diagnostics.addAll(result.getDiagnostics());
        }
        return new RelationshipAnalysisResult(relationships, diagnostics);
    }

    private String templateName(Path relativePath) {
        int start = 0;
        for (int i = 0; i < relativePath.getNameCount() - 1; i++) {
            if (relativePath.getName(i).toString().equalsIgnoreCase("templates")) {
                start = i + 1;
            }
        }
        String path = relativePath.subpath(start, relativePath.getNameCount())
                .toString().replace('\\', '/');
        return path.substring(0, path.length() - ".html".length());
    }

    public RelationshipAnalysisResult analyze(ProgramNode program) {
        List<ControllerTemplateRelationship> relationships = new ArrayList<>();
        List<Diagnostic> diagnostics = new ArrayList<>();

        if (program == null) {
            diagnostics.add(new Diagnostic(
                    Diagnostic.Severity.ERROR,
                    "AST_NULL",
                    "Cannot analyze a null ProgramNode",
                    0));
            return new RelationshipAnalysisResult(relationships, diagnostics);
        }

        for (ClassNode controller : findControllers(program)) {
            for (ASTNode methodNode : controller.getMethods()) {
                MethodNode method = (MethodNode) methodNode;
                AnnotationNode mapping = findMapping(method);

                if (mapping == null) {
                    continue;
                }

                Set<String> modelAttributes = findModelAttributes(method);
                Set<String> views = findReturnedTemplates(method);
                if (views.isEmpty()) {
                    if (method.hasBody() && returnsRedirect(method.getBody())) {
                        continue;
                    }
                    views.add(null);
                }
                for (String templateName : views) {
                    Path templateFile = templateName == null
                            ? null : templateDirectory.resolve(templateName + ".html");
                    boolean templateExists = templateName != null
                            && (parsedTemplates.containsKey(templateName)
                            || Files.isRegularFile(templateFile));
                    Map<String, Integer> templateVariables = templateExists
                            ? readTemplateVariables(templateName, templateFile, diagnostics,
                                    method.getLineNumber())
                            : new LinkedHashMap<>();
                    List<String> missingAttributes = templateVariables.keySet().stream()
                            .filter(variable -> !modelAttributes.contains(variable))
                            .toList();

                    ControllerTemplateRelationship relationship =
                            new ControllerTemplateRelationship(
                                    controller.getClassName(), method.getMethodName(),
                                    normalizeAnnotationName(mapping.getAnnotationName()),
                                    mappingPath(controller, mapping), templateName, templateFile,
                                    templateExists, modelAttributes.stream().toList(),
                                    List.copyOf(templateVariables.keySet()), missingAttributes);
                    relationships.add(relationship);
                    addRelationshipDiagnostics(relationship, method.getLineNumber(),
                            diagnostics, templateVariables);
                }
            }
        }

        return new RelationshipAnalysisResult(relationships, diagnostics);
    }

    private List<ClassNode> findControllers(ProgramNode program) {
        List<ClassNode> controllers = new ArrayList<>();
        collectControllers(program, controllers);
        return controllers;
    }

    private void collectControllers(ASTNode node, List<ClassNode> controllers) {
        if (node instanceof ClassNode classNode && isController(classNode)) {
            controllers.add(classNode);
        }

        for (ASTNode child : node.getChildren()) {
            collectControllers(child, controllers);
        }
    }

    private boolean isController(ClassNode classNode) {
        return classNode.getAnnotations().stream()
                .map(AnnotationNode.class::cast)
                .map(AnnotationNode::getAnnotationName)
                .map(this::normalizeAnnotationName)
                .anyMatch(name -> name.equals("Controller") || name.equals("RestController"));
    }

    private AnnotationNode findMapping(MethodNode method) {
        return method.getAnnotations().stream()
                .map(AnnotationNode.class::cast)
                .filter(annotation -> MAPPING_ANNOTATIONS.contains(
                        normalizeAnnotationName(annotation.getAnnotationName())))
                .findFirst()
                .orElse(null);
    }

    private Set<String> findReturnedTemplates(MethodNode method) {
        Set<String> views = new LinkedHashSet<>();
        if (method.hasBody()) {
            collectReturnedTemplates(method.getBody(), views);
        }
        return views;
    }

    private void collectReturnedTemplates(ASTNode node, Set<String> views) {
        if (node instanceof ReturnNode returned) {
            String view = literalString(returned.getValue());
            if (view != null && !view.startsWith("redirect:")
                    && !view.startsWith("forward:")) {
                views.add(view);
            }
        }
        for (ASTNode child : node.getChildren()) {
            collectReturnedTemplates(child, views);
        }
    }

    private boolean returnsRedirect(ASTNode node) {
        if (node instanceof ReturnNode returned) {
            String value = literalString(returned.getValue());
            if (value != null && (value.startsWith("redirect:")
                    || value.startsWith("forward:"))) {
                return true;
            }
        }
        for (ASTNode child : node.getChildren()) {
            if (returnsRedirect(child)) {
                return true;
            }
        }
        return false;
    }

    private Set<String> findModelAttributes(MethodNode method) {
        Set<String> attributes = new LinkedHashSet<>();
        collectModelAttributes(method, attributes);
        for (ParameterNode parameter : method.getParameters()) {
            for (ASTNode child : parameter.getChildren()) {
                if (child instanceof AnnotationNode annotation
                        && normalizeAnnotationName(annotation.getAnnotationName())
                                .equals("ModelAttribute")) {
                    String name = extractQuotedValue(annotation.getArguments());
                    attributes.add(name == null ? parameter.getParameterName() : name);
                }
            }
        }
        return attributes;
    }

    private void collectModelAttributes(ASTNode node, Set<String> attributes) {
        if (node instanceof ExpressionNode expression) {
            if (expression.getExpressionType().equals("Call")
                    && expression.getChildren().size() >= 2
                    && expression.getChildren().get(0) instanceof ExpressionNode callee
                    && callee.getExpression().endsWith(".addAttribute")
                    && expression.getChildren().get(1) instanceof ExpressionNode argument) {
                String name = literalString(argument.getExpression());
                if (name != null) {
                    attributes.add(name);
                }
            } else if (expression.getExpressionType().equals("General")) {
                // Retain compatibility with ASTs created manually by older callers.
                Matcher matcher = MODEL_ATTRIBUTE.matcher(expression.getExpression());
                while (matcher.find()) {
                    attributes.add(firstNonNull(matcher.group(1), matcher.group(2)));
                }
            }
        }

        for (ASTNode child : node.getChildren()) {
            collectModelAttributes(child, attributes);
        }
    }

    private Map<String, Integer> readTemplateVariables(
            String templateName,
            Path templateFile,
            List<Diagnostic> diagnostics,
            int lineNumber) {

        Map<String, Integer> variables = new LinkedHashMap<>();
        HtmlDocumentNode template = parsedTemplates.get(templateName);
        if (template == null) {
            try {
                template = AstParsers.parseHtml(Files.readString(templateFile, StandardCharsets.UTF_8));
            } catch (IOException | IllegalArgumentException exception) {
                diagnostics.add(new Diagnostic(
                        Diagnostic.Severity.ERROR,
                        "TEMPLATE_READ_FAILED",
                        "Cannot analyze template " + templateFile + ": " + exception.getMessage(),
                        lineNumber));
                return variables;
            }
        }
        collectTemplateVariables(template, Set.of(), variables);
        return variables;
    }

    private void collectTemplateVariables(ASTNode node, Set<String> localNames,
                                          Map<String, Integer> variables) {
        if (node instanceof HtmlElementNode element) {
            HtmlAttributeNode each = element.getAttributes().stream()
                    .filter(attribute -> attribute.getName().equals("th:each"))
                    .findFirst().orElse(null);
            if (each != null) {
                for (ThymeleafExpressionNode expression : each.getExpressions()) {
                    collectExpressionVariables(expression, localNames, variables);
                }
            }
            Set<String> scoped = localNames;
            if (each != null && each.getValue() != null) {
                Matcher aliases = EACH_ALIASES.matcher(each.getValue());
                if (aliases.find()) {
                    scoped = new LinkedHashSet<>(localNames);
                    scoped.add(aliases.group(1));
                    if (aliases.group(2) != null) {
                        scoped.add(aliases.group(2));
                    }
                }
            }
            for (HtmlAttributeNode attribute : element.getAttributes()) {
                if (attribute != each) {
                    for (ThymeleafExpressionNode expression : attribute.getExpressions()) {
                        collectExpressionVariables(expression, scoped, variables);
                    }
                }
            }
            for (ASTNode content : element.getContent()) {
                collectTemplateVariables(content, scoped, variables);
            }
            return;
        }
        if (node instanceof ThymeleafExpressionNode expression) {
            collectExpressionVariables(expression, localNames, variables);
            return;
        }
        for (ASTNode child : node.getChildren()) {
            collectTemplateVariables(child, localNames, variables);
        }
    }

    private void collectExpressionVariables(ThymeleafExpressionNode expression,
                                            Set<String> localNames,
                                            Map<String, Integer> variables) {
        if (expression.getKind() == ThymeleafExpressionNode.Kind.VARIABLE) {
            collectVariableNames(expression.getContent(), localNames,
                    expression.getLineNumber(), variables);
        }
        for (ThymeleafExpressionNode nested : expression.getNestedExpressions()) {
            collectExpressionVariables(nested, localNames, variables);
        }
    }

    private void collectVariableNames(String content, Set<String> localNames,
                                      int lineNumber, Map<String, Integer> variables) {
        char quote = 0;
        for (int i = 0; i < content.length();) {
            char current = content.charAt(i);
            if (quote != 0) {
                if (current == quote && (i == 0 || content.charAt(i - 1) != '\\')) {
                    quote = 0;
                }
                i++;
            } else if (current == '\'' || current == '"') {
                quote = current;
                i++;
            } else if (Character.isLetter(current) || current == '_' || current == '$') {
                int start = i++;
                while (i < content.length() && (Character.isLetterOrDigit(content.charAt(i))
                        || content.charAt(i) == '_' || content.charAt(i) == '$')) {
                    i++;
                }
                String name = content.substring(start, i);
                int previous = start - 1;
                while (previous >= 0 && Character.isWhitespace(content.charAt(previous))) {
                    previous--;
                }
                char prefix = previous < 0 ? 0 : content.charAt(previous);
                if (prefix != '.' && prefix != '#' && prefix != '@'
                        && !EXPRESSION_KEYWORDS.contains(name) && !localNames.contains(name)) {
                    variables.putIfAbsent(name, lineNumber);
                }
            } else {
                i++;
            }
        }
    }

    private void addRelationshipDiagnostics(
            ControllerTemplateRelationship relationship,
            int lineNumber,
            List<Diagnostic> diagnostics,
            Map<String, Integer> templateVariables) {

        if (relationship.getTemplateName() == null) {
            diagnostics.add(new Diagnostic(
                    Diagnostic.Severity.WARNING,
                    "TEMPLATE_RETURN_MISSING",
                    "Mapped method does not return a Thymeleaf template name",
                    lineNumber));
        } else if (!relationship.isTemplateExists()) {
            diagnostics.add(new Diagnostic(
                    Diagnostic.Severity.ERROR,
                    "TEMPLATE_NOT_FOUND",
                    "Template '" + relationship.getTemplateName() + ".html' was not found in "
                            + templateDirectory,
                    lineNumber));
        }

        for (String missing : relationship.getMissingModelAttributes()) {
            diagnostics.add(new Diagnostic(
                    Diagnostic.Severity.ERROR,
                    "MODEL_ATTRIBUTE_MISSING",
                    "Template " + relationship.getTemplateFile() + " uses '${" + missing
                            + "}' but the mapped method does not add it",
                    templateVariables.getOrDefault(missing, lineNumber)));
        }
    }

    private String extractMappingPath(AnnotationNode annotation) {
        String path = extractQuotedValue(annotation.getArguments());
        return path == null || path.isBlank() ? "/" : path;
    }

    private String mappingPath(ClassNode controller, AnnotationNode methodMapping) {
        String methodPath = extractMappingPath(methodMapping);
        String prefix = controller.getAnnotations().stream()
                .map(AnnotationNode.class::cast)
                .filter(annotation -> normalizeAnnotationName(annotation.getAnnotationName())
                        .equals("RequestMapping"))
                .map(this::extractMappingPath)
                .findFirst().orElse("");
        if (prefix.isEmpty() || prefix.equals("/")) {
            return methodPath;
        }
        if (methodPath.equals("/")) {
            return prefix;
        }
        return (prefix.endsWith("/") ? prefix.substring(0, prefix.length() - 1) : prefix)
                + (methodPath.startsWith("/") ? methodPath : "/" + methodPath);
    }

    private String extractQuotedValue(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }

        Matcher matcher = QUOTED_TEXT.matcher(text);
        if (matcher.find()) {
            return firstNonNull(matcher.group(1), matcher.group(2));
        }

        return null;
    }

    private String literalString(String text) {
        if (text == null || text.length() < 2) {
            return null;
        }
        char quote = text.charAt(0);
        return (quote == '"' || quote == '\'') && text.charAt(text.length() - 1) == quote
                ? text.substring(1, text.length() - 1) : null;
    }

    private String normalizeAnnotationName(String annotationName) {
        if (annotationName == null) {
            return "";
        }

        String normalized = annotationName.trim();
        if (normalized.startsWith("@")) {
            normalized = normalized.substring(1);
        }

        int separator = normalized.lastIndexOf('.');
        return separator >= 0 ? normalized.substring(separator + 1) : normalized;
    }

    private String firstNonNull(String first, String second) {
        return first != null ? first : second;
    }
}
