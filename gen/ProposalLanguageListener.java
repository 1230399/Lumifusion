// Generated from C:/Users/btmic/Desktop/Faculdade/Trabalhos 4Sem/LAPR/Sem4_/shodrone.proposal/ProposalLanguage.g4 by ANTLR 4.13.2
import org.antlr.v4.runtime.tree.ParseTreeListener;

/**
 * This interface defines a complete listener for a parse tree produced by
 * {@link ProposalLanguageParser}.
 */
public interface ProposalLanguageListener extends ParseTreeListener {
	/**
	 * Enter a parse tree produced by {@link ProposalLanguageParser#proposal}.
	 * @param ctx the parse tree
	 */
	void enterProposal(ProposalLanguageParser.ProposalContext ctx);
	/**
	 * Exit a parse tree produced by {@link ProposalLanguageParser#proposal}.
	 * @param ctx the parse tree
	 */
	void exitProposal(ProposalLanguageParser.ProposalContext ctx);
	/**
	 * Enter a parse tree produced by {@link ProposalLanguageParser#header}.
	 * @param ctx the parse tree
	 */
	void enterHeader(ProposalLanguageParser.HeaderContext ctx);
	/**
	 * Exit a parse tree produced by {@link ProposalLanguageParser#header}.
	 * @param ctx the parse tree
	 */
	void exitHeader(ProposalLanguageParser.HeaderContext ctx);
	/**
	 * Enter a parse tree produced by {@link ProposalLanguageParser#salutation}.
	 * @param ctx the parse tree
	 */
	void enterSalutation(ProposalLanguageParser.SalutationContext ctx);
	/**
	 * Exit a parse tree produced by {@link ProposalLanguageParser#salutation}.
	 * @param ctx the parse tree
	 */
	void exitSalutation(ProposalLanguageParser.SalutationContext ctx);
	/**
	 * Enter a parse tree produced by {@link ProposalLanguageParser#recipientInfo}.
	 * @param ctx the parse tree
	 */
	void enterRecipientInfo(ProposalLanguageParser.RecipientInfoContext ctx);
	/**
	 * Exit a parse tree produced by {@link ProposalLanguageParser#recipientInfo}.
	 * @param ctx the parse tree
	 */
	void exitRecipientInfo(ProposalLanguageParser.RecipientInfoContext ctx);
	/**
	 * Enter a parse tree produced by {@link ProposalLanguageParser#companyInfo}.
	 * @param ctx the parse tree
	 */
	void enterCompanyInfo(ProposalLanguageParser.CompanyInfoContext ctx);
	/**
	 * Exit a parse tree produced by {@link ProposalLanguageParser#companyInfo}.
	 * @param ctx the parse tree
	 */
	void exitCompanyInfo(ProposalLanguageParser.CompanyInfoContext ctx);
	/**
	 * Enter a parse tree produced by {@link ProposalLanguageParser#personInfo}.
	 * @param ctx the parse tree
	 */
	void enterPersonInfo(ProposalLanguageParser.PersonInfoContext ctx);
	/**
	 * Exit a parse tree produced by {@link ProposalLanguageParser#personInfo}.
	 * @param ctx the parse tree
	 */
	void exitPersonInfo(ProposalLanguageParser.PersonInfoContext ctx);
	/**
	 * Enter a parse tree produced by {@link ProposalLanguageParser#placeholderLine}.
	 * @param ctx the parse tree
	 */
	void enterPlaceholderLine(ProposalLanguageParser.PlaceholderLineContext ctx);
	/**
	 * Exit a parse tree produced by {@link ProposalLanguageParser#placeholderLine}.
	 * @param ctx the parse tree
	 */
	void exitPlaceholderLine(ProposalLanguageParser.PlaceholderLineContext ctx);
	/**
	 * Enter a parse tree produced by {@link ProposalLanguageParser#referenceLine}.
	 * @param ctx the parse tree
	 */
	void enterReferenceLine(ProposalLanguageParser.ReferenceLineContext ctx);
	/**
	 * Exit a parse tree produced by {@link ProposalLanguageParser#referenceLine}.
	 * @param ctx the parse tree
	 */
	void exitReferenceLine(ProposalLanguageParser.ReferenceLineContext ctx);
	/**
	 * Enter a parse tree produced by {@link ProposalLanguageParser#titleLine}.
	 * @param ctx the parse tree
	 */
	void enterTitleLine(ProposalLanguageParser.TitleLineContext ctx);
	/**
	 * Exit a parse tree produced by {@link ProposalLanguageParser#titleLine}.
	 * @param ctx the parse tree
	 */
	void exitTitleLine(ProposalLanguageParser.TitleLineContext ctx);
	/**
	 * Enter a parse tree produced by {@link ProposalLanguageParser#contentBlock}.
	 * @param ctx the parse tree
	 */
	void enterContentBlock(ProposalLanguageParser.ContentBlockContext ctx);
	/**
	 * Exit a parse tree produced by {@link ProposalLanguageParser#contentBlock}.
	 * @param ctx the parse tree
	 */
	void exitContentBlock(ProposalLanguageParser.ContentBlockContext ctx);
	/**
	 * Enter a parse tree produced by {@link ProposalLanguageParser#paragraph}.
	 * @param ctx the parse tree
	 */
	void enterParagraph(ProposalLanguageParser.ParagraphContext ctx);
	/**
	 * Exit a parse tree produced by {@link ProposalLanguageParser#paragraph}.
	 * @param ctx the parse tree
	 */
	void exitParagraph(ProposalLanguageParser.ParagraphContext ctx);
	/**
	 * Enter a parse tree produced by {@link ProposalLanguageParser#signature}.
	 * @param ctx the parse tree
	 */
	void enterSignature(ProposalLanguageParser.SignatureContext ctx);
	/**
	 * Exit a parse tree produced by {@link ProposalLanguageParser#signature}.
	 * @param ctx the parse tree
	 */
	void exitSignature(ProposalLanguageParser.SignatureContext ctx);
	/**
	 * Enter a parse tree produced by {@link ProposalLanguageParser#role}.
	 * @param ctx the parse tree
	 */
	void enterRole(ProposalLanguageParser.RoleContext ctx);
	/**
	 * Exit a parse tree produced by {@link ProposalLanguageParser#role}.
	 * @param ctx the parse tree
	 */
	void exitRole(ProposalLanguageParser.RoleContext ctx);
	/**
	 * Enter a parse tree produced by {@link ProposalLanguageParser#pageBreak}.
	 * @param ctx the parse tree
	 */
	void enterPageBreak(ProposalLanguageParser.PageBreakContext ctx);
	/**
	 * Exit a parse tree produced by {@link ProposalLanguageParser#pageBreak}.
	 * @param ctx the parse tree
	 */
	void exitPageBreak(ProposalLanguageParser.PageBreakContext ctx);
	/**
	 * Enter a parse tree produced by {@link ProposalLanguageParser#sectionHeader}.
	 * @param ctx the parse tree
	 */
	void enterSectionHeader(ProposalLanguageParser.SectionHeaderContext ctx);
	/**
	 * Exit a parse tree produced by {@link ProposalLanguageParser#sectionHeader}.
	 * @param ctx the parse tree
	 */
	void exitSectionHeader(ProposalLanguageParser.SectionHeaderContext ctx);
	/**
	 * Enter a parse tree produced by {@link ProposalLanguageParser#infoLine}.
	 * @param ctx the parse tree
	 */
	void enterInfoLine(ProposalLanguageParser.InfoLineContext ctx);
	/**
	 * Exit a parse tree produced by {@link ProposalLanguageParser#infoLine}.
	 * @param ctx the parse tree
	 */
	void exitInfoLine(ProposalLanguageParser.InfoLineContext ctx);
	/**
	 * Enter a parse tree produced by {@link ProposalLanguageParser#location}.
	 * @param ctx the parse tree
	 */
	void enterLocation(ProposalLanguageParser.LocationContext ctx);
	/**
	 * Exit a parse tree produced by {@link ProposalLanguageParser#location}.
	 * @param ctx the parse tree
	 */
	void exitLocation(ProposalLanguageParser.LocationContext ctx);
	/**
	 * Enter a parse tree produced by {@link ProposalLanguageParser#date}.
	 * @param ctx the parse tree
	 */
	void enterDate(ProposalLanguageParser.DateContext ctx);
	/**
	 * Exit a parse tree produced by {@link ProposalLanguageParser#date}.
	 * @param ctx the parse tree
	 */
	void exitDate(ProposalLanguageParser.DateContext ctx);
	/**
	 * Enter a parse tree produced by {@link ProposalLanguageParser#time}.
	 * @param ctx the parse tree
	 */
	void enterTime(ProposalLanguageParser.TimeContext ctx);
	/**
	 * Exit a parse tree produced by {@link ProposalLanguageParser#time}.
	 * @param ctx the parse tree
	 */
	void exitTime(ProposalLanguageParser.TimeContext ctx);
	/**
	 * Enter a parse tree produced by {@link ProposalLanguageParser#duration}.
	 * @param ctx the parse tree
	 */
	void enterDuration(ProposalLanguageParser.DurationContext ctx);
	/**
	 * Exit a parse tree produced by {@link ProposalLanguageParser#duration}.
	 * @param ctx the parse tree
	 */
	void exitDuration(ProposalLanguageParser.DurationContext ctx);
	/**
	 * Enter a parse tree produced by {@link ProposalLanguageParser#listHeader}.
	 * @param ctx the parse tree
	 */
	void enterListHeader(ProposalLanguageParser.ListHeaderContext ctx);
	/**
	 * Exit a parse tree produced by {@link ProposalLanguageParser#listHeader}.
	 * @param ctx the parse tree
	 */
	void exitListHeader(ProposalLanguageParser.ListHeaderContext ctx);
	/**
	 * Enter a parse tree produced by {@link ProposalLanguageParser#listItem}.
	 * @param ctx the parse tree
	 */
	void enterListItem(ProposalLanguageParser.ListItemContext ctx);
	/**
	 * Exit a parse tree produced by {@link ProposalLanguageParser#listItem}.
	 * @param ctx the parse tree
	 */
	void exitListItem(ProposalLanguageParser.ListItemContext ctx);
}