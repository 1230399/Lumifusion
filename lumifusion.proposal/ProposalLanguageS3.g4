grammar ProposalLanguageS3;

// ------------- PARSER RULES -------------

proposta
    : greeting contactSection referenceSection body closing NEWLINE* attachment
    ;

greeting
    : DEAR NEWLINE*
    ;

contactSection
    : company NEWLINE* address NEWLINE* vatNumber NEWLINE*
    ;

referenceSection
    : REFERENCE referenceCode WS* ' / ' date NEWLINE* SHOW_PROPOSAL
    ;

body
    : NEWLINE* introParagraph NEWLINE* techParagraph NEWLINE* insuranceParagraph NEWLINE* closingLine NEWLINE*
    ;

closing
    : NEWLINE* managerName NEWLINE* CRM_MANAGER NEWLINE* pageBreak NEWLINE*
    ;

attachment
    : ATTACHMENT WS* referenceCode NEWLINE*
      LOCATION WS* location NEWLINE*
      DATE_LABEL WS* date NEWLINE*
      TIME_LABEL WS* time NEWLINE*
      DURATION WS* duration ' minutes' NEWLINE*
      USED_DRONES NEWLINE* droneList NEWLINE*
      FIGURES NEWLINE* figureList NEWLINE*
    ;

introParagraph
    : company WS* VIP_PARAGRAPH
    ;

techParagraph
    : TECH_PARAGRAPH link WS* TECH_PARAGRAPH_PART2
    ;

insuranceParagraph
    : WS* INSURANCE_PARAGRAPH amount WS* INSURANCE_PARAGRAPH_PART2
    ;

closingLine
    : CLOSING_LINE NEWLINE* CLOSING_LINE_PART2 NEWLINE* BEST_REGARDS NEWLINE*
    ;

pageBreak
    : PAGE_BREAK? NEWLINE*
    ;

droneList
    : (droneModel NEWLINE*)+ pontos
    ;

figureList
    : (figureContent NEWLINE*)+ pontos
    ;

// ------------- SUB-RULES (USANDO MÚLTIPLOS TOKENS) -------------

// Permite múltiplas palavras/tokens até encontrar NEWLINE
name           : PLACEHOLDER | nameContent;
company        : PLACEHOLDER | companyContent;
address        : PLACEHOLDER | addressContent;
vatNumber      : PLACEHOLDER | VAT;

// Conteúdo específico para cada campo
nameContent    : (COMPANY_TOKEN | WS)+;
companyContent : (COMPANY_TOKEN | WS| NUMBER | PUNCTUATION)+;
addressContent : ( postalCode WS+ city | city WS+ postalCode )+;
postalCode     : POSTAL_CODE;
city           : COMPANY_TOKEN;

referenceCode  : PLACEHOLDER | REFERENCE_CODE;
date           : PLACEHOLDER | DATE;
link           : PLACEHOLDER | 'N/A' | URL;
amount         : PLACEHOLDER | value;
value          : CURRENCY;
managerName    : PLACEHOLDER | managerContent;
managerContent : (COMPANY_TOKEN | WS)+;
location       : PLACEHOLDER | GPS;
time           : PLACEHOLDER | TIME;
duration       : PLACEHOLDER | NUMBER;
droneModel     : droneName ' – ' droneNumber ' units.';
droneName      : PLACEHOLDER | (COMPANY_TOKEN | WS | NUMBER | '+')+ ;
droneNumber    : PLACEHOLDER | NUMBER;
figureContent  : showTime' – ' figureName ;
showTime       : PLACEHOLDER | NUMBER;
figureName     : PLACEHOLDER | (COMPANY_TOKEN | WS)+;
pontos         : '...'? NEWLINE*;

// ------------- LEXER RULES -------------

// Palavras-chave específicas PRIMEIRO
DEAR              : 'Dear Sirs,';
REFERENCE         : 'Reference ';
SHOW_PROPOSAL     : 'Show Proposal';
BEST_REGARDS      : 'Best regards,';
CRM_MANAGER       : 'CRM Manager';
ATTACHMENT        : 'Attachment – Show Details';
LOCATION          : 'Location –';
DATE_LABEL        : 'Date –';
TIME_LABEL        : 'Time –';
DURATION          : 'Duration –';
USED_DRONES       : '#List of used drones';
FIGURES           : '#List of figures';
VIP_PARAGRAPH     : ' is pleased to submit for your consideration a proposal for the execution of an aerial show with drones, as described below.';
TECH_PARAGRAPH    : 'Shodrone is a company that prioritizes safety, which is why it uses the most advanced AI technology to support the development of its shows, with all shows being previously and carefully tested/simulated with AI-Test© technology before being presented to the client. In the link ';
TECH_PARAGRAPH_PART2: 'there is a video with a simulation of the proposed show.';
INSURANCE_PARAGRAPH: 'With the application of AI-Test©, a Shodrone exclusive, we are confident in offering liability insurance in the amount of ';
INSURANCE_PARAGRAPH_PART2: ' for the show. Detailed show data is presented in the attachment.';
CLOSING_LINE      : 'Being certain that we will be the target of your preference.';
CLOSING_LINE_PART2: 'We subscribe at your disposal.';
PAGE_BREAK        : '[page break]';

// Placeholders
PLACEHOLDER       : '[' ~[\r\n\]]+ ']';

// Tokens com formato específico
REFERENCE_CODE    : 'SP-' DIGIT+ '/' DIGIT+;
POSTAL_CODE       : DIGIT DIGIT DIGIT DIGIT ('-' DIGIT DIGIT DIGIT)? | DIGIT DIGIT DIGIT DIGIT DIGIT ('-' DIGIT DIGIT DIGIT DIGIT)?;
VAT               : LETTER LETTER DIGIT DIGIT DIGIT DIGIT DIGIT DIGIT DIGIT DIGIT DIGIT;
DATE              : DIGIT DIGIT '/' DIGIT DIGIT '/' DIGIT DIGIT DIGIT DIGIT;
TIME              : DIGIT DIGIT ':' DIGIT DIGIT;
COMPANY_TOKEN     : WORD ;

GPS               : ('-')? DIGIT+ '.' DIGIT DIGIT DIGIT  WS* ',' WS*  ('-')? DIGIT+ '.' DIGIT DIGIT DIGIT WS*;
CURRENCY          : MONEY WS* DIGIT+ ('.' DIGIT+)+| DIGIT+ ('.' DIGIT+)+ WS* MONEY;
URL               : ('http' 's'? '://' | 'www.')? (DIGIT|LETTER|'/')+ ('.' (DIGIT|LETTER)+);
MONEY             : '€' | '$' | '£' | '¥' | '₿';
NUMBER            : DIGIT+;

// Tokens específicos para diferentes contextos

// Token base para palavras
WORD              : (LETTER | ACCENT_CHAR )+;

// Pontuação comum
PUNCTUATION       : [.,;:()&@#_|/\\-];

// Whitespace
WS                : [ \t]+;
NEWLINE           : [\r\n]+;

// Fragments
fragment LETTER      : [a-zA-Z];
fragment ACCENT_CHAR : [áàãâéèêíìîóòõôúùûçÁÀÃÂÉÈÊÍÌÎÓÒÕÔÚÙÛÇ];
fragment DIGIT       : [0-9];