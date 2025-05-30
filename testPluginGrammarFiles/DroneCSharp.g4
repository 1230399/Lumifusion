grammar DroneCSharp;

program: command* EOF;
command:
    'movePath' '(' IDENTIFIER ',' IDENTIFIER ')' ';'
    ;

IDENTIFIER: [a-zA-Z_][a-zA-Z0-9_]*;

WS: [ \t\r\n]+ -> skip;
