package com.compiler.visitor;

import com.compiler.ast.ClassNode;
import com.compiler.ast.PackageNode;
import com.compiler.grammar.JavaLexer;
import com.compiler.grammar.JavaParser;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.ParserRuleContext;

/** Dependency-free setup check; run this class's main method after test compilation. */
public final class JavaAstVisitorSetupTest {

    private JavaAstVisitorSetupTest() {
    }

    public static void main(String[] args) {
        String source = "\n\npackage com.example;\n\npublic class ProductController {}\n";
        JavaParser parser = new JavaParser(
                new CommonTokenStream(new JavaLexer(CharStreams.fromString(source))));
        JavaParser.CompilationUnitContext unit = parser.compilationUnit();
        if (parser.getNumberOfSyntaxErrors() != 0) {
            throw new AssertionError("Java fixture must parse without errors");
        }

        LineProbe visitor = new LineProbe();
        PackageNode packageNode = new PackageNode(
                "com.example", visitor.sourceLine(unit.packageDeclaration()));
        ClassNode classNode = new ClassNode(
                "ProductController",
                visitor.sourceLine(unit.typeDeclaration(0).classDeclaration()));

        assertLine("package", 3, packageNode.getLineNumber());
        assertLine("class", 5, classNode.getLineNumber());
        try {
            visitor.sourceLine(null);
            throw new AssertionError("Missing context must be rejected");
        } catch (IllegalArgumentException expected) {
            // A missing parser context has no meaningful source line.
        }

        System.out.println("JavaAstVisitor setup and source-line checks passed");
    }

    private static void assertLine(String label, int expected, int actual) {
        if (actual != expected) {
            throw new AssertionError(label + " line: expected " + expected + ", got " + actual);
        }
    }

    private static final class LineProbe extends JavaAstVisitor {
        int sourceLine(ParserRuleContext context) {
            return lineOf(context);
        }
    }
}
