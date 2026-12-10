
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

        // Static Import
        program.addImport(
                new ImportNode("java.lang.Math", true, false, 5));

        // Wildcard Import
        program.addImport(
                new ImportNode("java.util", false, true, 6));

        // Class
        ClassNode classNode = new ClassNode(
                "ProductController", null, null, 6);

        // Test Class Modifiers and Inheritance
        classNode.addModifier("public");
        classNode.setSuperClass("BaseController");
        classNode.addInterface("Serializable");

        System.out.println("Class Modifiers: "
                + classNode.getModifiers());

        System.out.println("Superclass: "
                + classNode.getSuperClass());

        System.out.println("Interfaces: "
                + classNode.getInterfaces());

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

        // Multiple Field Variables
        VariableDeclaratorNode firstVariable =
                new VariableDeclaratorNode("x", 7);

        firstVariable.setInitialValue("10");

        VariableDeclaratorNode secondVariable =
                new VariableDeclaratorNode("y", 7);

        secondVariable.setInitialValue("20");

        field.addDeclarator(firstVariable);
        field.addDeclarator(secondVariable);

        // Add Field to Class
        classNode.addField(field);

        // Test Field
        System.out.println("Field: "
                + field.getNodeInfo());

        System.out.println("Field Modifiers: "
                + field.getModifiers());

        System.out.println("Field Children: "
                + field.getChildren().size());

        System.out.println("Field Declarators: "
                + field.getDeclarators().size());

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

        method.addModifier("public");

        // Method Parameter
        ParameterNode methodParameter =
                new ParameterNode("categoryId", "int", 9);

        method.addParameter(methodParameter);

        // Test Parameter Array Dimensions
        methodParameter.setVarargs(false);
        methodParameter.addArrayDimension();

        System.out.println("Parameter Array Dimensions: "
                + methodParameter.getArrayDimensions());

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

        // Multiple Local Variables
        VariableDeclaratorNode localFirst =
                new VariableDeclaratorNode("a", 10);

        localFirst.setInitialValue("5");

        VariableDeclaratorNode localSecond =
                new VariableDeclaratorNode("b", 10);

        localSecond.setInitialValue("15");

        localVariable.addDeclarator(localFirst);
        localVariable.addDeclarator(localSecond);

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
        System.out.println("If: "
                + ifNode.getNodeInfo());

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

        System.out.println("Local Declarators: "
                + localVariable.getDeclarators().size());

        // Throw Statement
        ThrowNode throwNode = new ThrowNode(18);

        ExpressionNode throwExpression =
                new ExpressionNode(
                        "new RuntimeException()",
                        18
                );

        throwNode.setExpression(throwExpression);

        // Add Throw to Method Body
        block.addStatement(throwNode);

        // Test Throw
        System.out.println("Throw: "
                + throwNode.getNodeInfo());

        System.out.println("Throw Expression: "
                + throwNode.getExpression().getExpression());

        System.out.println("Throw Children: "
                + throwNode.getChildren().size());


        // Continue Statement
        ContinueNode continueNode = new ContinueNode(17);

        // Add Continue to Method Body
        block.addStatement(continueNode);

        // Test Continue
        System.out.println("Continue: "
                + continueNode.getNodeInfo());

        System.out.println("Continue Line: "
                + continueNode.getLineNumber());


        // Break Statement
        BreakNode breakNode = new BreakNode(17);

        // Add Break to Method Body
        block.addStatement(breakNode);

        // Test Break
        System.out.println("Break: "
                + breakNode.getNodeInfo());

        System.out.println("Break Line: "
                + breakNode.getLineNumber());


        // For Statement
        ForNode forNode = new ForNode(18);

        // Initialization: int i = 0
        LocalVariableDeclarationNode forInitialization =
                new LocalVariableDeclarationNode(
                        "i", "int", "0", 18
                );

        forNode.setInitialization(forInitialization);

        // Condition: i < 10
        ExpressionNode forCondition =
                new ExpressionNode("i < 10", 18);

        forNode.setCondition(forCondition);

        // Update: i++
        ExpressionNode forUpdate =
                new ExpressionNode("i++", 18);

        forNode.addUpdate(forUpdate);

        // Body
        BlockNode forBody = new BlockNode(19);

        forBody.addStatement(
                new ExpressionNode("count++", 19)
        );

        forNode.setBody(forBody);

        // Add For to Method Body
        block.addStatement(forNode);

        // Test For
        System.out.println("For: "
                + forNode.getNodeInfo());

        System.out.println("For Initialization: "
                + forNode.getInitialization().getNodeInfo());

        System.out.println("For Condition: "
                + forNode.getCondition().getExpression());

        System.out.println("For Updates: "
                + forNode.getUpdates().size());

        System.out.println("For Children: "
                + forNode.getChildren().size());


        // Do-While Statement
        DoWhileNode doWhileNode =
                new DoWhileNode("count < 10", 16);

        // Do-While Body
        BlockNode doWhileBody = new BlockNode(16);

        doWhileBody.addStatement(
                new ExpressionNode("count++", 16)
        );

        doWhileNode.setBody(doWhileBody);

        // Do-While Condition
        ExpressionNode doWhileCondition =
                new ExpressionNode("count < 10", 17);

        doWhileNode.setConditionExpression(doWhileCondition);

        // Add Do-While to Method Body
        block.addStatement(doWhileNode);

        // Test Do-While
        System.out.println("Do-While: "
                + doWhileNode.getNodeInfo());

        System.out.println("Do-While Condition: "
                + doWhileNode.getConditionExpression().getExpression());

        System.out.println("Do-While Children: "
                + doWhileNode.getChildren().size());


