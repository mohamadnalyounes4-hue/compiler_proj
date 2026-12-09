
package com.compiler.ast;

public class ASTTest {

    public static void main(String[] args) {

        // Create Program
        ProgramNode program = new ProgramNode(1);

        // Package
        PackageNode packageNode =
                new PackageNode("com.example.controller", 1);

        program.setPackage(packageNode);

        // Imports
        program.addImport(
                new ImportNode(
                        "org.springframework.stereotype.Controller", 3));

        program.addImport(
                new ImportNode(
                        "org.springframework.web.bind.annotation.GetMapping", 4));

        // Class
        ClassNode classNode = new ClassNode(
                "ProductController", null, null, 6);

        // Test Class Modifiers and Inheritance
        classNode.addModifier("public");
        classNode.setSuperClass("BaseController");
        classNode.addInterface("Serializable");

        System.out.println("Class Modifiers: " + classNode.getModifiers());
        System.out.println("Superclass: " + classNode.getSuperClass());
        System.out.println("Interfaces: " + classNode.getInterfaces());

        // Class Annotation
        classNode.addAnnotation(
                new AnnotationNode("Controller", null, 5));
        // Field
        FieldNode field = new FieldNode(
                "productService",
                "ProductService",
                null,
                7
        );

        field.addModifier("private");

        field.addAnnotation(
                new AnnotationNode("Autowired", null, 7)
        );

        classNode.addField(field);

// Test Field
        System.out.println("Field: " + field.getNodeInfo());

        System.out.println("Field Modifiers: "
                + field.getModifiers());

        System.out.println("Field Children: "
                + field.getChildren().size());
// Constructor
        ConstructorNode constructor =
                new ConstructorNode("ProductController", 11);

        constructor.addModifier("public");

// Constructor Parameter
        ParameterNode parameter =
                new ParameterNode("id", "int", 11);

        constructor.addParameter(parameter);

// Constructor Body
        BlockNode constructorBody = new BlockNode(11);

        constructor.setBody(constructorBody);

// Add Constructor to Class
        classNode.addConstructor(constructor);

// Test Constructor
        System.out.println("Constructor: "
                + constructor.getNodeInfo());

        System.out.println("Constructor Modifiers: "
                + constructor.getModifiers());

        System.out.println("Constructor Children: "
                + constructor.getChildren().size());

        System.out.println("Parameter: "
                + parameter.getNodeInfo());
        // Method
        MethodNode method = new MethodNode(
                "getProducts", "String", 9);
        // Method Modifier
        method.addModifier("public");

// Method Parameter
        ParameterNode methodParameter =
                new ParameterNode("categoryId", "int", 9);

        method.addParameter(methodParameter);

        method.addAnnotation(
                new AnnotationNode("GetMapping", "\"/products\"", 8));

        // Method Body
        BlockNode block = new BlockNode(9);
        // Local Variable
        LocalVariableDeclarationNode localVariable =
                new LocalVariableDeclarationNode(
                        "count", "int", "10", 10
                );

        ExpressionNode initialExpression =
                new ExpressionNode("10", 10);

        localVariable.setInitialExpression(initialExpression);

        block.addStatement(localVariable);
        // If Statement
        IfNode ifNode = new IfNode("count > 0", 11);

// Condition Expression
        ExpressionNode condition =
                new ExpressionNode("count > 0", 11);

        ifNode.setConditionExpression(condition);

// Then Branch
        BlockNode thenBlock = new BlockNode(12);
        thenBlock.addStatement(
                new ReturnNode("count", 12)
        );

        ifNode.setThenBranch(thenBlock);

// Else Branch
        BlockNode elseBlock = new BlockNode(13);
        elseBlock.addStatement(
                new ReturnNode("0", 13)
        );

        ifNode.setElseBranch(elseBlock);

// Add If to Method Body
        block.addStatement(ifNode);

// Test If
        System.out.println("If: " + ifNode.getNodeInfo());

        System.out.println("If Condition: "
                + ifNode.getConditionExpression().getExpression());

        System.out.println("If Children: "
                + ifNode.getChildren().size());

// Test Local Variable
        System.out.println("Local Variable: "
                + localVariable.getNodeInfo());

        System.out.println("Initial Value: "
                + localVariable.getInitialValue());

        System.out.println("Local Variable Children: "
                + localVariable.getChildren().size());

        ReturnNode returnNode =
                new ReturnNode("\"products\"", 10);

        ExpressionNode expression =
                new ExpressionNode("\"products\"", 10);

        returnNode.setExpression(expression);

        block.addStatement(returnNode);
        method.setBody(block);

        classNode.addMethod(method);

        program.addClass(classNode);

        // Test AST
        System.out.println("AST Test Started");

        System.out.println("Program: " + program.getNodeInfo());

        System.out.println("Program Children: "
                + program.getChildren().size());

        System.out.println("Class: " + classNode.getNodeInfo());

        System.out.println("Method: " + method.getNodeInfo());
        System.out.println("Method Modifiers: "
                + method.getModifiers());

        System.out.println("Method Parameter: "
                + methodParameter.getNodeInfo());

        System.out.println("Method Children: "
                + method.getChildren().size());

        System.out.println("Return: " + returnNode.getNodeInfo());

        System.out.println("Return Children: "
                + returnNode.getChildren().size());

        System.out.println("AST Test Completed Successfully");
    }
}
