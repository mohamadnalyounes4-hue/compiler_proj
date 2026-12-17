# Web Visitor to AST contract

This document defines the web AST interface for the AST owner and for the Symbol Table and printing/relationship work. Every node extends `ASTNode`, has a one-based source line, and is attached to one parent. `AstIntegrity.requireTree(root)` verifies these properties.

| Parser rule | AST node | Children and stored data |
| --- | --- | --- |
| `HTMLParser.htmlDocument` | `HtmlDocumentNode` | Top-level elements and text in source order. |
| `HTMLParser.htmlElement` | `HtmlElementNode` | Tag name, self-closing flag, attributes, then nested elements/text. Open and closing tag names must match. |
| `HTMLParser.attribute` | `HtmlAttributeNode` | Attribute name and unquoted value; embedded Thymeleaf expressions are children. A null value means a boolean attribute. |
| HTML `TEXT` | `HtmlTextNode` | Original text and any embedded Thymeleaf expressions. |
| `ThymeleafParser.thymeleafDocument` | `ThymeleafDocumentNode` | Standalone expressions in source order. |
| `variableExpression`, `selectionExpression`, `linkExpression`, `messageExpression` | `ThymeleafExpressionNode` | Kind (`VARIABLE`, `SELECTION`, `LINK`, `MESSAGE`), raw expression, inner content, and nested expressions where present. |
| `CSSParser.cssDocument` | `CssDocumentNode` | CSS rules in source order. |
| `CSSParser.cssRule` | `CssRuleNode` | Selectors followed by declarations. |
| `CSSParser.selector` | `CssSelectorNode` | Selector text, including whitespace within the parsed selector. |
| `CSSParser.declaration` | `CssDeclarationNode` | Property name and value text, including internal whitespace. |

`AstParsers.parseJava`, `parseHtml`, `parseThymeleaf`, and `parseCss` accept source strings and return typed roots. `AstParsers.parseProject(Path sourceDirectory)` walks `.java`, `.html`, and `.css` files below the supplied source directory and returns a `ParsedProjectAst` whose maps are keyed by relative paths. Its `javaFiles()`, `htmlFiles()`, `cssFiles()`, and `allRoots()` accessors are the handoff interface. Each parser reports syntax errors with a file path when parsing a project. No Symbol Table dependency is required to build the AST.

Example:

```java
ParsedProjectAst project = AstParsers.parseProject(Path.of("sample-app", "src", "main"));
for (ProgramNode javaRoot : project.javaFiles().values()) {
    System.out.println(new ASTPrinter().print(javaRoot));
}
for (HtmlDocumentNode htmlRoot : project.htmlFiles().values()) {
    System.out.println(new ASTPrinter().print(htmlRoot));
}
```

The Symbol Table owner can traverse each `ProgramNode` and the web roots through the same `ASTNode.getChildren()` interface. The relationship analyzer accepts each `ProgramNode` from `javaFiles().values()` and the template directory path.

The HTML visitor scans attribute values and text for Thymeleaf expressions. Simple expressions are parsed by `ThymeleafParser`. Complex expressions such as `@{/products/{id}(id=${product.id})}` exceed the current Thymeleaf grammar; the outer link is retained as a `ThymeleafExpressionNode` with its exact text, and nested `${product.id}` is parsed and attached. The enclosing `HtmlAttributeNode` also retains its entire value. The HTML grammar requires quoted attribute values and explicit closing or self-closing tags. CSS support follows the current grammar's selector and value rules. Extending those language grammars belongs to the Lexer/Parser work, and these AST node types can remain the same.
