grammar DSL;

program: version declarations statements EOF;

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

lineDeclaration: 'Line' ID '(' ID ',' ID ',' ID ')' ';';

rectangleDeclaration: 'Rectangle' ID '(' ID ',' ID ',' ID ',' ID ')' ';';

circleDeclaration: 'Circle' ID '(' ID ',' ID ',' ID ')' ';';

circumferenceDeclaration: 'Circumference' ID '(' ID ',' ID ',' ID ')' ';';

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

move: 'move' '(' coordinate ',' expression ',' ID ')';

movePos: 'movePos' '(' ID ',' ID ')';

rotate
    : 'rotate' '(' ID ',' expression ',' expression ')'
    | 'rotate' '(' ID ',' ID ',' expression ',' expression ')'
    ;

groupBlock: 'group' statements 'endgroup';

beforeBlock: 'before' statements 'endbefore';

afterBlock: 'after' statements 'endafter';

pauseStatement: 'pause' '(' expression ')' ';';

expression
    : NUMBER
    | ID
    | 'PI'
    | expression op=('*'|'/') expression
    | expression op=('+'|'-') expression
    | '(' expression ')'
    | expression '*' expression
    | NUMBER '*' 'PI'
    ;

VERSION_NUM: [0-9]+ ('.' [0-9]+)*;
ID: [a-zA-Z][a-zA-Z0-9]*;
NUMBER: [0-9]+ ('.' [0-9]+)?;
WS: [ \t\r\n]+ -> skip;
COMMENT: '//' ~[\r\n]* -> skip;