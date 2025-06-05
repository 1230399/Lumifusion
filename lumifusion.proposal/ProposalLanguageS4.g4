grammar ProposalLanguageS4;

proposta: introducao corpoConteudo secaoInformacaoTecnica EOF;

// =============================================
// 1. Introdução (Cabeçalho)
// =============================================
// A introdução inclui saudação, nome da empresa, morada e NIF
introducao:
    linhaSaudacao
    linhaNomeRepresentante
    linhaEmpresa
    linhaMorada
    linhaNIF
    (NEWLINE)+;

// Linha com saudação (ex: "Caro cliente,")
linhaSaudacao: saudacao NEWLINE;
// Nome do representante
linhaNomeRepresentante: nomeRepresentante NEWLINE;
// Nome da empresa
linhaEmpresa: nomeEmpresa NEWLINE;
// Morada da empresa
linhaMorada: morada NEWLINE;
// Número de identificação fiscal
linhaNIF: numeroNIF NEWLINE;

// Saudação pode ser texto normal ou um placeholder
saudacao: PLACEHOLDER | TEXT;

// =============================================
// 2. Corpo do Conteúdo
// =============================================
// Parte principal com referência, título, texto, assinatura e quebra de página
corpoConteudo:
    blocoReferencia
    blocoTitulo
    blocoInformacao
    blocoAssinatura
    quebraPagina;

// Linha com referência da proposta (ex: "Referência ABC123 / 01-01-2025")
blocoReferencia: linhaReferencia (NEWLINE)+;
// Título da proposta
blocoTitulo: textoTitulo (NEWLINE)+;

linhaReferencia: ('Referência ' | 'Reference ') WS* numeroProposta WS* ' / ' WS* data;
numeroProposta: PLACEHOLDER | TEXT;
data: PLACEHOLDER | TEXT;

// Texto fixo para o título da proposta
textoTitulo: 'Proposta de Show' | 'Show Proposal';

// Texto do corpo pode ser parágrafos ou apenas cumprimento direto
blocoInformacao: Cumprimentos | paragrafo+;

// Um parágrafo contém uma ou mais linhas de conteúdo
paragrafo: linhaConteudo (NEWLINE)*;

// Cada linha de conteúdo tem uma sequência de elementos
linhaConteudo: conteudo+;

// Elementos possíveis de conteúdo: links, valores, texto livre, etc.
conteudo:
    LINK
    | VALOR_SEGURO
    | PLACEHOLDER
    | TEXT
    | WS;

// Bloco de assinatura
blocoAssinatura:
    ('Best regards,' | 'Melhores cumprimentos,') (NEWLINE)+
    nomeCRM (NEWLINE)+ 'CRM Manager' (NEWLINE)+;

// Marca uma quebra de página
quebraPagina: '[page break]' (NEWLINE)+;

// =============================================
// 3. Informação Técnica (Anexo)
// =============================================
secaoInformacaoTecnica:
    linhaCabecalhoTecnico
    NEWLINE*
    linhasDetalheTecnico;

// Cabeçalho do anexo (ex: "Anexo – Detalhes do Show ABC123")
linhaCabecalhoTecnico:
    ANEXO WS* numeroProposta;

// Detalhes técnicos: local, data, hora, drones, figuras, etc.
linhasDetalheTecnico:
    linhaLocal
    linhaData
    linhaHora
    linhaDuracao
    cabecalhoListaDrones
    entradaDrone+
    pontos
    cabecalhoListaFiguras
    entradaFigura+
    pontos;

// Linhas com dados técnicos básicos
linhaLocal: LOCAL WS* local (NEWLINE)+;
linhaData: DATA WS* dataInfo (NEWLINE)+;
linhaHora: HORA WS* hora (NEWLINE)+;
linhaDuracao: DURACAO WS* duracao WS* MINUTOS (NEWLINE)+;

// Drones utilizados no show
entradaDrone: modelo WS* ESPACO WS* quantidade WS* UNIDADES (NEWLINE)+;
// Figuras exibidas no show
entradaFigura: posicao WS* ESPACO WS* nomeFigura (NEWLINE)+;

// Cabeçalhos das listas
cabecalhoListaDrones: LISTA_DRONES (NEWLINE)*;
cabecalhoListaFiguras: LISTA_FIGURAS (NEWLINE)*;

pontos: PONTOS (NEWLINE)*;

// =============================================
// Placeholders
// =============================================
nomeEmpresa: PLACEHOLDER | TEXT;
nomeRepresentante: PLACEHOLDER | TEXT;
morada: PLACEHOLDER | TEXT;
numeroNIF: PLACEHOLDER | TEXT;

local: PLACEHOLDER;
dataInfo: PLACEHOLDER;
hora: PLACEHOLDER;
duracao: PLACEHOLDER;
modelo: PLACEHOLDER;
quantidade: PLACEHOLDER;
posicao: PLACEHOLDER;
nomeFigura: PLACEHOLDER;

nomeCRM: PLACEHOLDER;

// =============================================
// Tokens
// =============================================
LINK: 'link';
VALOR_SEGURO: 'amount of' | 'valor do seguro';
Cumprimentos: 'Best regards,' | 'Melhores cumprimentos,';
ANEXO: 'Anexo – Detalhes do Show ' | 'Attachment – Show Details ';
LOCAL: 'Local de realização – ' | 'Location – ';
DATA: 'Data – ' | 'Date – ';
HORA: 'Hora – ' | 'Time – ';
DURACAO: 'Duração – ' | 'Duration – ';
MINUTOS: ' minutos' | ' minutes';
UNIDADES: ' unidades.' | ' units.';
ESPACO: (' – ' | ' - ');
LISTA_DRONES: '#Lista de drones utilizados' | '#List of used drones';
LISTA_FIGURAS: '#Lista de figuras' | '#List of figures';
PONTOS: '...' | '...';

// Regras léxicas comuns
PLACEHOLDER: '[' (~[\]] | '\\]')+ ']';
NEWLINE: '\r'? '\n';
WS: [ \t]+;
TEXT: ~[\r\n[\]]+;
