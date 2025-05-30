grammar DronePython;

program: item* EOF;
item: instruction;

instruction:
    'takeOff' '(' expression ',' expression ')' |
    'land' '(' expression ')' |
    'move' '(' expression ',' expression ')' |
    'blink' '(' expression ')'
    ;

expression: NUMBER | IDENTIFIER;

NUMBER: [0-9]+ ('.' [0-9]+)?;
IDENTIFIER: [a-zA-Z_][a-zA-Z0-9_]*;

WS: [ \t\r\n]+ -> skip;
