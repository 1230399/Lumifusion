grammar DroneJS;

script: line* EOF;
line: command ';';

command:
    'lightsOn' '(' ')' |
    'blink' '(' expression ')'
    ;

expression: NUMBER | IDENTIFIER;

NUMBER: [0-9]+ ('.' [0-9]+)?;
IDENTIFIER: [a-zA-Z_$][a-zA-Z0-9_$]*;

WS: [ \t\r\n]+ -> skip;
