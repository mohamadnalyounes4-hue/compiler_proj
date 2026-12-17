package com.compiler.visitor;

import com.compiler.ast.CssDocumentNode;
import com.compiler.ast.HtmlDocumentNode;
import com.compiler.ast.ProgramNode;
import com.compiler.ast.ThymeleafDocumentNode;
import com.compiler.generated.CSSLexer;
import com.compiler.generated.CSSParser;
import com.compiler.generated.HTMLLexer;
import com.compiler.generated.HTMLParser;
import com.compiler.generated.ThymeleafLexer;
import com.compiler.generated.ThymeleafParser;
import com.compiler.grammar.JavaLexer;
import com.compiler.grammar.JavaParser;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.Lexer;
import org.antlr.v4.runtime.Parser;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Stream;

/** Entry point for the ASTs consumed by symbol-table and reporting code. */
public final class AstParsers {
    private AstParsers() {
    }

    public static ProgramNode parseJava(String source) {
        JavaLexer lexer = new JavaLexer(CharStreams.fromString(source));
        JavaParser parser = new JavaParser(new CommonTokenStream(lexer));
        SyntaxErrorCollector errors = watch(lexer, parser);
        JavaParser.CompilationUnitContext context = parser.compilationUnit();
        errors.requireValid("Java");
        ProgramNode root = (ProgramNode) new JavaAstVisitor().visit(context);
        AstIntegrity.requireTree(root);
        return root;
    }

    public static HtmlDocumentNode parseHtml(String source) {
        HTMLLexer lexer = new HTMLLexer(CharStreams.fromString(source));
        HTMLParser parser = new HTMLParser(new CommonTokenStream(lexer));
        SyntaxErrorCollector errors = watch(lexer, parser);
        HTMLParser.HtmlDocumentContext context = parser.htmlDocument();
        errors.requireValid("HTML");
        HtmlDocumentNode root = (HtmlDocumentNode) new HtmlAstVisitor().visit(context);
        AstIntegrity.requireTree(root);
        return root;
    }

    public static ThymeleafDocumentNode parseThymeleaf(String source) {
        ThymeleafLexer lexer = new ThymeleafLexer(CharStreams.fromString(source));
        ThymeleafParser parser = new ThymeleafParser(new CommonTokenStream(lexer));
        SyntaxErrorCollector errors = watch(lexer, parser);
        ThymeleafParser.ThymeleafDocumentContext context = parser.thymeleafDocument();
        errors.requireValid("Thymeleaf");
        ThymeleafDocumentNode root = (ThymeleafDocumentNode) new ThymeleafAstVisitor().visit(context);
        AstIntegrity.requireTree(root);
        return root;
    }

    public static CssDocumentNode parseCss(String source) {
        CSSLexer lexer = new CSSLexer(CharStreams.fromString(source));
        CSSParser parser = new CSSParser(new CommonTokenStream(lexer));
        SyntaxErrorCollector errors = watch(lexer, parser);
        CSSParser.CssDocumentContext context = parser.cssDocument();
        errors.requireValid("CSS");
        CssDocumentNode root = (CssDocumentNode) new CssAstVisitor().visit(context);
        AstIntegrity.requireTree(root);
        return root;
    }

    /** Parses .java, .html, and .css files below a supplied source directory. */
    public static ParsedProjectAst parseProject(Path sourceDirectory) throws IOException {
        Path root = sourceDirectory.toAbsolutePath().normalize();
        if (!Files.isDirectory(root)) {
            throw new IllegalArgumentException("Source directory does not exist: " + root);
        }
        Map<Path, ProgramNode> javaFiles = new LinkedHashMap<>();
        Map<Path, HtmlDocumentNode> htmlFiles = new LinkedHashMap<>();
        Map<Path, CssDocumentNode> cssFiles = new LinkedHashMap<>();
        List<Path> files;
        try (Stream<Path> paths = Files.walk(root)) {
            files = paths.filter(Files::isRegularFile).sorted().toList();
        }
        for (Path file : files) {
            String name = file.getFileName().toString().toLowerCase(Locale.ROOT);
            if (!name.endsWith(".java") && !name.endsWith(".html") && !name.endsWith(".css")) {
                continue;
            }
            String source = Files.readString(file, StandardCharsets.UTF_8);
            Path relative = root.relativize(file);
            try {
                if (name.endsWith(".java")) {
                    javaFiles.put(relative, parseJava(source));
                } else if (name.endsWith(".html")) {
                    htmlFiles.put(relative, parseHtml(source));
                } else {
                    cssFiles.put(relative, parseCss(source));
                }
            } catch (IllegalArgumentException error) {
                throw new IllegalArgumentException("In " + relative + ": " + error.getMessage(), error);
            }
        }
        return new ParsedProjectAst(javaFiles, htmlFiles, cssFiles);
    }

    private static SyntaxErrorCollector watch(Lexer lexer, Parser parser) {
        SyntaxErrorCollector errors = new SyntaxErrorCollector();
        lexer.removeErrorListeners();
        lexer.addErrorListener(errors);
        parser.removeErrorListeners();
        parser.addErrorListener(errors);
        return errors;
    }
}
