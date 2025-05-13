grammar ProposalLanguage;

// Parser Rules
document
    : content EOF
    ;

content
    : (placeholder | pageBreak | ANY_TEXT | NEWLINE | ELLIPSIS)+
    ;

placeholder
    : name
    | address
    | vatNumber
    | proposalNumber
    | date
    | link
    | moneyValue
    | crmManagerName
    | gpsCoordinates
    | time
    | duration
    | droneModel
    | quantity
    | positionNumber
    | figureName
    ;

pageBreak
    : '[page break]'
    ;

name
    : '[' NAME_CONTENT ']'
    ;

address
    : '[' ADDRESS_CONTENT ']'
    ;

vatNumber
    : '[' VAT_NUMBER_CONTENT ']'
    ;

proposalNumber
    : '[' PROPOSAL_NUMBER_CONTENT ']'
    ;

date
    : '[' DATE_CONTENT ']'
    ;

link
    : '[' LINK_CONTENT ']'
    ;

moneyValue
    : '[' MONEY_CONTENT ']'
    ;

crmManagerName
    : '[' CRM_MANAGER_CONTENT ']'
    ;

gpsCoordinates
    : '[' GPS_CONTENT ']'
    ;

time
    : '[' TIME_CONTENT ']'
    ;

duration
    : '[' DURATION_CONTENT ']'
    ;

droneModel
    : '[' DRONE_MODEL_CONTENT ']'
    ;

quantity
    : '[' QUANTITY_CONTENT ']'
    ;

positionNumber
    : '[' POSITION_NUMBER_CONTENT ']'
    ;

figureName
    : '[' FIGURE_NAME_CONTENT ']'
    ;

// Lexer Rules
NAME_CONTENT : LETTER (LETTER | DIGIT | SPACE | '-')* ;
ADDRESS_CONTENT : (LETTER | DIGIT | SPACE | '-' | '.')+ ;
VAT_NUMBER_CONTENT : ('PT')? DIGIT+ ;
PROPOSAL_NUMBER_CONTENT : 'SR-' [A-Z0-9]{8} ;
DATE_CONTENT : DIGIT{2} '/' DIGIT{2} '/' DIGIT{4} ;
LINK_CONTENT : ('www.' | 'http://' | 'https://') (LETTER | DIGIT | '.' | '/' | '-' | '_')+ ;
MONEY_CONTENT : DIGIT+ ('.' DIGIT+)? ;
CRM_MANAGER_CONTENT : (LETTER | DIGIT | SPACE | '-' | '.')+ ('CRM Manager')? ;
GPS_CONTENT : ('-')? DIGIT+ ('.' DIGIT+)? ',' ('-')? DIGIT+ ('.' DIGIT+)? ;
TIME_CONTENT : DIGIT{2} ':' DIGIT{2} ;
DURATION_CONTENT : DIGIT+ ;
DRONE_MODEL_CONTENT : (LETTER | DIGIT | SPACE | '-' | '.')+ ;
QUANTITY_CONTENT : DIGIT+ ;
POSITION_NUMBER_CONTENT : DIGIT+ ;
FIGURE_NAME_CONTENT : 'FG-' [A-Z0-9]{8} ;

ELLIPSIS : '...' ;
NEWLINE : '\r'? '\n' | '\r' ;
WS : [ \t]+ -> skip ;

ANY_TEXT : (LETTER | DIGIT | SYMBOL | ACCENTED | SPACE)+ ;

fragment SYMBOL : [.,;:!?"'()\-–—«»@%&$/=+©] ;
fragment ACCENTED : [áéíóúâêîôûàèìòùãõçÁÉÍÓÚÂÊÎÔÛÀÈÌÒÙÃÕÇ] ;
fragment LETTER : [a-zA-Z] ;
fragment DIGIT : [0-9] ;
fragment SPACE : ' ' ;