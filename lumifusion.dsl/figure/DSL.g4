grammar DSL;

// Entry point: a program consists of version, declarations, statements, and EOF
prog: version declarations statements EOF;

// Version declaration, e.g., DSL version 1.0;
version: 'DSL' 'version' VERSION_NUM ';';

// Zero or more declarations (drone types, positions, etc.)
declarations: declaration*;

// Declaration types: drone type, position, velocity, or distance
declaration
    : droneTypeDeclaration
    | positionDeclaration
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

// Zero or more statements (shapes, method calls, blocks, etc.)
statements: statement*;

// Statement types: shape, method call, group/before/after blocks, pause
statement
    : shapeDeclaration
    | methodCall
    | groupBlock
    | beforeBlock
    | afterBlock
    | pauseStatement
    ;

// Shape declarations: line, rectangle, circle, circumference
shapeDeclaration
    : lineDeclaration
    | rectangleDeclaration
    | circleDeclaration
    | circumferenceDeclaration
    ;

// Line shape, e.g., Line l1 (x, y, z);
lineDeclaration: 'Line' ID '(' expression ',' expression ',' expression ')' ';';

// Rectangle shape, e.g., Rectangle r1 (x, y, w, h);
rectangleDeclaration: 'Rectangle' ID '(' expression ',' expression ',' expression ',' expression ')' ';';

// Circle shape, e.g., Circle c1 (x, y, r);
circleDeclaration: 'Circle' ID '(' expression ',' expression ',' expression ')' ';';

// Circumference shape, e.g., Circumference c1 (x, y, r);
circumferenceDeclaration: 'Circumference' ID '(' expression ',' expression ',' expression ')' ';';

// Method call on an object, e.g., drone1.move(...);
methodCall
    : ID '.' method ';'
    ;

// Methods: lightsOn, lightsOff, move, movePos, rotate
method
    : lightsOn
    | lightsOff
    | move
    | movePos
    | rotate
    ;

// Turn lights on with a color, e.g., lightsOn(RED)
lightsOn: 'lightsOn' '(' color ')';

// Turn lights off, e.g., lightsOff
lightsOff: 'lightsOff';

// Color can be a predefined color or an ID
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

// Move method, e.g., move((x, y, z), speed, time)
move: 'move' '(' coordinate ',' expression ',' expression ')';

// Move to a position, e.g., movePos(x, y)
movePos: 'movePos' '(' expression ',' expression ')';

// Rotate method, with 3 (AXIS, ROTATION, VELOCITY) or 4 parameters (POSITION, AXIS, ROTATION, VELOCITY)
rotate
    : 'rotate' '(' expression ',' expression ',' expression ')'
    | 'rotate' '(' expression ',' expression ',' expression ',' expression ')'
    ;

// Group block - do actions in the same time : group ... endgroup
groupBlock: 'group' statements 'endgroup';

// Before block: before ... endbefore
beforeBlock: 'before' statements 'endbefore';

// After block: after ... endafter
afterBlock: 'after' statements 'endafter';

// Pause statement, e.g., pause(5);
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