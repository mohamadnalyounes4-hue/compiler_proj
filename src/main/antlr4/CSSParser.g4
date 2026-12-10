parser grammar CSSParser;
@header {
    package com.compiler.generated;
}
options {
    tokenVocab = CSSLexer;
}
cssDocument
    : cssRule* EOF
    ;

cssRule
    : selectorList LBRACE declaration* RBRACE
    ;

selectorList
    : selector (COMMA selector)*
    ;

selector
    : selectorPart+
    ;

selectorPart
    : IDENTIFIER
    | HASH IDENTIFIER
    | DOT IDENTIFIER
    | STAR
    ;

declaration
    : IDENTIFIER COLON cssValue SEMICOLON?
    ;

cssValue
    : valuePart+
    ;

valuePart
    : IDENTIFIER
    | NUMBER
    | DIMENSION
    | STRING_LITERAL
    | HASH IDENTIFIER
    | IMPORTANT
    | LPAREN
    | RPAREN
    | COMMA
    | COLON
    ;
