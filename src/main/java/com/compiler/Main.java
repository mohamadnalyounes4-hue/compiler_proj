package com.compiler;

import com.compiler.analysis.RelationshipAnalysisResult;
import com.compiler.analysis.RelationshipAnalyzer;
import com.compiler.ast.ASTNode;
import com.compiler.printing.ASTPrinter;
import com.compiler.visitor.AstParsers;
import com.compiler.visitor.ParsedProjectAst;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        int status = run(args, System.out, System.err);
        if (status != 0) {
            System.exit(status);
        }
    }

    /** Prints all ASTs and controller-template diagnostics for a source directory. */
    public static int run(String[] args, PrintStream out, PrintStream err) {
        if (args.length < 1 || args.length > 2) {
            err.println("Usage: Main <source-directory> [template-directory]");
            return 2;
        }
        Path sourceDirectory = Path.of(args[0]);
        Path templateDirectory = args.length == 2
                ? Path.of(args[1]) : findTemplateDirectory(sourceDirectory);
        try {
            ParsedProjectAst project = AstParsers.parseProject(sourceDirectory);
            ASTPrinter printer = new ASTPrinter();
            printAsts(project.javaFiles(), printer, out);
            printAsts(project.htmlFiles(), printer, out);
            printAsts(project.cssFiles(), printer, out);

            RelationshipAnalysisResult analysis = new RelationshipAnalyzer(templateDirectory)
                    .analyze(project);
            out.println("=== Controller / Template relationships ===");
            for (String line : analysis.formatLines()) {
                out.println(line);
            }
            if (analysis.formatLines().isEmpty()) {
                out.println("No mapped controller methods found.");
            }
            return analysis.isValid() ? 0 : 1;
        } catch (IOException | IllegalArgumentException error) {
            err.println("Cannot analyze project: " + error.getMessage());
            return 2;
        }
    }

    private static void printAsts(Map<Path, ? extends ASTNode> files,
                                  ASTPrinter printer, PrintStream out) {
        files.forEach((path, root) -> {
            out.println("=== AST: " + path + " ===");
            out.print(printer.print(root));
        });
    }

    private static Path findTemplateDirectory(Path sourceDirectory) {
        Path inSource = sourceDirectory.resolve(Path.of("resources", "templates"));
        if (Files.isDirectory(inSource)) {
            return inSource;
        }
        Path inProject = sourceDirectory.resolve(Path.of("src", "main", "resources", "templates"));
        if (Files.isDirectory(inProject)) {
            return inProject;
        }
        return sourceDirectory.resolve("templates");
    }
}
