lexer grammar HTMLLexer;

@header {
    package com.compiler.generated;
}

HTML_COMMENT : '<!--' .*? '-->' -> skip;
DOCTYPE : '<!DOCTYPE' .*? '>' -> skip;

CLOSE_TAG : '</' -> pushMode(TAG_MODE);
TAG_OPEN : '<' -> pushMode(TAG_MODE);

TEXT : ~[<]+;

mode TAG_MODE;

TAG_CLOSE : '>' -> popMode;
SELF_CLOSE : '/>' -> popMode;

EQUALS : '=';

STRING_VALUE
    : '"' (~["\r\n])* '"'
    | '\'' (~['\r\n])* '\''
    ;

ATTRIBUTE_NAME
    : [a-zA-Z_:] [a-zA-Z0-9_:.-]*
    ;

TAG_WS : [ \t\r\n]+ -> skip;
