grammar DSL;

prog: version declarations statements EOF;

version: 'DSL' 'version' VERSION_NUM ';';

declarations: declaration*;

declaration
    : droneTypeDeclaration
    | positionDeclaration
    | velocityDeclaration
    | distanceDeclaration
    ;

droneTypeDeclaration: 'DroneType' ID ';';

positionDeclaration: 'Position' ID '=' coordinate ';';

velocityDeclaration: 'Velocity' ID '=' expression ';';

distanceDeclaration: 'Distance' ID '=' expression ';';

coordinate: '(' expression ',' expression ',' expression ')';

statements: statement*;

statement
    : shapeDeclaration
    | methodCall
    | groupBlock
    | beforeBlock
    | afterBlock
    | pauseStatement
    ;

shapeDeclaration
    : lineDeclaration
    | rectangleDeclaration
    | circleDeclaration
    | circumferenceDeclaration
    ;

lineDeclaration: 'Line' ID '(' expression ',' expression ',' expression ')' ';';

rectangleDeclaration: 'Rectangle' ID '(' expression ',' expression ',' expression ',' expression ')' ';';

circleDeclaration: 'Circle' ID '(' expression ',' expression ',' expression ')' ';';

circumferenceDeclaration: 'Circumference' ID '(' expression ',' expression ',' expression ')' ';';

methodCall
    : ID '.' method ';'
    ;

method
    : lightsOn
    | lightsOff
    | move
    | movePos
    | rotate
    ;

lightsOn: 'lightsOn' '(' color ')';

lightsOff: 'lightsOff';

color
    : 'RED'
    | 'GREEN'
    | 'YELLOW'
    | 'BLUE'
    | 'WHITE'
    | 'ORANGE'
    | 'PURPLE'
    | 'CYAN'
    | ID
    ;

move: 'move' '(' coordinate ',' expression ',' expression ')';

movePos: 'movePos' '(' expression ',' expression ')';

rotate
    : 'rotate' '(' expression ',' expression ',' expression ')'
    | 'rotate' '(' expression ',' expression ',' expression ',' expression ')'
    ;

groupBlock: 'group' statements 'endgroup';

beforeBlock: 'before' statements 'endbefore';

afterBlock: 'after' statements 'endafter';

pauseStatement: 'pause' '(' expression ')' ';';

expression
    : '(' expression ')'
    | '-' expression
    | expression op=('*'|'/') expression
    | expression op=('+'|'-') expression
    | NUMBER '*' 'PI'
    | 'PI'
    | NUMBER
    | ID
    ;

NUMBER: [0-9]+ ('.' [0-9]+)?;
VERSION_NUM: [0-9]+ ('.' [0-9]+)*;
ID: [a-zA-Z][a-zA-Z0-9]*;
WS: [ \t\r\n]+ -> skip;
COMMENT: '//' ~[\r\n]* -> skip;