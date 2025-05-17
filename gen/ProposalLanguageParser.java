// Generated from C:/Users/btmic/Desktop/Faculdade/Trabalhos 4Sem/LAPR/Sem4_/shodrone.proposal/ProposalLanguage.g4 by ANTLR 4.13.2
import org.antlr.v4.runtime.atn.*;
import org.antlr.v4.runtime.dfa.DFA;
import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.misc.*;
import org.antlr.v4.runtime.tree.*;
import java.util.List;
import java.util.Iterator;
import java.util.ArrayList;

@SuppressWarnings({"all", "warnings", "unchecked", "unused", "cast", "CheckReturnValue", "this-escape"})
public class ProposalLanguageParser extends Parser {
	static { RuntimeMetaData.checkVersion("4.13.2", RuntimeMetaData.VERSION); }

	protected static final DFA[] _decisionToDFA;
	protected static final PredictionContextCache _sharedContextCache =
		new PredictionContextCache();
	public static final int
		T__0=1, T__1=2, T__2=3, T__3=4, T__4=5, T__5=6, T__6=7, T__7=8, T__8=9, 
		T__9=10, T__10=11, T__11=12, T__12=13, T__13=14, T__14=15, T__15=16, T__16=17, 
		T__17=18, T__18=19, T__19=20, T__20=21, T__21=22, T__22=23, T__23=24, 
		T__24=25, T__25=26, TITLE=27, PLACEHOLDER=28, TEXT=29, NEWLINE=30, WS=31;
	public static final int
		RULE_proposal = 0, RULE_header = 1, RULE_salutation = 2, RULE_recipientInfo = 3, 
		RULE_companyInfo = 4, RULE_personInfo = 5, RULE_placeholderLine = 6, RULE_referenceLine = 7, 
		RULE_titleLine = 8, RULE_contentBlock = 9, RULE_paragraph = 10, RULE_signature = 11, 
		RULE_role = 12, RULE_pageBreak = 13, RULE_sectionHeader = 14, RULE_infoLine = 15, 
		RULE_location = 16, RULE_date = 17, RULE_time = 18, RULE_duration = 19, 
		RULE_listHeader = 20, RULE_listItem = 21;
	private static String[] makeRuleNames() {
		return new String[] {
			"proposal", "header", "salutation", "recipientInfo", "companyInfo", "personInfo", 
			"placeholderLine", "referenceLine", "titleLine", "contentBlock", "paragraph", 
			"signature", "role", "pageBreak", "sectionHeader", "infoLine", "location", 
			"date", "time", "duration", "listHeader", "listItem"
		};
	}
	public static final String[] ruleNames = makeRuleNames();

	private static String[] makeLiteralNames() {
		return new String[] {
			null, "'Refer\\u00EAncia'", "'Reference'", "'/'", "'CRM Manager'", "'Sales Manager'", 
			"'[page break]'", "'Anexo \\u2013 Detalhes do Show'", "'Attachment \\u2013 Show Details'", 
			"'Local de realiza\\u00E7\\u00E3o \\u2013'", "'Location \\u2013'", "'Data \\u2013'", 
			"'Date \\u2013'", "'Hora \\u2013'", "'Time \\u2013'", "'Dura\\u00E7\\u00E3o \\u2013'", 
			"'Duration \\u2013'", "'minutos'", "'minutes'", "'#Lista de drones utilizados'", 
			"'#List of used drones'", "'#Lista de figuras'", "'#List of figures'", 
			"'\\u2013'", "'-'", "'unidades.'", "'units.'"
		};
	}
	private static final String[] _LITERAL_NAMES = makeLiteralNames();
	private static String[] makeSymbolicNames() {
		return new String[] {
			null, null, null, null, null, null, null, null, null, null, null, null, 
			null, null, null, null, null, null, null, null, null, null, null, null, 
			null, null, null, "TITLE", "PLACEHOLDER", "TEXT", "NEWLINE", "WS"
		};
	}
	private static final String[] _SYMBOLIC_NAMES = makeSymbolicNames();
	public static final Vocabulary VOCABULARY = new VocabularyImpl(_LITERAL_NAMES, _SYMBOLIC_NAMES);

	/**
	 * @deprecated Use {@link #VOCABULARY} instead.
	 */
	@Deprecated
	public static final String[] tokenNames;
	static {
		tokenNames = new String[_SYMBOLIC_NAMES.length];
		for (int i = 0; i < tokenNames.length; i++) {
			tokenNames[i] = VOCABULARY.getLiteralName(i);
			if (tokenNames[i] == null) {
				tokenNames[i] = VOCABULARY.getSymbolicName(i);
			}

			if (tokenNames[i] == null) {
				tokenNames[i] = "<INVALID>";
			}
		}
	}

	@Override
	@Deprecated
	public String[] getTokenNames() {
		return tokenNames;
	}

	@Override

	public Vocabulary getVocabulary() {
		return VOCABULARY;
	}

	@Override
	public String getGrammarFileName() { return "ProposalLanguage.g4"; }

	@Override
	public String[] getRuleNames() { return ruleNames; }

	@Override
	public String getSerializedATN() { return _serializedATN; }

	@Override
	public ATN getATN() { return _ATN; }

	public ProposalLanguageParser(TokenStream input) {
		super(input);
		_interp = new ParserATNSimulator(this,_ATN,_decisionToDFA,_sharedContextCache);
	}

