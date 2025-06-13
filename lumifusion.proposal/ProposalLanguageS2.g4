grammar ProposalLanguageS2;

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
      DURATION WS* duration ' minutos' NEWLINE*
      USED_DRONES NEWLINE* droneList NEWLINE*
      FIGURES NEWLINE* figureList NEWLINE*
    ;

introParagraph
    : SHODRONE_INTRO WS*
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
company        : PLACEHOLDER | companyContent;
address        : PLACEHOLDER | addressContent;
vatNumber      : PLACEHOLDER | VAT;

// Conteúdo específico para cada campo
companyContent : (COMPANY_TOKEN | WS| NUMBER | PUNCTUATION)+;
addressContent : ( postalCode WS+ city | city WS+ postalCode )+;
postalCode     : POSTAL_CODE;
city           : COMPANY_TOKEN | NUMBER;

referenceCode  : PLACEHOLDER | REFERENCE_CODE;
date           : PLACEHOLDER | DATE;
link           : PLACEHOLDER | 'N/A' |  URL;
amount         : PLACEHOLDER | value;
value          : CURRENCY;
managerName    : PLACEHOLDER | managerContent;
managerContent : (COMPANY_TOKEN | NUMBER | WS)+;
location       : PLACEHOLDER | GPS;
time           : PLACEHOLDER | TIME;
duration       : PLACEHOLDER | NUMBER;
droneModel     : droneName ' – ' droneNumber ' unidades.';
droneName      : PLACEHOLDER | (COMPANY_TOKEN | WS | NUMBER)+ ;
droneNumber    : PLACEHOLDER | NUMBER;
figureContent  : showTime' – ' figureName ;
showTime       : PLACEHOLDER | NUMBER;
figureName     : PLACEHOLDER | (COMPANY_TOKEN | NUMBER | WS)+;
pontos         : '...'? NEWLINE*;

// ------------- LEXER RULES -------------

// Palavras-chave específicas PRIMEIRO
DEAR              : 'Exmos. Senhores';
REFERENCE         : 'Referência ';
SHOW_PROPOSAL     : 'Proposta de Show';
BEST_REGARDS      : 'Melhores cumprimentos,';
CRM_MANAGER       : 'CRM Manager';
ATTACHMENT        : 'Anexo – Detalhes do Show';
LOCATION          : 'Local de realização –';
DATE_LABEL        : 'Data –';
TIME_LABEL        : 'Hora –';
DURATION          : 'Duração –';
USED_DRONES       : '#Lista de drones utilizados';
FIGURES           : '#Lista de figuras';
SHODRONE_INTRO    : 'A Shodrone tem o prazer de submeter à V/ apreciação uma proposta para execução de um show aéreo com drones, conforme descrição abaixo.';
TECH_PARAGRAPH    : 'A Shodrone é uma empresa que dá prioridade à segurança, pelo que usa a mais avançada tecnologia de IA para apoiar o desenvolvimento dos seus shows, sendo que todos os shows são prévia e cuidadosamente testados/simulados com a tecnologia AI-Test© antes de serem apresentados ao cliente. No link ';
TECH_PARAGRAPH_PART2: ' encontra-se um vídeo com a simulação do show proposto.';
INSURANCE_PARAGRAPH: 'Com a aplicação do AI-Test©, um exclusivo da Shodrone, temos a confiança de oferecer um seguro de responsabilidade civil no valor de ';
INSURANCE_PARAGRAPH_PART2: ' para o show. Os dados detalhados do show são apresentados em anexo.';
CLOSING_LINE      : 'Estando certos que seremos alvo da V/ preferência.';
CLOSING_LINE_PART2: 'Subscrevemo-nos ao dispor.';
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