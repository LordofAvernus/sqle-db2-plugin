lexer grammar DB2Lexer;

options {
    language = Java;
}

// Keywords
SELECT : 'SELECT';
FROM : 'FROM';
WHERE : 'WHERE';
ORDER : 'ORDER';
BY : 'BY';
DESC : 'DESC';
ASC : 'ASC';
GROUP : 'GROUP';
HAVING : 'HAVING';
AS : 'AS';
DISTINCT : 'DISTINCT';
UNION : 'UNION';
INTERSECT : 'INTERSECT';
EXCEPT : 'EXCEPT';
ALL : 'ALL';
IN : 'IN';
NOT : 'NOT';
NULL : 'NULL';
AND : 'AND';
OR : 'OR';
BETWEEN : 'BETWEEN';
LIKE : 'LIKE';
ESCAPE : 'ESCAPE';
IS : 'IS';
TRUE : 'TRUE';
FALSE : 'FALSE';
FETCH : 'FETCH';
FIRST : 'FIRST';
NEXT : 'NEXT';
ONLY : 'ONLY';
ROWS : 'ROWS';
ROW_NUMBER : 'ROW_NUMBER';
OVER : 'OVER';

// Identifiers
ID : [a-zA-Z][a-zA-Z0-9_]*;

// Literals
INTEGER : [0-9]+;
DECIMAL : [0-9]*'.'[0-9]+;
STRING : '\'' ( ~'\'' | '\'\'' )* '\'';

// Operators
PLUS : '+';
MINUS : '-';
ASTERISK : '*';
SLASH : '/';
MOD : '%';
EQ : '=';
NEQ : '<>';
LT : '<';
LTE : '<=';
GT : '>';
GTE : '>=';
LPAREN : '(';
RPAREN : ')';
COMMA : ',';
COLON : ':';
DOT : '.';
EXCLAMATION : '!';
AMPERSAND : '&';
VERTICAL_BAR : '|';
CARET : '^';
TILDE : '~';
QUESTION_MARK : '?';
AT_SYMBOL : '@';

// Whitespace
WHITESPACE : [ \t\r\n]+ -> skip;

// Comments
SINGLE_LINE_COMMENT : '--' ~( '\r' | '\n' )* ( '\r'? '\n' | EOF ) -> skip;
MULTI_LINE_COMMENT : '/*' .*? '*/' -> skip;

// Unknown tokens
UNKNOWN : . -> skip;
