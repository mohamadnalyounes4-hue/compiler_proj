# Java Visitor to AST contract

This is the mapping for `JavaAstVisitor`. A rule creates an AST node only when it represents a useful semantic element; grammar wrappers forward their child result. Each created node receives `lineOf(ctx)` from the context representing that element, which reads `ctx.getStart().getLine()` (one-based).

| JavaParser rule or alternative | Existing AST class | Placement / data |
| --- | --- | --- |
| `compilationUnit` | `ProgramNode` | Root; attach package, imports, and types in source order. |
| `packageDeclaration` | `PackageNode` | `ProgramNode.setPackage`. |
| `importDeclaration` | `ImportNode` | `ProgramNode.addImport`; preserve static and wildcard flags. |
| `classDeclaration` | `ClassNode` | Top level or nested class; carry name, superclass, interfaces, type parameters, modifiers, annotations, and members. |
| `interfaceDeclaration` | `InterfaceNode` | Top level or nested interface; carry name, extended interfaces, modifiers, annotations, and members. |
| `enumDeclaration` | `EnumNode` | Top level enum; carry name, modifiers, annotations, and members. |
| `fieldDeclaration` | `FieldNode` | Class/interface member; attach each `VariableDeclaratorNode` and annotations. |
| `methodDeclaration` | `MethodNode` | Member; attach parameters, annotations, return type, and optional body. |
| `constructorDeclaration` | `ConstructorNode` | Member; attach parameters, annotations, and body. |
| `parameter` | `ParameterNode` | Method/constructor parameter. |
| `annotation` / `springAnnotation` | `AnnotationNode` | Attach to declaration or parameter; preserve name and arguments. |
| `block` | `BlockNode` | Method body or statement body; attach statements in order. |
| `statement: RETURN` | `ReturnNode` | Attach optional `ExpressionNode`. |
| `statement: IF` | `IfNode` | Attach condition and then/else branches. |
| `statement: FOR` | `ForNode` | Attach initialization, condition, updates, and body from `forControl`. |
| `statement: WHILE` | `WhileNode` | Attach condition and body. |
| `statement: DO` | `DoWhileNode` | Attach body and condition. |
| `statement: BREAK` | `BreakNode` | Attach to containing block. |
| `statement: CONTINUE` | `ContinueNode` | Attach to containing block. |
| `statement: THROW` | `ThrowNode` | Attach thrown expression. |
| `localVariableDeclaration` / `localVariableDeclarationNoSemi` | `LocalVariableDeclarationNode` | Attach each `VariableDeclaratorNode`; no-semicolon form is used in `forControl`. |
| `variableDeclarator` | `VariableDeclaratorNode` | Preserve name, array dimensions, and optional initializer. |
| `expression` and expression operators | `ExpressionNode` | Represent an expression, including conditions, initializers, return values, and expression statements. |

`typeDeclaration`, `classMember`, `methodBody`, `parameterList`, `variableDeclarators`, `forControl`, `expressionList`, and `statement: block` are traversal wrappers. `qualifiedName`, type rules, modifiers, and annotation arguments supply properties to their parent nodes. A lone semicolon produces no AST node.

The Java visitor builds declarations, statements, and a precedence-aware expression tree. Each `ExpressionNode` keeps the compact source text; `expressionType` identifies operations such as `Binary:+`, `Assignment:=`, `Conditional`, `Unary:-`, `Call`, `MemberAccess`, `New:Item`, `Group`, `Identifier`, and `Literal`. Child expressions are operands in source order. For fields and local variables with multiple declarators, the declaration node keeps the first name and initializer as summary properties; each `VariableDeclaratorNode` owns its own initializer expression in the AST. An empty control-statement body is represented by an empty `BlockNode`; a standalone semicolon is omitted.

HTML, Thymeleaf, and CSS use the separate node contract in `web-visitor-ast-contract.md`.
