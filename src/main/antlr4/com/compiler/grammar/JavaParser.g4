parser grammar JavaParser;
options {
    tokenVocab = JavaLexer;
}

compilationUnit
    : packageDeclaration?
      importDeclaration*
      typeDeclaration*
      EOF
    ;

packageDeclaration
    : PACKAGE qualifiedName SEMICOLON
    ;

importDeclaration
    : IMPORT STATIC? qualifiedName (DOT MULTIPLY)? SEMICOLON
    ;

qualifiedName
    : IDENTIFIER (DOT IDENTIFIER)*
    ;

typeDeclaration
    : annotation* modifier*
      (classDeclaration
      | interfaceDeclaration
      | enumDeclaration)
    ;

classDeclaration
    : CLASS IDENTIFIER
      typeParameters?
      (EXTENDS typeType)?
      (IMPLEMENTS typeList)?
      classBody
    ;

interfaceDeclaration
    : INTERFACE IDENTIFIER
      typeParameters?
      (EXTENDS typeList)?
      interfaceBody
    ;

enumDeclaration
    : ENUM IDENTIFIER classBody
    ;

classBody
    : LBRACE classMember* RBRACE
    ;

interfaceBody
    : LBRACE classMember* RBRACE
    ;

classMember
    : fieldDeclaration
    | methodDeclaration
    | constructorDeclaration
    | classDeclaration
    | interfaceDeclaration
    | SEMICOLON
    ;

fieldDeclaration
    : annotation*
      modifier*
      typeType
      variableDeclarators
      SEMICOLON
    ;

variableDeclarators
    : variableDeclarator (COMMA variableDeclarator)*
    ;

variableDeclarator
    : IDENTIFIER arraySuffix* (EQUAL expression)?
    ;

methodDeclaration
    : annotation*
      modifier*
      typeTypeOrVoid
      IDENTIFIER
      typeParameters?
      LPAREN parameterList? RPAREN
      arraySuffix*
      (THROWS typeList)?
      methodBody
    ;

constructorDeclaration
    : annotation*
      modifier*
      IDENTIFIER
      LPAREN parameterList? RPAREN
      (THROWS typeList)?
      methodBody
    ;

methodBody
    : block
    | SEMICOLON
    ;

parameterList
    : parameter (COMMA parameter)*
    ;

parameter
    : annotation*
      modifier*
      typeType
      ELLIPSIS?
      IDENTIFIER
      arraySuffix*
    ;

typeTypeOrVoid
    : typeType
    | VOID
    ;

typeType
    : (primitiveType | qualifiedName typeArguments? | STRING)
      arraySuffix*
    ;

primitiveType
    : INT
    | LONG
    | DOUBLE
    | FLOAT
    | BOOLEAN
    | CHAR
    | BYTE
    | SHORT
    ;

typeList
    : typeType (COMMA typeType)*
    ;

typeArguments
    : LESS typeType (COMMA typeType)* GREATER
    ;

typeParameters
    : LESS IDENTIFIER (COMMA IDENTIFIER)* GREATER
    ;

arraySuffix
    : LBRACKET RBRACKET
    ;

annotation
    : springAnnotation
    | AT qualifiedName annotationArguments?
    ;

springAnnotation
    : AT_CONTROLLER
    | AT_REST_CONTROLLER
    | AT_SERVICE
    | AT_COMPONENT
    | AT_REPOSITORY
    | AT_AUTOWIRED
    | AT_GET_MAPPING annotationArguments?
    | AT_POST_MAPPING annotationArguments?
    | AT_PUT_MAPPING annotationArguments?
    | AT_DELETE_MAPPING annotationArguments?
    | AT_PATCH_MAPPING annotationArguments?
    | AT_REQUEST_MAPPING annotationArguments?
    | AT_PATH_VARIABLE annotationArguments?
    | AT_REQUEST_PARAM annotationArguments?
    | AT_MODEL_ATTRIBUTE annotationArguments?
    | AT_REQUEST_BODY
    | AT_RESPONSE_BODY
    | AT_BEAN
    | AT_CONFIGURATION
    ;

annotationArguments
    : LPAREN (annotationElement (COMMA annotationElement)*)? RPAREN
    ;

annotationElement
    : IDENTIFIER EQUAL expression
    | expression
    ;

modifier
    : PUBLIC
    | PRIVATE
    | PROTECTED
    | STATIC
    | FINAL
    | ABSTRACT
    ;

block
    : LBRACE statement* RBRACE
    ;

statement
    : block
    | RETURN expression? SEMICOLON
    | localVariableDeclaration
    | IF LPAREN expression RPAREN statement
      (ELSE statement)?
    | WHILE LPAREN expression RPAREN statement
    | DO statement WHILE LPAREN expression RPAREN SEMICOLON
    | FOR LPAREN forControl RPAREN statement
    | BREAK SEMICOLON
    | CONTINUE SEMICOLON
    | THROW expression SEMICOLON
    | expression SEMICOLON
    | SEMICOLON
    ;

localVariableDeclaration
    : annotation* typeType variableDeclarators SEMICOLON
    ;

forControl
    : localVariableDeclarationNoSemi? SEMICOLON
      expression? SEMICOLON
      expressionList?
    ;

localVariableDeclarationNoSemi
    : typeType variableDeclarators
    ;

expressionList
    : expression (COMMA expression)*
    ;

expression
    : assignmentExpression
    ;

assignmentExpression
    : conditionalExpression
      (assignmentOperator assignmentExpression)?
    ;

assignmentOperator
    : EQUAL
    | PLUS_ASSIGN
    | MINUS_ASSIGN
    | MULTIPLY_ASSIGN
    | DIVIDE_ASSIGN
    ;

conditionalExpression
    : logicalOrExpression
      (QUESTION expression COLON conditionalExpression)?
    ;

logicalOrExpression
    : logicalAndExpression (OR logicalAndExpression)*
    ;

logicalAndExpression
    : equalityExpression (AND equalityExpression)*
    ;

equalityExpression
    : relationalExpression
      ((EQUAL_EQUAL | NOT_EQUAL) relationalExpression)*
    ;

relationalExpression
    : additiveExpression
      ((GREATER | LESS | GREATER_EQUAL | LESS_EQUAL
        | INSTANCEOF) additiveExpression)*
    ;

additiveExpression
    : multiplicativeExpression
      ((PLUS | MINUS) multiplicativeExpression)*
    ;

multiplicativeExpression
    : unaryExpression
      ((MULTIPLY | DIVIDE | MODULO) unaryExpression)*
    ;

unaryExpression
    : (NOT | PLUS | MINUS | PLUS_PLUS | MINUS_MINUS) unaryExpression
    | postfixExpression
    ;

postfixExpression
    : primaryExpression postfixPart*
    ;

postfixPart
    : DOT IDENTIFIER
    | arguments
    | PLUS_PLUS
    | MINUS_MINUS
    ;

arguments
    : LPAREN argumentList? RPAREN
    ;

argumentList
    : expression (COMMA expression)*
    ;

primaryExpression
    : IDENTIFIER
    | qualifiedName
    | NUMBER
    | STRING_LITERAL
    | CHAR_LITERAL
    | TRUE
    | FALSE
    | NULL
    | THIS
    | SUPER
    | NEW typeType arguments
    | LPAREN expression RPAREN
    ;
