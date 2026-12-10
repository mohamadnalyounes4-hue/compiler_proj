lexer grammar CSSLexer;

@header {
    package com.compiler.generated;
}

HASH : '#';
DOT : '.';
STAR : '*';

LBRACE : '{';
RBRACE : '}';
COLON : ':';
SEMICOLON : ';';
COMMA : ',';
LPAREN : '(';
RPAREN : ')';

IMPORTANT : '!important';

STRING_LITERAL
    : '"' (~["\r\n])* '"'
    | '\'' (~['\r\n])* '\''
    ;

NUMBER
    : [0-9]+ ('.' [0-9]+)?
    ;

DIMENSION
    : [0-9]+ ('.' [0-9]+)?
      ('px' | 'em' | 'rem' | '%' | 'vh' | 'vw')
    ;

IDENTIFIER
    : '-'? [a-zA-Z_] [a-zA-Z0-9_-]*
    ;

COMMENT
    : '/*' .*? '*/' -> skip
    ;

WS : [ \t\r\n]+ -> skip;

OTHER : .;
