grammar DroneJava;

program: statement* EOF;
statement: declaration | instruction;

declaration: type IDENTIFIER '=' expression ';';
type: 'Position' | 'Vector';

instruction:
    'move' '(' expression ',' expression ')' ';' |
    'land' '(' expression ')' ';'
    ;

expression: NUMBER | IDENTIFIER;

NUMBER: [0-9]+ ('.' [0-9]+)?;
IDENTIFIER: [a-zA-Z_][a-zA-Z0-9_]*;

WS: [ \t\r\n]+ -> skip;
