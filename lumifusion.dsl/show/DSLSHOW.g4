grammar DSLSHOW;

// Entry point: a program consists of version, a Timeline block, a Fleet block, and Figure blocks
prog: timelineBlock fleetBlock figureBlocks EOF;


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

// Content of a figure block - now includes version and drone type declarations
figureContent: ( droneTypeDeclaration | declaration | statement)*;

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

// Statement types in a figure: shape, method call, group block, pause, before/after blocks
statement
    : shapeDeclaration
    | methodCall
    | groupBlock
    | pauseStatement
    | beforeBlock
    | afterBlock
    ;

// Shape declarations: line, rectangle, circle, circumference
shapeDeclaration
    : lineDeclaration
    | rectangleDeclaration
    | circleDeclaration
    | circumferenceDeclaration
    ;

// Line shape, e.g., Line l1(pos, length, droneType);
lineDeclaration: 'Line' ID '(' (coordinate | ID) ',' expression ',' ID ')' ';';

// Rectangle shape, e.g., Rectangle r1(pos, width, height, droneType);
rectangleDeclaration: 'Rectangle' ID '(' (coordinate | ID) ',' expression ',' expression ',' ID ')' ';';

// Circle shape, e.g., Circle c1(pos, radius, droneType);
circleDeclaration: 'Circle' ID '(' (coordinate | ID) ',' expression ',' ID ')' ';';

// Circumference shape, e.g., Circumference cf1(pos, radius, droneType);
circumferenceDeclaration: 'Circumference' ID '(' (coordinate | ID) ',' expression ',' ID ')' ';';

// Method call on an object, e.g., drone1.move(...);
methodCall
    : ID '.' method ';'
    ;

// Methods: lightsOn, lightsOff, move, rotate, movePos
method
    : lightsOn
    | lightsOff
    | move
    | rotate
    | movePos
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

// Rotate method - now supports both forms:
// rotate(axis, angle, velocity) and rotate(center, axis, angle, velocity)
rotate: 'rotate' '('
    ( (coordinate | ID) ',' expression ',' expression |
      (coordinate | ID) ',' (coordinate | ID) ',' expression ',' expression )
    ')';

// Move to position method, e.g., movePos(pos, velocity)
movePos: 'movePos' '(' (coordinate | ID) ',' expression ')';

// Group block - do actions in the same time : group ... endgroup
groupBlock: 'group' statement* 'endgroup';

// Before block - actions to execute before main sequence
beforeBlock: 'before' statement* 'endbefore';

// After block - actions to execute after main sequence
afterBlock: 'after' statement* 'endafter';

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
ID: [a-zA-Z][a-zA-Z0-9\-]*;

// Whitespace (skipped)
WS: [ \t\r\n]+ -> skip;

// Single-line comments (skipped)
COMMENT: '//' ~[\r\n]* -> skip;

// To add semantic validation for the constraints:
// 1. All drones in the Fleet must be used
// 2. All executed Figures in Timeline must exist
// 3. All referenced positions, velocities, and distances must be declared
// 4. All shape instances must use declared drone types
// This would need to be implemented in a listener or visitor after parsing