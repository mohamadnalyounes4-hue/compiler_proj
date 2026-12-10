lexer grammar ThymeleafLexer;

@header {
    package com.compiler.generated;
}

TH_TEXT     : 'th:text';
TH_EACH     : 'th:each';
TH_IF       : 'th:if';
TH_UNLESS   : 'th:unless';
TH_HREF     : 'th:href';
TH_ACTION   : 'th:action';
TH_VALUE    : 'th:value';
TH_FIELD    : 'th:field';
TH_OBJECT   : 'th:object';
TH_REPLACE  : 'th:replace';
TH_INSERT   : 'th:insert';
TH_FRAGMENT : 'th:fragment';

DOLLAR_OPEN : '${';
STAR_OPEN   : '*{';
AT_OPEN     : '@{';
HASH_OPEN   : '#{';

EXPRESSION_CLOSE : '}';

NOT_EQUAL : '!=';
EQUAL     : '==';
AND       : 'and';
OR        : 'or';
NOT       : 'not';

DOT       : '.';
COLON     : ':';
COMMA     : ',';
SLASH     : '/';
LPAREN    : '(';
RPAREN    : ')';
LBRACKET  : '[';
RBRACKET  : ']';

STRING_LITERAL
    : '"' (~["\r\n])* '"'
    | '\'' (~['\r\n])* '\''
    ;

NUMBER : [0-9]+;
BOOLEAN : 'true' | 'false';
NULL_VALUE : 'null';

IDENTIFIER : [a-zA-Z_] [a-zA-Z0-9_]*;

WS : [ \t\r\n]+ -> skip;

OTHER : .;
