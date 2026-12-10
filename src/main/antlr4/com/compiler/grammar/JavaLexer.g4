lexer grammar JavaLexer;

PACKAGE     : 'package';
IMPORT      : 'import';

PUBLIC      : 'public';
PRIVATE     : 'private';
PROTECTED   : 'protected';
STATIC      : 'static';
FINAL       : 'final';
ABSTRACT    : 'abstract';

CLASS       : 'class';
INTERFACE   : 'interface';
ENUM        : 'enum';
EXTENDS     : 'extends';
IMPLEMENTS  : 'implements';

VOID        : 'void';
RETURN      : 'return';
NEW         : 'new';
THIS        : 'this';
SUPER       : 'super';

IF          : 'if';
ELSE        : 'else';
FOR         : 'for';
WHILE       : 'while';
DO          : 'do';
BREAK       : 'break';
CONTINUE    : 'continue';

THROW       : 'throw';
THROWS      : 'throws';
TRY         : 'try';
CATCH       : 'catch';
FINALLY     : 'finally';

INSTANCEOF  : 'instanceof';

AT_CONTROLLER        : '@Controller';
AT_REST_CONTROLLER   : '@RestController';
AT_SERVICE           : '@Service';
AT_COMPONENT         : '@Component';
AT_REPOSITORY        : '@Repository';
AT_AUTOWIRED         : '@Autowired';

AT_GET_MAPPING       : '@GetMapping';
AT_POST_MAPPING      : '@PostMapping';
AT_PUT_MAPPING       : '@PutMapping';
AT_DELETE_MAPPING    : '@DeleteMapping';
AT_PATCH_MAPPING     : '@PatchMapping';
AT_REQUEST_MAPPING   : '@RequestMapping';

AT_PATH_VARIABLE     : '@PathVariable';
AT_REQUEST_PARAM     : '@RequestParam';
AT_MODEL_ATTRIBUTE   : '@ModelAttribute';
AT_REQUEST_BODY      : '@RequestBody';
AT_RESPONSE_BODY     : '@ResponseBody';
AT_BEAN              : '@Bean';
AT_CONFIGURATION     : '@Configuration';
AT : '@';

INT         : 'int';
LONG        : 'long';
DOUBLE      : 'double';
FLOAT       : 'float';
BOOLEAN     : 'boolean';
CHAR        : 'char';
BYTE        : 'byte';
SHORT       : 'short';

STRING      : 'String';

TRUE        : 'true';
FALSE       : 'false';
NULL        : 'null';

EQUAL_EQUAL       : '==';
NOT_EQUAL         : '!=';
GREATER_EQUAL     : '>=';
LESS_EQUAL        : '<=';

AND               : '&&';
OR                : '||';

PLUS_PLUS         : '++';
MINUS_MINUS       : '--';

PLUS_ASSIGN       : '+=';
MINUS_ASSIGN      : '-=';
MULTIPLY_ASSIGN   : '*=';
DIVIDE_ASSIGN     : '/=';

PLUS              : '+';
MINUS             : '-';
MULTIPLY          : '*';
DIVIDE            : '/';
MODULO            : '%';

EQUAL             : '=';
GREATER           : '>';
LESS              : '<';
NOT               : '!';
QUESTION          : '?';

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

ELLIPSIS    : '...';

IDENTIFIER
    : [a-zA-Z_$] [a-zA-Z0-9_$]*
    ;

NUMBER
    : [0-9]+ ('.' [0-9]+)?
    ;

STRING_LITERAL
    : '"' ( '\\' . | ~["\\\r\n] )* '"'
    ;

CHAR_LITERAL
    : '\'' ( '\\' . | ~['\\\r\n] ) '\''
    ;

LINE_COMMENT
    : '//' ~[\r\n]* -> skip
    ;

BLOCK_COMMENT
    : '/*' .*? '*/' -> skip
    ;

WS
    : [ \t\r\n]+ -> skip
    ;