// While Statement
        WhileNode whileNode = new WhileNode("count < 10", 14);

// While Condition
        ExpressionNode whileCondition =
                new ExpressionNode("count < 10", 14);

        whileNode.setConditionExpression(whileCondition);

// While Body
        BlockNode whileBody = new BlockNode(15);

        whileBody.addStatement(
                new ExpressionNode("count++", 15)
        );

        whileNode.setBody(whileBody);

// Add While to Method Body
        block.addStatement(whileNode);

// Test While
        System.out.println("While: "
                + whileNode.getNodeInfo());

        System.out.println("While Condition: "
                + whileNode.getConditionExpression().getExpression());

        System.out.println("While Children: "
                + whileNode.getChildren().size());


        // Return Statement
        ReturnNode returnNode =
                new ReturnNode("\"products\"", 10);

        ExpressionNode expression =
                new ExpressionNode("\"products\"", 10);

        returnNode.setExpression(expression);

        block.addStatement(returnNode);

        method.setBody(block);

        classNode.addMethod(method);


        // Test Expression Tree
        ExpressionNode binaryExpression =
                new ExpressionNode("a + b", "Binary", 10);

        ExpressionNode leftOperand =
                new ExpressionNode("a", "Identifier", 10);

        ExpressionNode rightOperand =
                new ExpressionNode("b", "Identifier", 10);

        binaryExpression.addOperand(leftOperand);
        binaryExpression.addOperand(rightOperand);

        System.out.println("Expression Type: "
                + binaryExpression.getExpressionType());

        System.out.println("Expression Children: "
                + binaryExpression.getChildren().size());

        // Interface Test
        InterfaceNode interfaceNode =
                new InterfaceNode("ProductRepository", 20);

        interfaceNode.addModifier("public");
        interfaceNode.addExtendedInterface("Serializable");

        program.addInterface(interfaceNode);

        // Enum Test
        EnumNode enumNode =
                new EnumNode("ProductStatus", 25);

        enumNode.addModifier("public");
        enumNode.addImplementedInterface("Serializable");

        program.addEnum(enumNode);

        // Add Class to Program
        program.addClass(classNode);

        // Test Interface
        System.out.println("Interface: "
                + interfaceNode.getNodeInfo());

        System.out.println("Extended Interfaces: "
                + interfaceNode.getExtendedInterfaces());

        // Test Enum
        System.out.println("Enum: "
                + enumNode.getNodeInfo());

        System.out.println("Implemented Interfaces: "
                + enumNode.getImplementedInterfaces());

        // Test AST
        System.out.println("\nAST Test Started");

        System.out.println("Program: "
                + program.getNodeInfo());

        System.out.println("Program Children: "
                + program.getChildren().size());

        System.out.println("Class: "
                + classNode.getNodeInfo());

        System.out.println("Method: "
                + method.getNodeInfo());

        System.out.println("Method Modifiers: "
                + method.getModifiers());

        System.out.println("Method Parameters: "
                + method.getParameters().size());

        System.out.println("Method Parameter: "
                + methodParameter.getNodeInfo());

        System.out.println("Method Children: "
                + method.getChildren().size());

        System.out.println("Return: "
                + returnNode.getNodeInfo());

        System.out.println("Return Children: "
                + returnNode.getChildren().size());

        // Verify AST Structure

        if (program.getPackage() != packageNode) {
            throw new AssertionError("Package relationship failed");
        }

        if (packageNode.getParent() != program) {
            throw new AssertionError("Package parent failed");
        }

        if (classNode.getParent() != program) {
            throw new AssertionError("Class parent failed");
        }

        if (method.getParent() != classNode) {
            throw new AssertionError("Method parent failed");
        }

        if (block.getParent() != method) {
            throw new AssertionError("Method body parent failed");
        }

        if (returnNode.getParent() != block) {
            throw new AssertionError("Return parent failed");
        }

        if (!"Return".equals(returnNode.getNodeName())) {
            throw new AssertionError("Node name failed");
        }

        if (returnNode.getLineNumber() != 10) {
            throw new AssertionError("Line number failed");
        }

        System.out.println("All AST checks passed successfully");
        if (whileNode.getParent() != block) {
            throw new AssertionError("While parent failed");
        }

        if (whileBody.getParent() != whileNode) {
            throw new AssertionError("While body parent failed");
        }

        if (whileNode.getChildren().size() != 2) {
            throw new AssertionError("While children failed");
        }
        if (doWhileNode.getParent() != block) {
            throw new AssertionError("Do-While parent failed");
        }

        if (doWhileBody.getParent() != doWhileNode) {
            throw new AssertionError("Do-While body parent failed");
        }

        if (doWhileNode.getChildren().size() != 2) {
            throw new AssertionError("Do-While children failed");
        }

        if (forNode.getParent() != block) {
            throw new AssertionError("For parent failed");
        }

        if (forInitialization.getParent() != forNode) {
            throw new AssertionError("For initialization failed");
        }

        if (forCondition.getParent() != forNode) {
            throw new AssertionError("For condition failed");
        }

        if (forUpdate.getParent() != forNode) {
            throw new AssertionError("For update failed");
        }

        if (forBody.getParent() != forNode) {
            throw new AssertionError("For body failed");
        }

        if (forNode.getChildren().size() != 4) {
            throw new AssertionError("For children failed");
        }

        if (breakNode.getParent() != block) {
            throw new AssertionError("Break parent failed");
        }

        if (!breakNode.getNodeName().equals("Break")) {
            throw new AssertionError("Break node name failed");
        }

        if (breakNode.getLineNumber() != 17) {
            throw new AssertionError("Break line number failed");
        }

        if (continueNode.getParent() != block) {
            throw new AssertionError("Continue parent failed");
        }

        if (!continueNode.getNodeName().equals("Continue")) {
            throw new AssertionError("Continue node name failed");
        }

        if (continueNode.getLineNumber() != 17) {
            throw new AssertionError("Continue line number failed");
        }

        if (throwNode.getParent() != block) {
            throw new AssertionError("Throw parent failed");
        }

        if (throwExpression.getParent() != throwNode) {
            throw new AssertionError("Throw expression failed");
        }

        if (throwNode.getChildren().size() != 1) {
            throw new AssertionError("Throw children failed");
        }

        if (!throwNode.getNodeName().equals("Throw")) {
            throw new AssertionError("Throw node name failed");
        }

        if (throwNode.getLineNumber() != 18) {
            throw new AssertionError("Throw line number failed");
        }




    }
}
