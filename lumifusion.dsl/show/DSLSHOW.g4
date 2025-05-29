grammar DSLSHOW;

// Entry point: a program consists of version, a Timeline block, a Fleet block, and Figure blocks
prog: version timelineBlock fleetBlock figureBlocks EOF;

// Version declaration, e.g., DSL version 2.2.1;
version: 'DSL' 'version' VERSION_NUM ';';

// Timeline block defining sequence of figure executions
timelineBlock: 'Timeline' '{' timelineStatement* '}';

// Timeline statements: execute a figure or pause
timelineStatement
    : 'execute' ID ';'
    | pauseStatement
    ;

// Fleet block defining the drone types
fleetBlock: 'Fleet' '{' droneTypeDeclaration* '}';

// Figure blocks
figureBlocks: figureBlock*;

// Single figure block
figureBlock: 'Figure' ID '{' figureContent '}';

// Content of a figure block
figureContent: (declaration | statement)*;

// Declaration types within a figure: position, velocity, or distance
declaration
    : positionDeclaration
    | velocityDeclaration
    | distanceDeclaration
    ;

// Declares a drone type, e.g., DroneType myDrone;
droneTypeDeclaration: 'DroneType' ID ';';

// Declares a position, e.g., Position pos1 = (1,2,3);
positionDeclaration: 'Position' ID '=' coordinate ';';

// Declares a velocity, e.g., Velocity v1 = 10;
velocityDeclaration: 'Velocity' ID '=' expression ';';

// Declares a distance, e.g., Distance d1 = 5;
distanceDeclaration: 'Distance' ID '=' expression ';';

// Coordinate is a tuple of three expressions, e.g., (x, y, z)
coordinate: '(' expression ',' expression ',' expression ')';

// Statement types in a figure: shape, method call, group block, pause
statement
    : shapeDeclaration
    | methodCall
    | groupBlock
    | pauseStatement
    ;

// Shape declarations: line, rectangle, circle, etc.
shapeDeclaration
    : lineDeclaration
    | rectangleDeclaration
    ;

// Line shape, e.g., Line l1(pos, length, droneType);
lineDeclaration: 'Line' ID '(' (coordinate | ID) ',' expression ',' ID ')' ';';

// Rectangle shape, e.g., Rectangle r1(pos, width, height, droneType);
rectangleDeclaration: 'Rectangle' ID '(' (coordinate | ID) ',' expression ',' expression ',' ID ')' ';';

// Method call on an object, e.g., drone1.move(...);
methodCall
    : ID '.' method ';'
    ;

// Methods: lightsOn, lightsOff, move, rotate
method
    : lightsOn
    | lightsOff
    | move
    | rotate
    ;

// Turn lights on with a color, e.g., lightsOn(RED)
lightsOn: 'lightsOn' '(' color ')';

// Turn lights off, e.g., lightsOff
lightsOff: 'lightsOff';

// Color can be a predefined color
color
    : 'RED'
    | 'GREEN'
    | 'YELLOW'
    | 'BLUE'
    | 'WHITE'
    | 'ORANGE'
    | 'PURPLE'
    | 'CYAN'
    ;

// Move method, e.g., move((0, 0, 1), 30, 5.1)
move: 'move' '(' coordinate ',' expression ',' expression ')';

// Rotate method, e.g., rotate((0,1,0), PI, PI/10)
rotate: 'rotate' '(' (coordinate | ID) ',' expression ',' expression ')';

// Group block - do actions in the same time : group ... endgroup
groupBlock: 'group' statement* 'endgroup';

// Pause statement, e.g., pause(10);
pauseStatement: 'pause' '(' expression ')' ';';

// Expressions: arithmetic, parenthesis, negative, PI, numbers, IDs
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

// Lexer rules

// Numbers, e.g., 123 or 123.45
NUMBER: [0-9]+ ('.' [0-9]+)?;

// Version numbers, e.g., 1.0 or 1.0.2
VERSION_NUM: [0-9]+ ('.' [0-9]+)*;

// Identifiers, e.g., variable or drone names
ID: [a-zA-Z][a-zA-Z0-9]*;

// Whitespace (skipped)
WS: [ \t\r\n]+ -> skip;

// Single-line comments (skipped)
COMMENT: '//' ~[\r\n]* -> skip;

// To add semantic validation for the constraints:
// 1. All drones in the Fleet must be used
// 2. All executed Figures in Timeline must exist
// This would need to be implemented in a listener or visitor after parsing