	@SuppressWarnings("CheckReturnValue")
	public static class ProposalContext extends ParserRuleContext {
		public TerminalNode EOF() { return getToken(ProposalLanguageParser.EOF, 0); }
		public List<HeaderContext> header() {
			return getRuleContexts(HeaderContext.class);
		}
		public HeaderContext header(int i) {
			return getRuleContext(HeaderContext.class,i);
		}
		public List<ContentBlockContext> contentBlock() {
			return getRuleContexts(ContentBlockContext.class);
		}
		public ContentBlockContext contentBlock(int i) {
			return getRuleContext(ContentBlockContext.class,i);
		}
		public List<TerminalNode> TEXT() { return getTokens(ProposalLanguageParser.TEXT); }
		public TerminalNode TEXT(int i) {
			return getToken(ProposalLanguageParser.TEXT, i);
		}
		public List<TerminalNode> NEWLINE() { return getTokens(ProposalLanguageParser.NEWLINE); }
		public TerminalNode NEWLINE(int i) {
			return getToken(ProposalLanguageParser.NEWLINE, i);
		}
		public ProposalContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_proposal; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof ProposalLanguageListener ) ((ProposalLanguageListener)listener).enterProposal(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof ProposalLanguageListener ) ((ProposalLanguageListener)listener).exitProposal(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof ProposalLanguageVisitor ) return ((ProposalLanguageVisitor<? extends T>)visitor).visitProposal(this);
			else return visitor.visitChildren(this);
		}
	}

	public final ProposalContext proposal() throws RecognitionException {
		ProposalContext _localctx = new ProposalContext(_ctx, getState());
		enterRule(_localctx, 0, RULE_proposal);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(50);
			_errHandler.sync(this);
			_la = _input.LA(1);
			while ((((_la) & ~0x3f) == 0 && ((1L << _la) & 4034527168L) != 0)) {
				{
				setState(48);
				_errHandler.sync(this);
				switch ( getInterpreter().adaptivePredict(_input,0,_ctx) ) {
				case 1:
					{
					setState(44);
					header();
					}
					break;
				case 2:
					{
					setState(45);
					contentBlock();
					}
					break;
				case 3:
					{
					setState(46);
					match(TEXT);
					}
					break;
				case 4:
					{
					setState(47);
					match(NEWLINE);
					}
					break;
				}
				}
				setState(52);
				_errHandler.sync(this);
				_la = _input.LA(1);
			}
			setState(53);
			match(EOF);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class HeaderContext extends ParserRuleContext {
		public SalutationContext salutation() {
			return getRuleContext(SalutationContext.class,0);
		}
		public RecipientInfoContext recipientInfo() {
			return getRuleContext(RecipientInfoContext.class,0);
		}
		public ReferenceLineContext referenceLine() {
			return getRuleContext(ReferenceLineContext.class,0);
		}
		public TitleLineContext titleLine() {
			return getRuleContext(TitleLineContext.class,0);
		}
		public HeaderContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_header; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof ProposalLanguageListener ) ((ProposalLanguageListener)listener).enterHeader(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof ProposalLanguageListener ) ((ProposalLanguageListener)listener).exitHeader(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof ProposalLanguageVisitor ) return ((ProposalLanguageVisitor<? extends T>)visitor).visitHeader(this);
			else return visitor.visitChildren(this);
		}
	}

	public final HeaderContext header() throws RecognitionException {
		HeaderContext _localctx = new HeaderContext(_ctx, getState());
		enterRule(_localctx, 2, RULE_header);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(55);
			salutation();
			setState(56);
			recipientInfo();
			setState(57);
			referenceLine();
			setState(58);
			titleLine();
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class SalutationContext extends ParserRuleContext {
		public TerminalNode TEXT() { return getToken(ProposalLanguageParser.TEXT, 0); }
		public List<TerminalNode> NEWLINE() { return getTokens(ProposalLanguageParser.NEWLINE); }
		public TerminalNode NEWLINE(int i) {
			return getToken(ProposalLanguageParser.NEWLINE, i);
		}
		public SalutationContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_salutation; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof ProposalLanguageListener ) ((ProposalLanguageListener)listener).enterSalutation(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof ProposalLanguageListener ) ((ProposalLanguageListener)listener).exitSalutation(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof ProposalLanguageVisitor ) return ((ProposalLanguageVisitor<? extends T>)visitor).visitSalutation(this);
			else return visitor.visitChildren(this);
		}
	}

	public final SalutationContext salutation() throws RecognitionException {
		SalutationContext _localctx = new SalutationContext(_ctx, getState());
		enterRule(_localctx, 4, RULE_salutation);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(60);
			match(TEXT);
			setState(62); 
			_errHandler.sync(this);
			_la = _input.LA(1);
			do {
				{
				{
				setState(61);
				match(NEWLINE);
				}
				}
				setState(64); 
				_errHandler.sync(this);
				_la = _input.LA(1);
			} while ( _la==NEWLINE );
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class RecipientInfoContext extends ParserRuleContext {
		public CompanyInfoContext companyInfo() {
			return getRuleContext(CompanyInfoContext.class,0);
		}
		public PersonInfoContext personInfo() {
			return getRuleContext(PersonInfoContext.class,0);
		}
		public RecipientInfoContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_recipientInfo; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof ProposalLanguageListener ) ((ProposalLanguageListener)listener).enterRecipientInfo(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof ProposalLanguageListener ) ((ProposalLanguageListener)listener).exitRecipientInfo(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof ProposalLanguageVisitor ) return ((ProposalLanguageVisitor<? extends T>)visitor).visitRecipientInfo(this);
			else return visitor.visitChildren(this);
		}
	}

	public final RecipientInfoContext recipientInfo() throws RecognitionException {
		RecipientInfoContext _localctx = new RecipientInfoContext(_ctx, getState());
		enterRule(_localctx, 6, RULE_recipientInfo);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(68);
			_errHandler.sync(this);
			switch ( getInterpreter().adaptivePredict(_input,3,_ctx) ) {
			case 1:
				{
				setState(66);
				companyInfo();
				}
				break;
			case 2:
				{
				setState(67);
				personInfo();
				}
				break;
			}
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class CompanyInfoContext extends ParserRuleContext {
		public List<PlaceholderLineContext> placeholderLine() {
			return getRuleContexts(PlaceholderLineContext.class);
		}
		public PlaceholderLineContext placeholderLine(int i) {
			return getRuleContext(PlaceholderLineContext.class,i);
		}
		public CompanyInfoContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_companyInfo; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof ProposalLanguageListener ) ((ProposalLanguageListener)listener).enterCompanyInfo(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof ProposalLanguageListener ) ((ProposalLanguageListener)listener).exitCompanyInfo(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof ProposalLanguageVisitor ) return ((ProposalLanguageVisitor<? extends T>)visitor).visitCompanyInfo(this);
			else return visitor.visitChildren(this);
		}
	}

	public final CompanyInfoContext companyInfo() throws RecognitionException {
		CompanyInfoContext _localctx = new CompanyInfoContext(_ctx, getState());
		enterRule(_localctx, 8, RULE_companyInfo);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(70);
			placeholderLine();
			setState(71);
			placeholderLine();
			setState(72);
			placeholderLine();
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class PersonInfoContext extends ParserRuleContext {
		public List<PlaceholderLineContext> placeholderLine() {
			return getRuleContexts(PlaceholderLineContext.class);
		}
		public PlaceholderLineContext placeholderLine(int i) {
			return getRuleContext(PlaceholderLineContext.class,i);
		}
		public PersonInfoContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_personInfo; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof ProposalLanguageListener ) ((ProposalLanguageListener)listener).enterPersonInfo(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof ProposalLanguageListener ) ((ProposalLanguageListener)listener).exitPersonInfo(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof ProposalLanguageVisitor ) return ((ProposalLanguageVisitor<? extends T>)visitor).visitPersonInfo(this);
			else return visitor.visitChildren(this);
		}
	}

	public final PersonInfoContext personInfo() throws RecognitionException {
		PersonInfoContext _localctx = new PersonInfoContext(_ctx, getState());
		enterRule(_localctx, 10, RULE_personInfo);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(74);
			placeholderLine();
			setState(76);
			_errHandler.sync(this);
			switch ( getInterpreter().adaptivePredict(_input,4,_ctx) ) {
			case 1:
				{
				setState(75);
				placeholderLine();
				}
				break;
			}
			setState(78);
			placeholderLine();
			setState(79);
			placeholderLine();
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class PlaceholderLineContext extends ParserRuleContext {
		public TerminalNode PLACEHOLDER() { return getToken(ProposalLanguageParser.PLACEHOLDER, 0); }
		public TerminalNode NEWLINE() { return getToken(ProposalLanguageParser.NEWLINE, 0); }
		public PlaceholderLineContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_placeholderLine; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof ProposalLanguageListener ) ((ProposalLanguageListener)listener).enterPlaceholderLine(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof ProposalLanguageListener ) ((ProposalLanguageListener)listener).exitPlaceholderLine(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof ProposalLanguageVisitor ) return ((ProposalLanguageVisitor<? extends T>)visitor).visitPlaceholderLine(this);
			else return visitor.visitChildren(this);
		}
	}

	public final PlaceholderLineContext placeholderLine() throws RecognitionException {
		PlaceholderLineContext _localctx = new PlaceholderLineContext(_ctx, getState());
		enterRule(_localctx, 12, RULE_placeholderLine);
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(81);
			match(PLACEHOLDER);
			setState(82);
			match(NEWLINE);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class ReferenceLineContext extends ParserRuleContext {
		public List<TerminalNode> PLACEHOLDER() { return getTokens(ProposalLanguageParser.PLACEHOLDER); }
		public TerminalNode PLACEHOLDER(int i) {
			return getToken(ProposalLanguageParser.PLACEHOLDER, i);
		}
		public List<TerminalNode> WS() { return getTokens(ProposalLanguageParser.WS); }
		public TerminalNode WS(int i) {
			return getToken(ProposalLanguageParser.WS, i);
		}
		public List<TerminalNode> NEWLINE() { return getTokens(ProposalLanguageParser.NEWLINE); }
		public TerminalNode NEWLINE(int i) {
			return getToken(ProposalLanguageParser.NEWLINE, i);
		}
		public ReferenceLineContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_referenceLine; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof ProposalLanguageListener ) ((ProposalLanguageListener)listener).enterReferenceLine(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof ProposalLanguageListener ) ((ProposalLanguageListener)listener).exitReferenceLine(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof ProposalLanguageVisitor ) return ((ProposalLanguageVisitor<? extends T>)visitor).visitReferenceLine(this);
			else return visitor.visitChildren(this);
		}
	}

	public final ReferenceLineContext referenceLine() throws RecognitionException {
		ReferenceLineContext _localctx = new ReferenceLineContext(_ctx, getState());
		enterRule(_localctx, 14, RULE_referenceLine);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(84);
			_la = _input.LA(1);
			if ( !(_la==T__0 || _la==T__1) ) {
			_errHandler.recoverInline(this);
			}
			else {
				if ( _input.LA(1)==Token.EOF ) matchedEOF = true;
				_errHandler.reportMatch(this);
				consume();
			}
			setState(88);
			_errHandler.sync(this);
			_la = _input.LA(1);
			while (_la==WS) {
				{
				{
				setState(85);
				match(WS);
				}
				}
				setState(90);
				_errHandler.sync(this);
				_la = _input.LA(1);
			}
			setState(91);
			match(PLACEHOLDER);
			setState(95);
			_errHandler.sync(this);
			_la = _input.LA(1);
			while (_la==WS) {
				{
				{
				setState(92);
				match(WS);
				}
				}
				setState(97);
				_errHandler.sync(this);
				_la = _input.LA(1);
			}
			setState(98);
			match(T__2);
			setState(102);
			_errHandler.sync(this);
			_la = _input.LA(1);
			while (_la==WS) {
				{
				{
				setState(99);
				match(WS);
				}
				}
				setState(104);
				_errHandler.sync(this);
				_la = _input.LA(1);
			}
			setState(105);
			match(PLACEHOLDER);
			setState(107); 
			_errHandler.sync(this);
			_la = _input.LA(1);
			do {
				{
				{
				setState(106);
				match(NEWLINE);
				}
				}
				setState(109); 
				_errHandler.sync(this);
				_la = _input.LA(1);
			} while ( _la==NEWLINE );
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class TitleLineContext extends ParserRuleContext {
		public TerminalNode TITLE() { return getToken(ProposalLanguageParser.TITLE, 0); }
		public List<TerminalNode> NEWLINE() { return getTokens(ProposalLanguageParser.NEWLINE); }
		public TerminalNode NEWLINE(int i) {
			return getToken(ProposalLanguageParser.NEWLINE, i);
		}
		public TitleLineContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_titleLine; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof ProposalLanguageListener ) ((ProposalLanguageListener)listener).enterTitleLine(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof ProposalLanguageListener ) ((ProposalLanguageListener)listener).exitTitleLine(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof ProposalLanguageVisitor ) return ((ProposalLanguageVisitor<? extends T>)visitor).visitTitleLine(this);
			else return visitor.visitChildren(this);
		}
	}

	public final TitleLineContext titleLine() throws RecognitionException {
		TitleLineContext _localctx = new TitleLineContext(_ctx, getState());
		enterRule(_localctx, 16, RULE_titleLine);
		try {
			int _alt;
			enterOuterAlt(_localctx, 1);
			{
			setState(111);
			match(TITLE);
			setState(113); 
			_errHandler.sync(this);
			_alt = 1;
			do {
				switch (_alt) {
				case 1:
					{
					{
					setState(112);
					match(NEWLINE);
					}
					}
					break;
				default:
					throw new NoViableAltException(this);
				}
				setState(115); 
				_errHandler.sync(this);
				_alt = getInterpreter().adaptivePredict(_input,9,_ctx);
			} while ( _alt!=2 && _alt!=org.antlr.v4.runtime.atn.ATN.INVALID_ALT_NUMBER );
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class ContentBlockContext extends ParserRuleContext {
		public ParagraphContext paragraph() {
			return getRuleContext(ParagraphContext.class,0);
		}
		public SignatureContext signature() {
			return getRuleContext(SignatureContext.class,0);
		}
		public PageBreakContext pageBreak() {
			return getRuleContext(PageBreakContext.class,0);
		}
		public SectionHeaderContext sectionHeader() {
			return getRuleContext(SectionHeaderContext.class,0);
		}
		public InfoLineContext infoLine() {
			return getRuleContext(InfoLineContext.class,0);
		}
		public ListHeaderContext listHeader() {
			return getRuleContext(ListHeaderContext.class,0);
		}
		public ListItemContext listItem() {
			return getRuleContext(ListItemContext.class,0);
		}
		public ContentBlockContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_contentBlock; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof ProposalLanguageListener ) ((ProposalLanguageListener)listener).enterContentBlock(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof ProposalLanguageListener ) ((ProposalLanguageListener)listener).exitContentBlock(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof ProposalLanguageVisitor ) return ((ProposalLanguageVisitor<? extends T>)visitor).visitContentBlock(this);
			else return visitor.visitChildren(this);
		}
	}

	public final ContentBlockContext contentBlock() throws RecognitionException {
		ContentBlockContext _localctx = new ContentBlockContext(_ctx, getState());
		enterRule(_localctx, 18, RULE_contentBlock);
		try {
			setState(124);
			_errHandler.sync(this);
			switch ( getInterpreter().adaptivePredict(_input,10,_ctx) ) {
			case 1:
				enterOuterAlt(_localctx, 1);
				{
				setState(117);
				paragraph();
				}
				break;
			case 2:
				enterOuterAlt(_localctx, 2);
				{
				setState(118);
				signature();
				}
				break;
			case 3:
				enterOuterAlt(_localctx, 3);
				{
				setState(119);
				pageBreak();
				}
				break;
			case 4:
				enterOuterAlt(_localctx, 4);
				{
				setState(120);
				sectionHeader();
				}
				break;
			case 5:
				enterOuterAlt(_localctx, 5);
				{
				setState(121);
				infoLine();
				}
				break;
			case 6:
				enterOuterAlt(_localctx, 6);
				{
				setState(122);
				listHeader();
				}
				break;
			case 7:
				enterOuterAlt(_localctx, 7);
				{
				setState(123);
				listItem();
				}
				break;
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class ParagraphContext extends ParserRuleContext {
		public List<TerminalNode> TEXT() { return getTokens(ProposalLanguageParser.TEXT); }
		public TerminalNode TEXT(int i) {
			return getToken(ProposalLanguageParser.TEXT, i);
		}
		public List<TerminalNode> PLACEHOLDER() { return getTokens(ProposalLanguageParser.PLACEHOLDER); }
		public TerminalNode PLACEHOLDER(int i) {
			return getToken(ProposalLanguageParser.PLACEHOLDER, i);
		}
		public List<TerminalNode> WS() { return getTokens(ProposalLanguageParser.WS); }
		public TerminalNode WS(int i) {
			return getToken(ProposalLanguageParser.WS, i);
		}
		public List<TerminalNode> NEWLINE() { return getTokens(ProposalLanguageParser.NEWLINE); }
		public TerminalNode NEWLINE(int i) {
			return getToken(ProposalLanguageParser.NEWLINE, i);
		}
		public ParagraphContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_paragraph; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof ProposalLanguageListener ) ((ProposalLanguageListener)listener).enterParagraph(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof ProposalLanguageListener ) ((ProposalLanguageListener)listener).exitParagraph(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof ProposalLanguageVisitor ) return ((ProposalLanguageVisitor<? extends T>)visitor).visitParagraph(this);
			else return visitor.visitChildren(this);
		}
	}

	public final ParagraphContext paragraph() throws RecognitionException {
		ParagraphContext _localctx = new ParagraphContext(_ctx, getState());
		enterRule(_localctx, 20, RULE_paragraph);
		int _la;
		try {
			int _alt;
			enterOuterAlt(_localctx, 1);
			{
			setState(127); 
			_errHandler.sync(this);
			_alt = 1;
			do {
				switch (_alt) {
				case 1:
					{
					{
					setState(126);
					_la = _input.LA(1);
					if ( !((((_la) & ~0x3f) == 0 && ((1L << _la) & 4026531840L) != 0)) ) {
					_errHandler.recoverInline(this);
					}
					else {
						if ( _input.LA(1)==Token.EOF ) matchedEOF = true;
						_errHandler.reportMatch(this);
						consume();
					}
					}
					}
					break;
				default:
					throw new NoViableAltException(this);
				}
				setState(129); 
				_errHandler.sync(this);
				_alt = getInterpreter().adaptivePredict(_input,11,_ctx);
			} while ( _alt!=2 && _alt!=org.antlr.v4.runtime.atn.ATN.INVALID_ALT_NUMBER );
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class SignatureContext extends ParserRuleContext {
		public TerminalNode PLACEHOLDER() { return getToken(ProposalLanguageParser.PLACEHOLDER, 0); }
		public List<TerminalNode> NEWLINE() { return getTokens(ProposalLanguageParser.NEWLINE); }
		public TerminalNode NEWLINE(int i) {
			return getToken(ProposalLanguageParser.NEWLINE, i);
		}
		public RoleContext role() {
			return getRuleContext(RoleContext.class,0);
		}
		public SignatureContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_signature; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof ProposalLanguageListener ) ((ProposalLanguageListener)listener).enterSignature(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof ProposalLanguageListener ) ((ProposalLanguageListener)listener).exitSignature(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof ProposalLanguageVisitor ) return ((ProposalLanguageVisitor<? extends T>)visitor).visitSignature(this);
			else return visitor.visitChildren(this);
		}
	}

	public final SignatureContext signature() throws RecognitionException {
		SignatureContext _localctx = new SignatureContext(_ctx, getState());
		enterRule(_localctx, 22, RULE_signature);
		try {
			int _alt;
			enterOuterAlt(_localctx, 1);
			{
			setState(131);
			match(PLACEHOLDER);
			setState(132);
			match(NEWLINE);
			setState(133);
			role();
			setState(135); 
			_errHandler.sync(this);
			_alt = 1;
			do {
				switch (_alt) {
				case 1:
					{
					{
					setState(134);
					match(NEWLINE);
					}
					}
					break;
				default:
					throw new NoViableAltException(this);
				}
				setState(137); 
				_errHandler.sync(this);
				_alt = getInterpreter().adaptivePredict(_input,12,_ctx);
			} while ( _alt!=2 && _alt!=org.antlr.v4.runtime.atn.ATN.INVALID_ALT_NUMBER );
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class RoleContext extends ParserRuleContext {
		public RoleContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_role; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof ProposalLanguageListener ) ((ProposalLanguageListener)listener).enterRole(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof ProposalLanguageListener ) ((ProposalLanguageListener)listener).exitRole(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof ProposalLanguageVisitor ) return ((ProposalLanguageVisitor<? extends T>)visitor).visitRole(this);
			else return visitor.visitChildren(this);
		}
	}

	public final RoleContext role() throws RecognitionException {
		RoleContext _localctx = new RoleContext(_ctx, getState());
		enterRule(_localctx, 24, RULE_role);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(139);
			_la = _input.LA(1);
			if ( !(_la==T__3 || _la==T__4) ) {
			_errHandler.recoverInline(this);
			}
			else {
				if ( _input.LA(1)==Token.EOF ) matchedEOF = true;
				_errHandler.reportMatch(this);
				consume();
			}
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class PageBreakContext extends ParserRuleContext {
		public List<TerminalNode> NEWLINE() { return getTokens(ProposalLanguageParser.NEWLINE); }
		public TerminalNode NEWLINE(int i) {
			return getToken(ProposalLanguageParser.NEWLINE, i);
		}
		public PageBreakContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_pageBreak; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof ProposalLanguageListener ) ((ProposalLanguageListener)listener).enterPageBreak(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof ProposalLanguageListener ) ((ProposalLanguageListener)listener).exitPageBreak(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof ProposalLanguageVisitor ) return ((ProposalLanguageVisitor<? extends T>)visitor).visitPageBreak(this);
			else return visitor.visitChildren(this);
		}
	}

	public final PageBreakContext pageBreak() throws RecognitionException {
		PageBreakContext _localctx = new PageBreakContext(_ctx, getState());
		enterRule(_localctx, 26, RULE_pageBreak);
		try {
			int _alt;
			enterOuterAlt(_localctx, 1);
			{
			setState(141);
			match(T__5);
			setState(143); 
			_errHandler.sync(this);
			_alt = 1;
			do {
				switch (_alt) {
				case 1:
					{
					{
					setState(142);
					match(NEWLINE);
					}
					}
					break;
				default:
					throw new NoViableAltException(this);
				}
				setState(145); 
				_errHandler.sync(this);
				_alt = getInterpreter().adaptivePredict(_input,13,_ctx);
			} while ( _alt!=2 && _alt!=org.antlr.v4.runtime.atn.ATN.INVALID_ALT_NUMBER );
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class SectionHeaderContext extends ParserRuleContext {
		public TerminalNode PLACEHOLDER() { return getToken(ProposalLanguageParser.PLACEHOLDER, 0); }
		public List<TerminalNode> WS() { return getTokens(ProposalLanguageParser.WS); }
		public TerminalNode WS(int i) {
			return getToken(ProposalLanguageParser.WS, i);
		}
		public List<TerminalNode> NEWLINE() { return getTokens(ProposalLanguageParser.NEWLINE); }
		public TerminalNode NEWLINE(int i) {
			return getToken(ProposalLanguageParser.NEWLINE, i);
		}
		public SectionHeaderContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_sectionHeader; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof ProposalLanguageListener ) ((ProposalLanguageListener)listener).enterSectionHeader(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof ProposalLanguageListener ) ((ProposalLanguageListener)listener).exitSectionHeader(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof ProposalLanguageVisitor ) return ((ProposalLanguageVisitor<? extends T>)visitor).visitSectionHeader(this);
			else return visitor.visitChildren(this);
		}
	}

	public final SectionHeaderContext sectionHeader() throws RecognitionException {
		SectionHeaderContext _localctx = new SectionHeaderContext(_ctx, getState());
		enterRule(_localctx, 28, RULE_sectionHeader);
		int _la;
		try {
			int _alt;
			enterOuterAlt(_localctx, 1);
			{
			setState(147);
			_la = _input.LA(1);
			if ( !(_la==T__6 || _la==T__7) ) {
			_errHandler.recoverInline(this);
			}
			else {
				if ( _input.LA(1)==Token.EOF ) matchedEOF = true;
				_errHandler.reportMatch(this);
				consume();
			}
			setState(151);
			_errHandler.sync(this);
			_la = _input.LA(1);
			while (_la==WS) {
				{
				{
				setState(148);
				match(WS);
				}
				}
				setState(153);
				_errHandler.sync(this);
				_la = _input.LA(1);
			}
			setState(154);
			match(PLACEHOLDER);
			setState(156); 
			_errHandler.sync(this);
			_alt = 1;
			do {
				switch (_alt) {
				case 1:
					{
					{
					setState(155);
					match(NEWLINE);
					}
					}
					break;
				default:
					throw new NoViableAltException(this);
				}
				setState(158); 
				_errHandler.sync(this);
				_alt = getInterpreter().adaptivePredict(_input,15,_ctx);
			} while ( _alt!=2 && _alt!=org.antlr.v4.runtime.atn.ATN.INVALID_ALT_NUMBER );
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class InfoLineContext extends ParserRuleContext {
		public LocationContext location() {
			return getRuleContext(LocationContext.class,0);
		}
		public DateContext date() {
			return getRuleContext(DateContext.class,0);
		}
		public TimeContext time() {
			return getRuleContext(TimeContext.class,0);
		}
		public DurationContext duration() {
			return getRuleContext(DurationContext.class,0);
		}
		public List<TerminalNode> NEWLINE() { return getTokens(ProposalLanguageParser.NEWLINE); }
		public TerminalNode NEWLINE(int i) {
			return getToken(ProposalLanguageParser.NEWLINE, i);
		}
		public InfoLineContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_infoLine; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof ProposalLanguageListener ) ((ProposalLanguageListener)listener).enterInfoLine(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof ProposalLanguageListener ) ((ProposalLanguageListener)listener).exitInfoLine(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof ProposalLanguageVisitor ) return ((ProposalLanguageVisitor<? extends T>)visitor).visitInfoLine(this);
			else return visitor.visitChildren(this);
		}
	}

	public final InfoLineContext infoLine() throws RecognitionException {
		InfoLineContext _localctx = new InfoLineContext(_ctx, getState());
		enterRule(_localctx, 30, RULE_infoLine);
		try {
			int _alt;
			enterOuterAlt(_localctx, 1);
			{
			setState(164);
			_errHandler.sync(this);
			switch (_input.LA(1)) {
			case T__8:
			case T__9:
				{
				setState(160);
				location();
				}
				break;
			case T__10:
			case T__11:
				{
				setState(161);
				date();
				}
				break;
			case T__12:
			case T__13:
				{
				setState(162);
				time();
				}
				break;
			case T__14:
			case T__15:
				{
				setState(163);
				duration();
				}
				break;
			default:
				throw new NoViableAltException(this);
			}
			setState(167); 
			_errHandler.sync(this);
			_alt = 1;
			do {
				switch (_alt) {
				case 1:
					{
					{
					setState(166);
					match(NEWLINE);
					}
					}
					break;
				default:
					throw new NoViableAltException(this);
				}
				setState(169); 
				_errHandler.sync(this);
				_alt = getInterpreter().adaptivePredict(_input,17,_ctx);
			} while ( _alt!=2 && _alt!=org.antlr.v4.runtime.atn.ATN.INVALID_ALT_NUMBER );
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class LocationContext extends ParserRuleContext {
		public TerminalNode PLACEHOLDER() { return getToken(ProposalLanguageParser.PLACEHOLDER, 0); }
		public List<TerminalNode> WS() { return getTokens(ProposalLanguageParser.WS); }
		public TerminalNode WS(int i) {
			return getToken(ProposalLanguageParser.WS, i);
		}
		public LocationContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_location; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof ProposalLanguageListener ) ((ProposalLanguageListener)listener).enterLocation(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof ProposalLanguageListener ) ((ProposalLanguageListener)listener).exitLocation(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof ProposalLanguageVisitor ) return ((ProposalLanguageVisitor<? extends T>)visitor).visitLocation(this);
			else return visitor.visitChildren(this);
		}
	}

	public final LocationContext location() throws RecognitionException {
		LocationContext _localctx = new LocationContext(_ctx, getState());
		enterRule(_localctx, 32, RULE_location);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(171);
			_la = _input.LA(1);
			if ( !(_la==T__8 || _la==T__9) ) {
			_errHandler.recoverInline(this);
			}
			else {
				if ( _input.LA(1)==Token.EOF ) matchedEOF = true;
				_errHandler.reportMatch(this);
				consume();
			}
			setState(175);
			_errHandler.sync(this);
			_la = _input.LA(1);
			while (_la==WS) {
				{
				{
				setState(172);
				match(WS);
				}
				}
				setState(177);
				_errHandler.sync(this);
				_la = _input.LA(1);
			}
			setState(178);
			match(PLACEHOLDER);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class DateContext extends ParserRuleContext {
		public TerminalNode PLACEHOLDER() { return getToken(ProposalLanguageParser.PLACEHOLDER, 0); }
		public List<TerminalNode> WS() { return getTokens(ProposalLanguageParser.WS); }
		public TerminalNode WS(int i) {
			return getToken(ProposalLanguageParser.WS, i);
		}
		public DateContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_date; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof ProposalLanguageListener ) ((ProposalLanguageListener)listener).enterDate(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof ProposalLanguageListener ) ((ProposalLanguageListener)listener).exitDate(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof ProposalLanguageVisitor ) return ((ProposalLanguageVisitor<? extends T>)visitor).visitDate(this);
			else return visitor.visitChildren(this);
		}
	}

	public final DateContext date() throws RecognitionException {
		DateContext _localctx = new DateContext(_ctx, getState());
		enterRule(_localctx, 34, RULE_date);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(180);
			_la = _input.LA(1);
			if ( !(_la==T__10 || _la==T__11) ) {
			_errHandler.recoverInline(this);
			}
			else {
				if ( _input.LA(1)==Token.EOF ) matchedEOF = true;
				_errHandler.reportMatch(this);
				consume();
			}
			setState(184);
			_errHandler.sync(this);
			_la = _input.LA(1);
			while (_la==WS) {
				{
				{
				setState(181);
				match(WS);
				}
				}
				setState(186);
				_errHandler.sync(this);
				_la = _input.LA(1);
			}
			setState(187);
			match(PLACEHOLDER);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class TimeContext extends ParserRuleContext {
		public TerminalNode PLACEHOLDER() { return getToken(ProposalLanguageParser.PLACEHOLDER, 0); }
		public List<TerminalNode> WS() { return getTokens(ProposalLanguageParser.WS); }
		public TerminalNode WS(int i) {
			return getToken(ProposalLanguageParser.WS, i);
		}
		public TimeContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_time; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof ProposalLanguageListener ) ((ProposalLanguageListener)listener).enterTime(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof ProposalLanguageListener ) ((ProposalLanguageListener)listener).exitTime(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof ProposalLanguageVisitor ) return ((ProposalLanguageVisitor<? extends T>)visitor).visitTime(this);
			else return visitor.visitChildren(this);
		}
	}

	public final TimeContext time() throws RecognitionException {
		TimeContext _localctx = new TimeContext(_ctx, getState());
		enterRule(_localctx, 36, RULE_time);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(189);
			_la = _input.LA(1);
			if ( !(_la==T__12 || _la==T__13) ) {
			_errHandler.recoverInline(this);
			}
			else {
				if ( _input.LA(1)==Token.EOF ) matchedEOF = true;
				_errHandler.reportMatch(this);
				consume();
			}
			setState(193);
			_errHandler.sync(this);
			_la = _input.LA(1);
			while (_la==WS) {
				{
				{
				setState(190);
				match(WS);
				}
				}
				setState(195);
				_errHandler.sync(this);
				_la = _input.LA(1);
			}
			setState(196);
			match(PLACEHOLDER);
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class DurationContext extends ParserRuleContext {
		public TerminalNode PLACEHOLDER() { return getToken(ProposalLanguageParser.PLACEHOLDER, 0); }
		public List<TerminalNode> WS() { return getTokens(ProposalLanguageParser.WS); }
		public TerminalNode WS(int i) {
			return getToken(ProposalLanguageParser.WS, i);
		}
		public DurationContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_duration; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof ProposalLanguageListener ) ((ProposalLanguageListener)listener).enterDuration(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof ProposalLanguageListener ) ((ProposalLanguageListener)listener).exitDuration(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof ProposalLanguageVisitor ) return ((ProposalLanguageVisitor<? extends T>)visitor).visitDuration(this);
			else return visitor.visitChildren(this);
		}
	}

	public final DurationContext duration() throws RecognitionException {
		DurationContext _localctx = new DurationContext(_ctx, getState());
		enterRule(_localctx, 38, RULE_duration);
		int _la;
		try {
			enterOuterAlt(_localctx, 1);
			{
			setState(198);
			_la = _input.LA(1);
			if ( !(_la==T__14 || _la==T__15) ) {
			_errHandler.recoverInline(this);
			}
			else {
				if ( _input.LA(1)==Token.EOF ) matchedEOF = true;
				_errHandler.reportMatch(this);
				consume();
			}
			setState(202);
			_errHandler.sync(this);
			_la = _input.LA(1);
			while (_la==WS) {
				{
				{
				setState(199);
				match(WS);
				}
				}
				setState(204);
				_errHandler.sync(this);
				_la = _input.LA(1);
			}
			setState(205);
			match(PLACEHOLDER);
			setState(209);
			_errHandler.sync(this);
			_la = _input.LA(1);
			while (_la==WS) {
				{
				{
				setState(206);
				match(WS);
				}
				}
				setState(211);
				_errHandler.sync(this);
				_la = _input.LA(1);
			}
			setState(213);
			_errHandler.sync(this);
			_la = _input.LA(1);
			if (_la==T__16 || _la==T__17) {
				{
				setState(212);
				_la = _input.LA(1);
				if ( !(_la==T__16 || _la==T__17) ) {
				_errHandler.recoverInline(this);
				}
				else {
					if ( _input.LA(1)==Token.EOF ) matchedEOF = true;
					_errHandler.reportMatch(this);
					consume();
				}
				}
			}

			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class ListHeaderContext extends ParserRuleContext {
		public List<TerminalNode> NEWLINE() { return getTokens(ProposalLanguageParser.NEWLINE); }
		public TerminalNode NEWLINE(int i) {
			return getToken(ProposalLanguageParser.NEWLINE, i);
		}
		public ListHeaderContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_listHeader; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof ProposalLanguageListener ) ((ProposalLanguageListener)listener).enterListHeader(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof ProposalLanguageListener ) ((ProposalLanguageListener)listener).exitListHeader(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof ProposalLanguageVisitor ) return ((ProposalLanguageVisitor<? extends T>)visitor).visitListHeader(this);
			else return visitor.visitChildren(this);
		}
	}

	public final ListHeaderContext listHeader() throws RecognitionException {
		ListHeaderContext _localctx = new ListHeaderContext(_ctx, getState());
		enterRule(_localctx, 40, RULE_listHeader);
		int _la;
		try {
			int _alt;
			enterOuterAlt(_localctx, 1);
			{
			setState(215);
			_la = _input.LA(1);
			if ( !((((_la) & ~0x3f) == 0 && ((1L << _la) & 7864320L) != 0)) ) {
			_errHandler.recoverInline(this);
			}
			else {
				if ( _input.LA(1)==Token.EOF ) matchedEOF = true;
				_errHandler.reportMatch(this);
				consume();
			}
			setState(217); 
			_errHandler.sync(this);
			_alt = 1;
			do {
				switch (_alt) {
				case 1:
					{
					{
					setState(216);
					match(NEWLINE);
					}
					}
					break;
				default:
					throw new NoViableAltException(this);
				}
				setState(219); 
				_errHandler.sync(this);
				_alt = getInterpreter().adaptivePredict(_input,24,_ctx);
			} while ( _alt!=2 && _alt!=org.antlr.v4.runtime.atn.ATN.INVALID_ALT_NUMBER );
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	@SuppressWarnings("CheckReturnValue")
	public static class ListItemContext extends ParserRuleContext {
		public List<TerminalNode> PLACEHOLDER() { return getTokens(ProposalLanguageParser.PLACEHOLDER); }
		public TerminalNode PLACEHOLDER(int i) {
			return getToken(ProposalLanguageParser.PLACEHOLDER, i);
		}
		public List<TerminalNode> WS() { return getTokens(ProposalLanguageParser.WS); }
		public TerminalNode WS(int i) {
			return getToken(ProposalLanguageParser.WS, i);
		}
		public List<TerminalNode> NEWLINE() { return getTokens(ProposalLanguageParser.NEWLINE); }
		public TerminalNode NEWLINE(int i) {
			return getToken(ProposalLanguageParser.NEWLINE, i);
		}
		public ListItemContext(ParserRuleContext parent, int invokingState) {
			super(parent, invokingState);
		}
		@Override public int getRuleIndex() { return RULE_listItem; }
		@Override
		public void enterRule(ParseTreeListener listener) {
			if ( listener instanceof ProposalLanguageListener ) ((ProposalLanguageListener)listener).enterListItem(this);
		}
		@Override
		public void exitRule(ParseTreeListener listener) {
			if ( listener instanceof ProposalLanguageListener ) ((ProposalLanguageListener)listener).exitListItem(this);
		}
		@Override
		public <T> T accept(ParseTreeVisitor<? extends T> visitor) {
			if ( visitor instanceof ProposalLanguageVisitor ) return ((ProposalLanguageVisitor<? extends T>)visitor).visitListItem(this);
			else return visitor.visitChildren(this);
		}
	}

	public final ListItemContext listItem() throws RecognitionException {
		ListItemContext _localctx = new ListItemContext(_ctx, getState());
		enterRule(_localctx, 42, RULE_listItem);
		int _la;
		try {
			int _alt;
			enterOuterAlt(_localctx, 1);
			{
			setState(221);
			match(PLACEHOLDER);
			setState(225);
			_errHandler.sync(this);
			_la = _input.LA(1);
			while (_la==WS) {
				{
				{
				setState(222);
				match(WS);
				}
				}
				setState(227);
				_errHandler.sync(this);
				_la = _input.LA(1);
			}
			setState(228);
			_la = _input.LA(1);
			if ( !(_la==T__22 || _la==T__23) ) {
			_errHandler.recoverInline(this);
			}
			else {
				if ( _input.LA(1)==Token.EOF ) matchedEOF = true;
				_errHandler.reportMatch(this);
				consume();
			}
			setState(232);
			_errHandler.sync(this);
			_la = _input.LA(1);
			while (_la==WS) {
				{
				{
				setState(229);
				match(WS);
				}
				}
				setState(234);
				_errHandler.sync(this);
				_la = _input.LA(1);
			}
			setState(235);
			match(PLACEHOLDER);
			setState(239);
			_errHandler.sync(this);
			_la = _input.LA(1);
			while (_la==WS) {
				{
				{
				setState(236);
				match(WS);
				}
				}
				setState(241);
				_errHandler.sync(this);
				_la = _input.LA(1);
			}
			setState(243);
			_errHandler.sync(this);
			_la = _input.LA(1);
			if (_la==T__24 || _la==T__25) {
				{
				setState(242);
				_la = _input.LA(1);
				if ( !(_la==T__24 || _la==T__25) ) {
				_errHandler.recoverInline(this);
				}
				else {
					if ( _input.LA(1)==Token.EOF ) matchedEOF = true;
					_errHandler.reportMatch(this);
					consume();
				}
				}
			}

			setState(246); 
			_errHandler.sync(this);
			_alt = 1;
			do {
				switch (_alt) {
				case 1:
					{
					{
					setState(245);
					match(NEWLINE);
					}
					}
					break;
				default:
					throw new NoViableAltException(this);
				}
				setState(248); 
				_errHandler.sync(this);
				_alt = getInterpreter().adaptivePredict(_input,29,_ctx);
			} while ( _alt!=2 && _alt!=org.antlr.v4.runtime.atn.ATN.INVALID_ALT_NUMBER );
			}
		}
		catch (RecognitionException re) {
			_localctx.exception = re;
			_errHandler.reportError(this, re);
			_errHandler.recover(this, re);
		}
		finally {
			exitRule();
		}
		return _localctx;
	}

	public static final String _serializedATN =
		"\u0004\u0001\u001f\u00fb\u0002\u0000\u0007\u0000\u0002\u0001\u0007\u0001"+
		"\u0002\u0002\u0007\u0002\u0002\u0003\u0007\u0003\u0002\u0004\u0007\u0004"+
		"\u0002\u0005\u0007\u0005\u0002\u0006\u0007\u0006\u0002\u0007\u0007\u0007"+
		"\u0002\b\u0007\b\u0002\t\u0007\t\u0002\n\u0007\n\u0002\u000b\u0007\u000b"+
		"\u0002\f\u0007\f\u0002\r\u0007\r\u0002\u000e\u0007\u000e\u0002\u000f\u0007"+
		"\u000f\u0002\u0010\u0007\u0010\u0002\u0011\u0007\u0011\u0002\u0012\u0007"+
		"\u0012\u0002\u0013\u0007\u0013\u0002\u0014\u0007\u0014\u0002\u0015\u0007"+
		"\u0015\u0001\u0000\u0001\u0000\u0001\u0000\u0001\u0000\u0005\u00001\b"+
		"\u0000\n\u0000\f\u00004\t\u0000\u0001\u0000\u0001\u0000\u0001\u0001\u0001"+
		"\u0001\u0001\u0001\u0001\u0001\u0001\u0001\u0001\u0002\u0001\u0002\u0004"+
		"\u0002?\b\u0002\u000b\u0002\f\u0002@\u0001\u0003\u0001\u0003\u0003\u0003"+
		"E\b\u0003\u0001\u0004\u0001\u0004\u0001\u0004\u0001\u0004\u0001\u0005"+
		"\u0001\u0005\u0003\u0005M\b\u0005\u0001\u0005\u0001\u0005\u0001\u0005"+
		"\u0001\u0006\u0001\u0006\u0001\u0006\u0001\u0007\u0001\u0007\u0005\u0007"+
		"W\b\u0007\n\u0007\f\u0007Z\t\u0007\u0001\u0007\u0001\u0007\u0005\u0007"+
		"^\b\u0007\n\u0007\f\u0007a\t\u0007\u0001\u0007\u0001\u0007\u0005\u0007"+
		"e\b\u0007\n\u0007\f\u0007h\t\u0007\u0001\u0007\u0001\u0007\u0004\u0007"+
		"l\b\u0007\u000b\u0007\f\u0007m\u0001\b\u0001\b\u0004\br\b\b\u000b\b\f"+
		"\bs\u0001\t\u0001\t\u0001\t\u0001\t\u0001\t\u0001\t\u0001\t\u0003\t}\b"+
		"\t\u0001\n\u0004\n\u0080\b\n\u000b\n\f\n\u0081\u0001\u000b\u0001\u000b"+
		"\u0001\u000b\u0001\u000b\u0004\u000b\u0088\b\u000b\u000b\u000b\f\u000b"+
		"\u0089\u0001\f\u0001\f\u0001\r\u0001\r\u0004\r\u0090\b\r\u000b\r\f\r\u0091"+
		"\u0001\u000e\u0001\u000e\u0005\u000e\u0096\b\u000e\n\u000e\f\u000e\u0099"+
		"\t\u000e\u0001\u000e\u0001\u000e\u0004\u000e\u009d\b\u000e\u000b\u000e"+
		"\f\u000e\u009e\u0001\u000f\u0001\u000f\u0001\u000f\u0001\u000f\u0003\u000f"+
		"\u00a5\b\u000f\u0001\u000f\u0004\u000f\u00a8\b\u000f\u000b\u000f\f\u000f"+
		"\u00a9\u0001\u0010\u0001\u0010\u0005\u0010\u00ae\b\u0010\n\u0010\f\u0010"+
		"\u00b1\t\u0010\u0001\u0010\u0001\u0010\u0001\u0011\u0001\u0011\u0005\u0011"+
		"\u00b7\b\u0011\n\u0011\f\u0011\u00ba\t\u0011\u0001\u0011\u0001\u0011\u0001"+
		"\u0012\u0001\u0012\u0005\u0012\u00c0\b\u0012\n\u0012\f\u0012\u00c3\t\u0012"+
		"\u0001\u0012\u0001\u0012\u0001\u0013\u0001\u0013\u0005\u0013\u00c9\b\u0013"+
		"\n\u0013\f\u0013\u00cc\t\u0013\u0001\u0013\u0001\u0013\u0005\u0013\u00d0"+
		"\b\u0013\n\u0013\f\u0013\u00d3\t\u0013\u0001\u0013\u0003\u0013\u00d6\b"+
		"\u0013\u0001\u0014\u0001\u0014\u0004\u0014\u00da\b\u0014\u000b\u0014\f"+
		"\u0014\u00db\u0001\u0015\u0001\u0015\u0005\u0015\u00e0\b\u0015\n\u0015"+
		"\f\u0015\u00e3\t\u0015\u0001\u0015\u0001\u0015\u0005\u0015\u00e7\b\u0015"+
		"\n\u0015\f\u0015\u00ea\t\u0015\u0001\u0015\u0001\u0015\u0005\u0015\u00ee"+
		"\b\u0015\n\u0015\f\u0015\u00f1\t\u0015\u0001\u0015\u0003\u0015\u00f4\b"+
		"\u0015\u0001\u0015\u0004\u0015\u00f7\b\u0015\u000b\u0015\f\u0015\u00f8"+
		"\u0001\u0015\u0000\u0000\u0016\u0000\u0002\u0004\u0006\b\n\f\u000e\u0010"+
		"\u0012\u0014\u0016\u0018\u001a\u001c\u001e \"$&(*\u0000\f\u0001\u0000"+
		"\u0001\u0002\u0001\u0000\u001c\u001f\u0001\u0000\u0004\u0005\u0001\u0000"+
		"\u0007\b\u0001\u0000\t\n\u0001\u0000\u000b\f\u0001\u0000\r\u000e\u0001"+
		"\u0000\u000f\u0010\u0001\u0000\u0011\u0012\u0001\u0000\u0013\u0016\u0001"+
		"\u0000\u0017\u0018\u0001\u0000\u0019\u001a\u010b\u00002\u0001\u0000\u0000"+
		"\u0000\u00027\u0001\u0000\u0000\u0000\u0004<\u0001\u0000\u0000\u0000\u0006"+
		"D\u0001\u0000\u0000\u0000\bF\u0001\u0000\u0000\u0000\nJ\u0001\u0000\u0000"+
		"\u0000\fQ\u0001\u0000\u0000\u0000\u000eT\u0001\u0000\u0000\u0000\u0010"+
		"o\u0001\u0000\u0000\u0000\u0012|\u0001\u0000\u0000\u0000\u0014\u007f\u0001"+
		"\u0000\u0000\u0000\u0016\u0083\u0001\u0000\u0000\u0000\u0018\u008b\u0001"+
		"\u0000\u0000\u0000\u001a\u008d\u0001\u0000\u0000\u0000\u001c\u0093\u0001"+
		"\u0000\u0000\u0000\u001e\u00a4\u0001\u0000\u0000\u0000 \u00ab\u0001\u0000"+
		"\u0000\u0000\"\u00b4\u0001\u0000\u0000\u0000$\u00bd\u0001\u0000\u0000"+
		"\u0000&\u00c6\u0001\u0000\u0000\u0000(\u00d7\u0001\u0000\u0000\u0000*"+
		"\u00dd\u0001\u0000\u0000\u0000,1\u0003\u0002\u0001\u0000-1\u0003\u0012"+
		"\t\u0000.1\u0005\u001d\u0000\u0000/1\u0005\u001e\u0000\u00000,\u0001\u0000"+
		"\u0000\u00000-\u0001\u0000\u0000\u00000.\u0001\u0000\u0000\u00000/\u0001"+
		"\u0000\u0000\u000014\u0001\u0000\u0000\u000020\u0001\u0000\u0000\u0000"+
		"23\u0001\u0000\u0000\u000035\u0001\u0000\u0000\u000042\u0001\u0000\u0000"+
		"\u000056\u0005\u0000\u0000\u00016\u0001\u0001\u0000\u0000\u000078\u0003"+
		"\u0004\u0002\u000089\u0003\u0006\u0003\u00009:\u0003\u000e\u0007\u0000"+
		":;\u0003\u0010\b\u0000;\u0003\u0001\u0000\u0000\u0000<>\u0005\u001d\u0000"+
		"\u0000=?\u0005\u001e\u0000\u0000>=\u0001\u0000\u0000\u0000?@\u0001\u0000"+
		"\u0000\u0000@>\u0001\u0000\u0000\u0000@A\u0001\u0000\u0000\u0000A\u0005"+
		"\u0001\u0000\u0000\u0000BE\u0003\b\u0004\u0000CE\u0003\n\u0005\u0000D"+
		"B\u0001\u0000\u0000\u0000DC\u0001\u0000\u0000\u0000E\u0007\u0001\u0000"+
		"\u0000\u0000FG\u0003\f\u0006\u0000GH\u0003\f\u0006\u0000HI\u0003\f\u0006"+
		"\u0000I\t\u0001\u0000\u0000\u0000JL\u0003\f\u0006\u0000KM\u0003\f\u0006"+
		"\u0000LK\u0001\u0000\u0000\u0000LM\u0001\u0000\u0000\u0000MN\u0001\u0000"+
		"\u0000\u0000NO\u0003\f\u0006\u0000OP\u0003\f\u0006\u0000P\u000b\u0001"+
		"\u0000\u0000\u0000QR\u0005\u001c\u0000\u0000RS\u0005\u001e\u0000\u0000"+
		"S\r\u0001\u0000\u0000\u0000TX\u0007\u0000\u0000\u0000UW\u0005\u001f\u0000"+
		"\u0000VU\u0001\u0000\u0000\u0000WZ\u0001\u0000\u0000\u0000XV\u0001\u0000"+
		"\u0000\u0000XY\u0001\u0000\u0000\u0000Y[\u0001\u0000\u0000\u0000ZX\u0001"+
		"\u0000\u0000\u0000[_\u0005\u001c\u0000\u0000\\^\u0005\u001f\u0000\u0000"+
		"]\\\u0001\u0000\u0000\u0000^a\u0001\u0000\u0000\u0000_]\u0001\u0000\u0000"+
		"\u0000_`\u0001\u0000\u0000\u0000`b\u0001\u0000\u0000\u0000a_\u0001\u0000"+
		"\u0000\u0000bf\u0005\u0003\u0000\u0000ce\u0005\u001f\u0000\u0000dc\u0001"+
		"\u0000\u0000\u0000eh\u0001\u0000\u0000\u0000fd\u0001\u0000\u0000\u0000"+
		"fg\u0001\u0000\u0000\u0000gi\u0001\u0000\u0000\u0000hf\u0001\u0000\u0000"+
		"\u0000ik\u0005\u001c\u0000\u0000jl\u0005\u001e\u0000\u0000kj\u0001\u0000"+
		"\u0000\u0000lm\u0001\u0000\u0000\u0000mk\u0001\u0000\u0000\u0000mn\u0001"+
		"\u0000\u0000\u0000n\u000f\u0001\u0000\u0000\u0000oq\u0005\u001b\u0000"+
		"\u0000pr\u0005\u001e\u0000\u0000qp\u0001\u0000\u0000\u0000rs\u0001\u0000"+
		"\u0000\u0000sq\u0001\u0000\u0000\u0000st\u0001\u0000\u0000\u0000t\u0011"+
		"\u0001\u0000\u0000\u0000u}\u0003\u0014\n\u0000v}\u0003\u0016\u000b\u0000"+
		"w}\u0003\u001a\r\u0000x}\u0003\u001c\u000e\u0000y}\u0003\u001e\u000f\u0000"+
		"z}\u0003(\u0014\u0000{}\u0003*\u0015\u0000|u\u0001\u0000\u0000\u0000|"+
		"v\u0001\u0000\u0000\u0000|w\u0001\u0000\u0000\u0000|x\u0001\u0000\u0000"+
		"\u0000|y\u0001\u0000\u0000\u0000|z\u0001\u0000\u0000\u0000|{\u0001\u0000"+
		"\u0000\u0000}\u0013\u0001\u0000\u0000\u0000~\u0080\u0007\u0001\u0000\u0000"+
		"\u007f~\u0001\u0000\u0000\u0000\u0080\u0081\u0001\u0000\u0000\u0000\u0081"+
		"\u007f\u0001\u0000\u0000\u0000\u0081\u0082\u0001\u0000\u0000\u0000\u0082"+
		"\u0015\u0001\u0000\u0000\u0000\u0083\u0084\u0005\u001c\u0000\u0000\u0084"+
		"\u0085\u0005\u001e\u0000\u0000\u0085\u0087\u0003\u0018\f\u0000\u0086\u0088"+
		"\u0005\u001e\u0000\u0000\u0087\u0086\u0001\u0000\u0000\u0000\u0088\u0089"+
		"\u0001\u0000\u0000\u0000\u0089\u0087\u0001\u0000\u0000\u0000\u0089\u008a"+
		"\u0001\u0000\u0000\u0000\u008a\u0017\u0001\u0000\u0000\u0000\u008b\u008c"+
		"\u0007\u0002\u0000\u0000\u008c\u0019\u0001\u0000\u0000\u0000\u008d\u008f"+
		"\u0005\u0006\u0000\u0000\u008e\u0090\u0005\u001e\u0000\u0000\u008f\u008e"+
		"\u0001\u0000\u0000\u0000\u0090\u0091\u0001\u0000\u0000\u0000\u0091\u008f"+
		"\u0001\u0000\u0000\u0000\u0091\u0092\u0001\u0000\u0000\u0000\u0092\u001b"+
		"\u0001\u0000\u0000\u0000\u0093\u0097\u0007\u0003\u0000\u0000\u0094\u0096"+
		"\u0005\u001f\u0000\u0000\u0095\u0094\u0001\u0000\u0000\u0000\u0096\u0099"+
		"\u0001\u0000\u0000\u0000\u0097\u0095\u0001\u0000\u0000\u0000\u0097\u0098"+
		"\u0001\u0000\u0000\u0000\u0098\u009a\u0001\u0000\u0000\u0000\u0099\u0097"+
		"\u0001\u0000\u0000\u0000\u009a\u009c\u0005\u001c\u0000\u0000\u009b\u009d"+
		"\u0005\u001e\u0000\u0000\u009c\u009b\u0001\u0000\u0000\u0000\u009d\u009e"+
		"\u0001\u0000\u0000\u0000\u009e\u009c\u0001\u0000\u0000\u0000\u009e\u009f"+
		"\u0001\u0000\u0000\u0000\u009f\u001d\u0001\u0000\u0000\u0000\u00a0\u00a5"+
		"\u0003 \u0010\u0000\u00a1\u00a5\u0003\"\u0011\u0000\u00a2\u00a5\u0003"+
		"$\u0012\u0000\u00a3\u00a5\u0003&\u0013\u0000\u00a4\u00a0\u0001\u0000\u0000"+
		"\u0000\u00a4\u00a1\u0001\u0000\u0000\u0000\u00a4\u00a2\u0001\u0000\u0000"+
		"\u0000\u00a4\u00a3\u0001\u0000\u0000\u0000\u00a5\u00a7\u0001\u0000\u0000"+
		"\u0000\u00a6\u00a8\u0005\u001e\u0000\u0000\u00a7\u00a6\u0001\u0000\u0000"+
		"\u0000\u00a8\u00a9\u0001\u0000\u0000\u0000\u00a9\u00a7\u0001\u0000\u0000"+
		"\u0000\u00a9\u00aa\u0001\u0000\u0000\u0000\u00aa\u001f\u0001\u0000\u0000"+
		"\u0000\u00ab\u00af\u0007\u0004\u0000\u0000\u00ac\u00ae\u0005\u001f\u0000"+
		"\u0000\u00ad\u00ac\u0001\u0000\u0000\u0000\u00ae\u00b1\u0001\u0000\u0000"+
		"\u0000\u00af\u00ad\u0001\u0000\u0000\u0000\u00af\u00b0\u0001\u0000\u0000"+
		"\u0000\u00b0\u00b2\u0001\u0000\u0000\u0000\u00b1\u00af\u0001\u0000\u0000"+
		"\u0000\u00b2\u00b3\u0005\u001c\u0000\u0000\u00b3!\u0001\u0000\u0000\u0000"+
		"\u00b4\u00b8\u0007\u0005\u0000\u0000\u00b5\u00b7\u0005\u001f\u0000\u0000"+
		"\u00b6\u00b5\u0001\u0000\u0000\u0000\u00b7\u00ba\u0001\u0000\u0000\u0000"+
		"\u00b8\u00b6\u0001\u0000\u0000\u0000\u00b8\u00b9\u0001\u0000\u0000\u0000"+
		"\u00b9\u00bb\u0001\u0000\u0000\u0000\u00ba\u00b8\u0001\u0000\u0000\u0000"+
		"\u00bb\u00bc\u0005\u001c\u0000\u0000\u00bc#\u0001\u0000\u0000\u0000\u00bd"+
		"\u00c1\u0007\u0006\u0000\u0000\u00be\u00c0\u0005\u001f\u0000\u0000\u00bf"+
		"\u00be\u0001\u0000\u0000\u0000\u00c0\u00c3\u0001\u0000\u0000\u0000\u00c1"+
		"\u00bf\u0001\u0000\u0000\u0000\u00c1\u00c2\u0001\u0000\u0000\u0000\u00c2"+
		"\u00c4\u0001\u0000\u0000\u0000\u00c3\u00c1\u0001\u0000\u0000\u0000\u00c4"+
		"\u00c5\u0005\u001c\u0000\u0000\u00c5%\u0001\u0000\u0000\u0000\u00c6\u00ca"+
		"\u0007\u0007\u0000\u0000\u00c7\u00c9\u0005\u001f\u0000\u0000\u00c8\u00c7"+
		"\u0001\u0000\u0000\u0000\u00c9\u00cc\u0001\u0000\u0000\u0000\u00ca\u00c8"+
		"\u0001\u0000\u0000\u0000\u00ca\u00cb\u0001\u0000\u0000\u0000\u00cb\u00cd"+
		"\u0001\u0000\u0000\u0000\u00cc\u00ca\u0001\u0000\u0000\u0000\u00cd\u00d1"+
		"\u0005\u001c\u0000\u0000\u00ce\u00d0\u0005\u001f\u0000\u0000\u00cf\u00ce"+
		"\u0001\u0000\u0000\u0000\u00d0\u00d3\u0001\u0000\u0000\u0000\u00d1\u00cf"+
		"\u0001\u0000\u0000\u0000\u00d1\u00d2\u0001\u0000\u0000\u0000\u00d2\u00d5"+
		"\u0001\u0000\u0000\u0000\u00d3\u00d1\u0001\u0000\u0000\u0000\u00d4\u00d6"+
		"\u0007\b\u0000\u0000\u00d5\u00d4\u0001\u0000\u0000\u0000\u00d5\u00d6\u0001"+
		"\u0000\u0000\u0000\u00d6\'\u0001\u0000\u0000\u0000\u00d7\u00d9\u0007\t"+
		"\u0000\u0000\u00d8\u00da\u0005\u001e\u0000\u0000\u00d9\u00d8\u0001\u0000"+
		"\u0000\u0000\u00da\u00db\u0001\u0000\u0000\u0000\u00db\u00d9\u0001\u0000"+
		"\u0000\u0000\u00db\u00dc\u0001\u0000\u0000\u0000\u00dc)\u0001\u0000\u0000"+
		"\u0000\u00dd\u00e1\u0005\u001c\u0000\u0000\u00de\u00e0\u0005\u001f\u0000"+
		"\u0000\u00df\u00de\u0001\u0000\u0000\u0000\u00e0\u00e3\u0001\u0000\u0000"+
		"\u0000\u00e1\u00df\u0001\u0000\u0000\u0000\u00e1\u00e2\u0001\u0000\u0000"+
		"\u0000\u00e2\u00e4\u0001\u0000\u0000\u0000\u00e3\u00e1\u0001\u0000\u0000"+
		"\u0000\u00e4\u00e8\u0007\n\u0000\u0000\u00e5\u00e7\u0005\u001f\u0000\u0000"+
		"\u00e6\u00e5\u0001\u0000\u0000\u0000\u00e7\u00ea\u0001\u0000\u0000\u0000"+
		"\u00e8\u00e6\u0001\u0000\u0000\u0000\u00e8\u00e9\u0001\u0000\u0000\u0000"+
		"\u00e9\u00eb\u0001\u0000\u0000\u0000\u00ea\u00e8\u0001\u0000\u0000\u0000"+
		"\u00eb\u00ef\u0005\u001c\u0000\u0000\u00ec\u00ee\u0005\u001f\u0000\u0000"+
		"\u00ed\u00ec\u0001\u0000\u0000\u0000\u00ee\u00f1\u0001\u0000\u0000\u0000"+
		"\u00ef\u00ed\u0001\u0000\u0000\u0000\u00ef\u00f0\u0001\u0000\u0000\u0000"+
		"\u00f0\u00f3\u0001\u0000\u0000\u0000\u00f1\u00ef\u0001\u0000\u0000\u0000"+
		"\u00f2\u00f4\u0007\u000b\u0000\u0000\u00f3\u00f2\u0001\u0000\u0000\u0000"+
		"\u00f3\u00f4\u0001\u0000\u0000\u0000\u00f4\u00f6\u0001\u0000\u0000\u0000"+
		"\u00f5\u00f7\u0005\u001e\u0000\u0000\u00f6\u00f5\u0001\u0000\u0000\u0000"+
		"\u00f7\u00f8\u0001\u0000\u0000\u0000\u00f8\u00f6\u0001\u0000\u0000\u0000"+
		"\u00f8\u00f9\u0001\u0000\u0000\u0000\u00f9+\u0001\u0000\u0000\u0000\u001e"+
		"02@DLX_fms|\u0081\u0089\u0091\u0097\u009e\u00a4\u00a9\u00af\u00b8\u00c1"+
		"\u00ca\u00d1\u00d5\u00db\u00e1\u00e8\u00ef\u00f3\u00f8";
	public static final ATN _ATN =
		new ATNDeserializer().deserialize(_serializedATN.toCharArray());
	static {
		_decisionToDFA = new DFA[_ATN.getNumberOfDecisions()];
		for (int i = 0; i < _ATN.getNumberOfDecisions(); i++) {
			_decisionToDFA[i] = new DFA(_ATN.getDecisionState(i), i);
		}
	}
}