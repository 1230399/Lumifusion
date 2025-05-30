grammar DroneCpp;

program: stmt* EOF;
stmt: instr | varDecl;

instr: 'takeOff' '(' expression ',' expression ')' ';';

varDecl: type IDENTIFIER '=' expression ';';
type: 'Distance' | 'Time';

expression: NUMBER | IDENTIFIER;

NUMBER: [0-9]+ ('.' [0-9]+)?;
IDENTIFIER: [a-zA-Z_][a-zA-Z0-9_]*;

WS: [ \t\r\n]+ -> skip;
