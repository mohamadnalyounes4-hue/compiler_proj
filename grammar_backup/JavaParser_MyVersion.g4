parser grammar JavaParser_MyVersion;

options {
    tokenVocab = JavaLexer_MyVersion;
}

// Compilation Unit
compilationUnit
    : packageDeclaration?
      importDeclaration*
      typeDeclaration*
      EOF
    ;

// Package and Import
packageDeclaration
    : PACKAGE qualifiedName SEMICOLON
    ;

importDeclaration
    : IMPORT qualifiedName (DOT MULTIPLY)? SEMICOLON
    ;

qualifiedName
    : IDENTIFIER (DOT IDENTIFIER)*
    ;

// Classes
typeDeclaration
    : annotation* modifier* classDeclaration
    ;

classDeclaration
    : CLASS IDENTIFIER
      (EXTENDS qualifiedName)?
      (IMPLEMENTS qualifiedName)?
      classBody
    ;

classBody
    : LBRACE classMember* RBRACE
    ;

classMember
    : fieldDeclaration
    | methodDeclaration
    | constructorDeclaration
    ;

// Fields
fieldDeclaration
    : annotation* modifier* typeType
      IDENTIFIER (EQUAL expression)?
      SEMICOLON
    ;

// Methods
methodDeclaration
    : annotation* modifier*
      typeTypeOrVoid IDENTIFIER
      LPAREN parameterList? RPAREN
      block
    ;

constructorDeclaration
    : modifier* IDENTIFIER
      LPAREN parameterList? RPAREN
      block
    ;

// Parameters
parameterList
    : parameter (COMMA parameter)*
    ;

parameter
    : typeType IDENTIFIER
    ;

// Types
typeTypeOrVoid
    : typeType
    | VOID
    ;

typeType
    : primitiveType
    | qualifiedName
    ;

primitiveType
    : INT | LONG | DOUBLE | FLOAT
    | BOOLEAN | CHAR | BYTE | SHORT | STRING
    ;

// Annotations
annotation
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
    | AT_REQUEST_MAPPING annotationArguments?
    | AT_PATH_VARIABLE annotationArguments?
    | AT_REQUEST_PARAM annotationArguments?
    | AT_REQUEST_BODY annotationArguments?
    | AT_MODEL_ATTRIBUTE annotationArguments?
    ;

annotationArguments
    : LPAREN expression? RPAREN
    ;

modifier
    : PUBLIC | PRIVATE | PROTECTED
    | STATIC | FINAL | ABSTRACT
    ;

// Statements
block
    : LBRACE statement* RBRACE
    ;

statement
    : block
    | RETURN expression? SEMICOLON
    | IF LPAREN expression RPAREN statement
      (ELSE statement)?
    | localVariableDeclaration
    | expression SEMICOLON
    ;

localVariableDeclaration
    : typeType IDENTIFIER
      (EQUAL expression)?
      SEMICOLON
    ;

// Expressions
expression
    : primary
      (DOT IDENTIFIER
      | LPAREN argumentList? RPAREN
      | (EQUAL | PLUS | MINUS | MULTIPLY | DIVIDE) expression
      )*
    ;

primary
    : IDENTIFIER
    | INTEGER_LITERAL
    | DECIMAL_LITERAL
    | STRING_LITERAL
    | CHAR_LITERAL
    | TRUE
    | FALSE
    | NULL
    | THIS
    | NEW qualifiedName LPAREN argumentList? RPAREN
    | LPAREN expression RPAREN
    ;

argumentList
    : expression (COMMA expression)*
    ;
