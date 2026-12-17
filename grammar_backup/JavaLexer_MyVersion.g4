lexer grammar JavaLexer_MyVersion;

// =====================================
// 1. JAVA KEYWORDS
// =====================================

PACKAGE     : 'package';
IMPORT      : 'import';
CLASS       : 'class';
INTERFACE   : 'interface';
PUBLIC      : 'public';
PRIVATE     : 'private';
PROTECTED   : 'protected';
STATIC      : 'static';
FINAL       : 'final';
ABSTRACT    : 'abstract';
VOID        : 'void';
RETURN      : 'return';
NEW         : 'new';
THIS        : 'this';
SUPER       : 'super';
EXTENDS     : 'extends';
IMPLEMENTS  : 'implements';
IF          : 'if';
ELSE        : 'else';
FOR         : 'for';
WHILE       : 'while';
TRY         : 'try';
CATCH       : 'catch';
FINALLY     : 'finally';
THROW       : 'throw';
THROWS      : 'throws';
NULL        : 'null';
TRUE        : 'true';
FALSE       : 'false';

// Data types
INT         : 'int';
LONG        : 'long';
DOUBLE      : 'double';
FLOAT       : 'float';
BOOLEAN     : 'boolean';
CHAR        : 'char';
BYTE        : 'byte';
SHORT       : 'short';
STRING      : 'String';

// =====================================
// 2. SPRING BOOT ANNOTATIONS
// =====================================

AT_CONTROLLER       : '@Controller';
AT_REST_CONTROLLER  : '@RestController';
AT_SERVICE          : '@Service';
AT_COMPONENT        : '@Component';
AT_REPOSITORY       : '@Repository';
AT_AUTOWIRED        : '@Autowired';
AT_GET_MAPPING      : '@GetMapping';
AT_POST_MAPPING     : '@PostMapping';
AT_PUT_MAPPING      : '@PutMapping';
AT_DELETE_MAPPING   : '@DeleteMapping';
AT_REQUEST_MAPPING  : '@RequestMapping';
AT_PATH_VARIABLE    : '@PathVariable';
AT_REQUEST_PARAM    : '@RequestParam';
AT_REQUEST_BODY     : '@RequestBody';
AT_MODEL_ATTRIBUTE  : '@ModelAttribute';

// =====================================
// 3. IDENTIFIERS AND LITERALS
// =====================================

IDENTIFIER
    : [a-zA-Z_$] [a-zA-Z0-9_$]*
    ;

INTEGER_LITERAL
    : [0-9]+
    ;

DECIMAL_LITERAL
    : [0-9]+ '.' [0-9]+
    ;

STRING_LITERAL
    : '"' ('\\' . | ~["\\\r\n])* '"'
    ;

CHAR_LITERAL
    : '\'' ('\\' . | ~['\\\r\n]) '\''
    ;

// =====================================
// 4. OPERATORS
// =====================================

EQUAL       : '=';
EQUAL_EQUAL : '==';
NOT_EQUAL   : '!=';
PLUS        : '+';
MINUS       : '-';
MULTIPLY    : '*';
DIVIDE      : '/';
MODULO      : '%';
GREATER     : '>';
LESS        : '<';
GREATER_EQUAL : '>=';
LESS_EQUAL  : '<=';
AND         : '&&';
OR          : '||';
NOT         : '!';
INCREMENT   : '++';
DECREMENT   : '--';

// =====================================
// 5. SEPARATORS
// =====================================

LPAREN      : '(';
RPAREN      : ')';
LBRACE      : '{';
RBRACE      : '}';
LBRACKET    : '[';
RBRACKET    : ']';
SEMICOLON   : ';';
COMMA       : ',';
DOT         : '.';
COLON       : ':';
QUESTION    : '?';
AT          : '@';

// =====================================
// 6. COMMENTS AND WHITESPACE
// =====================================

LINE_COMMENT
    : '//' ~[\r\n]* -> skip
    ;

BLOCK_COMMENT
    : '/*' .*? '*/' -> skip
    ;

WS
    : [ \t\r\n]+ -> skip
    ;
