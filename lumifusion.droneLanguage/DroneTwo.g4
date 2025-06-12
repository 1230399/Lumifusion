grammar DroneTwo;

// Parser Rules - handles specification document format
program: item* EOF;

item:
    codeStatement
    | specificationLine
    ;

codeStatement: variableDeclaration | instruction;

// Handle any line that's not a code statement (documentation, headers, etc.)
specificationLine: ~('Point' | 'Vector' | 'LinearVelocity' | 'AngularVelocity' | 'Distance' | 'Time' | 'takeOff' | 'land' | 'move' | 'movePath' | 'moveCircle' | 'hoover' | 'lightsOn' | 'lightsOff') TEXT_CONTENT? NEWLINE?;

variableDeclaration: type IDENTIFIER '=' expression ';';

type: 'Point' | 'Vector' | 'LinearVelocity' | 'AngularVelocity' | 'Distance' | 'Time';

expression:
    point                                       # PointExpr
    | vector                                    # VectorExpr
    | number                                    # NumberExpr
    | pointArray                                # PointArrayExpr
    | expression '-' expression                 # SubtractionExpr
    | expression '/' expression                 # DivisionExpr
    | expression '*' expression                 # MultiplicationExpr
    | expression '+' expression                 # AdditionExpr
    | IDENTIFIER                                # IdentifierExpr
    | 'PI'                                      # PiExpr
    | '(' expression ')'                        # ParenthesesExpr
    | color                                     # ColorExpr
    ;

point: '(' number ',' number ',' number ')';

vector: '(' number ',' number ',' number ')';

pointArray: '(' point (',' point)* ')';

color:
    'red' | 'green' | 'blue' | 'yellow' | 'orange' | 'purple' | 'white' | 'black'
    | 'cyan' | 'magenta' | 'pink' | 'brown' | 'gray' | 'grey'
    | STRING_LITERAL
    ;

number: FLOAT | INTEGER;

instruction:
    'takeOff' '(' (expression | placeholder) ',' (expression | placeholder) ')' ';'                    # TakeOffInstr
    | 'land' '(' (expression | placeholder) ')' ';'                                                    # LandInstr
    | 'move' '(' (expression | placeholder) ',' (expression | placeholder) ')' ';'                     # Move2ParamInstr
    | 'move' '(' (expression | placeholder) ',' (expression | placeholder) ',' (expression | placeholder) ')' ';'      # Move3ParamInstr
    | 'movePath' '(' (expression | placeholder) ',' (expression | placeholder) ')' ';'                 # MovePathInstr
    | 'moveCircle' '(' (expression | placeholder) ',' (expression | placeholder) ',' (expression | placeholder) ')' ';' # MoveCircleInstr
    | 'hoover' '(' (expression | placeholder) ')' ';'                                                  # HooverInstr
    | 'lightsOn' '(' (expression | placeholder) ')' ';'                                                # LightsOnInstr
    | 'lightsOff' '(' ')' ';'                                                                          # LightsOffInstr
    ;

placeholder: '<' PLACEHOLDER_TEXT '>';

// Lexer Rules
FLOAT: [0-9]+ '.' [0-9]+;
INTEGER: [0-9]+;
IDENTIFIER: [a-zA-Z][a-zA-Z0-9]*;
PLACEHOLDER_TEXT: [a-zA-Z0-9_ ]+;
STRING_LITERAL: '"' (~["\r\n])* '"';
TEXT_CONTENT: ~[\r\n]+;
NEWLINE: [\r\n]+;

// Whitespace (preserve structure)
WS: [ \t]+ -> skip;