// Generated from C:/Users/btmic/Desktop/Faculdade/Trabalhos 4Sem/LAPR/Sem4_/shodrone.proposal/ProposalLanguage.g4 by ANTLR 4.13.2
import org.antlr.v4.runtime.tree.ParseTreeVisitor;

/**
 * This interface defines a complete generic visitor for a parse tree produced
 * by {@link ProposalLanguageParser}.
 *
 * @param <T> The return type of the visit operation. Use {@link Void} for
 * operations with no return type.
 */
public interface ProposalLanguageVisitor<T> extends ParseTreeVisitor<T> {
	/**
	 * Visit a parse tree produced by {@link ProposalLanguageParser#proposal}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitProposal(ProposalLanguageParser.ProposalContext ctx);
	/**
	 * Visit a parse tree produced by {@link ProposalLanguageParser#header}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitHeader(ProposalLanguageParser.HeaderContext ctx);
	/**
	 * Visit a parse tree produced by {@link ProposalLanguageParser#salutation}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSalutation(ProposalLanguageParser.SalutationContext ctx);
	/**
	 * Visit a parse tree produced by {@link ProposalLanguageParser#recipientInfo}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRecipientInfo(ProposalLanguageParser.RecipientInfoContext ctx);
	/**
	 * Visit a parse tree produced by {@link ProposalLanguageParser#companyInfo}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCompanyInfo(ProposalLanguageParser.CompanyInfoContext ctx);
	/**
	 * Visit a parse tree produced by {@link ProposalLanguageParser#personInfo}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPersonInfo(ProposalLanguageParser.PersonInfoContext ctx);
	/**
	 * Visit a parse tree produced by {@link ProposalLanguageParser#placeholderLine}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPlaceholderLine(ProposalLanguageParser.PlaceholderLineContext ctx);
	/**
	 * Visit a parse tree produced by {@link ProposalLanguageParser#referenceLine}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitReferenceLine(ProposalLanguageParser.ReferenceLineContext ctx);
	/**
	 * Visit a parse tree produced by {@link ProposalLanguageParser#titleLine}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTitleLine(ProposalLanguageParser.TitleLineContext ctx);
	/**
	 * Visit a parse tree produced by {@link ProposalLanguageParser#contentBlock}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitContentBlock(ProposalLanguageParser.ContentBlockContext ctx);
	/**
	 * Visit a parse tree produced by {@link ProposalLanguageParser#paragraph}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitParagraph(ProposalLanguageParser.ParagraphContext ctx);
	/**
	 * Visit a parse tree produced by {@link ProposalLanguageParser#signature}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSignature(ProposalLanguageParser.SignatureContext ctx);
	/**
	 * Visit a parse tree produced by {@link ProposalLanguageParser#role}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRole(ProposalLanguageParser.RoleContext ctx);
	/**
	 * Visit a parse tree produced by {@link ProposalLanguageParser#pageBreak}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPageBreak(ProposalLanguageParser.PageBreakContext ctx);
	/**
	 * Visit a parse tree produced by {@link ProposalLanguageParser#sectionHeader}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSectionHeader(ProposalLanguageParser.SectionHeaderContext ctx);
	/**
	 * Visit a parse tree produced by {@link ProposalLanguageParser#infoLine}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitInfoLine(ProposalLanguageParser.InfoLineContext ctx);
	/**
	 * Visit a parse tree produced by {@link ProposalLanguageParser#location}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitLocation(ProposalLanguageParser.LocationContext ctx);
	/**
	 * Visit a parse tree produced by {@link ProposalLanguageParser#date}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDate(ProposalLanguageParser.DateContext ctx);
	/**
	 * Visit a parse tree produced by {@link ProposalLanguageParser#time}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTime(ProposalLanguageParser.TimeContext ctx);
	/**
	 * Visit a parse tree produced by {@link ProposalLanguageParser#duration}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDuration(ProposalLanguageParser.DurationContext ctx);
	/**
	 * Visit a parse tree produced by {@link ProposalLanguageParser#listHeader}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitListHeader(ProposalLanguageParser.ListHeaderContext ctx);
	/**
	 * Visit a parse tree produced by {@link ProposalLanguageParser#listItem}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitListItem(ProposalLanguageParser.ListItemContext ctx);
}