package com.compiler.personfive;

import com.compiler.ast.AnnotationNode;
import com.compiler.ast.BlockNode;
import com.compiler.ast.ClassNode;
import com.compiler.ast.MethodNode;
import com.compiler.ast.ProgramNode;
import com.compiler.ast.ReturnNode;
import com.compiler.printing.ASTPrinter;

/** Executable smoke test for the AST printing part of person five's work. */
public final class ASTPrinterTest {

    private ASTPrinterTest() {
    }

    public static void main(String[] args) {
        ProgramNode program = new ProgramNode(1);
        ClassNode controller = new ClassNode("ProductController", 3);
        controller.addAnnotation(new AnnotationNode("Controller", null, 3));

        MethodNode method = new MethodNode("getProducts", "String", 6);
        method.addAnnotation(new AnnotationNode("GetMapping", "\"/products\"", 5));
        BlockNode body = new BlockNode(6);
        body.addStatement(new ReturnNode("\"products\"", 7));
        method.setBody(body);
        controller.addMethod(method);
        program.addClass(controller);

        String printed = new ASTPrinter().print(program);

        requireContains(printed, "Program { Program, line=1 }");
        requireContains(printed, "Class { Class: ProductController, line=3 }");
        requireContains(printed, "Annotation { Annotation: Controller, line=3 }");
        requireContains(printed, "Method { Method: getProducts, Return Type: String, line=6 }");
        requireContains(printed, "Return { Return: \"products\", line=7 }");

        System.out.println(printed);
        System.out.println("AST printer test passed");
    }

    private static void requireContains(String text, String expected) {
        if (!text.contains(expected)) {
            throw new AssertionError("Expected AST output to contain: " + expected);
        }
    }
}
