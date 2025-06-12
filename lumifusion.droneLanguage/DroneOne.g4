grammar DroneOne;

// Parser Rules - handles specification document format
program: item* EOF;

item:
    codeStatement
    | specificationLine
    ;

codeStatement: variableDeclaration | instruction;

// Handle any line that's not a code statement (documentation, headers, etc.)
specificationLine: ~('Position' | 'Vector' | 'LinearVelocity' | 'AngularVelocity' | 'Distance' | 'Time' | 'takeOff' | 'land' | 'move' | 'movePath' | 'hoover' | 'lightsOn' | 'lightsOff' | 'blink') TEXT_CONTENT? NEWLINE?;

variableDeclaration: type IDENTIFIER '=' expression ';';

type: 'Position' | 'Vector' | 'LinearVelocity' | 'AngularVelocity' | 'Distance' | 'Time';

expression:
    position                                    # PositionExpr
    | vector                                    # VectorExpr
    | number                                    # NumberExpr
    | positionArray                             # PositionArrayExpr
    | expression '-' expression                 # SubtractionExpr
    | expression '/' expression                 # DivisionExpr
    | expression '*' expression                 # MultiplicationExpr
    | expression '+' expression                 # AdditionExpr
    | IDENTIFIER                                # IdentifierExpr
    | 'PI'                                      # PiExpr
    | '(' expression ')'                        # ParenthesesExpr
    ;

position: '(' number ',' number ',' number ')';

vector: '(' number ',' number ',' number ')';

positionArray: '(' position (',' position)* ')';

number: FLOAT | INTEGER;

instruction:
    'takeOff' '(' (expression | placeholder) ',' (expression | placeholder) ')' ';'                    # TakeOffInstr
    | 'land' '(' (expression | placeholder) ')' ';'                                                    # LandInstr
    | 'move' '(' (expression | placeholder) ',' (expression | placeholder) ')' ';'                     # Move2ParamInstr
    | 'move' '(' (expression | placeholder) ',' (expression | placeholder) ',' (expression | placeholder) ')' ';'      # Move3ParamInstr
    | 'movePath' '(' (expression | placeholder) ',' (expression | placeholder) ')' ';'                 # MovePathInstr
    | 'hoover' '(' (expression | placeholder) ')' ';'                                                  # HooverInstr
    | 'lightsOn' '(' ')' ';'                                                                           # LightsOnInstr
    | 'lightsOff' '(' ')' ';'                                                                          # LightsOffInstr
    | 'blink' '(' (expression | placeholder) ')' ';'                                                   # BlinkInstr
    ;

placeholder: '<' PLACEHOLDER_TEXT '>';

// Lexer Rules
FLOAT: [0-9]+ '.' [0-9]+;
INTEGER: [0-9]+;
IDENTIFIER: [a-zA-Z][a-zA-Z0-9]*;
PLACEHOLDER_TEXT: [a-zA-Z0-9_ ]+;
TEXT_CONTENT: ~[\r\n]+;
NEWLINE: [\r\n]+;

// Whitespace (preserve structure)
WS: [ \t]+ -> skip;