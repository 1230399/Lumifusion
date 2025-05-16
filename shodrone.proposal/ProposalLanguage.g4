grammar ProposalLanguage;

proposal: (header | contentBlock | TEXT | NEWLINE)* EOF;
header: salutation recipientInfo referenceLine titleLine;

salutation: TEXT NEWLINE+;
recipientInfo: (companyInfo | personInfo);
companyInfo: placeholderLine placeholderLine placeholderLine;
personInfo: placeholderLine placeholderLine? placeholderLine placeholderLine;
placeholderLine: PLACEHOLDER NEWLINE;
referenceLine: ('Referência' | 'Reference') WS* PLACEHOLDER WS* '/' WS* PLACEHOLDER NEWLINE+;
titleLine: TITLE NEWLINE+;


contentBlock:
    paragraph |
    signature |
    pageBreak |
    sectionHeader |
    infoLine |
    listHeader |
    listItem;

paragraph: (TEXT | PLACEHOLDER | WS | NEWLINE)+;
signature: PLACEHOLDER NEWLINE role NEWLINE+;
role: 'CRM Manager' | 'Sales Manager';
pageBreak: '[page break]' NEWLINE+;
sectionHeader: ('Anexo – Detalhes do Show' | 'Attachment – Show Details') WS* PLACEHOLDER NEWLINE+;
infoLine: (location | date | time | duration) NEWLINE+;
location: ('Local de realização –' | 'Location –') WS* PLACEHOLDER;
date: ('Data –' | 'Date –') WS* PLACEHOLDER;
time: ('Hora –' | 'Time –') WS* PLACEHOLDER;
duration: ('Duração –' | 'Duration –') WS* PLACEHOLDER WS* ('minutos' | 'minutes')?;
listHeader: ('#Lista de drones utilizados' | '#List of used drones' |
             '#Lista de figuras' | '#List of figures') NEWLINE+;
listItem: PLACEHOLDER WS* ('–'|'-') WS* PLACEHOLDER WS* ('unidades.' | 'units.')? NEWLINE+;

TITLE: 'Proposta de Show' | 'Show Proposal';
PLACEHOLDER: '[' (~[\]] | '\\]')+ ']';
TEXT: ~[\r\n[\]]+;
NEWLINE: '\r'? '\n';
WS: [ \t]+ -> skip;
