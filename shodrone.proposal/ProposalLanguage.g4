grammar ProposalLanguage;

// A proposta é uma sequência de linhas, algumas das quais têm significado especial
proposal: line* EOF;

// Uma linha pode ser uma linha especial ou qualquer texto
line: specialLine | textLine | emptyLine;

// Linhas especiais que têm formatos específicos
specialLine:
    referenceLine |
    titleLine |
    pageBreak |
    sectionHeader |
    locationLine |
    dateLine |
    timeLine |
    durationLine |
    listHeaderLine |
    listItemLine;

// Uma linha de texto comum (não especial)
textLine: (TEXT | PLACEHOLDER | WS)+ NEWLINE?;  // NEWLINE opcional no final

// Uma linha vazia
emptyLine: NEWLINE;

// Linha de referência
referenceLine: ('Referência' | 'Reference') WS* PLACEHOLDER WS* '/' WS* PLACEHOLDER NEWLINE;

// Linha de título (com versões em português e inglês)
titleLine: titleText NEWLINE;
titleText: 'Proposta de Show' | 'Show Proposal';

// Quebra de página
pageBreak: '[page break]' NEWLINE;

// Cabeçalho de seção
sectionHeader: ('Anexo – Detalhes do Show' | 'Attachment – Show Details') WS* PLACEHOLDER NEWLINE;

// Linhas de informação
locationLine: ('Local de realização –' | 'Location –') WS* PLACEHOLDER NEWLINE;
dateLine: ('Data –' | 'Date –') WS* PLACEHOLDER NEWLINE;
timeLine: ('Hora –' | 'Time –') WS* PLACEHOLDER NEWLINE;
durationLine: ('Duração –' | 'Duration –') WS* PLACEHOLDER WS* ('minutos' | 'minutes')? NEWLINE;

// Cabeçalhos de lista
listHeaderLine: ('#Lista de drones utilizados' | '#List of used drones' |
             '#Lista de figuras' | '#List of figures') NEWLINE;

// Item de lista
listItemLine: PLACEHOLDER WS* ('–'|'-') WS* PLACEHOLDER WS* ('unidades.' | 'units.')? NEWLINE?;  // NEWLINE opcional no final

// Regra especial para o último item que pode não ter quebra de linha
lastLine: (TEXT | PLACEHOLDER | WS)+ | PLACEHOLDER WS* ('–'|'-') WS* PLACEHOLDER WS* ('unidades.' | 'units.')?;

// Lexer rules
PLACEHOLDER: '[' (~[\]] | '\\]')+ ']';
TEXT: ~[\r\n[\]]+;
NEWLINE: '\r'? '\n';
WS: [ \t]+;