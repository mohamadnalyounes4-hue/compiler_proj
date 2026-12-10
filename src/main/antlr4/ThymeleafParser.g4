parser grammar ThymeleafParser;
@header {
    package com.compiler.generated;
}
options {
    tokenVocab = ThymeleafLexer;
}

thymeleafDocument
    : expression* EOF
    ;

expression
    : variableExpression
    | selectionExpression
    | linkExpression
    | messageExpression
    ;

variableExpression
    : DOLLAR_OPEN expressionContent EXPRESSION_CLOSE
    ;

selectionExpression
    : STAR_OPEN expressionContent EXPRESSION_CLOSE
    ;

linkExpression
    : AT_OPEN expressionContent EXPRESSION_CLOSE
    ;

messageExpression
    : HASH_OPEN expressionContent EXPRESSION_CLOSE
    ;

expressionContent
    : expressionPart+
    ;

expressionPart
    : IDENTIFIER
    | STRING_LITERAL
    | NUMBER
    | BOOLEAN
    | NULL_VALUE
    | DOT
    | COLON
    | COMMA
    | SLASH
    | LPAREN
    | RPAREN
    | LBRACKET
    | RBRACKET
    | NOT_EQUAL
    | EQUAL
    | AND
    | OR
    | NOT
    ;
