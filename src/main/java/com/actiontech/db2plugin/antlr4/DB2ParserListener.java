// Generated from C:/actiontech_java/db2plugin/src/main/antlr4\DB2Parser.g4 by ANTLR 4.12.0
package com.actiontech.db2plugin.antlr4;
import org.antlr.v4.runtime.tree.ParseTreeListener;

/**
 * This interface defines a complete listener for a parse tree produced by
 * {@link DB2Parser}.
 */
public interface DB2ParserListener extends ParseTreeListener {
	/**
	 * Enter a parse tree produced by {@link DB2Parser#startRule}.
	 * @param ctx the parse tree
	 */
	void enterStartRule(DB2Parser.StartRuleContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#startRule}.
	 * @param ctx the parse tree
	 */
	void exitStartRule(DB2Parser.StartRuleContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#sqlStatement}.
	 * @param ctx the parse tree
	 */
	void enterSqlStatement(DB2Parser.SqlStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#sqlStatement}.
	 * @param ctx the parse tree
	 */
	void exitSqlStatement(DB2Parser.SqlStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#query}.
	 * @param ctx the parse tree
	 */
	void enterQuery(DB2Parser.QueryContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#query}.
	 * @param ctx the parse tree
	 */
	void exitQuery(DB2Parser.QueryContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#cursorName}.
	 * @param ctx the parse tree
	 */
	void enterCursorName(DB2Parser.CursorNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#cursorName}.
	 * @param ctx the parse tree
	 */
	void exitCursorName(DB2Parser.CursorNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#statementName}.
	 * @param ctx the parse tree
	 */
	void enterStatementName(DB2Parser.StatementNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#statementName}.
	 * @param ctx the parse tree
	 */
	void exitStatementName(DB2Parser.StatementNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#descriptorName}.
	 * @param ctx the parse tree
	 */
	void enterDescriptorName(DB2Parser.DescriptorNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#descriptorName}.
	 * @param ctx the parse tree
	 */
	void exitDescriptorName(DB2Parser.DescriptorNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#holdability}.
	 * @param ctx the parse tree
	 */
	void enterHoldability(DB2Parser.HoldabilityContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#holdability}.
	 * @param ctx the parse tree
	 */
	void exitHoldability(DB2Parser.HoldabilityContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#returnability}.
	 * @param ctx the parse tree
	 */
	void enterReturnability(DB2Parser.ReturnabilityContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#returnability}.
	 * @param ctx the parse tree
	 */
	void exitReturnability(DB2Parser.ReturnabilityContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#rowsetPositioning}.
	 * @param ctx the parse tree
	 */
	void enterRowsetPositioning(DB2Parser.RowsetPositioningContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#rowsetPositioning}.
	 * @param ctx the parse tree
	 */
	void exitRowsetPositioning(DB2Parser.RowsetPositioningContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#notNullPhrase}.
	 * @param ctx the parse tree
	 */
	void enterNotNullPhrase(DB2Parser.NotNullPhraseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#notNullPhrase}.
	 * @param ctx the parse tree
	 */
	void exitNotNullPhrase(DB2Parser.NotNullPhraseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#allocateCursorStatement}.
	 * @param ctx the parse tree
	 */
	void enterAllocateCursorStatement(DB2Parser.AllocateCursorStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#allocateCursorStatement}.
	 * @param ctx the parse tree
	 */
	void exitAllocateCursorStatement(DB2Parser.AllocateCursorStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#rsLocatorVariable}.
	 * @param ctx the parse tree
	 */
	void enterRsLocatorVariable(DB2Parser.RsLocatorVariableContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#rsLocatorVariable}.
	 * @param ctx the parse tree
	 */
	void exitRsLocatorVariable(DB2Parser.RsLocatorVariableContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#alterDatabaseStatement}.
	 * @param ctx the parse tree
	 */
	void enterAlterDatabaseStatement(DB2Parser.AlterDatabaseStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#alterDatabaseStatement}.
	 * @param ctx the parse tree
	 */
	void exitAlterDatabaseStatement(DB2Parser.AlterDatabaseStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#alterFunctionStatement}.
	 * @param ctx the parse tree
	 */
	void enterAlterFunctionStatement(DB2Parser.AlterFunctionStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#alterFunctionStatement}.
	 * @param ctx the parse tree
	 */
	void exitAlterFunctionStatement(DB2Parser.AlterFunctionStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#alterFunctionStatementExternal}.
	 * @param ctx the parse tree
	 */
	void enterAlterFunctionStatementExternal(DB2Parser.AlterFunctionStatementExternalContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#alterFunctionStatementExternal}.
	 * @param ctx the parse tree
	 */
	void exitAlterFunctionStatementExternal(DB2Parser.AlterFunctionStatementExternalContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#alterFunctionStatementCompiledSqlScalar}.
	 * @param ctx the parse tree
	 */
	void enterAlterFunctionStatementCompiledSqlScalar(DB2Parser.AlterFunctionStatementCompiledSqlScalarContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#alterFunctionStatementCompiledSqlScalar}.
	 * @param ctx the parse tree
	 */
	void exitAlterFunctionStatementCompiledSqlScalar(DB2Parser.AlterFunctionStatementCompiledSqlScalarContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#alterWhichFunction1}.
	 * @param ctx the parse tree
	 */
	void enterAlterWhichFunction1(DB2Parser.AlterWhichFunction1Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#alterWhichFunction1}.
	 * @param ctx the parse tree
	 */
	void exitAlterWhichFunction1(DB2Parser.AlterWhichFunction1Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#alterWhichFunction2}.
	 * @param ctx the parse tree
	 */
	void enterAlterWhichFunction2(DB2Parser.AlterWhichFunction2Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#alterWhichFunction2}.
	 * @param ctx the parse tree
	 */
	void exitAlterWhichFunction2(DB2Parser.AlterWhichFunction2Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#functionCompiledSqlScalarRoutineSpecification}.
	 * @param ctx the parse tree
	 */
	void enterFunctionCompiledSqlScalarRoutineSpecification(DB2Parser.FunctionCompiledSqlScalarRoutineSpecificationContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#functionCompiledSqlScalarRoutineSpecification}.
	 * @param ctx the parse tree
	 */
	void exitFunctionCompiledSqlScalarRoutineSpecification(DB2Parser.FunctionCompiledSqlScalarRoutineSpecificationContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#alterFunctionStatementInlineSqlScalar}.
	 * @param ctx the parse tree
	 */
	void enterAlterFunctionStatementInlineSqlScalar(DB2Parser.AlterFunctionStatementInlineSqlScalarContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#alterFunctionStatementInlineSqlScalar}.
	 * @param ctx the parse tree
	 */
	void exitAlterFunctionStatementInlineSqlScalar(DB2Parser.AlterFunctionStatementInlineSqlScalarContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#alterFunctionStatementSqlTable}.
	 * @param ctx the parse tree
	 */
	void enterAlterFunctionStatementSqlTable(DB2Parser.AlterFunctionStatementSqlTableContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#alterFunctionStatementSqlTable}.
	 * @param ctx the parse tree
	 */
	void exitAlterFunctionStatementSqlTable(DB2Parser.AlterFunctionStatementSqlTableContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#functionReturnsClause}.
	 * @param ctx the parse tree
	 */
	void enterFunctionReturnsClause(DB2Parser.FunctionReturnsClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#functionReturnsClause}.
	 * @param ctx the parse tree
	 */
	void exitFunctionReturnsClause(DB2Parser.FunctionReturnsClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#functionDesignator1}.
	 * @param ctx the parse tree
	 */
	void enterFunctionDesignator1(DB2Parser.FunctionDesignator1Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#functionDesignator1}.
	 * @param ctx the parse tree
	 */
	void exitFunctionDesignator1(DB2Parser.FunctionDesignator1Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#functionDesignator2}.
	 * @param ctx the parse tree
	 */
	void enterFunctionDesignator2(DB2Parser.FunctionDesignator2Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#functionDesignator2}.
	 * @param ctx the parse tree
	 */
	void exitFunctionDesignator2(DB2Parser.FunctionDesignator2Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#alterIndexStatement}.
	 * @param ctx the parse tree
	 */
	void enterAlterIndexStatement(DB2Parser.AlterIndexStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#alterIndexStatement}.
	 * @param ctx the parse tree
	 */
	void exitAlterIndexStatement(DB2Parser.AlterIndexStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#alterMaskStatement}.
	 * @param ctx the parse tree
	 */
	void enterAlterMaskStatement(DB2Parser.AlterMaskStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#alterMaskStatement}.
	 * @param ctx the parse tree
	 */
	void exitAlterMaskStatement(DB2Parser.AlterMaskStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#alterPermissionStatement}.
	 * @param ctx the parse tree
	 */
	void enterAlterPermissionStatement(DB2Parser.AlterPermissionStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#alterPermissionStatement}.
	 * @param ctx the parse tree
	 */
	void exitAlterPermissionStatement(DB2Parser.AlterPermissionStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#alterProcedureStatement}.
	 * @param ctx the parse tree
	 */
	void enterAlterProcedureStatement(DB2Parser.AlterProcedureStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#alterProcedureStatement}.
	 * @param ctx the parse tree
	 */
	void exitAlterProcedureStatement(DB2Parser.AlterProcedureStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#alterProcedureSQLPLStatement}.
	 * @param ctx the parse tree
	 */
	void enterAlterProcedureSQLPLStatement(DB2Parser.AlterProcedureSQLPLStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#alterProcedureSQLPLStatement}.
	 * @param ctx the parse tree
	 */
	void exitAlterProcedureSQLPLStatement(DB2Parser.AlterProcedureSQLPLStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#alterWhichProcedureSQLPL1}.
	 * @param ctx the parse tree
	 */
	void enterAlterWhichProcedureSQLPL1(DB2Parser.AlterWhichProcedureSQLPL1Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#alterWhichProcedureSQLPL1}.
	 * @param ctx the parse tree
	 */
	void exitAlterWhichProcedureSQLPL1(DB2Parser.AlterWhichProcedureSQLPL1Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#alterWhichProcedureSQLPL2}.
	 * @param ctx the parse tree
	 */
	void enterAlterWhichProcedureSQLPL2(DB2Parser.AlterWhichProcedureSQLPL2Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#alterWhichProcedureSQLPL2}.
	 * @param ctx the parse tree
	 */
	void exitAlterWhichProcedureSQLPL2(DB2Parser.AlterWhichProcedureSQLPL2Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#applicationCompatibilityPhrase}.
	 * @param ctx the parse tree
	 */
	void enterApplicationCompatibilityPhrase(DB2Parser.ApplicationCompatibilityPhraseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#applicationCompatibilityPhrase}.
	 * @param ctx the parse tree
	 */
	void exitApplicationCompatibilityPhrase(DB2Parser.ApplicationCompatibilityPhraseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#alterSequenceStatement}.
	 * @param ctx the parse tree
	 */
	void enterAlterSequenceStatement(DB2Parser.AlterSequenceStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#alterSequenceStatement}.
	 * @param ctx the parse tree
	 */
	void exitAlterSequenceStatement(DB2Parser.AlterSequenceStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#alterStogroupStatement}.
	 * @param ctx the parse tree
	 */
	void enterAlterStogroupStatement(DB2Parser.AlterStogroupStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#alterStogroupStatement}.
	 * @param ctx the parse tree
	 */
	void exitAlterStogroupStatement(DB2Parser.AlterStogroupStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#alterTableStatement}.
	 * @param ctx the parse tree
	 */
	void enterAlterTableStatement(DB2Parser.AlterTableStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#alterTableStatement}.
	 * @param ctx the parse tree
	 */
	void exitAlterTableStatement(DB2Parser.AlterTableStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#alterTablespaceStatement}.
	 * @param ctx the parse tree
	 */
	void enterAlterTablespaceStatement(DB2Parser.AlterTablespaceStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#alterTablespaceStatement}.
	 * @param ctx the parse tree
	 */
	void exitAlterTablespaceStatement(DB2Parser.AlterTablespaceStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#alterTriggerStatement}.
	 * @param ctx the parse tree
	 */
	void enterAlterTriggerStatement(DB2Parser.AlterTriggerStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#alterTriggerStatement}.
	 * @param ctx the parse tree
	 */
	void exitAlterTriggerStatement(DB2Parser.AlterTriggerStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#alterTrustedContextStatement}.
	 * @param ctx the parse tree
	 */
	void enterAlterTrustedContextStatement(DB2Parser.AlterTrustedContextStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#alterTrustedContextStatement}.
	 * @param ctx the parse tree
	 */
	void exitAlterTrustedContextStatement(DB2Parser.AlterTrustedContextStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#alterViewStatement}.
	 * @param ctx the parse tree
	 */
	void enterAlterViewStatement(DB2Parser.AlterViewStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#alterViewStatement}.
	 * @param ctx the parse tree
	 */
	void exitAlterViewStatement(DB2Parser.AlterViewStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#associateLocatorsStatement}.
	 * @param ctx the parse tree
	 */
	void enterAssociateLocatorsStatement(DB2Parser.AssociateLocatorsStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#associateLocatorsStatement}.
	 * @param ctx the parse tree
	 */
	void exitAssociateLocatorsStatement(DB2Parser.AssociateLocatorsStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#beginDeclareSectionStatement}.
	 * @param ctx the parse tree
	 */
	void enterBeginDeclareSectionStatement(DB2Parser.BeginDeclareSectionStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#beginDeclareSectionStatement}.
	 * @param ctx the parse tree
	 */
	void exitBeginDeclareSectionStatement(DB2Parser.BeginDeclareSectionStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#callStatement}.
	 * @param ctx the parse tree
	 */
	void enterCallStatement(DB2Parser.CallStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#callStatement}.
	 * @param ctx the parse tree
	 */
	void exitCallStatement(DB2Parser.CallStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#closeStatement}.
	 * @param ctx the parse tree
	 */
	void enterCloseStatement(DB2Parser.CloseStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#closeStatement}.
	 * @param ctx the parse tree
	 */
	void exitCloseStatement(DB2Parser.CloseStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#commentStatement}.
	 * @param ctx the parse tree
	 */
	void enterCommentStatement(DB2Parser.CommentStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#commentStatement}.
	 * @param ctx the parse tree
	 */
	void exitCommentStatement(DB2Parser.CommentStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#commitStatement}.
	 * @param ctx the parse tree
	 */
	void enterCommitStatement(DB2Parser.CommitStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#commitStatement}.
	 * @param ctx the parse tree
	 */
	void exitCommitStatement(DB2Parser.CommitStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#connectStatement}.
	 * @param ctx the parse tree
	 */
	void enterConnectStatement(DB2Parser.ConnectStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#connectStatement}.
	 * @param ctx the parse tree
	 */
	void exitConnectStatement(DB2Parser.ConnectStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#createAliasStatement}.
	 * @param ctx the parse tree
	 */
	void enterCreateAliasStatement(DB2Parser.CreateAliasStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#createAliasStatement}.
	 * @param ctx the parse tree
	 */
	void exitCreateAliasStatement(DB2Parser.CreateAliasStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#createAuxiliaryTableStatement}.
	 * @param ctx the parse tree
	 */
	void enterCreateAuxiliaryTableStatement(DB2Parser.CreateAuxiliaryTableStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#createAuxiliaryTableStatement}.
	 * @param ctx the parse tree
	 */
	void exitCreateAuxiliaryTableStatement(DB2Parser.CreateAuxiliaryTableStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#createSchemaStatement}.
	 * @param ctx the parse tree
	 */
	void enterCreateSchemaStatement(DB2Parser.CreateSchemaStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#createSchemaStatement}.
	 * @param ctx the parse tree
	 */
	void exitCreateSchemaStatement(DB2Parser.CreateSchemaStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#authorizationClause}.
	 * @param ctx the parse tree
	 */
	void enterAuthorizationClause(DB2Parser.AuthorizationClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#authorizationClause}.
	 * @param ctx the parse tree
	 */
	void exitAuthorizationClause(DB2Parser.AuthorizationClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#createDatabaseStatement}.
	 * @param ctx the parse tree
	 */
	void enterCreateDatabaseStatement(DB2Parser.CreateDatabaseStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#createDatabaseStatement}.
	 * @param ctx the parse tree
	 */
	void exitCreateDatabaseStatement(DB2Parser.CreateDatabaseStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#createFunctionStatement}.
	 * @param ctx the parse tree
	 */
	void enterCreateFunctionStatement(DB2Parser.CreateFunctionStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#createFunctionStatement}.
	 * @param ctx the parse tree
	 */
	void exitCreateFunctionStatement(DB2Parser.CreateFunctionStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#createFunctionStatementExternalScalar}.
	 * @param ctx the parse tree
	 */
	void enterCreateFunctionStatementExternalScalar(DB2Parser.CreateFunctionStatementExternalScalarContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#createFunctionStatementExternalScalar}.
	 * @param ctx the parse tree
	 */
	void exitCreateFunctionStatementExternalScalar(DB2Parser.CreateFunctionStatementExternalScalarContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#createFunctionStatementExternalScalarReturnsPhrase}.
	 * @param ctx the parse tree
	 */
	void enterCreateFunctionStatementExternalScalarReturnsPhrase(DB2Parser.CreateFunctionStatementExternalScalarReturnsPhraseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#createFunctionStatementExternalScalarReturnsPhrase}.
	 * @param ctx the parse tree
	 */
	void exitCreateFunctionStatementExternalScalarReturnsPhrase(DB2Parser.CreateFunctionStatementExternalScalarReturnsPhraseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#createFunctionStatementExternalTable}.
	 * @param ctx the parse tree
	 */
	void enterCreateFunctionStatementExternalTable(DB2Parser.CreateFunctionStatementExternalTableContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#createFunctionStatementExternalTable}.
	 * @param ctx the parse tree
	 */
	void exitCreateFunctionStatementExternalTable(DB2Parser.CreateFunctionStatementExternalTableContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#createFunctionStatementExternalTableReturnsPhrase}.
	 * @param ctx the parse tree
	 */
	void enterCreateFunctionStatementExternalTableReturnsPhrase(DB2Parser.CreateFunctionStatementExternalTableReturnsPhraseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#createFunctionStatementExternalTableReturnsPhrase}.
	 * @param ctx the parse tree
	 */
	void exitCreateFunctionStatementExternalTableReturnsPhrase(DB2Parser.CreateFunctionStatementExternalTableReturnsPhraseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#externalTableFunctionColumn}.
	 * @param ctx the parse tree
	 */
	void enterExternalTableFunctionColumn(DB2Parser.ExternalTableFunctionColumnContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#externalTableFunctionColumn}.
	 * @param ctx the parse tree
	 */
	void exitExternalTableFunctionColumn(DB2Parser.ExternalTableFunctionColumnContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#createFunctionStatementSourced}.
	 * @param ctx the parse tree
	 */
	void enterCreateFunctionStatementSourced(DB2Parser.CreateFunctionStatementSourcedContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#createFunctionStatementSourced}.
	 * @param ctx the parse tree
	 */
	void exitCreateFunctionStatementSourced(DB2Parser.CreateFunctionStatementSourcedContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#createFunctionStatementSourcedReturnsPhrase}.
	 * @param ctx the parse tree
	 */
	void enterCreateFunctionStatementSourcedReturnsPhrase(DB2Parser.CreateFunctionStatementSourcedReturnsPhraseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#createFunctionStatementSourcedReturnsPhrase}.
	 * @param ctx the parse tree
	 */
	void exitCreateFunctionStatementSourcedReturnsPhrase(DB2Parser.CreateFunctionStatementSourcedReturnsPhraseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#createFunctionStatementSourcedSourcePhrase}.
	 * @param ctx the parse tree
	 */
	void enterCreateFunctionStatementSourcedSourcePhrase(DB2Parser.CreateFunctionStatementSourcedSourcePhraseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#createFunctionStatementSourcedSourcePhrase}.
	 * @param ctx the parse tree
	 */
	void exitCreateFunctionStatementSourcedSourcePhrase(DB2Parser.CreateFunctionStatementSourcedSourcePhraseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#createFunctionStatementInlineSqlScalar}.
	 * @param ctx the parse tree
	 */
	void enterCreateFunctionStatementInlineSqlScalar(DB2Parser.CreateFunctionStatementInlineSqlScalarContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#createFunctionStatementInlineSqlScalar}.
	 * @param ctx the parse tree
	 */
	void exitCreateFunctionStatementInlineSqlScalar(DB2Parser.CreateFunctionStatementInlineSqlScalarContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#createFunctionStatementCompiledSqlScalar}.
	 * @param ctx the parse tree
	 */
	void enterCreateFunctionStatementCompiledSqlScalar(DB2Parser.CreateFunctionStatementCompiledSqlScalarContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#createFunctionStatementCompiledSqlScalar}.
	 * @param ctx the parse tree
	 */
	void exitCreateFunctionStatementCompiledSqlScalar(DB2Parser.CreateFunctionStatementCompiledSqlScalarContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#createFunctionStatementSqlTable}.
	 * @param ctx the parse tree
	 */
	void enterCreateFunctionStatementSqlTable(DB2Parser.CreateFunctionStatementSqlTableContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#createFunctionStatementSqlTable}.
	 * @param ctx the parse tree
	 */
	void exitCreateFunctionStatementSqlTable(DB2Parser.CreateFunctionStatementSqlTableContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#createGlobalTemporaryTableStatement}.
	 * @param ctx the parse tree
	 */
	void enterCreateGlobalTemporaryTableStatement(DB2Parser.CreateGlobalTemporaryTableStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#createGlobalTemporaryTableStatement}.
	 * @param ctx the parse tree
	 */
	void exitCreateGlobalTemporaryTableStatement(DB2Parser.CreateGlobalTemporaryTableStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#createIndexStatement}.
	 * @param ctx the parse tree
	 */
	void enterCreateIndexStatement(DB2Parser.CreateIndexStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#createIndexStatement}.
	 * @param ctx the parse tree
	 */
	void exitCreateIndexStatement(DB2Parser.CreateIndexStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#createLobTablespaceStatement}.
	 * @param ctx the parse tree
	 */
	void enterCreateLobTablespaceStatement(DB2Parser.CreateLobTablespaceStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#createLobTablespaceStatement}.
	 * @param ctx the parse tree
	 */
	void exitCreateLobTablespaceStatement(DB2Parser.CreateLobTablespaceStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#createMaskStatement}.
	 * @param ctx the parse tree
	 */
	void enterCreateMaskStatement(DB2Parser.CreateMaskStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#createMaskStatement}.
	 * @param ctx the parse tree
	 */
	void exitCreateMaskStatement(DB2Parser.CreateMaskStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#createPermissionStatement}.
	 * @param ctx the parse tree
	 */
	void enterCreatePermissionStatement(DB2Parser.CreatePermissionStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#createPermissionStatement}.
	 * @param ctx the parse tree
	 */
	void exitCreatePermissionStatement(DB2Parser.CreatePermissionStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#createProcedureSQLPLStatement}.
	 * @param ctx the parse tree
	 */
	void enterCreateProcedureSQLPLStatement(DB2Parser.CreateProcedureSQLPLStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#createProcedureSQLPLStatement}.
	 * @param ctx the parse tree
	 */
	void exitCreateProcedureSQLPLStatement(DB2Parser.CreateProcedureSQLPLStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#sqlRoutineBody}.
	 * @param ctx the parse tree
	 */
	void enterSqlRoutineBody(DB2Parser.SqlRoutineBodyContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#sqlRoutineBody}.
	 * @param ctx the parse tree
	 */
	void exitSqlRoutineBody(DB2Parser.SqlRoutineBodyContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#obfuscatedStatementText}.
	 * @param ctx the parse tree
	 */
	void enterObfuscatedStatementText(DB2Parser.ObfuscatedStatementTextContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#obfuscatedStatementText}.
	 * @param ctx the parse tree
	 */
	void exitObfuscatedStatementText(DB2Parser.ObfuscatedStatementTextContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#probablySQLPL}.
	 * @param ctx the parse tree
	 */
	void enterProbablySQLPL(DB2Parser.ProbablySQLPLContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#probablySQLPL}.
	 * @param ctx the parse tree
	 */
	void exitProbablySQLPL(DB2Parser.ProbablySQLPLContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#createProcedureStatement}.
	 * @param ctx the parse tree
	 */
	void enterCreateProcedureStatement(DB2Parser.CreateProcedureStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#createProcedureStatement}.
	 * @param ctx the parse tree
	 */
	void exitCreateProcedureStatement(DB2Parser.CreateProcedureStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#createRoleStatement}.
	 * @param ctx the parse tree
	 */
	void enterCreateRoleStatement(DB2Parser.CreateRoleStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#createRoleStatement}.
	 * @param ctx the parse tree
	 */
	void exitCreateRoleStatement(DB2Parser.CreateRoleStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#createSequenceStatement}.
	 * @param ctx the parse tree
	 */
	void enterCreateSequenceStatement(DB2Parser.CreateSequenceStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#createSequenceStatement}.
	 * @param ctx the parse tree
	 */
	void exitCreateSequenceStatement(DB2Parser.CreateSequenceStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#createStogroupStatement}.
	 * @param ctx the parse tree
	 */
	void enterCreateStogroupStatement(DB2Parser.CreateStogroupStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#createStogroupStatement}.
	 * @param ctx the parse tree
	 */
	void exitCreateStogroupStatement(DB2Parser.CreateStogroupStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#createTableStatement}.
	 * @param ctx the parse tree
	 */
	void enterCreateTableStatement(DB2Parser.CreateTableStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#createTableStatement}.
	 * @param ctx the parse tree
	 */
	void exitCreateTableStatement(DB2Parser.CreateTableStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#createTableOptions}.
	 * @param ctx the parse tree
	 */
	void enterCreateTableOptions(DB2Parser.CreateTableOptionsContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#createTableOptions}.
	 * @param ctx the parse tree
	 */
	void exitCreateTableOptions(DB2Parser.CreateTableOptionsContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#createTablespaceStatement}.
	 * @param ctx the parse tree
	 */
	void enterCreateTablespaceStatement(DB2Parser.CreateTablespaceStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#createTablespaceStatement}.
	 * @param ctx the parse tree
	 */
	void exitCreateTablespaceStatement(DB2Parser.CreateTablespaceStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#createTriggerStatement}.
	 * @param ctx the parse tree
	 */
	void enterCreateTriggerStatement(DB2Parser.CreateTriggerStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#createTriggerStatement}.
	 * @param ctx the parse tree
	 */
	void exitCreateTriggerStatement(DB2Parser.CreateTriggerStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#createTrustedContextStatement}.
	 * @param ctx the parse tree
	 */
	void enterCreateTrustedContextStatement(DB2Parser.CreateTrustedContextStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#createTrustedContextStatement}.
	 * @param ctx the parse tree
	 */
	void exitCreateTrustedContextStatement(DB2Parser.CreateTrustedContextStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#createTypeArrayStatement}.
	 * @param ctx the parse tree
	 */
	void enterCreateTypeArrayStatement(DB2Parser.CreateTypeArrayStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#createTypeArrayStatement}.
	 * @param ctx the parse tree
	 */
	void exitCreateTypeArrayStatement(DB2Parser.CreateTypeArrayStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#createTypeDistinctStatement}.
	 * @param ctx the parse tree
	 */
	void enterCreateTypeDistinctStatement(DB2Parser.CreateTypeDistinctStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#createTypeDistinctStatement}.
	 * @param ctx the parse tree
	 */
	void exitCreateTypeDistinctStatement(DB2Parser.CreateTypeDistinctStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#createVariableStatement}.
	 * @param ctx the parse tree
	 */
	void enterCreateVariableStatement(DB2Parser.CreateVariableStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#createVariableStatement}.
	 * @param ctx the parse tree
	 */
	void exitCreateVariableStatement(DB2Parser.CreateVariableStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#createViewStatement}.
	 * @param ctx the parse tree
	 */
	void enterCreateViewStatement(DB2Parser.CreateViewStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#createViewStatement}.
	 * @param ctx the parse tree
	 */
	void exitCreateViewStatement(DB2Parser.CreateViewStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#declareCursorStatement}.
	 * @param ctx the parse tree
	 */
	void enterDeclareCursorStatement(DB2Parser.DeclareCursorStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#declareCursorStatement}.
	 * @param ctx the parse tree
	 */
	void exitDeclareCursorStatement(DB2Parser.DeclareCursorStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#declareGlobalTemporaryTableStatement}.
	 * @param ctx the parse tree
	 */
	void enterDeclareGlobalTemporaryTableStatement(DB2Parser.DeclareGlobalTemporaryTableStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#declareGlobalTemporaryTableStatement}.
	 * @param ctx the parse tree
	 */
	void exitDeclareGlobalTemporaryTableStatement(DB2Parser.DeclareGlobalTemporaryTableStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#declareTableStatement}.
	 * @param ctx the parse tree
	 */
	void enterDeclareTableStatement(DB2Parser.DeclareTableStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#declareTableStatement}.
	 * @param ctx the parse tree
	 */
	void exitDeclareTableStatement(DB2Parser.DeclareTableStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#declareStatementStatement}.
	 * @param ctx the parse tree
	 */
	void enterDeclareStatementStatement(DB2Parser.DeclareStatementStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#declareStatementStatement}.
	 * @param ctx the parse tree
	 */
	void exitDeclareStatementStatement(DB2Parser.DeclareStatementStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#declareVariableStatement}.
	 * @param ctx the parse tree
	 */
	void enterDeclareVariableStatement(DB2Parser.DeclareVariableStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#declareVariableStatement}.
	 * @param ctx the parse tree
	 */
	void exitDeclareVariableStatement(DB2Parser.DeclareVariableStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#deleteStatement}.
	 * @param ctx the parse tree
	 */
	void enterDeleteStatement(DB2Parser.DeleteStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#deleteStatement}.
	 * @param ctx the parse tree
	 */
	void exitDeleteStatement(DB2Parser.DeleteStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#describeStatement}.
	 * @param ctx the parse tree
	 */
	void enterDescribeStatement(DB2Parser.DescribeStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#describeStatement}.
	 * @param ctx the parse tree
	 */
	void exitDescribeStatement(DB2Parser.DescribeStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#describeCursorStatement}.
	 * @param ctx the parse tree
	 */
	void enterDescribeCursorStatement(DB2Parser.DescribeCursorStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#describeCursorStatement}.
	 * @param ctx the parse tree
	 */
	void exitDescribeCursorStatement(DB2Parser.DescribeCursorStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#describeInputStatement}.
	 * @param ctx the parse tree
	 */
	void enterDescribeInputStatement(DB2Parser.DescribeInputStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#describeInputStatement}.
	 * @param ctx the parse tree
	 */
	void exitDescribeInputStatement(DB2Parser.DescribeInputStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#describeOutputStatement}.
	 * @param ctx the parse tree
	 */
	void enterDescribeOutputStatement(DB2Parser.DescribeOutputStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#describeOutputStatement}.
	 * @param ctx the parse tree
	 */
	void exitDescribeOutputStatement(DB2Parser.DescribeOutputStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#describeProcedureStatement}.
	 * @param ctx the parse tree
	 */
	void enterDescribeProcedureStatement(DB2Parser.DescribeProcedureStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#describeProcedureStatement}.
	 * @param ctx the parse tree
	 */
	void exitDescribeProcedureStatement(DB2Parser.DescribeProcedureStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#describeTableStatement}.
	 * @param ctx the parse tree
	 */
	void enterDescribeTableStatement(DB2Parser.DescribeTableStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#describeTableStatement}.
	 * @param ctx the parse tree
	 */
	void exitDescribeTableStatement(DB2Parser.DescribeTableStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#dropStatement}.
	 * @param ctx the parse tree
	 */
	void enterDropStatement(DB2Parser.DropStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#dropStatement}.
	 * @param ctx the parse tree
	 */
	void exitDropStatement(DB2Parser.DropStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#endDeclareSectionStatement}.
	 * @param ctx the parse tree
	 */
	void enterEndDeclareSectionStatement(DB2Parser.EndDeclareSectionStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#endDeclareSectionStatement}.
	 * @param ctx the parse tree
	 */
	void exitEndDeclareSectionStatement(DB2Parser.EndDeclareSectionStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#exchangeStatement}.
	 * @param ctx the parse tree
	 */
	void enterExchangeStatement(DB2Parser.ExchangeStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#exchangeStatement}.
	 * @param ctx the parse tree
	 */
	void exitExchangeStatement(DB2Parser.ExchangeStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#executeStatement}.
	 * @param ctx the parse tree
	 */
	void enterExecuteStatement(DB2Parser.ExecuteStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#executeStatement}.
	 * @param ctx the parse tree
	 */
	void exitExecuteStatement(DB2Parser.ExecuteStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#executeImmediateStatement}.
	 * @param ctx the parse tree
	 */
	void enterExecuteImmediateStatement(DB2Parser.ExecuteImmediateStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#executeImmediateStatement}.
	 * @param ctx the parse tree
	 */
	void exitExecuteImmediateStatement(DB2Parser.ExecuteImmediateStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#explainStatement}.
	 * @param ctx the parse tree
	 */
	void enterExplainStatement(DB2Parser.ExplainStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#explainStatement}.
	 * @param ctx the parse tree
	 */
	void exitExplainStatement(DB2Parser.ExplainStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#fetchStatement}.
	 * @param ctx the parse tree
	 */
	void enterFetchStatement(DB2Parser.FetchStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#fetchStatement}.
	 * @param ctx the parse tree
	 */
	void exitFetchStatement(DB2Parser.FetchStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#freeLocatorStatement}.
	 * @param ctx the parse tree
	 */
	void enterFreeLocatorStatement(DB2Parser.FreeLocatorStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#freeLocatorStatement}.
	 * @param ctx the parse tree
	 */
	void exitFreeLocatorStatement(DB2Parser.FreeLocatorStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#getDiagnosticsStatement}.
	 * @param ctx the parse tree
	 */
	void enterGetDiagnosticsStatement(DB2Parser.GetDiagnosticsStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#getDiagnosticsStatement}.
	 * @param ctx the parse tree
	 */
	void exitGetDiagnosticsStatement(DB2Parser.GetDiagnosticsStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#grantStatement}.
	 * @param ctx the parse tree
	 */
	void enterGrantStatement(DB2Parser.GrantStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#grantStatement}.
	 * @param ctx the parse tree
	 */
	void exitGrantStatement(DB2Parser.GrantStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#holdLocatorStatement}.
	 * @param ctx the parse tree
	 */
	void enterHoldLocatorStatement(DB2Parser.HoldLocatorStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#holdLocatorStatement}.
	 * @param ctx the parse tree
	 */
	void exitHoldLocatorStatement(DB2Parser.HoldLocatorStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#includeStatement}.
	 * @param ctx the parse tree
	 */
	void enterIncludeStatement(DB2Parser.IncludeStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#includeStatement}.
	 * @param ctx the parse tree
	 */
	void exitIncludeStatement(DB2Parser.IncludeStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#insertStatement}.
	 * @param ctx the parse tree
	 */
	void enterInsertStatement(DB2Parser.InsertStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#insertStatement}.
	 * @param ctx the parse tree
	 */
	void exitInsertStatement(DB2Parser.InsertStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#valueItem}.
	 * @param ctx the parse tree
	 */
	void enterValueItem(DB2Parser.ValueItemContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#valueItem}.
	 * @param ctx the parse tree
	 */
	void exitValueItem(DB2Parser.ValueItemContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#labelStatement}.
	 * @param ctx the parse tree
	 */
	void enterLabelStatement(DB2Parser.LabelStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#labelStatement}.
	 * @param ctx the parse tree
	 */
	void exitLabelStatement(DB2Parser.LabelStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#lockTableStatement}.
	 * @param ctx the parse tree
	 */
	void enterLockTableStatement(DB2Parser.LockTableStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#lockTableStatement}.
	 * @param ctx the parse tree
	 */
	void exitLockTableStatement(DB2Parser.LockTableStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#mergeStatement}.
	 * @param ctx the parse tree
	 */
	void enterMergeStatement(DB2Parser.MergeStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#mergeStatement}.
	 * @param ctx the parse tree
	 */
	void exitMergeStatement(DB2Parser.MergeStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#openStatement}.
	 * @param ctx the parse tree
	 */
	void enterOpenStatement(DB2Parser.OpenStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#openStatement}.
	 * @param ctx the parse tree
	 */
	void exitOpenStatement(DB2Parser.OpenStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#prepareStatement}.
	 * @param ctx the parse tree
	 */
	void enterPrepareStatement(DB2Parser.PrepareStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#prepareStatement}.
	 * @param ctx the parse tree
	 */
	void exitPrepareStatement(DB2Parser.PrepareStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#refreshTableStatement}.
	 * @param ctx the parse tree
	 */
	void enterRefreshTableStatement(DB2Parser.RefreshTableStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#refreshTableStatement}.
	 * @param ctx the parse tree
	 */
	void exitRefreshTableStatement(DB2Parser.RefreshTableStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#releaseConnectionStatement}.
	 * @param ctx the parse tree
	 */
	void enterReleaseConnectionStatement(DB2Parser.ReleaseConnectionStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#releaseConnectionStatement}.
	 * @param ctx the parse tree
	 */
	void exitReleaseConnectionStatement(DB2Parser.ReleaseConnectionStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#releaseSavepointStatement}.
	 * @param ctx the parse tree
	 */
	void enterReleaseSavepointStatement(DB2Parser.ReleaseSavepointStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#releaseSavepointStatement}.
	 * @param ctx the parse tree
	 */
	void exitReleaseSavepointStatement(DB2Parser.ReleaseSavepointStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#renameStatement}.
	 * @param ctx the parse tree
	 */
	void enterRenameStatement(DB2Parser.RenameStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#renameStatement}.
	 * @param ctx the parse tree
	 */
	void exitRenameStatement(DB2Parser.RenameStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#revokeStatement}.
	 * @param ctx the parse tree
	 */
	void enterRevokeStatement(DB2Parser.RevokeStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#revokeStatement}.
	 * @param ctx the parse tree
	 */
	void exitRevokeStatement(DB2Parser.RevokeStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#rollbackStatement}.
	 * @param ctx the parse tree
	 */
	void enterRollbackStatement(DB2Parser.RollbackStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#rollbackStatement}.
	 * @param ctx the parse tree
	 */
	void exitRollbackStatement(DB2Parser.RollbackStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#savepointStatement}.
	 * @param ctx the parse tree
	 */
	void enterSavepointStatement(DB2Parser.SavepointStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#savepointStatement}.
	 * @param ctx the parse tree
	 */
	void exitSavepointStatement(DB2Parser.SavepointStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#setAssignmentStatement}.
	 * @param ctx the parse tree
	 */
	void enterSetAssignmentStatement(DB2Parser.SetAssignmentStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#setAssignmentStatement}.
	 * @param ctx the parse tree
	 */
	void exitSetAssignmentStatement(DB2Parser.SetAssignmentStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#setConnectionStatement}.
	 * @param ctx the parse tree
	 */
	void enterSetConnectionStatement(DB2Parser.SetConnectionStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#setConnectionStatement}.
	 * @param ctx the parse tree
	 */
	void exitSetConnectionStatement(DB2Parser.SetConnectionStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#setEncryptionPasswordStatement}.
	 * @param ctx the parse tree
	 */
	void enterSetEncryptionPasswordStatement(DB2Parser.SetEncryptionPasswordStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#setEncryptionPasswordStatement}.
	 * @param ctx the parse tree
	 */
	void exitSetEncryptionPasswordStatement(DB2Parser.SetEncryptionPasswordStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#setPathStatement}.
	 * @param ctx the parse tree
	 */
	void enterSetPathStatement(DB2Parser.SetPathStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#setPathStatement}.
	 * @param ctx the parse tree
	 */
	void exitSetPathStatement(DB2Parser.SetPathStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#setSchemaStatement}.
	 * @param ctx the parse tree
	 */
	void enterSetSchemaStatement(DB2Parser.SetSchemaStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#setSchemaStatement}.
	 * @param ctx the parse tree
	 */
	void exitSetSchemaStatement(DB2Parser.SetSchemaStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#setSessionTimezoneStatement}.
	 * @param ctx the parse tree
	 */
	void enterSetSessionTimezoneStatement(DB2Parser.SetSessionTimezoneStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#setSessionTimezoneStatement}.
	 * @param ctx the parse tree
	 */
	void exitSetSessionTimezoneStatement(DB2Parser.SetSessionTimezoneStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#setSpecialRegisterStatement}.
	 * @param ctx the parse tree
	 */
	void enterSetSpecialRegisterStatement(DB2Parser.SetSpecialRegisterStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#setSpecialRegisterStatement}.
	 * @param ctx the parse tree
	 */
	void exitSetSpecialRegisterStatement(DB2Parser.SetSpecialRegisterStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#signalStatement}.
	 * @param ctx the parse tree
	 */
	void enterSignalStatement(DB2Parser.SignalStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#signalStatement}.
	 * @param ctx the parse tree
	 */
	void exitSignalStatement(DB2Parser.SignalStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#transferOwnershipStatement}.
	 * @param ctx the parse tree
	 */
	void enterTransferOwnershipStatement(DB2Parser.TransferOwnershipStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#transferOwnershipStatement}.
	 * @param ctx the parse tree
	 */
	void exitTransferOwnershipStatement(DB2Parser.TransferOwnershipStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#truncateStatement}.
	 * @param ctx the parse tree
	 */
	void enterTruncateStatement(DB2Parser.TruncateStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#truncateStatement}.
	 * @param ctx the parse tree
	 */
	void exitTruncateStatement(DB2Parser.TruncateStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#updateStatement}.
	 * @param ctx the parse tree
	 */
	void enterUpdateStatement(DB2Parser.UpdateStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#updateStatement}.
	 * @param ctx the parse tree
	 */
	void exitUpdateStatement(DB2Parser.UpdateStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#valuesStatement}.
	 * @param ctx the parse tree
	 */
	void enterValuesStatement(DB2Parser.ValuesStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#valuesStatement}.
	 * @param ctx the parse tree
	 */
	void exitValuesStatement(DB2Parser.ValuesStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#valuesIntoStatement}.
	 * @param ctx the parse tree
	 */
	void enterValuesIntoStatement(DB2Parser.ValuesIntoStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#valuesIntoStatement}.
	 * @param ctx the parse tree
	 */
	void exitValuesIntoStatement(DB2Parser.ValuesIntoStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#wheneverStatement}.
	 * @param ctx the parse tree
	 */
	void enterWheneverStatement(DB2Parser.WheneverStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#wheneverStatement}.
	 * @param ctx the parse tree
	 */
	void exitWheneverStatement(DB2Parser.WheneverStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#valuesIntoTargetVariable}.
	 * @param ctx the parse tree
	 */
	void enterValuesIntoTargetVariable(DB2Parser.ValuesIntoTargetVariableContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#valuesIntoTargetVariable}.
	 * @param ctx the parse tree
	 */
	void exitValuesIntoTargetVariable(DB2Parser.ValuesIntoTargetVariableContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#ownedObject}.
	 * @param ctx the parse tree
	 */
	void enterOwnedObject(DB2Parser.OwnedObjectContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#ownedObject}.
	 * @param ctx the parse tree
	 */
	void exitOwnedObject(DB2Parser.OwnedObjectContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#newOwner}.
	 * @param ctx the parse tree
	 */
	void enterNewOwner(DB2Parser.NewOwnerContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#newOwner}.
	 * @param ctx the parse tree
	 */
	void exitNewOwner(DB2Parser.NewOwnerContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#grantCollectionStatement}.
	 * @param ctx the parse tree
	 */
	void enterGrantCollectionStatement(DB2Parser.GrantCollectionStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#grantCollectionStatement}.
	 * @param ctx the parse tree
	 */
	void exitGrantCollectionStatement(DB2Parser.GrantCollectionStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#grantDatabaseStatement}.
	 * @param ctx the parse tree
	 */
	void enterGrantDatabaseStatement(DB2Parser.GrantDatabaseStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#grantDatabaseStatement}.
	 * @param ctx the parse tree
	 */
	void exitGrantDatabaseStatement(DB2Parser.GrantDatabaseStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#grantFunctionOrProcedureStatement}.
	 * @param ctx the parse tree
	 */
	void enterGrantFunctionOrProcedureStatement(DB2Parser.GrantFunctionOrProcedureStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#grantFunctionOrProcedureStatement}.
	 * @param ctx the parse tree
	 */
	void exitGrantFunctionOrProcedureStatement(DB2Parser.GrantFunctionOrProcedureStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#grantPackageStatement}.
	 * @param ctx the parse tree
	 */
	void enterGrantPackageStatement(DB2Parser.GrantPackageStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#grantPackageStatement}.
	 * @param ctx the parse tree
	 */
	void exitGrantPackageStatement(DB2Parser.GrantPackageStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#grantPlanStatement}.
	 * @param ctx the parse tree
	 */
	void enterGrantPlanStatement(DB2Parser.GrantPlanStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#grantPlanStatement}.
	 * @param ctx the parse tree
	 */
	void exitGrantPlanStatement(DB2Parser.GrantPlanStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#grantSchemaStatement}.
	 * @param ctx the parse tree
	 */
	void enterGrantSchemaStatement(DB2Parser.GrantSchemaStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#grantSchemaStatement}.
	 * @param ctx the parse tree
	 */
	void exitGrantSchemaStatement(DB2Parser.GrantSchemaStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#grantSequenceStatement}.
	 * @param ctx the parse tree
	 */
	void enterGrantSequenceStatement(DB2Parser.GrantSequenceStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#grantSequenceStatement}.
	 * @param ctx the parse tree
	 */
	void exitGrantSequenceStatement(DB2Parser.GrantSequenceStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#grantSystemStatement}.
	 * @param ctx the parse tree
	 */
	void enterGrantSystemStatement(DB2Parser.GrantSystemStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#grantSystemStatement}.
	 * @param ctx the parse tree
	 */
	void exitGrantSystemStatement(DB2Parser.GrantSystemStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#grantTableStatement}.
	 * @param ctx the parse tree
	 */
	void enterGrantTableStatement(DB2Parser.GrantTableStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#grantTableStatement}.
	 * @param ctx the parse tree
	 */
	void exitGrantTableStatement(DB2Parser.GrantTableStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#grantTypeOrJarStatement}.
	 * @param ctx the parse tree
	 */
	void enterGrantTypeOrJarStatement(DB2Parser.GrantTypeOrJarStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#grantTypeOrJarStatement}.
	 * @param ctx the parse tree
	 */
	void exitGrantTypeOrJarStatement(DB2Parser.GrantTypeOrJarStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#grantVariableStatement}.
	 * @param ctx the parse tree
	 */
	void enterGrantVariableStatement(DB2Parser.GrantVariableStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#grantVariableStatement}.
	 * @param ctx the parse tree
	 */
	void exitGrantVariableStatement(DB2Parser.GrantVariableStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#grantUseOfStatement}.
	 * @param ctx the parse tree
	 */
	void enterGrantUseOfStatement(DB2Parser.GrantUseOfStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#grantUseOfStatement}.
	 * @param ctx the parse tree
	 */
	void exitGrantUseOfStatement(DB2Parser.GrantUseOfStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#revokeCollectionStatement}.
	 * @param ctx the parse tree
	 */
	void enterRevokeCollectionStatement(DB2Parser.RevokeCollectionStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#revokeCollectionStatement}.
	 * @param ctx the parse tree
	 */
	void exitRevokeCollectionStatement(DB2Parser.RevokeCollectionStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#revokeDatabaseStatement}.
	 * @param ctx the parse tree
	 */
	void enterRevokeDatabaseStatement(DB2Parser.RevokeDatabaseStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#revokeDatabaseStatement}.
	 * @param ctx the parse tree
	 */
	void exitRevokeDatabaseStatement(DB2Parser.RevokeDatabaseStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#revokeFunctionOrProcedureStatement}.
	 * @param ctx the parse tree
	 */
	void enterRevokeFunctionOrProcedureStatement(DB2Parser.RevokeFunctionOrProcedureStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#revokeFunctionOrProcedureStatement}.
	 * @param ctx the parse tree
	 */
	void exitRevokeFunctionOrProcedureStatement(DB2Parser.RevokeFunctionOrProcedureStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#revokePackageStatement}.
	 * @param ctx the parse tree
	 */
	void enterRevokePackageStatement(DB2Parser.RevokePackageStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#revokePackageStatement}.
	 * @param ctx the parse tree
	 */
	void exitRevokePackageStatement(DB2Parser.RevokePackageStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#revokePlanStatement}.
	 * @param ctx the parse tree
	 */
	void enterRevokePlanStatement(DB2Parser.RevokePlanStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#revokePlanStatement}.
	 * @param ctx the parse tree
	 */
	void exitRevokePlanStatement(DB2Parser.RevokePlanStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#revokeSchemaStatement}.
	 * @param ctx the parse tree
	 */
	void enterRevokeSchemaStatement(DB2Parser.RevokeSchemaStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#revokeSchemaStatement}.
	 * @param ctx the parse tree
	 */
	void exitRevokeSchemaStatement(DB2Parser.RevokeSchemaStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#revokeSequenceStatement}.
	 * @param ctx the parse tree
	 */
	void enterRevokeSequenceStatement(DB2Parser.RevokeSequenceStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#revokeSequenceStatement}.
	 * @param ctx the parse tree
	 */
	void exitRevokeSequenceStatement(DB2Parser.RevokeSequenceStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#revokeSystemStatement}.
	 * @param ctx the parse tree
	 */
	void enterRevokeSystemStatement(DB2Parser.RevokeSystemStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#revokeSystemStatement}.
	 * @param ctx the parse tree
	 */
	void exitRevokeSystemStatement(DB2Parser.RevokeSystemStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#revokeTableStatement}.
	 * @param ctx the parse tree
	 */
	void enterRevokeTableStatement(DB2Parser.RevokeTableStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#revokeTableStatement}.
	 * @param ctx the parse tree
	 */
	void exitRevokeTableStatement(DB2Parser.RevokeTableStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#revokeTypeOrJarStatement}.
	 * @param ctx the parse tree
	 */
	void enterRevokeTypeOrJarStatement(DB2Parser.RevokeTypeOrJarStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#revokeTypeOrJarStatement}.
	 * @param ctx the parse tree
	 */
	void exitRevokeTypeOrJarStatement(DB2Parser.RevokeTypeOrJarStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#revokeVariableStatement}.
	 * @param ctx the parse tree
	 */
	void enterRevokeVariableStatement(DB2Parser.RevokeVariableStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#revokeVariableStatement}.
	 * @param ctx the parse tree
	 */
	void exitRevokeVariableStatement(DB2Parser.RevokeVariableStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#revokeUseOfStatement}.
	 * @param ctx the parse tree
	 */
	void enterRevokeUseOfStatement(DB2Parser.RevokeUseOfStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#revokeUseOfStatement}.
	 * @param ctx the parse tree
	 */
	void exitRevokeUseOfStatement(DB2Parser.RevokeUseOfStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#grantUseOfTarget}.
	 * @param ctx the parse tree
	 */
	void enterGrantUseOfTarget(DB2Parser.GrantUseOfTargetContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#grantUseOfTarget}.
	 * @param ctx the parse tree
	 */
	void exitGrantUseOfTarget(DB2Parser.GrantUseOfTargetContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#grantVariableAuthority}.
	 * @param ctx the parse tree
	 */
	void enterGrantVariableAuthority(DB2Parser.GrantVariableAuthorityContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#grantVariableAuthority}.
	 * @param ctx the parse tree
	 */
	void exitGrantVariableAuthority(DB2Parser.GrantVariableAuthorityContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#grantTableAuthority}.
	 * @param ctx the parse tree
	 */
	void enterGrantTableAuthority(DB2Parser.GrantTableAuthorityContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#grantTableAuthority}.
	 * @param ctx the parse tree
	 */
	void exitGrantTableAuthority(DB2Parser.GrantTableAuthorityContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#grantSystemAuthority}.
	 * @param ctx the parse tree
	 */
	void enterGrantSystemAuthority(DB2Parser.GrantSystemAuthorityContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#grantSystemAuthority}.
	 * @param ctx the parse tree
	 */
	void exitGrantSystemAuthority(DB2Parser.GrantSystemAuthorityContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#grantSequenceAuthority}.
	 * @param ctx the parse tree
	 */
	void enterGrantSequenceAuthority(DB2Parser.GrantSequenceAuthorityContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#grantSequenceAuthority}.
	 * @param ctx the parse tree
	 */
	void exitGrantSequenceAuthority(DB2Parser.GrantSequenceAuthorityContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#grantSchemaAuthority}.
	 * @param ctx the parse tree
	 */
	void enterGrantSchemaAuthority(DB2Parser.GrantSchemaAuthorityContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#grantSchemaAuthority}.
	 * @param ctx the parse tree
	 */
	void exitGrantSchemaAuthority(DB2Parser.GrantSchemaAuthorityContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#grantPlanAuthority}.
	 * @param ctx the parse tree
	 */
	void enterGrantPlanAuthority(DB2Parser.GrantPlanAuthorityContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#grantPlanAuthority}.
	 * @param ctx the parse tree
	 */
	void exitGrantPlanAuthority(DB2Parser.GrantPlanAuthorityContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#grantPackageAuthority}.
	 * @param ctx the parse tree
	 */
	void enterGrantPackageAuthority(DB2Parser.GrantPackageAuthorityContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#grantPackageAuthority}.
	 * @param ctx the parse tree
	 */
	void exitGrantPackageAuthority(DB2Parser.GrantPackageAuthorityContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#packageSpecification}.
	 * @param ctx the parse tree
	 */
	void enterPackageSpecification(DB2Parser.PackageSpecificationContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#packageSpecification}.
	 * @param ctx the parse tree
	 */
	void exitPackageSpecification(DB2Parser.PackageSpecificationContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#functionSpecification}.
	 * @param ctx the parse tree
	 */
	void enterFunctionSpecification(DB2Parser.FunctionSpecificationContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#functionSpecification}.
	 * @param ctx the parse tree
	 */
	void exitFunctionSpecification(DB2Parser.FunctionSpecificationContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#grantee}.
	 * @param ctx the parse tree
	 */
	void enterGrantee(DB2Parser.GranteeContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#grantee}.
	 * @param ctx the parse tree
	 */
	void exitGrantee(DB2Parser.GranteeContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#withGrantOption}.
	 * @param ctx the parse tree
	 */
	void enterWithGrantOption(DB2Parser.WithGrantOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#withGrantOption}.
	 * @param ctx the parse tree
	 */
	void exitWithGrantOption(DB2Parser.WithGrantOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#revokeByOption}.
	 * @param ctx the parse tree
	 */
	void enterRevokeByOption(DB2Parser.RevokeByOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#revokeByOption}.
	 * @param ctx the parse tree
	 */
	void exitRevokeByOption(DB2Parser.RevokeByOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#revokeDependentPrivilegesOption}.
	 * @param ctx the parse tree
	 */
	void enterRevokeDependentPrivilegesOption(DB2Parser.RevokeDependentPrivilegesOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#revokeDependentPrivilegesOption}.
	 * @param ctx the parse tree
	 */
	void exitRevokeDependentPrivilegesOption(DB2Parser.RevokeDependentPrivilegesOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#grantDatabaseAuthority}.
	 * @param ctx the parse tree
	 */
	void enterGrantDatabaseAuthority(DB2Parser.GrantDatabaseAuthorityContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#grantDatabaseAuthority}.
	 * @param ctx the parse tree
	 */
	void exitGrantDatabaseAuthority(DB2Parser.GrantDatabaseAuthorityContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#statementInformation}.
	 * @param ctx the parse tree
	 */
	void enterStatementInformation(DB2Parser.StatementInformationContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#statementInformation}.
	 * @param ctx the parse tree
	 */
	void exitStatementInformation(DB2Parser.StatementInformationContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#statementInformationVariableEquate}.
	 * @param ctx the parse tree
	 */
	void enterStatementInformationVariableEquate(DB2Parser.StatementInformationVariableEquateContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#statementInformationVariableEquate}.
	 * @param ctx the parse tree
	 */
	void exitStatementInformationVariableEquate(DB2Parser.StatementInformationVariableEquateContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#statementInformationItemName}.
	 * @param ctx the parse tree
	 */
	void enterStatementInformationItemName(DB2Parser.StatementInformationItemNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#statementInformationItemName}.
	 * @param ctx the parse tree
	 */
	void exitStatementInformationItemName(DB2Parser.StatementInformationItemNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#conditionInformation}.
	 * @param ctx the parse tree
	 */
	void enterConditionInformation(DB2Parser.ConditionInformationContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#conditionInformation}.
	 * @param ctx the parse tree
	 */
	void exitConditionInformation(DB2Parser.ConditionInformationContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#conditionInformationVariableEquate}.
	 * @param ctx the parse tree
	 */
	void enterConditionInformationVariableEquate(DB2Parser.ConditionInformationVariableEquateContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#conditionInformationVariableEquate}.
	 * @param ctx the parse tree
	 */
	void exitConditionInformationVariableEquate(DB2Parser.ConditionInformationVariableEquateContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#conditionInformationItemName}.
	 * @param ctx the parse tree
	 */
	void enterConditionInformationItemName(DB2Parser.ConditionInformationItemNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#conditionInformationItemName}.
	 * @param ctx the parse tree
	 */
	void exitConditionInformationItemName(DB2Parser.ConditionInformationItemNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#connectionInformationItemName}.
	 * @param ctx the parse tree
	 */
	void enterConnectionInformationItemName(DB2Parser.ConnectionInformationItemNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#connectionInformationItemName}.
	 * @param ctx the parse tree
	 */
	void exitConnectionInformationItemName(DB2Parser.ConnectionInformationItemNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#combinedInformation}.
	 * @param ctx the parse tree
	 */
	void enterCombinedInformation(DB2Parser.CombinedInformationContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#combinedInformation}.
	 * @param ctx the parse tree
	 */
	void exitCombinedInformation(DB2Parser.CombinedInformationContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#combinedInformationOption}.
	 * @param ctx the parse tree
	 */
	void enterCombinedInformationOption(DB2Parser.CombinedInformationOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#combinedInformationOption}.
	 * @param ctx the parse tree
	 */
	void exitCombinedInformationOption(DB2Parser.CombinedInformationOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#fetchOrientation}.
	 * @param ctx the parse tree
	 */
	void enterFetchOrientation(DB2Parser.FetchOrientationContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#fetchOrientation}.
	 * @param ctx the parse tree
	 */
	void exitFetchOrientation(DB2Parser.FetchOrientationContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#rowPositioned}.
	 * @param ctx the parse tree
	 */
	void enterRowPositioned(DB2Parser.RowPositionedContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#rowPositioned}.
	 * @param ctx the parse tree
	 */
	void exitRowPositioned(DB2Parser.RowPositionedContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#rowsetPositioned}.
	 * @param ctx the parse tree
	 */
	void enterRowsetPositioned(DB2Parser.RowsetPositionedContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#rowsetPositioned}.
	 * @param ctx the parse tree
	 */
	void exitRowsetPositioned(DB2Parser.RowsetPositionedContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#singleRowFetch}.
	 * @param ctx the parse tree
	 */
	void enterSingleRowFetch(DB2Parser.SingleRowFetchContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#singleRowFetch}.
	 * @param ctx the parse tree
	 */
	void exitSingleRowFetch(DB2Parser.SingleRowFetchContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#fetchTargetVariable}.
	 * @param ctx the parse tree
	 */
	void enterFetchTargetVariable(DB2Parser.FetchTargetVariableContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#fetchTargetVariable}.
	 * @param ctx the parse tree
	 */
	void exitFetchTargetVariable(DB2Parser.FetchTargetVariableContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#multipleRowFetch}.
	 * @param ctx the parse tree
	 */
	void enterMultipleRowFetch(DB2Parser.MultipleRowFetchContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#multipleRowFetch}.
	 * @param ctx the parse tree
	 */
	void exitMultipleRowFetch(DB2Parser.MultipleRowFetchContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#multipleRowFetchForClause}.
	 * @param ctx the parse tree
	 */
	void enterMultipleRowFetchForClause(DB2Parser.MultipleRowFetchForClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#multipleRowFetchForClause}.
	 * @param ctx the parse tree
	 */
	void exitMultipleRowFetchForClause(DB2Parser.MultipleRowFetchForClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#multipleRowFetchIntoClause}.
	 * @param ctx the parse tree
	 */
	void enterMultipleRowFetchIntoClause(DB2Parser.MultipleRowFetchIntoClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#multipleRowFetchIntoClause}.
	 * @param ctx the parse tree
	 */
	void exitMultipleRowFetchIntoClause(DB2Parser.MultipleRowFetchIntoClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#explainPlanClause}.
	 * @param ctx the parse tree
	 */
	void enterExplainPlanClause(DB2Parser.ExplainPlanClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#explainPlanClause}.
	 * @param ctx the parse tree
	 */
	void exitExplainPlanClause(DB2Parser.ExplainPlanClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#explainStmtcacheClause}.
	 * @param ctx the parse tree
	 */
	void enterExplainStmtcacheClause(DB2Parser.ExplainStmtcacheClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#explainStmtcacheClause}.
	 * @param ctx the parse tree
	 */
	void exitExplainStmtcacheClause(DB2Parser.ExplainStmtcacheClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#explainPackageClause}.
	 * @param ctx the parse tree
	 */
	void enterExplainPackageClause(DB2Parser.ExplainPackageClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#explainPackageClause}.
	 * @param ctx the parse tree
	 */
	void exitExplainPackageClause(DB2Parser.ExplainPackageClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#explainStabilizedDynamicQueryClause}.
	 * @param ctx the parse tree
	 */
	void enterExplainStabilizedDynamicQueryClause(DB2Parser.ExplainStabilizedDynamicQueryClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#explainStabilizedDynamicQueryClause}.
	 * @param ctx the parse tree
	 */
	void exitExplainStabilizedDynamicQueryClause(DB2Parser.ExplainStabilizedDynamicQueryClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#packageScopeSpecification}.
	 * @param ctx the parse tree
	 */
	void enterPackageScopeSpecification(DB2Parser.PackageScopeSpecificationContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#packageScopeSpecification}.
	 * @param ctx the parse tree
	 */
	void exitPackageScopeSpecification(DB2Parser.PackageScopeSpecificationContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#collectionName}.
	 * @param ctx the parse tree
	 */
	void enterCollectionName(DB2Parser.CollectionNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#collectionName}.
	 * @param ctx the parse tree
	 */
	void exitCollectionName(DB2Parser.CollectionNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#packageScopePackageName}.
	 * @param ctx the parse tree
	 */
	void enterPackageScopePackageName(DB2Parser.PackageScopePackageNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#packageScopePackageName}.
	 * @param ctx the parse tree
	 */
	void exitPackageScopePackageName(DB2Parser.PackageScopePackageNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#versionName}.
	 * @param ctx the parse tree
	 */
	void enterVersionName(DB2Parser.VersionNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#versionName}.
	 * @param ctx the parse tree
	 */
	void exitVersionName(DB2Parser.VersionNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#sourceRowData}.
	 * @param ctx the parse tree
	 */
	void enterSourceRowData(DB2Parser.SourceRowDataContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#sourceRowData}.
	 * @param ctx the parse tree
	 */
	void exitSourceRowData(DB2Parser.SourceRowDataContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#aliasDesignation}.
	 * @param ctx the parse tree
	 */
	void enterAliasDesignation(DB2Parser.AliasDesignationContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#aliasDesignation}.
	 * @param ctx the parse tree
	 */
	void exitAliasDesignation(DB2Parser.AliasDesignationContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#dropDatabaseClause}.
	 * @param ctx the parse tree
	 */
	void enterDropDatabaseClause(DB2Parser.DropDatabaseClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#dropDatabaseClause}.
	 * @param ctx the parse tree
	 */
	void exitDropDatabaseClause(DB2Parser.DropDatabaseClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#dropSchemaClause}.
	 * @param ctx the parse tree
	 */
	void enterDropSchemaClause(DB2Parser.DropSchemaClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#dropSchemaClause}.
	 * @param ctx the parse tree
	 */
	void exitDropSchemaClause(DB2Parser.DropSchemaClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#dropFunctionClause}.
	 * @param ctx the parse tree
	 */
	void enterDropFunctionClause(DB2Parser.DropFunctionClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#dropFunctionClause}.
	 * @param ctx the parse tree
	 */
	void exitDropFunctionClause(DB2Parser.DropFunctionClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#dropIndexClause}.
	 * @param ctx the parse tree
	 */
	void enterDropIndexClause(DB2Parser.DropIndexClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#dropIndexClause}.
	 * @param ctx the parse tree
	 */
	void exitDropIndexClause(DB2Parser.DropIndexClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#dropMaskClause}.
	 * @param ctx the parse tree
	 */
	void enterDropMaskClause(DB2Parser.DropMaskClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#dropMaskClause}.
	 * @param ctx the parse tree
	 */
	void exitDropMaskClause(DB2Parser.DropMaskClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#dropPackageClause}.
	 * @param ctx the parse tree
	 */
	void enterDropPackageClause(DB2Parser.DropPackageClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#dropPackageClause}.
	 * @param ctx the parse tree
	 */
	void exitDropPackageClause(DB2Parser.DropPackageClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#dropPermissionClause}.
	 * @param ctx the parse tree
	 */
	void enterDropPermissionClause(DB2Parser.DropPermissionClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#dropPermissionClause}.
	 * @param ctx the parse tree
	 */
	void exitDropPermissionClause(DB2Parser.DropPermissionClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#dropProcedureClause}.
	 * @param ctx the parse tree
	 */
	void enterDropProcedureClause(DB2Parser.DropProcedureClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#dropProcedureClause}.
	 * @param ctx the parse tree
	 */
	void exitDropProcedureClause(DB2Parser.DropProcedureClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#dropRoleClause}.
	 * @param ctx the parse tree
	 */
	void enterDropRoleClause(DB2Parser.DropRoleClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#dropRoleClause}.
	 * @param ctx the parse tree
	 */
	void exitDropRoleClause(DB2Parser.DropRoleClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#dropSequenceClause}.
	 * @param ctx the parse tree
	 */
	void enterDropSequenceClause(DB2Parser.DropSequenceClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#dropSequenceClause}.
	 * @param ctx the parse tree
	 */
	void exitDropSequenceClause(DB2Parser.DropSequenceClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#dropStogroupClause}.
	 * @param ctx the parse tree
	 */
	void enterDropStogroupClause(DB2Parser.DropStogroupClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#dropStogroupClause}.
	 * @param ctx the parse tree
	 */
	void exitDropStogroupClause(DB2Parser.DropStogroupClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#dropSynonymClause}.
	 * @param ctx the parse tree
	 */
	void enterDropSynonymClause(DB2Parser.DropSynonymClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#dropSynonymClause}.
	 * @param ctx the parse tree
	 */
	void exitDropSynonymClause(DB2Parser.DropSynonymClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#dropTableClause}.
	 * @param ctx the parse tree
	 */
	void enterDropTableClause(DB2Parser.DropTableClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#dropTableClause}.
	 * @param ctx the parse tree
	 */
	void exitDropTableClause(DB2Parser.DropTableClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#dropTablespaceClause}.
	 * @param ctx the parse tree
	 */
	void enterDropTablespaceClause(DB2Parser.DropTablespaceClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#dropTablespaceClause}.
	 * @param ctx the parse tree
	 */
	void exitDropTablespaceClause(DB2Parser.DropTablespaceClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#dropTriggerClause}.
	 * @param ctx the parse tree
	 */
	void enterDropTriggerClause(DB2Parser.DropTriggerClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#dropTriggerClause}.
	 * @param ctx the parse tree
	 */
	void exitDropTriggerClause(DB2Parser.DropTriggerClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#dropTrustedContextClause}.
	 * @param ctx the parse tree
	 */
	void enterDropTrustedContextClause(DB2Parser.DropTrustedContextClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#dropTrustedContextClause}.
	 * @param ctx the parse tree
	 */
	void exitDropTrustedContextClause(DB2Parser.DropTrustedContextClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#dropTypeClause}.
	 * @param ctx the parse tree
	 */
	void enterDropTypeClause(DB2Parser.DropTypeClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#dropTypeClause}.
	 * @param ctx the parse tree
	 */
	void exitDropTypeClause(DB2Parser.DropTypeClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#dropVariableClause}.
	 * @param ctx the parse tree
	 */
	void enterDropVariableClause(DB2Parser.DropVariableClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#dropVariableClause}.
	 * @param ctx the parse tree
	 */
	void exitDropVariableClause(DB2Parser.DropVariableClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#dropViewClause}.
	 * @param ctx the parse tree
	 */
	void enterDropViewClause(DB2Parser.DropViewClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#dropViewClause}.
	 * @param ctx the parse tree
	 */
	void exitDropViewClause(DB2Parser.DropViewClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#packageDesignator}.
	 * @param ctx the parse tree
	 */
	void enterPackageDesignator(DB2Parser.PackageDesignatorContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#packageDesignator}.
	 * @param ctx the parse tree
	 */
	void exitPackageDesignator(DB2Parser.PackageDesignatorContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#describeUsingOption}.
	 * @param ctx the parse tree
	 */
	void enterDescribeUsingOption(DB2Parser.DescribeUsingOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#describeUsingOption}.
	 * @param ctx the parse tree
	 */
	void exitDescribeUsingOption(DB2Parser.DescribeUsingOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#declareGlobalTemporaryTableLikeClause}.
	 * @param ctx the parse tree
	 */
	void enterDeclareGlobalTemporaryTableLikeClause(DB2Parser.DeclareGlobalTemporaryTableLikeClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#declareGlobalTemporaryTableLikeClause}.
	 * @param ctx the parse tree
	 */
	void exitDeclareGlobalTemporaryTableLikeClause(DB2Parser.DeclareGlobalTemporaryTableLikeClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#onCommitClause}.
	 * @param ctx the parse tree
	 */
	void enterOnCommitClause(DB2Parser.OnCommitClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#onCommitClause}.
	 * @param ctx the parse tree
	 */
	void exitOnCommitClause(DB2Parser.OnCommitClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#loggedWithRollbackClause}.
	 * @param ctx the parse tree
	 */
	void enterLoggedWithRollbackClause(DB2Parser.LoggedWithRollbackClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#loggedWithRollbackClause}.
	 * @param ctx the parse tree
	 */
	void exitLoggedWithRollbackClause(DB2Parser.LoggedWithRollbackClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#createViewCheckOptionClause}.
	 * @param ctx the parse tree
	 */
	void enterCreateViewCheckOptionClause(DB2Parser.CreateViewCheckOptionClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#createViewCheckOptionClause}.
	 * @param ctx the parse tree
	 */
	void exitCreateViewCheckOptionClause(DB2Parser.CreateViewCheckOptionClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#trustedContextDefaultRoleClause}.
	 * @param ctx the parse tree
	 */
	void enterTrustedContextDefaultRoleClause(DB2Parser.TrustedContextDefaultRoleClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#trustedContextDefaultRoleClause}.
	 * @param ctx the parse tree
	 */
	void exitTrustedContextDefaultRoleClause(DB2Parser.TrustedContextDefaultRoleClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#trustedContextEnableDisableClause}.
	 * @param ctx the parse tree
	 */
	void enterTrustedContextEnableDisableClause(DB2Parser.TrustedContextEnableDisableClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#trustedContextEnableDisableClause}.
	 * @param ctx the parse tree
	 */
	void exitTrustedContextEnableDisableClause(DB2Parser.TrustedContextEnableDisableClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#trustedContextDefaultSecurityLabelClause}.
	 * @param ctx the parse tree
	 */
	void enterTrustedContextDefaultSecurityLabelClause(DB2Parser.TrustedContextDefaultSecurityLabelClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#trustedContextDefaultSecurityLabelClause}.
	 * @param ctx the parse tree
	 */
	void exitTrustedContextDefaultSecurityLabelClause(DB2Parser.TrustedContextDefaultSecurityLabelClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#trustedContextAttributesClause}.
	 * @param ctx the parse tree
	 */
	void enterTrustedContextAttributesClause(DB2Parser.TrustedContextAttributesClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#trustedContextAttributesClause}.
	 * @param ctx the parse tree
	 */
	void exitTrustedContextAttributesClause(DB2Parser.TrustedContextAttributesClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#trustedContextWithUseForClause}.
	 * @param ctx the parse tree
	 */
	void enterTrustedContextWithUseForClause(DB2Parser.TrustedContextWithUseForClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#trustedContextWithUseForClause}.
	 * @param ctx the parse tree
	 */
	void exitTrustedContextWithUseForClause(DB2Parser.TrustedContextWithUseForClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#trustedContextAttribute1}.
	 * @param ctx the parse tree
	 */
	void enterTrustedContextAttribute1(DB2Parser.TrustedContextAttribute1Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#trustedContextAttribute1}.
	 * @param ctx the parse tree
	 */
	void exitTrustedContextAttribute1(DB2Parser.TrustedContextAttribute1Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#trustedContextAttribute2}.
	 * @param ctx the parse tree
	 */
	void enterTrustedContextAttribute2(DB2Parser.TrustedContextAttribute2Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#trustedContextAttribute2}.
	 * @param ctx the parse tree
	 */
	void exitTrustedContextAttribute2(DB2Parser.TrustedContextAttribute2Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#trustedContextUseFor}.
	 * @param ctx the parse tree
	 */
	void enterTrustedContextUseFor(DB2Parser.TrustedContextUseForContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#trustedContextUseFor}.
	 * @param ctx the parse tree
	 */
	void exitTrustedContextUseFor(DB2Parser.TrustedContextUseForContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#userOptions}.
	 * @param ctx the parse tree
	 */
	void enterUserOptions(DB2Parser.UserOptionsContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#userOptions}.
	 * @param ctx the parse tree
	 */
	void exitUserOptions(DB2Parser.UserOptionsContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#triggerDefinition}.
	 * @param ctx the parse tree
	 */
	void enterTriggerDefinition(DB2Parser.TriggerDefinitionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#triggerDefinition}.
	 * @param ctx the parse tree
	 */
	void exitTriggerDefinition(DB2Parser.TriggerDefinitionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#triggerActivationTime}.
	 * @param ctx the parse tree
	 */
	void enterTriggerActivationTime(DB2Parser.TriggerActivationTimeContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#triggerActivationTime}.
	 * @param ctx the parse tree
	 */
	void exitTriggerActivationTime(DB2Parser.TriggerActivationTimeContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#triggerEvent}.
	 * @param ctx the parse tree
	 */
	void enterTriggerEvent(DB2Parser.TriggerEventContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#triggerEvent}.
	 * @param ctx the parse tree
	 */
	void exitTriggerEvent(DB2Parser.TriggerEventContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#triggerGranularity}.
	 * @param ctx the parse tree
	 */
	void enterTriggerGranularity(DB2Parser.TriggerGranularityContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#triggerGranularity}.
	 * @param ctx the parse tree
	 */
	void exitTriggerGranularity(DB2Parser.TriggerGranularityContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#triggeredAction}.
	 * @param ctx the parse tree
	 */
	void enterTriggeredAction(DB2Parser.TriggeredActionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#triggeredAction}.
	 * @param ctx the parse tree
	 */
	void exitTriggeredAction(DB2Parser.TriggeredActionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#sqlTriggerBody}.
	 * @param ctx the parse tree
	 */
	void enterSqlTriggerBody(DB2Parser.SqlTriggerBodyContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#sqlTriggerBody}.
	 * @param ctx the parse tree
	 */
	void exitSqlTriggerBody(DB2Parser.SqlTriggerBodyContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#triggeredSqlStatement}.
	 * @param ctx the parse tree
	 */
	void enterTriggeredSqlStatement(DB2Parser.TriggeredSqlStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#triggeredSqlStatement}.
	 * @param ctx the parse tree
	 */
	void exitTriggeredSqlStatement(DB2Parser.TriggeredSqlStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#triggerDefinitionOption}.
	 * @param ctx the parse tree
	 */
	void enterTriggerDefinitionOption(DB2Parser.TriggerDefinitionOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#triggerDefinitionOption}.
	 * @param ctx the parse tree
	 */
	void exitTriggerDefinitionOption(DB2Parser.TriggerDefinitionOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#createTableInClause}.
	 * @param ctx the parse tree
	 */
	void enterCreateTableInClause(DB2Parser.CreateTableInClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#createTableInClause}.
	 * @param ctx the parse tree
	 */
	void exitCreateTableInClause(DB2Parser.CreateTableInClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#customVolatileClause}.
	 * @param ctx the parse tree
	 */
	void enterCustomVolatileClause(DB2Parser.CustomVolatileClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#customVolatileClause}.
	 * @param ctx the parse tree
	 */
	void exitCustomVolatileClause(DB2Parser.CustomVolatileClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#createTableColumnDefinition}.
	 * @param ctx the parse tree
	 */
	void enterCreateTableColumnDefinition(DB2Parser.CreateTableColumnDefinitionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#createTableColumnDefinition}.
	 * @param ctx the parse tree
	 */
	void exitCreateTableColumnDefinition(DB2Parser.CreateTableColumnDefinitionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#editprocClause}.
	 * @param ctx the parse tree
	 */
	void enterEditprocClause(DB2Parser.EditprocClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#editprocClause}.
	 * @param ctx the parse tree
	 */
	void exitEditprocClause(DB2Parser.EditprocClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#validprocClause}.
	 * @param ctx the parse tree
	 */
	void enterValidprocClause(DB2Parser.ValidprocClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#validprocClause}.
	 * @param ctx the parse tree
	 */
	void exitValidprocClause(DB2Parser.ValidprocClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#auditClause}.
	 * @param ctx the parse tree
	 */
	void enterAuditClause(DB2Parser.AuditClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#auditClause}.
	 * @param ctx the parse tree
	 */
	void exitAuditClause(DB2Parser.AuditClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#obidClause}.
	 * @param ctx the parse tree
	 */
	void enterObidClause(DB2Parser.ObidClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#obidClause}.
	 * @param ctx the parse tree
	 */
	void exitObidClause(DB2Parser.ObidClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#dataCaptureClause}.
	 * @param ctx the parse tree
	 */
	void enterDataCaptureClause(DB2Parser.DataCaptureClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#dataCaptureClause}.
	 * @param ctx the parse tree
	 */
	void exitDataCaptureClause(DB2Parser.DataCaptureClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#restrictOnDropClause}.
	 * @param ctx the parse tree
	 */
	void enterRestrictOnDropClause(DB2Parser.RestrictOnDropClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#restrictOnDropClause}.
	 * @param ctx the parse tree
	 */
	void exitRestrictOnDropClause(DB2Parser.RestrictOnDropClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#ccsidClause1}.
	 * @param ctx the parse tree
	 */
	void enterCcsidClause1(DB2Parser.CcsidClause1Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#ccsidClause1}.
	 * @param ctx the parse tree
	 */
	void exitCcsidClause1(DB2Parser.CcsidClause1Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#ccsidClause2}.
	 * @param ctx the parse tree
	 */
	void enterCcsidClause2(DB2Parser.CcsidClause2Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#ccsidClause2}.
	 * @param ctx the parse tree
	 */
	void exitCcsidClause2(DB2Parser.CcsidClause2Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#cardinalityClause}.
	 * @param ctx the parse tree
	 */
	void enterCardinalityClause(DB2Parser.CardinalityClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#cardinalityClause}.
	 * @param ctx the parse tree
	 */
	void exitCardinalityClause(DB2Parser.CardinalityClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#appendClause}.
	 * @param ctx the parse tree
	 */
	void enterAppendClause(DB2Parser.AppendClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#appendClause}.
	 * @param ctx the parse tree
	 */
	void exitAppendClause(DB2Parser.AppendClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#memberClause}.
	 * @param ctx the parse tree
	 */
	void enterMemberClause(DB2Parser.MemberClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#memberClause}.
	 * @param ctx the parse tree
	 */
	void exitMemberClause(DB2Parser.MemberClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#trackmodClause}.
	 * @param ctx the parse tree
	 */
	void enterTrackmodClause(DB2Parser.TrackmodClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#trackmodClause}.
	 * @param ctx the parse tree
	 */
	void exitTrackmodClause(DB2Parser.TrackmodClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#pagenumClause}.
	 * @param ctx the parse tree
	 */
	void enterPagenumClause(DB2Parser.PagenumClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#pagenumClause}.
	 * @param ctx the parse tree
	 */
	void exitPagenumClause(DB2Parser.PagenumClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#fieldprocClause}.
	 * @param ctx the parse tree
	 */
	void enterFieldprocClause(DB2Parser.FieldprocClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#fieldprocClause}.
	 * @param ctx the parse tree
	 */
	void exitFieldprocClause(DB2Parser.FieldprocClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#asSecurityLabelClause}.
	 * @param ctx the parse tree
	 */
	void enterAsSecurityLabelClause(DB2Parser.AsSecurityLabelClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#asSecurityLabelClause}.
	 * @param ctx the parse tree
	 */
	void exitAsSecurityLabelClause(DB2Parser.AsSecurityLabelClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#implicitlyHiddenClause}.
	 * @param ctx the parse tree
	 */
	void enterImplicitlyHiddenClause(DB2Parser.ImplicitlyHiddenClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#implicitlyHiddenClause}.
	 * @param ctx the parse tree
	 */
	void exitImplicitlyHiddenClause(DB2Parser.ImplicitlyHiddenClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#inlineLengthClause}.
	 * @param ctx the parse tree
	 */
	void enterInlineLengthClause(DB2Parser.InlineLengthClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#inlineLengthClause}.
	 * @param ctx the parse tree
	 */
	void exitInlineLengthClause(DB2Parser.InlineLengthClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#copyOptions}.
	 * @param ctx the parse tree
	 */
	void enterCopyOptions(DB2Parser.CopyOptionsContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#copyOptions}.
	 * @param ctx the parse tree
	 */
	void exitCopyOptions(DB2Parser.CopyOptionsContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#copyOptionIdentity}.
	 * @param ctx the parse tree
	 */
	void enterCopyOptionIdentity(DB2Parser.CopyOptionIdentityContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#copyOptionIdentity}.
	 * @param ctx the parse tree
	 */
	void exitCopyOptionIdentity(DB2Parser.CopyOptionIdentityContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#copyOptionRowChangeTimestamp}.
	 * @param ctx the parse tree
	 */
	void enterCopyOptionRowChangeTimestamp(DB2Parser.CopyOptionRowChangeTimestampContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#copyOptionRowChangeTimestamp}.
	 * @param ctx the parse tree
	 */
	void exitCopyOptionRowChangeTimestamp(DB2Parser.CopyOptionRowChangeTimestampContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#copyOptionColumnDefaults}.
	 * @param ctx the parse tree
	 */
	void enterCopyOptionColumnDefaults(DB2Parser.CopyOptionColumnDefaultsContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#copyOptionColumnDefaults}.
	 * @param ctx the parse tree
	 */
	void exitCopyOptionColumnDefaults(DB2Parser.CopyOptionColumnDefaultsContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#copyOptionXmlTypeModifiers}.
	 * @param ctx the parse tree
	 */
	void enterCopyOptionXmlTypeModifiers(DB2Parser.CopyOptionXmlTypeModifiersContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#copyOptionXmlTypeModifiers}.
	 * @param ctx the parse tree
	 */
	void exitCopyOptionXmlTypeModifiers(DB2Parser.CopyOptionXmlTypeModifiersContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#asResultTable}.
	 * @param ctx the parse tree
	 */
	void enterAsResultTable(DB2Parser.AsResultTableContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#asResultTable}.
	 * @param ctx the parse tree
	 */
	void exitAsResultTable(DB2Parser.AsResultTableContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#declareGlobalTemporaryTableAsResultTable}.
	 * @param ctx the parse tree
	 */
	void enterDeclareGlobalTemporaryTableAsResultTable(DB2Parser.DeclareGlobalTemporaryTableAsResultTableContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#declareGlobalTemporaryTableAsResultTable}.
	 * @param ctx the parse tree
	 */
	void exitDeclareGlobalTemporaryTableAsResultTable(DB2Parser.DeclareGlobalTemporaryTableAsResultTableContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#createTableMaterializedQueryDefinition}.
	 * @param ctx the parse tree
	 */
	void enterCreateTableMaterializedQueryDefinition(DB2Parser.CreateTableMaterializedQueryDefinitionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#createTableMaterializedQueryDefinition}.
	 * @param ctx the parse tree
	 */
	void exitCreateTableMaterializedQueryDefinition(DB2Parser.CreateTableMaterializedQueryDefinitionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#createTableColumnConstraint}.
	 * @param ctx the parse tree
	 */
	void enterCreateTableColumnConstraint(DB2Parser.CreateTableColumnConstraintContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#createTableColumnConstraint}.
	 * @param ctx the parse tree
	 */
	void exitCreateTableColumnConstraint(DB2Parser.CreateTableColumnConstraintContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#organizationClause}.
	 * @param ctx the parse tree
	 */
	void enterOrganizationClause(DB2Parser.OrganizationClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#organizationClause}.
	 * @param ctx the parse tree
	 */
	void exitOrganizationClause(DB2Parser.OrganizationClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#createGlobalTemporaryTableColumnDefinition}.
	 * @param ctx the parse tree
	 */
	void enterCreateGlobalTemporaryTableColumnDefinition(DB2Parser.CreateGlobalTemporaryTableColumnDefinitionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#createGlobalTemporaryTableColumnDefinition}.
	 * @param ctx the parse tree
	 */
	void exitCreateGlobalTemporaryTableColumnDefinition(DB2Parser.CreateGlobalTemporaryTableColumnDefinitionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#declareGlobalTemporaryTableColumnDefinition}.
	 * @param ctx the parse tree
	 */
	void enterDeclareGlobalTemporaryTableColumnDefinition(DB2Parser.DeclareGlobalTemporaryTableColumnDefinitionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#declareGlobalTemporaryTableColumnDefinition}.
	 * @param ctx the parse tree
	 */
	void exitDeclareGlobalTemporaryTableColumnDefinition(DB2Parser.DeclareGlobalTemporaryTableColumnDefinitionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#parameterDeclaration1}.
	 * @param ctx the parse tree
	 */
	void enterParameterDeclaration1(DB2Parser.ParameterDeclaration1Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#parameterDeclaration1}.
	 * @param ctx the parse tree
	 */
	void exitParameterDeclaration1(DB2Parser.ParameterDeclaration1Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#parameterDeclaration2}.
	 * @param ctx the parse tree
	 */
	void enterParameterDeclaration2(DB2Parser.ParameterDeclaration2Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#parameterDeclaration2}.
	 * @param ctx the parse tree
	 */
	void exitParameterDeclaration2(DB2Parser.ParameterDeclaration2Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#parameterDeclaration3}.
	 * @param ctx the parse tree
	 */
	void enterParameterDeclaration3(DB2Parser.ParameterDeclaration3Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#parameterDeclaration3}.
	 * @param ctx the parse tree
	 */
	void exitParameterDeclaration3(DB2Parser.ParameterDeclaration3Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#createFunctionStatementExternalScalarOptions}.
	 * @param ctx the parse tree
	 */
	void enterCreateFunctionStatementExternalScalarOptions(DB2Parser.CreateFunctionStatementExternalScalarOptionsContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#createFunctionStatementExternalScalarOptions}.
	 * @param ctx the parse tree
	 */
	void exitCreateFunctionStatementExternalScalarOptions(DB2Parser.CreateFunctionStatementExternalScalarOptionsContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#externalNameOption1}.
	 * @param ctx the parse tree
	 */
	void enterExternalNameOption1(DB2Parser.ExternalNameOption1Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#externalNameOption1}.
	 * @param ctx the parse tree
	 */
	void exitExternalNameOption1(DB2Parser.ExternalNameOption1Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#externalNameOption2}.
	 * @param ctx the parse tree
	 */
	void enterExternalNameOption2(DB2Parser.ExternalNameOption2Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#externalNameOption2}.
	 * @param ctx the parse tree
	 */
	void exitExternalNameOption2(DB2Parser.ExternalNameOption2Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#dynamicResultSetOption}.
	 * @param ctx the parse tree
	 */
	void enterDynamicResultSetOption(DB2Parser.DynamicResultSetOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#dynamicResultSetOption}.
	 * @param ctx the parse tree
	 */
	void exitDynamicResultSetOption(DB2Parser.DynamicResultSetOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#languageOption1}.
	 * @param ctx the parse tree
	 */
	void enterLanguageOption1(DB2Parser.LanguageOption1Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#languageOption1}.
	 * @param ctx the parse tree
	 */
	void exitLanguageOption1(DB2Parser.LanguageOption1Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#languageOption2}.
	 * @param ctx the parse tree
	 */
	void enterLanguageOption2(DB2Parser.LanguageOption2Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#languageOption2}.
	 * @param ctx the parse tree
	 */
	void exitLanguageOption2(DB2Parser.LanguageOption2Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#languageOption3}.
	 * @param ctx the parse tree
	 */
	void enterLanguageOption3(DB2Parser.LanguageOption3Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#languageOption3}.
	 * @param ctx the parse tree
	 */
	void exitLanguageOption3(DB2Parser.LanguageOption3Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#languageOption4}.
	 * @param ctx the parse tree
	 */
	void enterLanguageOption4(DB2Parser.LanguageOption4Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#languageOption4}.
	 * @param ctx the parse tree
	 */
	void exitLanguageOption4(DB2Parser.LanguageOption4Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#languageOption5}.
	 * @param ctx the parse tree
	 */
	void enterLanguageOption5(DB2Parser.LanguageOption5Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#languageOption5}.
	 * @param ctx the parse tree
	 */
	void exitLanguageOption5(DB2Parser.LanguageOption5Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#parameterStyleOption1}.
	 * @param ctx the parse tree
	 */
	void enterParameterStyleOption1(DB2Parser.ParameterStyleOption1Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#parameterStyleOption1}.
	 * @param ctx the parse tree
	 */
	void exitParameterStyleOption1(DB2Parser.ParameterStyleOption1Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#parameterStyleOption2}.
	 * @param ctx the parse tree
	 */
	void enterParameterStyleOption2(DB2Parser.ParameterStyleOption2Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#parameterStyleOption2}.
	 * @param ctx the parse tree
	 */
	void exitParameterStyleOption2(DB2Parser.ParameterStyleOption2Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#parameterStyleOption3}.
	 * @param ctx the parse tree
	 */
	void enterParameterStyleOption3(DB2Parser.ParameterStyleOption3Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#parameterStyleOption3}.
	 * @param ctx the parse tree
	 */
	void exitParameterStyleOption3(DB2Parser.ParameterStyleOption3Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#deterministicOption}.
	 * @param ctx the parse tree
	 */
	void enterDeterministicOption(DB2Parser.DeterministicOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#deterministicOption}.
	 * @param ctx the parse tree
	 */
	void exitDeterministicOption(DB2Parser.DeterministicOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#fencedOption}.
	 * @param ctx the parse tree
	 */
	void enterFencedOption(DB2Parser.FencedOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#fencedOption}.
	 * @param ctx the parse tree
	 */
	void exitFencedOption(DB2Parser.FencedOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#nullInputOption1}.
	 * @param ctx the parse tree
	 */
	void enterNullInputOption1(DB2Parser.NullInputOption1Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#nullInputOption1}.
	 * @param ctx the parse tree
	 */
	void exitNullInputOption1(DB2Parser.NullInputOption1Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#nullInputOption2}.
	 * @param ctx the parse tree
	 */
	void enterNullInputOption2(DB2Parser.NullInputOption2Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#nullInputOption2}.
	 * @param ctx the parse tree
	 */
	void exitNullInputOption2(DB2Parser.NullInputOption2Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#nullInputOption3}.
	 * @param ctx the parse tree
	 */
	void enterNullInputOption3(DB2Parser.NullInputOption3Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#nullInputOption3}.
	 * @param ctx the parse tree
	 */
	void exitNullInputOption3(DB2Parser.NullInputOption3Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#nullInputOption4}.
	 * @param ctx the parse tree
	 */
	void enterNullInputOption4(DB2Parser.NullInputOption4Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#nullInputOption4}.
	 * @param ctx the parse tree
	 */
	void exitNullInputOption4(DB2Parser.NullInputOption4Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#debugOption}.
	 * @param ctx the parse tree
	 */
	void enterDebugOption(DB2Parser.DebugOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#debugOption}.
	 * @param ctx the parse tree
	 */
	void exitDebugOption(DB2Parser.DebugOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#sqlDataOption1}.
	 * @param ctx the parse tree
	 */
	void enterSqlDataOption1(DB2Parser.SqlDataOption1Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#sqlDataOption1}.
	 * @param ctx the parse tree
	 */
	void exitSqlDataOption1(DB2Parser.SqlDataOption1Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#sqlDataOption2}.
	 * @param ctx the parse tree
	 */
	void enterSqlDataOption2(DB2Parser.SqlDataOption2Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#sqlDataOption2}.
	 * @param ctx the parse tree
	 */
	void exitSqlDataOption2(DB2Parser.SqlDataOption2Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#sqlDataOption3}.
	 * @param ctx the parse tree
	 */
	void enterSqlDataOption3(DB2Parser.SqlDataOption3Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#sqlDataOption3}.
	 * @param ctx the parse tree
	 */
	void exitSqlDataOption3(DB2Parser.SqlDataOption3Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#sqlDataOption4}.
	 * @param ctx the parse tree
	 */
	void enterSqlDataOption4(DB2Parser.SqlDataOption4Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#sqlDataOption4}.
	 * @param ctx the parse tree
	 */
	void exitSqlDataOption4(DB2Parser.SqlDataOption4Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#externalActionOption}.
	 * @param ctx the parse tree
	 */
	void enterExternalActionOption(DB2Parser.ExternalActionOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#externalActionOption}.
	 * @param ctx the parse tree
	 */
	void exitExternalActionOption(DB2Parser.ExternalActionOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#packagePathOption}.
	 * @param ctx the parse tree
	 */
	void enterPackagePathOption(DB2Parser.PackagePathOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#packagePathOption}.
	 * @param ctx the parse tree
	 */
	void exitPackagePathOption(DB2Parser.PackagePathOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#scratchpadOption}.
	 * @param ctx the parse tree
	 */
	void enterScratchpadOption(DB2Parser.ScratchpadOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#scratchpadOption}.
	 * @param ctx the parse tree
	 */
	void exitScratchpadOption(DB2Parser.ScratchpadOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#finalCallOption}.
	 * @param ctx the parse tree
	 */
	void enterFinalCallOption(DB2Parser.FinalCallOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#finalCallOption}.
	 * @param ctx the parse tree
	 */
	void exitFinalCallOption(DB2Parser.FinalCallOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#parallelOption1}.
	 * @param ctx the parse tree
	 */
	void enterParallelOption1(DB2Parser.ParallelOption1Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#parallelOption1}.
	 * @param ctx the parse tree
	 */
	void exitParallelOption1(DB2Parser.ParallelOption1Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#parallelOption2}.
	 * @param ctx the parse tree
	 */
	void enterParallelOption2(DB2Parser.ParallelOption2Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#parallelOption2}.
	 * @param ctx the parse tree
	 */
	void exitParallelOption2(DB2Parser.ParallelOption2Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#dbinfoOption}.
	 * @param ctx the parse tree
	 */
	void enterDbinfoOption(DB2Parser.DbinfoOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#dbinfoOption}.
	 * @param ctx the parse tree
	 */
	void exitDbinfoOption(DB2Parser.DbinfoOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#cardinalityOption}.
	 * @param ctx the parse tree
	 */
	void enterCardinalityOption(DB2Parser.CardinalityOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#cardinalityOption}.
	 * @param ctx the parse tree
	 */
	void exitCardinalityOption(DB2Parser.CardinalityOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#collectionIdOption}.
	 * @param ctx the parse tree
	 */
	void enterCollectionIdOption(DB2Parser.CollectionIdOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#collectionIdOption}.
	 * @param ctx the parse tree
	 */
	void exitCollectionIdOption(DB2Parser.CollectionIdOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#wlmEnvironmentOption1}.
	 * @param ctx the parse tree
	 */
	void enterWlmEnvironmentOption1(DB2Parser.WlmEnvironmentOption1Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#wlmEnvironmentOption1}.
	 * @param ctx the parse tree
	 */
	void exitWlmEnvironmentOption1(DB2Parser.WlmEnvironmentOption1Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#wlmEnvironmentOption2}.
	 * @param ctx the parse tree
	 */
	void enterWlmEnvironmentOption2(DB2Parser.WlmEnvironmentOption2Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#wlmEnvironmentOption2}.
	 * @param ctx the parse tree
	 */
	void exitWlmEnvironmentOption2(DB2Parser.WlmEnvironmentOption2Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#wlmEnvironmentOption3}.
	 * @param ctx the parse tree
	 */
	void enterWlmEnvironmentOption3(DB2Parser.WlmEnvironmentOption3Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#wlmEnvironmentOption3}.
	 * @param ctx the parse tree
	 */
	void exitWlmEnvironmentOption3(DB2Parser.WlmEnvironmentOption3Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#asuTimeOption}.
	 * @param ctx the parse tree
	 */
	void enterAsuTimeOption(DB2Parser.AsuTimeOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#asuTimeOption}.
	 * @param ctx the parse tree
	 */
	void exitAsuTimeOption(DB2Parser.AsuTimeOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#stayResidentOption}.
	 * @param ctx the parse tree
	 */
	void enterStayResidentOption(DB2Parser.StayResidentOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#stayResidentOption}.
	 * @param ctx the parse tree
	 */
	void exitStayResidentOption(DB2Parser.StayResidentOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#programTypeOption}.
	 * @param ctx the parse tree
	 */
	void enterProgramTypeOption(DB2Parser.ProgramTypeOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#programTypeOption}.
	 * @param ctx the parse tree
	 */
	void exitProgramTypeOption(DB2Parser.ProgramTypeOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#securityOption}.
	 * @param ctx the parse tree
	 */
	void enterSecurityOption(DB2Parser.SecurityOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#securityOption}.
	 * @param ctx the parse tree
	 */
	void exitSecurityOption(DB2Parser.SecurityOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#stopAfterFailureOption}.
	 * @param ctx the parse tree
	 */
	void enterStopAfterFailureOption(DB2Parser.StopAfterFailureOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#stopAfterFailureOption}.
	 * @param ctx the parse tree
	 */
	void exitStopAfterFailureOption(DB2Parser.StopAfterFailureOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#runOptionsOption}.
	 * @param ctx the parse tree
	 */
	void enterRunOptionsOption(DB2Parser.RunOptionsOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#runOptionsOption}.
	 * @param ctx the parse tree
	 */
	void exitRunOptionsOption(DB2Parser.RunOptionsOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#commitOnReturnOption}.
	 * @param ctx the parse tree
	 */
	void enterCommitOnReturnOption(DB2Parser.CommitOnReturnOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#commitOnReturnOption}.
	 * @param ctx the parse tree
	 */
	void exitCommitOnReturnOption(DB2Parser.CommitOnReturnOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#specialRegistersOption}.
	 * @param ctx the parse tree
	 */
	void enterSpecialRegistersOption(DB2Parser.SpecialRegistersOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#specialRegistersOption}.
	 * @param ctx the parse tree
	 */
	void exitSpecialRegistersOption(DB2Parser.SpecialRegistersOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#specialRegistersOption2}.
	 * @param ctx the parse tree
	 */
	void enterSpecialRegistersOption2(DB2Parser.SpecialRegistersOption2Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#specialRegistersOption2}.
	 * @param ctx the parse tree
	 */
	void exitSpecialRegistersOption2(DB2Parser.SpecialRegistersOption2Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#dispatchOption}.
	 * @param ctx the parse tree
	 */
	void enterDispatchOption(DB2Parser.DispatchOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#dispatchOption}.
	 * @param ctx the parse tree
	 */
	void exitDispatchOption(DB2Parser.DispatchOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#securedOption}.
	 * @param ctx the parse tree
	 */
	void enterSecuredOption(DB2Parser.SecuredOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#securedOption}.
	 * @param ctx the parse tree
	 */
	void exitSecuredOption(DB2Parser.SecuredOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#specificNameOption1}.
	 * @param ctx the parse tree
	 */
	void enterSpecificNameOption1(DB2Parser.SpecificNameOption1Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#specificNameOption1}.
	 * @param ctx the parse tree
	 */
	void exitSpecificNameOption1(DB2Parser.SpecificNameOption1Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#specificNameOption2}.
	 * @param ctx the parse tree
	 */
	void enterSpecificNameOption2(DB2Parser.SpecificNameOption2Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#specificNameOption2}.
	 * @param ctx the parse tree
	 */
	void exitSpecificNameOption2(DB2Parser.SpecificNameOption2Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#parameterOption1}.
	 * @param ctx the parse tree
	 */
	void enterParameterOption1(DB2Parser.ParameterOption1Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#parameterOption1}.
	 * @param ctx the parse tree
	 */
	void exitParameterOption1(DB2Parser.ParameterOption1Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#parameterOption2}.
	 * @param ctx the parse tree
	 */
	void enterParameterOption2(DB2Parser.ParameterOption2Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#parameterOption2}.
	 * @param ctx the parse tree
	 */
	void exitParameterOption2(DB2Parser.ParameterOption2Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#createFunctionStatementExternalTableOptions}.
	 * @param ctx the parse tree
	 */
	void enterCreateFunctionStatementExternalTableOptions(DB2Parser.CreateFunctionStatementExternalTableOptionsContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#createFunctionStatementExternalTableOptions}.
	 * @param ctx the parse tree
	 */
	void exitCreateFunctionStatementExternalTableOptions(DB2Parser.CreateFunctionStatementExternalTableOptionsContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#createFunctionStatementSourcedOptions}.
	 * @param ctx the parse tree
	 */
	void enterCreateFunctionStatementSourcedOptions(DB2Parser.CreateFunctionStatementSourcedOptionsContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#createFunctionStatementSourcedOptions}.
	 * @param ctx the parse tree
	 */
	void exitCreateFunctionStatementSourcedOptions(DB2Parser.CreateFunctionStatementSourcedOptionsContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#inlineSqlScalarFunctionDefinition}.
	 * @param ctx the parse tree
	 */
	void enterInlineSqlScalarFunctionDefinition(DB2Parser.InlineSqlScalarFunctionDefinitionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#inlineSqlScalarFunctionDefinition}.
	 * @param ctx the parse tree
	 */
	void exitInlineSqlScalarFunctionDefinition(DB2Parser.InlineSqlScalarFunctionDefinitionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#createFunctionStatementInlineSqlScalarOptions}.
	 * @param ctx the parse tree
	 */
	void enterCreateFunctionStatementInlineSqlScalarOptions(DB2Parser.CreateFunctionStatementInlineSqlScalarOptionsContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#createFunctionStatementInlineSqlScalarOptions}.
	 * @param ctx the parse tree
	 */
	void exitCreateFunctionStatementInlineSqlScalarOptions(DB2Parser.CreateFunctionStatementInlineSqlScalarOptionsContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#compiledSqlScalarFunctionDefinition}.
	 * @param ctx the parse tree
	 */
	void enterCompiledSqlScalarFunctionDefinition(DB2Parser.CompiledSqlScalarFunctionDefinitionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#compiledSqlScalarFunctionDefinition}.
	 * @param ctx the parse tree
	 */
	void exitCompiledSqlScalarFunctionDefinition(DB2Parser.CompiledSqlScalarFunctionDefinitionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#createFunctionStatementCompiledSqlScalarOptions}.
	 * @param ctx the parse tree
	 */
	void enterCreateFunctionStatementCompiledSqlScalarOptions(DB2Parser.CreateFunctionStatementCompiledSqlScalarOptionsContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#createFunctionStatementCompiledSqlScalarOptions}.
	 * @param ctx the parse tree
	 */
	void exitCreateFunctionStatementCompiledSqlScalarOptions(DB2Parser.CreateFunctionStatementCompiledSqlScalarOptionsContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#sqlTableFunctionDefinition}.
	 * @param ctx the parse tree
	 */
	void enterSqlTableFunctionDefinition(DB2Parser.SqlTableFunctionDefinitionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#sqlTableFunctionDefinition}.
	 * @param ctx the parse tree
	 */
	void exitSqlTableFunctionDefinition(DB2Parser.SqlTableFunctionDefinitionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#createFunctionStatementSqlTableOptions}.
	 * @param ctx the parse tree
	 */
	void enterCreateFunctionStatementSqlTableOptions(DB2Parser.CreateFunctionStatementSqlTableOptionsContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#createFunctionStatementSqlTableOptions}.
	 * @param ctx the parse tree
	 */
	void exitCreateFunctionStatementSqlTableOptions(DB2Parser.CreateFunctionStatementSqlTableOptionsContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#sequenceAlias}.
	 * @param ctx the parse tree
	 */
	void enterSequenceAlias(DB2Parser.SequenceAliasContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#sequenceAlias}.
	 * @param ctx the parse tree
	 */
	void exitSequenceAlias(DB2Parser.SequenceAliasContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#tableAlias}.
	 * @param ctx the parse tree
	 */
	void enterTableAlias(DB2Parser.TableAliasContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#tableAlias}.
	 * @param ctx the parse tree
	 */
	void exitTableAlias(DB2Parser.TableAliasContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#authorization}.
	 * @param ctx the parse tree
	 */
	void enterAuthorization(DB2Parser.AuthorizationContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#authorization}.
	 * @param ctx the parse tree
	 */
	void exitAuthorization(DB2Parser.AuthorizationContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#searchedDelete}.
	 * @param ctx the parse tree
	 */
	void enterSearchedDelete(DB2Parser.SearchedDeleteContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#searchedDelete}.
	 * @param ctx the parse tree
	 */
	void exitSearchedDelete(DB2Parser.SearchedDeleteContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#positionedDelete}.
	 * @param ctx the parse tree
	 */
	void enterPositionedDelete(DB2Parser.PositionedDeleteContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#positionedDelete}.
	 * @param ctx the parse tree
	 */
	void exitPositionedDelete(DB2Parser.PositionedDeleteContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#searchedUpdate}.
	 * @param ctx the parse tree
	 */
	void enterSearchedUpdate(DB2Parser.SearchedUpdateContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#searchedUpdate}.
	 * @param ctx the parse tree
	 */
	void exitSearchedUpdate(DB2Parser.SearchedUpdateContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#positionedUpdate}.
	 * @param ctx the parse tree
	 */
	void enterPositionedUpdate(DB2Parser.PositionedUpdateContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#positionedUpdate}.
	 * @param ctx the parse tree
	 */
	void exitPositionedUpdate(DB2Parser.PositionedUpdateContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#sourceValues}.
	 * @param ctx the parse tree
	 */
	void enterSourceValues(DB2Parser.SourceValuesContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#sourceValues}.
	 * @param ctx the parse tree
	 */
	void exitSourceValues(DB2Parser.SourceValuesContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#valuesSingleRow}.
	 * @param ctx the parse tree
	 */
	void enterValuesSingleRow(DB2Parser.ValuesSingleRowContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#valuesSingleRow}.
	 * @param ctx the parse tree
	 */
	void exitValuesSingleRow(DB2Parser.ValuesSingleRowContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#valuesMultipleRow}.
	 * @param ctx the parse tree
	 */
	void enterValuesMultipleRow(DB2Parser.ValuesMultipleRowContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#valuesMultipleRow}.
	 * @param ctx the parse tree
	 */
	void exitValuesMultipleRow(DB2Parser.ValuesMultipleRowContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#matchingCondition}.
	 * @param ctx the parse tree
	 */
	void enterMatchingCondition(DB2Parser.MatchingConditionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#matchingCondition}.
	 * @param ctx the parse tree
	 */
	void exitMatchingCondition(DB2Parser.MatchingConditionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#modificationOperation}.
	 * @param ctx the parse tree
	 */
	void enterModificationOperation(DB2Parser.ModificationOperationContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#modificationOperation}.
	 * @param ctx the parse tree
	 */
	void exitModificationOperation(DB2Parser.ModificationOperationContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#assignmentClause}.
	 * @param ctx the parse tree
	 */
	void enterAssignmentClause(DB2Parser.AssignmentClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#assignmentClause}.
	 * @param ctx the parse tree
	 */
	void exitAssignmentClause(DB2Parser.AssignmentClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#setAssignmentClause}.
	 * @param ctx the parse tree
	 */
	void enterSetAssignmentClause(DB2Parser.SetAssignmentClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#setAssignmentClause}.
	 * @param ctx the parse tree
	 */
	void exitSetAssignmentClause(DB2Parser.SetAssignmentClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#setAssignmentTargetVariable}.
	 * @param ctx the parse tree
	 */
	void enterSetAssignmentTargetVariable(DB2Parser.SetAssignmentTargetVariableContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#setAssignmentTargetVariable}.
	 * @param ctx the parse tree
	 */
	void exitSetAssignmentTargetVariable(DB2Parser.SetAssignmentTargetVariableContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#updateOperation}.
	 * @param ctx the parse tree
	 */
	void enterUpdateOperation(DB2Parser.UpdateOperationContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#updateOperation}.
	 * @param ctx the parse tree
	 */
	void exitUpdateOperation(DB2Parser.UpdateOperationContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#deleteOperation}.
	 * @param ctx the parse tree
	 */
	void enterDeleteOperation(DB2Parser.DeleteOperationContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#deleteOperation}.
	 * @param ctx the parse tree
	 */
	void exitDeleteOperation(DB2Parser.DeleteOperationContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#insertOperation}.
	 * @param ctx the parse tree
	 */
	void enterInsertOperation(DB2Parser.InsertOperationContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#insertOperation}.
	 * @param ctx the parse tree
	 */
	void exitInsertOperation(DB2Parser.InsertOperationContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#signalInformation}.
	 * @param ctx the parse tree
	 */
	void enterSignalInformation(DB2Parser.SignalInformationContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#signalInformation}.
	 * @param ctx the parse tree
	 */
	void exitSignalInformation(DB2Parser.SignalInformationContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#valuesList1}.
	 * @param ctx the parse tree
	 */
	void enterValuesList1(DB2Parser.ValuesList1Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#valuesList1}.
	 * @param ctx the parse tree
	 */
	void exitValuesList1(DB2Parser.ValuesList1Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#valuesList2}.
	 * @param ctx the parse tree
	 */
	void enterValuesList2(DB2Parser.ValuesList2Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#valuesList2}.
	 * @param ctx the parse tree
	 */
	void exitValuesList2(DB2Parser.ValuesList2Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#valuesList3}.
	 * @param ctx the parse tree
	 */
	void enterValuesList3(DB2Parser.ValuesList3Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#valuesList3}.
	 * @param ctx the parse tree
	 */
	void exitValuesList3(DB2Parser.ValuesList3Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#valuesList4}.
	 * @param ctx the parse tree
	 */
	void enterValuesList4(DB2Parser.ValuesList4Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#valuesList4}.
	 * @param ctx the parse tree
	 */
	void exitValuesList4(DB2Parser.ValuesList4Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#includeColumns}.
	 * @param ctx the parse tree
	 */
	void enterIncludeColumns(DB2Parser.IncludeColumnsContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#includeColumns}.
	 * @param ctx the parse tree
	 */
	void exitIncludeColumns(DB2Parser.IncludeColumnsContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#multipleRowInsert}.
	 * @param ctx the parse tree
	 */
	void enterMultipleRowInsert(DB2Parser.MultipleRowInsertContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#multipleRowInsert}.
	 * @param ctx the parse tree
	 */
	void exitMultipleRowInsert(DB2Parser.MultipleRowInsertContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#regenerateClause}.
	 * @param ctx the parse tree
	 */
	void enterRegenerateClause(DB2Parser.RegenerateClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#regenerateClause}.
	 * @param ctx the parse tree
	 */
	void exitRegenerateClause(DB2Parser.RegenerateClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#alterIndexOptions}.
	 * @param ctx the parse tree
	 */
	void enterAlterIndexOptions(DB2Parser.AlterIndexOptionsContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#alterIndexOptions}.
	 * @param ctx the parse tree
	 */
	void exitAlterIndexOptions(DB2Parser.AlterIndexOptionsContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#bufferpoolOption}.
	 * @param ctx the parse tree
	 */
	void enterBufferpoolOption(DB2Parser.BufferpoolOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#bufferpoolOption}.
	 * @param ctx the parse tree
	 */
	void exitBufferpoolOption(DB2Parser.BufferpoolOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#closeOption}.
	 * @param ctx the parse tree
	 */
	void enterCloseOption(DB2Parser.CloseOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#closeOption}.
	 * @param ctx the parse tree
	 */
	void exitCloseOption(DB2Parser.CloseOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#copyOption}.
	 * @param ctx the parse tree
	 */
	void enterCopyOption(DB2Parser.CopyOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#copyOption}.
	 * @param ctx the parse tree
	 */
	void exitCopyOption(DB2Parser.CopyOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#dssizeOption}.
	 * @param ctx the parse tree
	 */
	void enterDssizeOption(DB2Parser.DssizeOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#dssizeOption}.
	 * @param ctx the parse tree
	 */
	void exitDssizeOption(DB2Parser.DssizeOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#piecesizeOption}.
	 * @param ctx the parse tree
	 */
	void enterPiecesizeOption(DB2Parser.PiecesizeOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#piecesizeOption}.
	 * @param ctx the parse tree
	 */
	void exitPiecesizeOption(DB2Parser.PiecesizeOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#clusterOption}.
	 * @param ctx the parse tree
	 */
	void enterClusterOption(DB2Parser.ClusterOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#clusterOption}.
	 * @param ctx the parse tree
	 */
	void exitClusterOption(DB2Parser.ClusterOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#paddedOption}.
	 * @param ctx the parse tree
	 */
	void enterPaddedOption(DB2Parser.PaddedOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#paddedOption}.
	 * @param ctx the parse tree
	 */
	void exitPaddedOption(DB2Parser.PaddedOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#compressOption}.
	 * @param ctx the parse tree
	 */
	void enterCompressOption(DB2Parser.CompressOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#compressOption}.
	 * @param ctx the parse tree
	 */
	void exitCompressOption(DB2Parser.CompressOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#defineOption}.
	 * @param ctx the parse tree
	 */
	void enterDefineOption(DB2Parser.DefineOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#defineOption}.
	 * @param ctx the parse tree
	 */
	void exitDefineOption(DB2Parser.DefineOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#locksizeOption}.
	 * @param ctx the parse tree
	 */
	void enterLocksizeOption(DB2Parser.LocksizeOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#locksizeOption}.
	 * @param ctx the parse tree
	 */
	void exitLocksizeOption(DB2Parser.LocksizeOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#lockmaxOption}.
	 * @param ctx the parse tree
	 */
	void enterLockmaxOption(DB2Parser.LockmaxOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#lockmaxOption}.
	 * @param ctx the parse tree
	 */
	void exitLockmaxOption(DB2Parser.LockmaxOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#enableDisableOption}.
	 * @param ctx the parse tree
	 */
	void enterEnableDisableOption(DB2Parser.EnableDisableOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#enableDisableOption}.
	 * @param ctx the parse tree
	 */
	void exitEnableDisableOption(DB2Parser.EnableDisableOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#loggedOption}.
	 * @param ctx the parse tree
	 */
	void enterLoggedOption(DB2Parser.LoggedOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#loggedOption}.
	 * @param ctx the parse tree
	 */
	void exitLoggedOption(DB2Parser.LoggedOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#notAtomicPhrase}.
	 * @param ctx the parse tree
	 */
	void enterNotAtomicPhrase(DB2Parser.NotAtomicPhraseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#notAtomicPhrase}.
	 * @param ctx the parse tree
	 */
	void exitNotAtomicPhrase(DB2Parser.NotAtomicPhraseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#alterIndexPartitionOptions}.
	 * @param ctx the parse tree
	 */
	void enterAlterIndexPartitionOptions(DB2Parser.AlterIndexPartitionOptionsContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#alterIndexPartitionOptions}.
	 * @param ctx the parse tree
	 */
	void exitAlterIndexPartitionOptions(DB2Parser.AlterIndexPartitionOptionsContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#usingSpecification1}.
	 * @param ctx the parse tree
	 */
	void enterUsingSpecification1(DB2Parser.UsingSpecification1Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#usingSpecification1}.
	 * @param ctx the parse tree
	 */
	void exitUsingSpecification1(DB2Parser.UsingSpecification1Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#freeSpecification}.
	 * @param ctx the parse tree
	 */
	void enterFreeSpecification(DB2Parser.FreeSpecificationContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#freeSpecification}.
	 * @param ctx the parse tree
	 */
	void exitFreeSpecification(DB2Parser.FreeSpecificationContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#gbpcacheSpecification}.
	 * @param ctx the parse tree
	 */
	void enterGbpcacheSpecification(DB2Parser.GbpcacheSpecificationContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#gbpcacheSpecification}.
	 * @param ctx the parse tree
	 */
	void exitGbpcacheSpecification(DB2Parser.GbpcacheSpecificationContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#partitionElement}.
	 * @param ctx the parse tree
	 */
	void enterPartitionElement(DB2Parser.PartitionElementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#partitionElement}.
	 * @param ctx the parse tree
	 */
	void exitPartitionElement(DB2Parser.PartitionElementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#applCompatValue}.
	 * @param ctx the parse tree
	 */
	void enterApplCompatValue(DB2Parser.ApplCompatValueContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#applCompatValue}.
	 * @param ctx the parse tree
	 */
	void exitApplCompatValue(DB2Parser.ApplCompatValueContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#functionLevel}.
	 * @param ctx the parse tree
	 */
	void enterFunctionLevel(DB2Parser.FunctionLevelContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#functionLevel}.
	 * @param ctx the parse tree
	 */
	void exitFunctionLevel(DB2Parser.FunctionLevelContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#functionParameterType}.
	 * @param ctx the parse tree
	 */
	void enterFunctionParameterType(DB2Parser.FunctionParameterTypeContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#functionParameterType}.
	 * @param ctx the parse tree
	 */
	void exitFunctionParameterType(DB2Parser.FunctionParameterTypeContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#functionDataType}.
	 * @param ctx the parse tree
	 */
	void enterFunctionDataType(DB2Parser.FunctionDataTypeContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#functionDataType}.
	 * @param ctx the parse tree
	 */
	void exitFunctionDataType(DB2Parser.FunctionDataTypeContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#functionBuiltInType}.
	 * @param ctx the parse tree
	 */
	void enterFunctionBuiltInType(DB2Parser.FunctionBuiltInTypeContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#functionBuiltInType}.
	 * @param ctx the parse tree
	 */
	void exitFunctionBuiltInType(DB2Parser.FunctionBuiltInTypeContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#procedureBuiltinType}.
	 * @param ctx the parse tree
	 */
	void enterProcedureBuiltinType(DB2Parser.ProcedureBuiltinTypeContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#procedureBuiltinType}.
	 * @param ctx the parse tree
	 */
	void exitProcedureBuiltinType(DB2Parser.ProcedureBuiltinTypeContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#createTypeArrayBuiltinType}.
	 * @param ctx the parse tree
	 */
	void enterCreateTypeArrayBuiltinType(DB2Parser.CreateTypeArrayBuiltinTypeContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#createTypeArrayBuiltinType}.
	 * @param ctx the parse tree
	 */
	void exitCreateTypeArrayBuiltinType(DB2Parser.CreateTypeArrayBuiltinTypeContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#createTypeArrayBuiltinType2}.
	 * @param ctx the parse tree
	 */
	void enterCreateTypeArrayBuiltinType2(DB2Parser.CreateTypeArrayBuiltinType2Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#createTypeArrayBuiltinType2}.
	 * @param ctx the parse tree
	 */
	void exitCreateTypeArrayBuiltinType2(DB2Parser.CreateTypeArrayBuiltinType2Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#createVariableBuiltInType}.
	 * @param ctx the parse tree
	 */
	void enterCreateVariableBuiltInType(DB2Parser.CreateVariableBuiltInTypeContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#createVariableBuiltInType}.
	 * @param ctx the parse tree
	 */
	void exitCreateVariableBuiltInType(DB2Parser.CreateVariableBuiltInTypeContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#sourceDataType}.
	 * @param ctx the parse tree
	 */
	void enterSourceDataType(DB2Parser.SourceDataTypeContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#sourceDataType}.
	 * @param ctx the parse tree
	 */
	void exitSourceDataType(DB2Parser.SourceDataTypeContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#functionExternalOptionList}.
	 * @param ctx the parse tree
	 */
	void enterFunctionExternalOptionList(DB2Parser.FunctionExternalOptionListContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#functionExternalOptionList}.
	 * @param ctx the parse tree
	 */
	void exitFunctionExternalOptionList(DB2Parser.FunctionExternalOptionListContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#functionCompiledSqlScalarOptionList}.
	 * @param ctx the parse tree
	 */
	void enterFunctionCompiledSqlScalarOptionList(DB2Parser.FunctionCompiledSqlScalarOptionListContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#functionCompiledSqlScalarOptionList}.
	 * @param ctx the parse tree
	 */
	void exitFunctionCompiledSqlScalarOptionList(DB2Parser.FunctionCompiledSqlScalarOptionListContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#functionInlineSqlScalarOptionList}.
	 * @param ctx the parse tree
	 */
	void enterFunctionInlineSqlScalarOptionList(DB2Parser.FunctionInlineSqlScalarOptionListContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#functionInlineSqlScalarOptionList}.
	 * @param ctx the parse tree
	 */
	void exitFunctionInlineSqlScalarOptionList(DB2Parser.FunctionInlineSqlScalarOptionListContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#functionSqlTableOptionList}.
	 * @param ctx the parse tree
	 */
	void enterFunctionSqlTableOptionList(DB2Parser.FunctionSqlTableOptionListContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#functionSqlTableOptionList}.
	 * @param ctx the parse tree
	 */
	void exitFunctionSqlTableOptionList(DB2Parser.FunctionSqlTableOptionListContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#procedureOptionList}.
	 * @param ctx the parse tree
	 */
	void enterProcedureOptionList(DB2Parser.ProcedureOptionListContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#procedureOptionList}.
	 * @param ctx the parse tree
	 */
	void exitProcedureOptionList(DB2Parser.ProcedureOptionListContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#createProcedureOptionList}.
	 * @param ctx the parse tree
	 */
	void enterCreateProcedureOptionList(DB2Parser.CreateProcedureOptionListContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#createProcedureOptionList}.
	 * @param ctx the parse tree
	 */
	void exitCreateProcedureOptionList(DB2Parser.CreateProcedureOptionListContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#procedureSQLPLOptionList}.
	 * @param ctx the parse tree
	 */
	void enterProcedureSQLPLOptionList(DB2Parser.ProcedureSQLPLOptionListContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#procedureSQLPLOptionList}.
	 * @param ctx the parse tree
	 */
	void exitProcedureSQLPLOptionList(DB2Parser.ProcedureSQLPLOptionListContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#versionOption}.
	 * @param ctx the parse tree
	 */
	void enterVersionOption(DB2Parser.VersionOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#versionOption}.
	 * @param ctx the parse tree
	 */
	void exitVersionOption(DB2Parser.VersionOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#commitOnReturnOptionSQLPL}.
	 * @param ctx the parse tree
	 */
	void enterCommitOnReturnOptionSQLPL(DB2Parser.CommitOnReturnOptionSQLPLContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#commitOnReturnOptionSQLPL}.
	 * @param ctx the parse tree
	 */
	void exitCommitOnReturnOptionSQLPL(DB2Parser.CommitOnReturnOptionSQLPLContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#schemaQualifierOption}.
	 * @param ctx the parse tree
	 */
	void enterSchemaQualifierOption(DB2Parser.SchemaQualifierOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#schemaQualifierOption}.
	 * @param ctx the parse tree
	 */
	void exitSchemaQualifierOption(DB2Parser.SchemaQualifierOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#currentDataOption}.
	 * @param ctx the parse tree
	 */
	void enterCurrentDataOption(DB2Parser.CurrentDataOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#currentDataOption}.
	 * @param ctx the parse tree
	 */
	void exitCurrentDataOption(DB2Parser.CurrentDataOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#immediateWriteOption}.
	 * @param ctx the parse tree
	 */
	void enterImmediateWriteOption(DB2Parser.ImmediateWriteOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#immediateWriteOption}.
	 * @param ctx the parse tree
	 */
	void exitImmediateWriteOption(DB2Parser.ImmediateWriteOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#explainOption}.
	 * @param ctx the parse tree
	 */
	void enterExplainOption(DB2Parser.ExplainOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#explainOption}.
	 * @param ctx the parse tree
	 */
	void exitExplainOption(DB2Parser.ExplainOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#reoptOption}.
	 * @param ctx the parse tree
	 */
	void enterReoptOption(DB2Parser.ReoptOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#reoptOption}.
	 * @param ctx the parse tree
	 */
	void exitReoptOption(DB2Parser.ReoptOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#packageOwnerOption}.
	 * @param ctx the parse tree
	 */
	void enterPackageOwnerOption(DB2Parser.PackageOwnerOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#packageOwnerOption}.
	 * @param ctx the parse tree
	 */
	void exitPackageOwnerOption(DB2Parser.PackageOwnerOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#deferPrepareOption}.
	 * @param ctx the parse tree
	 */
	void enterDeferPrepareOption(DB2Parser.DeferPrepareOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#deferPrepareOption}.
	 * @param ctx the parse tree
	 */
	void exitDeferPrepareOption(DB2Parser.DeferPrepareOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#degreeOption}.
	 * @param ctx the parse tree
	 */
	void enterDegreeOption(DB2Parser.DegreeOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#degreeOption}.
	 * @param ctx the parse tree
	 */
	void exitDegreeOption(DB2Parser.DegreeOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#dynamicRulesOption}.
	 * @param ctx the parse tree
	 */
	void enterDynamicRulesOption(DB2Parser.DynamicRulesOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#dynamicRulesOption}.
	 * @param ctx the parse tree
	 */
	void exitDynamicRulesOption(DB2Parser.DynamicRulesOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#concurrentAccessOption}.
	 * @param ctx the parse tree
	 */
	void enterConcurrentAccessOption(DB2Parser.ConcurrentAccessOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#concurrentAccessOption}.
	 * @param ctx the parse tree
	 */
	void exitConcurrentAccessOption(DB2Parser.ConcurrentAccessOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#applicationEncodingOption}.
	 * @param ctx the parse tree
	 */
	void enterApplicationEncodingOption(DB2Parser.ApplicationEncodingOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#applicationEncodingOption}.
	 * @param ctx the parse tree
	 */
	void exitApplicationEncodingOption(DB2Parser.ApplicationEncodingOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#isolationLevelOption}.
	 * @param ctx the parse tree
	 */
	void enterIsolationLevelOption(DB2Parser.IsolationLevelOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#isolationLevelOption}.
	 * @param ctx the parse tree
	 */
	void exitIsolationLevelOption(DB2Parser.IsolationLevelOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#keepDynamicOption}.
	 * @param ctx the parse tree
	 */
	void enterKeepDynamicOption(DB2Parser.KeepDynamicOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#keepDynamicOption}.
	 * @param ctx the parse tree
	 */
	void exitKeepDynamicOption(DB2Parser.KeepDynamicOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#opthintOption}.
	 * @param ctx the parse tree
	 */
	void enterOpthintOption(DB2Parser.OpthintOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#opthintOption}.
	 * @param ctx the parse tree
	 */
	void exitOpthintOption(DB2Parser.OpthintOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#sqlPathOption}.
	 * @param ctx the parse tree
	 */
	void enterSqlPathOption(DB2Parser.SqlPathOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#sqlPathOption}.
	 * @param ctx the parse tree
	 */
	void exitSqlPathOption(DB2Parser.SqlPathOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#sqlPathOptionItem}.
	 * @param ctx the parse tree
	 */
	void enterSqlPathOptionItem(DB2Parser.SqlPathOptionItemContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#sqlPathOptionItem}.
	 * @param ctx the parse tree
	 */
	void exitSqlPathOptionItem(DB2Parser.SqlPathOptionItemContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#queryAccelerationOption}.
	 * @param ctx the parse tree
	 */
	void enterQueryAccelerationOption(DB2Parser.QueryAccelerationOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#queryAccelerationOption}.
	 * @param ctx the parse tree
	 */
	void exitQueryAccelerationOption(DB2Parser.QueryAccelerationOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#queryAccelerationOptionItem}.
	 * @param ctx the parse tree
	 */
	void enterQueryAccelerationOptionItem(DB2Parser.QueryAccelerationOptionItemContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#queryAccelerationOptionItem}.
	 * @param ctx the parse tree
	 */
	void exitQueryAccelerationOptionItem(DB2Parser.QueryAccelerationOptionItemContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#getAccelArchiveOption}.
	 * @param ctx the parse tree
	 */
	void enterGetAccelArchiveOption(DB2Parser.GetAccelArchiveOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#getAccelArchiveOption}.
	 * @param ctx the parse tree
	 */
	void exitGetAccelArchiveOption(DB2Parser.GetAccelArchiveOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#accelerationOption}.
	 * @param ctx the parse tree
	 */
	void enterAccelerationOption(DB2Parser.AccelerationOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#accelerationOption}.
	 * @param ctx the parse tree
	 */
	void exitAccelerationOption(DB2Parser.AccelerationOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#releaseAtOption}.
	 * @param ctx the parse tree
	 */
	void enterReleaseAtOption(DB2Parser.ReleaseAtOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#releaseAtOption}.
	 * @param ctx the parse tree
	 */
	void exitReleaseAtOption(DB2Parser.ReleaseAtOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#businessTimeSensitiveOption}.
	 * @param ctx the parse tree
	 */
	void enterBusinessTimeSensitiveOption(DB2Parser.BusinessTimeSensitiveOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#businessTimeSensitiveOption}.
	 * @param ctx the parse tree
	 */
	void exitBusinessTimeSensitiveOption(DB2Parser.BusinessTimeSensitiveOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#systemTimeSensitiveOption}.
	 * @param ctx the parse tree
	 */
	void enterSystemTimeSensitiveOption(DB2Parser.SystemTimeSensitiveOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#systemTimeSensitiveOption}.
	 * @param ctx the parse tree
	 */
	void exitSystemTimeSensitiveOption(DB2Parser.SystemTimeSensitiveOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#archiveSensitiveOption}.
	 * @param ctx the parse tree
	 */
	void enterArchiveSensitiveOption(DB2Parser.ArchiveSensitiveOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#archiveSensitiveOption}.
	 * @param ctx the parse tree
	 */
	void exitArchiveSensitiveOption(DB2Parser.ArchiveSensitiveOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#applcompatOption}.
	 * @param ctx the parse tree
	 */
	void enterApplcompatOption(DB2Parser.ApplcompatOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#applcompatOption}.
	 * @param ctx the parse tree
	 */
	void exitApplcompatOption(DB2Parser.ApplcompatOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#validateOption}.
	 * @param ctx the parse tree
	 */
	void enterValidateOption(DB2Parser.ValidateOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#validateOption}.
	 * @param ctx the parse tree
	 */
	void exitValidateOption(DB2Parser.ValidateOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#roundingOption}.
	 * @param ctx the parse tree
	 */
	void enterRoundingOption(DB2Parser.RoundingOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#roundingOption}.
	 * @param ctx the parse tree
	 */
	void exitRoundingOption(DB2Parser.RoundingOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#roundingOptionItem}.
	 * @param ctx the parse tree
	 */
	void enterRoundingOptionItem(DB2Parser.RoundingOptionItemContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#roundingOptionItem}.
	 * @param ctx the parse tree
	 */
	void exitRoundingOptionItem(DB2Parser.RoundingOptionItemContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#dateFormatOption}.
	 * @param ctx the parse tree
	 */
	void enterDateFormatOption(DB2Parser.DateFormatOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#dateFormatOption}.
	 * @param ctx the parse tree
	 */
	void exitDateFormatOption(DB2Parser.DateFormatOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#dateTimeFormatOptionItem}.
	 * @param ctx the parse tree
	 */
	void enterDateTimeFormatOptionItem(DB2Parser.DateTimeFormatOptionItemContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#dateTimeFormatOptionItem}.
	 * @param ctx the parse tree
	 */
	void exitDateTimeFormatOptionItem(DB2Parser.DateTimeFormatOptionItemContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#timeFormatOption}.
	 * @param ctx the parse tree
	 */
	void enterTimeFormatOption(DB2Parser.TimeFormatOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#timeFormatOption}.
	 * @param ctx the parse tree
	 */
	void exitTimeFormatOption(DB2Parser.TimeFormatOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#decimalOption}.
	 * @param ctx the parse tree
	 */
	void enterDecimalOption(DB2Parser.DecimalOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#decimalOption}.
	 * @param ctx the parse tree
	 */
	void exitDecimalOption(DB2Parser.DecimalOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#forUpdateOption}.
	 * @param ctx the parse tree
	 */
	void enterForUpdateOption(DB2Parser.ForUpdateOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#forUpdateOption}.
	 * @param ctx the parse tree
	 */
	void exitForUpdateOption(DB2Parser.ForUpdateOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#concentrateStatementsOption}.
	 * @param ctx the parse tree
	 */
	void enterConcentrateStatementsOption(DB2Parser.ConcentrateStatementsOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#concentrateStatementsOption}.
	 * @param ctx the parse tree
	 */
	void exitConcentrateStatementsOption(DB2Parser.ConcentrateStatementsOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#acceleratorOption}.
	 * @param ctx the parse tree
	 */
	void enterAcceleratorOption(DB2Parser.AcceleratorOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#acceleratorOption}.
	 * @param ctx the parse tree
	 */
	void exitAcceleratorOption(DB2Parser.AcceleratorOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#procedureDataType}.
	 * @param ctx the parse tree
	 */
	void enterProcedureDataType(DB2Parser.ProcedureDataTypeContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#procedureDataType}.
	 * @param ctx the parse tree
	 */
	void exitProcedureDataType(DB2Parser.ProcedureDataTypeContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#alterSequenceOptionList}.
	 * @param ctx the parse tree
	 */
	void enterAlterSequenceOptionList(DB2Parser.AlterSequenceOptionListContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#alterSequenceOptionList}.
	 * @param ctx the parse tree
	 */
	void exitAlterSequenceOptionList(DB2Parser.AlterSequenceOptionListContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#createSequenceOptionList}.
	 * @param ctx the parse tree
	 */
	void enterCreateSequenceOptionList(DB2Parser.CreateSequenceOptionListContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#createSequenceOptionList}.
	 * @param ctx the parse tree
	 */
	void exitCreateSequenceOptionList(DB2Parser.CreateSequenceOptionListContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#asTypeOption}.
	 * @param ctx the parse tree
	 */
	void enterAsTypeOption(DB2Parser.AsTypeOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#asTypeOption}.
	 * @param ctx the parse tree
	 */
	void exitAsTypeOption(DB2Parser.AsTypeOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#startOption}.
	 * @param ctx the parse tree
	 */
	void enterStartOption(DB2Parser.StartOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#startOption}.
	 * @param ctx the parse tree
	 */
	void exitStartOption(DB2Parser.StartOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#restartOption}.
	 * @param ctx the parse tree
	 */
	void enterRestartOption(DB2Parser.RestartOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#restartOption}.
	 * @param ctx the parse tree
	 */
	void exitRestartOption(DB2Parser.RestartOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#incrementOption}.
	 * @param ctx the parse tree
	 */
	void enterIncrementOption(DB2Parser.IncrementOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#incrementOption}.
	 * @param ctx the parse tree
	 */
	void exitIncrementOption(DB2Parser.IncrementOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#minvalueOption}.
	 * @param ctx the parse tree
	 */
	void enterMinvalueOption(DB2Parser.MinvalueOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#minvalueOption}.
	 * @param ctx the parse tree
	 */
	void exitMinvalueOption(DB2Parser.MinvalueOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#maxvalueOption}.
	 * @param ctx the parse tree
	 */
	void enterMaxvalueOption(DB2Parser.MaxvalueOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#maxvalueOption}.
	 * @param ctx the parse tree
	 */
	void exitMaxvalueOption(DB2Parser.MaxvalueOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#cycleOption}.
	 * @param ctx the parse tree
	 */
	void enterCycleOption(DB2Parser.CycleOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#cycleOption}.
	 * @param ctx the parse tree
	 */
	void exitCycleOption(DB2Parser.CycleOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#cacheOption}.
	 * @param ctx the parse tree
	 */
	void enterCacheOption(DB2Parser.CacheOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#cacheOption}.
	 * @param ctx the parse tree
	 */
	void exitCacheOption(DB2Parser.CacheOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#orderOption}.
	 * @param ctx the parse tree
	 */
	void enterOrderOption(DB2Parser.OrderOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#orderOption}.
	 * @param ctx the parse tree
	 */
	void exitOrderOption(DB2Parser.OrderOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#keyLabelOption}.
	 * @param ctx the parse tree
	 */
	void enterKeyLabelOption(DB2Parser.KeyLabelOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#keyLabelOption}.
	 * @param ctx the parse tree
	 */
	void exitKeyLabelOption(DB2Parser.KeyLabelOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#dataclasOption}.
	 * @param ctx the parse tree
	 */
	void enterDataclasOption(DB2Parser.DataclasOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#dataclasOption}.
	 * @param ctx the parse tree
	 */
	void exitDataclasOption(DB2Parser.DataclasOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#mgmtclasOption}.
	 * @param ctx the parse tree
	 */
	void enterMgmtclasOption(DB2Parser.MgmtclasOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#mgmtclasOption}.
	 * @param ctx the parse tree
	 */
	void exitMgmtclasOption(DB2Parser.MgmtclasOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#storclasOption}.
	 * @param ctx the parse tree
	 */
	void enterStorclasOption(DB2Parser.StorclasOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#storclasOption}.
	 * @param ctx the parse tree
	 */
	void exitStorclasOption(DB2Parser.StorclasOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#alterStogroupOptionList}.
	 * @param ctx the parse tree
	 */
	void enterAlterStogroupOptionList(DB2Parser.AlterStogroupOptionListContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#alterStogroupOptionList}.
	 * @param ctx the parse tree
	 */
	void exitAlterStogroupOptionList(DB2Parser.AlterStogroupOptionListContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#alterTableOptionList}.
	 * @param ctx the parse tree
	 */
	void enterAlterTableOptionList(DB2Parser.AlterTableOptionListContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#alterTableOptionList}.
	 * @param ctx the parse tree
	 */
	void exitAlterTableOptionList(DB2Parser.AlterTableOptionListContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#alterTablespaceOptionList}.
	 * @param ctx the parse tree
	 */
	void enterAlterTablespaceOptionList(DB2Parser.AlterTablespaceOptionListContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#alterTablespaceOptionList}.
	 * @param ctx the parse tree
	 */
	void exitAlterTablespaceOptionList(DB2Parser.AlterTablespaceOptionListContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#createTablespaceOptionList}.
	 * @param ctx the parse tree
	 */
	void enterCreateTablespaceOptionList(DB2Parser.CreateTablespaceOptionListContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#createTablespaceOptionList}.
	 * @param ctx the parse tree
	 */
	void exitCreateTablespaceOptionList(DB2Parser.CreateTablespaceOptionListContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#trustedContextOptionList}.
	 * @param ctx the parse tree
	 */
	void enterTrustedContextOptionList(DB2Parser.TrustedContextOptionListContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#trustedContextOptionList}.
	 * @param ctx the parse tree
	 */
	void exitTrustedContextOptionList(DB2Parser.TrustedContextOptionListContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#databaseOptionList}.
	 * @param ctx the parse tree
	 */
	void enterDatabaseOptionList(DB2Parser.DatabaseOptionListContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#databaseOptionList}.
	 * @param ctx the parse tree
	 */
	void exitDatabaseOptionList(DB2Parser.DatabaseOptionListContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#createIndexOptionList}.
	 * @param ctx the parse tree
	 */
	void enterCreateIndexOptionList(DB2Parser.CreateIndexOptionListContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#createIndexOptionList}.
	 * @param ctx the parse tree
	 */
	void exitCreateIndexOptionList(DB2Parser.CreateIndexOptionListContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#createLobTablespaceOptionList}.
	 * @param ctx the parse tree
	 */
	void enterCreateLobTablespaceOptionList(DB2Parser.CreateLobTablespaceOptionListContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#createLobTablespaceOptionList}.
	 * @param ctx the parse tree
	 */
	void exitCreateLobTablespaceOptionList(DB2Parser.CreateLobTablespaceOptionListContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#inDatabaseOption}.
	 * @param ctx the parse tree
	 */
	void enterInDatabaseOption(DB2Parser.InDatabaseOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#inDatabaseOption}.
	 * @param ctx the parse tree
	 */
	void exitInDatabaseOption(DB2Parser.InDatabaseOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#segsizeOption}.
	 * @param ctx the parse tree
	 */
	void enterSegsizeOption(DB2Parser.SegsizeOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#segsizeOption}.
	 * @param ctx the parse tree
	 */
	void exitSegsizeOption(DB2Parser.SegsizeOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#numpartsOption}.
	 * @param ctx the parse tree
	 */
	void enterNumpartsOption(DB2Parser.NumpartsOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#numpartsOption}.
	 * @param ctx the parse tree
	 */
	void exitNumpartsOption(DB2Parser.NumpartsOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#partitionByGrowthSpecification}.
	 * @param ctx the parse tree
	 */
	void enterPartitionByGrowthSpecification(DB2Parser.PartitionByGrowthSpecificationContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#partitionByGrowthSpecification}.
	 * @param ctx the parse tree
	 */
	void exitPartitionByGrowthSpecification(DB2Parser.PartitionByGrowthSpecificationContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#partitionByRangeSpecification}.
	 * @param ctx the parse tree
	 */
	void enterPartitionByRangeSpecification(DB2Parser.PartitionByRangeSpecificationContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#partitionByRangeSpecification}.
	 * @param ctx the parse tree
	 */
	void exitPartitionByRangeSpecification(DB2Parser.PartitionByRangeSpecificationContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#partitionByRangePartitionPhrase}.
	 * @param ctx the parse tree
	 */
	void enterPartitionByRangePartitionPhrase(DB2Parser.PartitionByRangePartitionPhraseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#partitionByRangePartitionPhrase}.
	 * @param ctx the parse tree
	 */
	void exitPartitionByRangePartitionPhrase(DB2Parser.PartitionByRangePartitionPhraseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#insertAlgorithmOption}.
	 * @param ctx the parse tree
	 */
	void enterInsertAlgorithmOption(DB2Parser.InsertAlgorithmOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#insertAlgorithmOption}.
	 * @param ctx the parse tree
	 */
	void exitInsertAlgorithmOption(DB2Parser.InsertAlgorithmOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#maxrowsOption}.
	 * @param ctx the parse tree
	 */
	void enterMaxrowsOption(DB2Parser.MaxrowsOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#maxrowsOption}.
	 * @param ctx the parse tree
	 */
	void exitMaxrowsOption(DB2Parser.MaxrowsOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#maxpartitionsOption}.
	 * @param ctx the parse tree
	 */
	void enterMaxpartitionsOption(DB2Parser.MaxpartitionsOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#maxpartitionsOption}.
	 * @param ctx the parse tree
	 */
	void exitMaxpartitionsOption(DB2Parser.MaxpartitionsOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#usingSpecification2}.
	 * @param ctx the parse tree
	 */
	void enterUsingSpecification2(DB2Parser.UsingSpecification2Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#usingSpecification2}.
	 * @param ctx the parse tree
	 */
	void exitUsingSpecification2(DB2Parser.UsingSpecification2Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#stogroupOptions}.
	 * @param ctx the parse tree
	 */
	void enterStogroupOptions(DB2Parser.StogroupOptionsContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#stogroupOptions}.
	 * @param ctx the parse tree
	 */
	void exitStogroupOptions(DB2Parser.StogroupOptionsContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#xmlIndexSpecification}.
	 * @param ctx the parse tree
	 */
	void enterXmlIndexSpecification(DB2Parser.XmlIndexSpecificationContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#xmlIndexSpecification}.
	 * @param ctx the parse tree
	 */
	void exitXmlIndexSpecification(DB2Parser.XmlIndexSpecificationContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#xmlPatternClause}.
	 * @param ctx the parse tree
	 */
	void enterXmlPatternClause(DB2Parser.XmlPatternClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#xmlPatternClause}.
	 * @param ctx the parse tree
	 */
	void exitXmlPatternClause(DB2Parser.XmlPatternClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#alterAttributesOptions}.
	 * @param ctx the parse tree
	 */
	void enterAlterAttributesOptions(DB2Parser.AlterAttributesOptionsContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#alterAttributesOptions}.
	 * @param ctx the parse tree
	 */
	void exitAlterAttributesOptions(DB2Parser.AlterAttributesOptionsContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#addAttributesOptions}.
	 * @param ctx the parse tree
	 */
	void enterAddAttributesOptions(DB2Parser.AddAttributesOptionsContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#addAttributesOptions}.
	 * @param ctx the parse tree
	 */
	void exitAddAttributesOptions(DB2Parser.AddAttributesOptionsContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#dropAttributesOptions}.
	 * @param ctx the parse tree
	 */
	void enterDropAttributesOptions(DB2Parser.DropAttributesOptionsContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#dropAttributesOptions}.
	 * @param ctx the parse tree
	 */
	void exitDropAttributesOptions(DB2Parser.DropAttributesOptionsContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#includeColumnPhrase}.
	 * @param ctx the parse tree
	 */
	void enterIncludeColumnPhrase(DB2Parser.IncludeColumnPhraseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#includeColumnPhrase}.
	 * @param ctx the parse tree
	 */
	void exitIncludeColumnPhrase(DB2Parser.IncludeColumnPhraseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#userClause}.
	 * @param ctx the parse tree
	 */
	void enterUserClause(DB2Parser.UserClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#userClause}.
	 * @param ctx the parse tree
	 */
	void exitUserClause(DB2Parser.UserClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#userClauseAddOptions}.
	 * @param ctx the parse tree
	 */
	void enterUserClauseAddOptions(DB2Parser.UserClauseAddOptionsContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#userClauseAddOptions}.
	 * @param ctx the parse tree
	 */
	void exitUserClauseAddOptions(DB2Parser.UserClauseAddOptionsContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#userClauseReplaceOptions}.
	 * @param ctx the parse tree
	 */
	void enterUserClauseReplaceOptions(DB2Parser.UserClauseReplaceOptionsContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#userClauseReplaceOptions}.
	 * @param ctx the parse tree
	 */
	void exitUserClauseReplaceOptions(DB2Parser.UserClauseReplaceOptionsContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#userClauseDropOptions}.
	 * @param ctx the parse tree
	 */
	void enterUserClauseDropOptions(DB2Parser.UserClauseDropOptionsContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#userClauseDropOptions}.
	 * @param ctx the parse tree
	 */
	void exitUserClauseDropOptions(DB2Parser.UserClauseDropOptionsContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#useOptions}.
	 * @param ctx the parse tree
	 */
	void enterUseOptions(DB2Parser.UseOptionsContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#useOptions}.
	 * @param ctx the parse tree
	 */
	void exitUseOptions(DB2Parser.UseOptionsContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#alterPartitionClause}.
	 * @param ctx the parse tree
	 */
	void enterAlterPartitionClause(DB2Parser.AlterPartitionClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#alterPartitionClause}.
	 * @param ctx the parse tree
	 */
	void exitAlterPartitionClause(DB2Parser.AlterPartitionClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#usingBlock}.
	 * @param ctx the parse tree
	 */
	void enterUsingBlock(DB2Parser.UsingBlockContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#usingBlock}.
	 * @param ctx the parse tree
	 */
	void exitUsingBlock(DB2Parser.UsingBlockContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#freeBlock}.
	 * @param ctx the parse tree
	 */
	void enterFreeBlock(DB2Parser.FreeBlockContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#freeBlock}.
	 * @param ctx the parse tree
	 */
	void exitFreeBlock(DB2Parser.FreeBlockContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#moveTableClause}.
	 * @param ctx the parse tree
	 */
	void enterMoveTableClause(DB2Parser.MoveTableClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#moveTableClause}.
	 * @param ctx the parse tree
	 */
	void exitMoveTableClause(DB2Parser.MoveTableClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#gbpcacheBlock}.
	 * @param ctx the parse tree
	 */
	void enterGbpcacheBlock(DB2Parser.GbpcacheBlockContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#gbpcacheBlock}.
	 * @param ctx the parse tree
	 */
	void exitGbpcacheBlock(DB2Parser.GbpcacheBlockContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#aliasDesignator}.
	 * @param ctx the parse tree
	 */
	void enterAliasDesignator(DB2Parser.AliasDesignatorContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#aliasDesignator}.
	 * @param ctx the parse tree
	 */
	void exitAliasDesignator(DB2Parser.AliasDesignatorContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#multipleColumnList}.
	 * @param ctx the parse tree
	 */
	void enterMultipleColumnList(DB2Parser.MultipleColumnListContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#multipleColumnList}.
	 * @param ctx the parse tree
	 */
	void exitMultipleColumnList(DB2Parser.MultipleColumnListContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#functionDesignator}.
	 * @param ctx the parse tree
	 */
	void enterFunctionDesignator(DB2Parser.FunctionDesignatorContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#functionDesignator}.
	 * @param ctx the parse tree
	 */
	void exitFunctionDesignator(DB2Parser.FunctionDesignatorContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#parameterType}.
	 * @param ctx the parse tree
	 */
	void enterParameterType(DB2Parser.ParameterTypeContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#parameterType}.
	 * @param ctx the parse tree
	 */
	void exitParameterType(DB2Parser.ParameterTypeContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#alterTableColumnDefinitionOptionList1}.
	 * @param ctx the parse tree
	 */
	void enterAlterTableColumnDefinitionOptionList1(DB2Parser.AlterTableColumnDefinitionOptionList1Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#alterTableColumnDefinitionOptionList1}.
	 * @param ctx the parse tree
	 */
	void exitAlterTableColumnDefinitionOptionList1(DB2Parser.AlterTableColumnDefinitionOptionList1Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#alterTableColumnDefinitionOptionList2}.
	 * @param ctx the parse tree
	 */
	void enterAlterTableColumnDefinitionOptionList2(DB2Parser.AlterTableColumnDefinitionOptionList2Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#alterTableColumnDefinitionOptionList2}.
	 * @param ctx the parse tree
	 */
	void exitAlterTableColumnDefinitionOptionList2(DB2Parser.AlterTableColumnDefinitionOptionList2Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#columnConstraint}.
	 * @param ctx the parse tree
	 */
	void enterColumnConstraint(DB2Parser.ColumnConstraintContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#columnConstraint}.
	 * @param ctx the parse tree
	 */
	void exitColumnConstraint(DB2Parser.ColumnConstraintContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#generatedClause}.
	 * @param ctx the parse tree
	 */
	void enterGeneratedClause(DB2Parser.GeneratedClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#generatedClause}.
	 * @param ctx the parse tree
	 */
	void exitGeneratedClause(DB2Parser.GeneratedClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#generatedClause2}.
	 * @param ctx the parse tree
	 */
	void enterGeneratedClause2(DB2Parser.GeneratedClause2Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#generatedClause2}.
	 * @param ctx the parse tree
	 */
	void exitGeneratedClause2(DB2Parser.GeneratedClause2Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#asIdentityClause}.
	 * @param ctx the parse tree
	 */
	void enterAsIdentityClause(DB2Parser.AsIdentityClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#asIdentityClause}.
	 * @param ctx the parse tree
	 */
	void exitAsIdentityClause(DB2Parser.AsIdentityClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#asIdentityClauseOptionList}.
	 * @param ctx the parse tree
	 */
	void enterAsIdentityClauseOptionList(DB2Parser.AsIdentityClauseOptionListContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#asIdentityClauseOptionList}.
	 * @param ctx the parse tree
	 */
	void exitAsIdentityClauseOptionList(DB2Parser.AsIdentityClauseOptionListContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#asRowChangeTimestampClause}.
	 * @param ctx the parse tree
	 */
	void enterAsRowChangeTimestampClause(DB2Parser.AsRowChangeTimestampClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#asRowChangeTimestampClause}.
	 * @param ctx the parse tree
	 */
	void exitAsRowChangeTimestampClause(DB2Parser.AsRowChangeTimestampClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#asRowTransactionStartIDClause}.
	 * @param ctx the parse tree
	 */
	void enterAsRowTransactionStartIDClause(DB2Parser.AsRowTransactionStartIDClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#asRowTransactionStartIDClause}.
	 * @param ctx the parse tree
	 */
	void exitAsRowTransactionStartIDClause(DB2Parser.AsRowTransactionStartIDClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#asRowTransactionTimestampClause}.
	 * @param ctx the parse tree
	 */
	void enterAsRowTransactionTimestampClause(DB2Parser.AsRowTransactionTimestampClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#asRowTransactionTimestampClause}.
	 * @param ctx the parse tree
	 */
	void exitAsRowTransactionTimestampClause(DB2Parser.AsRowTransactionTimestampClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#asGeneratedExpressionClause}.
	 * @param ctx the parse tree
	 */
	void enterAsGeneratedExpressionClause(DB2Parser.AsGeneratedExpressionClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#asGeneratedExpressionClause}.
	 * @param ctx the parse tree
	 */
	void exitAsGeneratedExpressionClause(DB2Parser.AsGeneratedExpressionClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#nonDeterministicExpression}.
	 * @param ctx the parse tree
	 */
	void enterNonDeterministicExpression(DB2Parser.NonDeterministicExpressionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#nonDeterministicExpression}.
	 * @param ctx the parse tree
	 */
	void exitNonDeterministicExpression(DB2Parser.NonDeterministicExpressionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#nonDeterministicExpressionSessionVariable}.
	 * @param ctx the parse tree
	 */
	void enterNonDeterministicExpressionSessionVariable(DB2Parser.NonDeterministicExpressionSessionVariableContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#nonDeterministicExpressionSessionVariable}.
	 * @param ctx the parse tree
	 */
	void exitNonDeterministicExpressionSessionVariable(DB2Parser.NonDeterministicExpressionSessionVariableContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#columnAlteration}.
	 * @param ctx the parse tree
	 */
	void enterColumnAlteration(DB2Parser.ColumnAlterationContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#columnAlteration}.
	 * @param ctx the parse tree
	 */
	void exitColumnAlteration(DB2Parser.ColumnAlterationContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#columnAlterationOptionList}.
	 * @param ctx the parse tree
	 */
	void enterColumnAlterationOptionList(DB2Parser.ColumnAlterationOptionListContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#columnAlterationOptionList}.
	 * @param ctx the parse tree
	 */
	void exitColumnAlterationOptionList(DB2Parser.ColumnAlterationOptionListContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#alteredDataType}.
	 * @param ctx the parse tree
	 */
	void enterAlteredDataType(DB2Parser.AlteredDataTypeContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#alteredDataType}.
	 * @param ctx the parse tree
	 */
	void exitAlteredDataType(DB2Parser.AlteredDataTypeContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#dataType}.
	 * @param ctx the parse tree
	 */
	void enterDataType(DB2Parser.DataTypeContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#dataType}.
	 * @param ctx the parse tree
	 */
	void exitDataType(DB2Parser.DataTypeContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#builtInType}.
	 * @param ctx the parse tree
	 */
	void enterBuiltInType(DB2Parser.BuiltInTypeContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#builtInType}.
	 * @param ctx the parse tree
	 */
	void exitBuiltInType(DB2Parser.BuiltInTypeContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#sequenceDataType}.
	 * @param ctx the parse tree
	 */
	void enterSequenceDataType(DB2Parser.SequenceDataTypeContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#sequenceDataType}.
	 * @param ctx the parse tree
	 */
	void exitSequenceDataType(DB2Parser.SequenceDataTypeContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#sequenceBuiltInType}.
	 * @param ctx the parse tree
	 */
	void enterSequenceBuiltInType(DB2Parser.SequenceBuiltInTypeContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#sequenceBuiltInType}.
	 * @param ctx the parse tree
	 */
	void exitSequenceBuiltInType(DB2Parser.SequenceBuiltInTypeContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#sqlDataType}.
	 * @param ctx the parse tree
	 */
	void enterSqlDataType(DB2Parser.SqlDataTypeContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#sqlDataType}.
	 * @param ctx the parse tree
	 */
	void exitSqlDataType(DB2Parser.SqlDataTypeContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#xmlTypeModifier}.
	 * @param ctx the parse tree
	 */
	void enterXmlTypeModifier(DB2Parser.XmlTypeModifierContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#xmlTypeModifier}.
	 * @param ctx the parse tree
	 */
	void exitXmlTypeModifier(DB2Parser.XmlTypeModifierContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#xmlSchemaSpecification}.
	 * @param ctx the parse tree
	 */
	void enterXmlSchemaSpecification(DB2Parser.XmlSchemaSpecificationContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#xmlSchemaSpecification}.
	 * @param ctx the parse tree
	 */
	void exitXmlSchemaSpecification(DB2Parser.XmlSchemaSpecificationContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#xmlElementName}.
	 * @param ctx the parse tree
	 */
	void enterXmlElementName(DB2Parser.XmlElementNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#xmlElementName}.
	 * @param ctx the parse tree
	 */
	void exitXmlElementName(DB2Parser.XmlElementNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#piName}.
	 * @param ctx the parse tree
	 */
	void enterPiName(DB2Parser.PiNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#piName}.
	 * @param ctx the parse tree
	 */
	void exitPiName(DB2Parser.PiNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#registeredXmlSchemaName}.
	 * @param ctx the parse tree
	 */
	void enterRegisteredXmlSchemaName(DB2Parser.RegisteredXmlSchemaNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#registeredXmlSchemaName}.
	 * @param ctx the parse tree
	 */
	void exitRegisteredXmlSchemaName(DB2Parser.RegisteredXmlSchemaNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#targetNamespace}.
	 * @param ctx the parse tree
	 */
	void enterTargetNamespace(DB2Parser.TargetNamespaceContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#targetNamespace}.
	 * @param ctx the parse tree
	 */
	void exitTargetNamespace(DB2Parser.TargetNamespaceContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#schemaLocation}.
	 * @param ctx the parse tree
	 */
	void enterSchemaLocation(DB2Parser.SchemaLocationContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#schemaLocation}.
	 * @param ctx the parse tree
	 */
	void exitSchemaLocation(DB2Parser.SchemaLocationContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#identityAlteration}.
	 * @param ctx the parse tree
	 */
	void enterIdentityAlteration(DB2Parser.IdentityAlterationContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#identityAlteration}.
	 * @param ctx the parse tree
	 */
	void exitIdentityAlteration(DB2Parser.IdentityAlterationContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#uniqueConstraint}.
	 * @param ctx the parse tree
	 */
	void enterUniqueConstraint(DB2Parser.UniqueConstraintContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#uniqueConstraint}.
	 * @param ctx the parse tree
	 */
	void exitUniqueConstraint(DB2Parser.UniqueConstraintContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#referentialConstraint}.
	 * @param ctx the parse tree
	 */
	void enterReferentialConstraint(DB2Parser.ReferentialConstraintContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#referentialConstraint}.
	 * @param ctx the parse tree
	 */
	void exitReferentialConstraint(DB2Parser.ReferentialConstraintContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#referencesClause}.
	 * @param ctx the parse tree
	 */
	void enterReferencesClause(DB2Parser.ReferencesClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#referencesClause}.
	 * @param ctx the parse tree
	 */
	void exitReferencesClause(DB2Parser.ReferencesClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#checkConstraint}.
	 * @param ctx the parse tree
	 */
	void enterCheckConstraint(DB2Parser.CheckConstraintContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#checkConstraint}.
	 * @param ctx the parse tree
	 */
	void exitCheckConstraint(DB2Parser.CheckConstraintContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#partitioningClause}.
	 * @param ctx the parse tree
	 */
	void enterPartitioningClause(DB2Parser.PartitioningClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#partitioningClause}.
	 * @param ctx the parse tree
	 */
	void exitPartitioningClause(DB2Parser.PartitioningClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#partitionExpression}.
	 * @param ctx the parse tree
	 */
	void enterPartitionExpression(DB2Parser.PartitionExpressionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#partitionExpression}.
	 * @param ctx the parse tree
	 */
	void exitPartitionExpression(DB2Parser.PartitionExpressionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#partitionLimitKey}.
	 * @param ctx the parse tree
	 */
	void enterPartitionLimitKey(DB2Parser.PartitionLimitKeyContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#partitionLimitKey}.
	 * @param ctx the parse tree
	 */
	void exitPartitionLimitKey(DB2Parser.PartitionLimitKeyContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#partitioningPhrase}.
	 * @param ctx the parse tree
	 */
	void enterPartitioningPhrase(DB2Parser.PartitioningPhraseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#partitioningPhrase}.
	 * @param ctx the parse tree
	 */
	void exitPartitioningPhrase(DB2Parser.PartitioningPhraseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#partitionHashSpace}.
	 * @param ctx the parse tree
	 */
	void enterPartitionHashSpace(DB2Parser.PartitionHashSpaceContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#partitionHashSpace}.
	 * @param ctx the parse tree
	 */
	void exitPartitionHashSpace(DB2Parser.PartitionHashSpaceContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#alterHashOrganization}.
	 * @param ctx the parse tree
	 */
	void enterAlterHashOrganization(DB2Parser.AlterHashOrganizationContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#alterHashOrganization}.
	 * @param ctx the parse tree
	 */
	void exitAlterHashOrganization(DB2Parser.AlterHashOrganizationContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#alterRowOrganization}.
	 * @param ctx the parse tree
	 */
	void enterAlterRowOrganization(DB2Parser.AlterRowOrganizationContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#alterRowOrganization}.
	 * @param ctx the parse tree
	 */
	void exitAlterRowOrganization(DB2Parser.AlterRowOrganizationContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#partitioningClauseElement}.
	 * @param ctx the parse tree
	 */
	void enterPartitioningClauseElement(DB2Parser.PartitioningClauseElementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#partitioningClauseElement}.
	 * @param ctx the parse tree
	 */
	void exitPartitioningClauseElement(DB2Parser.PartitioningClauseElementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#partitionClause}.
	 * @param ctx the parse tree
	 */
	void enterPartitionClause(DB2Parser.PartitionClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#partitionClause}.
	 * @param ctx the parse tree
	 */
	void exitPartitionClause(DB2Parser.PartitionClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#rotatePartitionClause}.
	 * @param ctx the parse tree
	 */
	void enterRotatePartitionClause(DB2Parser.RotatePartitionClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#rotatePartitionClause}.
	 * @param ctx the parse tree
	 */
	void exitRotatePartitionClause(DB2Parser.RotatePartitionClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#extraRowOption}.
	 * @param ctx the parse tree
	 */
	void enterExtraRowOption(DB2Parser.ExtraRowOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#extraRowOption}.
	 * @param ctx the parse tree
	 */
	void exitExtraRowOption(DB2Parser.ExtraRowOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#materializedQueryDefinition}.
	 * @param ctx the parse tree
	 */
	void enterMaterializedQueryDefinition(DB2Parser.MaterializedQueryDefinitionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#materializedQueryDefinition}.
	 * @param ctx the parse tree
	 */
	void exitMaterializedQueryDefinition(DB2Parser.MaterializedQueryDefinitionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#materializedQueryAlteration}.
	 * @param ctx the parse tree
	 */
	void enterMaterializedQueryAlteration(DB2Parser.MaterializedQueryAlterationContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#materializedQueryAlteration}.
	 * @param ctx the parse tree
	 */
	void exitMaterializedQueryAlteration(DB2Parser.MaterializedQueryAlterationContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#refreshableTableOptions}.
	 * @param ctx the parse tree
	 */
	void enterRefreshableTableOptions(DB2Parser.RefreshableTableOptionsContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#refreshableTableOptions}.
	 * @param ctx the parse tree
	 */
	void exitRefreshableTableOptions(DB2Parser.RefreshableTableOptionsContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#dataInitiallyDeferredPhrase}.
	 * @param ctx the parse tree
	 */
	void enterDataInitiallyDeferredPhrase(DB2Parser.DataInitiallyDeferredPhraseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#dataInitiallyDeferredPhrase}.
	 * @param ctx the parse tree
	 */
	void exitDataInitiallyDeferredPhrase(DB2Parser.DataInitiallyDeferredPhraseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#refreshDeferredPhrase}.
	 * @param ctx the parse tree
	 */
	void enterRefreshDeferredPhrase(DB2Parser.RefreshDeferredPhraseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#refreshDeferredPhrase}.
	 * @param ctx the parse tree
	 */
	void exitRefreshDeferredPhrase(DB2Parser.RefreshDeferredPhraseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#refreshableTableOptionsList}.
	 * @param ctx the parse tree
	 */
	void enterRefreshableTableOptionsList(DB2Parser.RefreshableTableOptionsListContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#refreshableTableOptionsList}.
	 * @param ctx the parse tree
	 */
	void exitRefreshableTableOptionsList(DB2Parser.RefreshableTableOptionsListContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#materializedQueryTableAlteration}.
	 * @param ctx the parse tree
	 */
	void enterMaterializedQueryTableAlteration(DB2Parser.MaterializedQueryTableAlterationContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#materializedQueryTableAlteration}.
	 * @param ctx the parse tree
	 */
	void exitMaterializedQueryTableAlteration(DB2Parser.MaterializedQueryTableAlterationContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#periodDefinition}.
	 * @param ctx the parse tree
	 */
	void enterPeriodDefinition(DB2Parser.PeriodDefinitionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#periodDefinition}.
	 * @param ctx the parse tree
	 */
	void exitPeriodDefinition(DB2Parser.PeriodDefinitionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#alterTableColumnDefinition}.
	 * @param ctx the parse tree
	 */
	void enterAlterTableColumnDefinition(DB2Parser.AlterTableColumnDefinitionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#alterTableColumnDefinition}.
	 * @param ctx the parse tree
	 */
	void exitAlterTableColumnDefinition(DB2Parser.AlterTableColumnDefinitionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#externalProgramName}.
	 * @param ctx the parse tree
	 */
	void enterExternalProgramName(DB2Parser.ExternalProgramNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#externalProgramName}.
	 * @param ctx the parse tree
	 */
	void exitExternalProgramName(DB2Parser.ExternalProgramNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#packagePath}.
	 * @param ctx the parse tree
	 */
	void enterPackagePath(DB2Parser.PackagePathContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#packagePath}.
	 * @param ctx the parse tree
	 */
	void exitPackagePath(DB2Parser.PackagePathContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#collectionID}.
	 * @param ctx the parse tree
	 */
	void enterCollectionID(DB2Parser.CollectionIDContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#collectionID}.
	 * @param ctx the parse tree
	 */
	void exitCollectionID(DB2Parser.CollectionIDContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#runTimeOptions}.
	 * @param ctx the parse tree
	 */
	void enterRunTimeOptions(DB2Parser.RunTimeOptionsContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#runTimeOptions}.
	 * @param ctx the parse tree
	 */
	void exitRunTimeOptions(DB2Parser.RunTimeOptionsContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#comparisonOperator}.
	 * @param ctx the parse tree
	 */
	void enterComparisonOperator(DB2Parser.ComparisonOperatorContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#comparisonOperator}.
	 * @param ctx the parse tree
	 */
	void exitComparisonOperator(DB2Parser.ComparisonOperatorContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#operator}.
	 * @param ctx the parse tree
	 */
	void enterOperator(DB2Parser.OperatorContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#operator}.
	 * @param ctx the parse tree
	 */
	void exitOperator(DB2Parser.OperatorContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#expression}.
	 * @param ctx the parse tree
	 */
	void enterExpression(DB2Parser.ExpressionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#expression}.
	 * @param ctx the parse tree
	 */
	void exitExpression(DB2Parser.ExpressionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#keyExpression}.
	 * @param ctx the parse tree
	 */
	void enterKeyExpression(DB2Parser.KeyExpressionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#keyExpression}.
	 * @param ctx the parse tree
	 */
	void exitKeyExpression(DB2Parser.KeyExpressionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#rowChangeExpression}.
	 * @param ctx the parse tree
	 */
	void enterRowChangeExpression(DB2Parser.RowChangeExpressionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#rowChangeExpression}.
	 * @param ctx the parse tree
	 */
	void exitRowChangeExpression(DB2Parser.RowChangeExpressionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#sequenceReference}.
	 * @param ctx the parse tree
	 */
	void enterSequenceReference(DB2Parser.SequenceReferenceContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#sequenceReference}.
	 * @param ctx the parse tree
	 */
	void exitSequenceReference(DB2Parser.SequenceReferenceContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#functionInvocation}.
	 * @param ctx the parse tree
	 */
	void enterFunctionInvocation(DB2Parser.FunctionInvocationContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#functionInvocation}.
	 * @param ctx the parse tree
	 */
	void exitFunctionInvocation(DB2Parser.FunctionInvocationContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#scalarFunctionInvocation}.
	 * @param ctx the parse tree
	 */
	void enterScalarFunctionInvocation(DB2Parser.ScalarFunctionInvocationContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#scalarFunctionInvocation}.
	 * @param ctx the parse tree
	 */
	void exitScalarFunctionInvocation(DB2Parser.ScalarFunctionInvocationContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#aggregateFunctionInvocation}.
	 * @param ctx the parse tree
	 */
	void enterAggregateFunctionInvocation(DB2Parser.AggregateFunctionInvocationContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#aggregateFunctionInvocation}.
	 * @param ctx the parse tree
	 */
	void exitAggregateFunctionInvocation(DB2Parser.AggregateFunctionInvocationContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#expr}.
	 * @param ctx the parse tree
	 */
	void enterExpr(DB2Parser.ExprContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#expr}.
	 * @param ctx the parse tree
	 */
	void exitExpr(DB2Parser.ExprContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#regressionFunctionInvocation}.
	 * @param ctx the parse tree
	 */
	void enterRegressionFunctionInvocation(DB2Parser.RegressionFunctionInvocationContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#regressionFunctionInvocation}.
	 * @param ctx the parse tree
	 */
	void exitRegressionFunctionInvocation(DB2Parser.RegressionFunctionInvocationContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#externalFunctionInvocation}.
	 * @param ctx the parse tree
	 */
	void enterExternalFunctionInvocation(DB2Parser.ExternalFunctionInvocationContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#externalFunctionInvocation}.
	 * @param ctx the parse tree
	 */
	void exitExternalFunctionInvocation(DB2Parser.ExternalFunctionInvocationContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#labeledDuration}.
	 * @param ctx the parse tree
	 */
	void enterLabeledDuration(DB2Parser.LabeledDurationContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#labeledDuration}.
	 * @param ctx the parse tree
	 */
	void exitLabeledDuration(DB2Parser.LabeledDurationContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#durationSuffix}.
	 * @param ctx the parse tree
	 */
	void enterDurationSuffix(DB2Parser.DurationSuffixContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#durationSuffix}.
	 * @param ctx the parse tree
	 */
	void exitDurationSuffix(DB2Parser.DurationSuffixContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#xmlCastSpecification}.
	 * @param ctx the parse tree
	 */
	void enterXmlCastSpecification(DB2Parser.XmlCastSpecificationContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#xmlCastSpecification}.
	 * @param ctx the parse tree
	 */
	void exitXmlCastSpecification(DB2Parser.XmlCastSpecificationContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#xmlParseSpecification}.
	 * @param ctx the parse tree
	 */
	void enterXmlParseSpecification(DB2Parser.XmlParseSpecificationContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#xmlParseSpecification}.
	 * @param ctx the parse tree
	 */
	void exitXmlParseSpecification(DB2Parser.XmlParseSpecificationContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#arrayElementSpecification}.
	 * @param ctx the parse tree
	 */
	void enterArrayElementSpecification(DB2Parser.ArrayElementSpecificationContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#arrayElementSpecification}.
	 * @param ctx the parse tree
	 */
	void exitArrayElementSpecification(DB2Parser.ArrayElementSpecificationContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#arrayIndex}.
	 * @param ctx the parse tree
	 */
	void enterArrayIndex(DB2Parser.ArrayIndexContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#arrayIndex}.
	 * @param ctx the parse tree
	 */
	void exitArrayIndex(DB2Parser.ArrayIndexContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#arrayConstructor}.
	 * @param ctx the parse tree
	 */
	void enterArrayConstructor(DB2Parser.ArrayConstructorContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#arrayConstructor}.
	 * @param ctx the parse tree
	 */
	void exitArrayConstructor(DB2Parser.ArrayConstructorContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#olapSpecification}.
	 * @param ctx the parse tree
	 */
	void enterOlapSpecification(DB2Parser.OlapSpecificationContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#olapSpecification}.
	 * @param ctx the parse tree
	 */
	void exitOlapSpecification(DB2Parser.OlapSpecificationContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#orderedOlapSpecification}.
	 * @param ctx the parse tree
	 */
	void enterOrderedOlapSpecification(DB2Parser.OrderedOlapSpecificationContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#orderedOlapSpecification}.
	 * @param ctx the parse tree
	 */
	void exitOrderedOlapSpecification(DB2Parser.OrderedOlapSpecificationContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#olapSpecificationFunction}.
	 * @param ctx the parse tree
	 */
	void enterOlapSpecificationFunction(DB2Parser.OlapSpecificationFunctionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#olapSpecificationFunction}.
	 * @param ctx the parse tree
	 */
	void exitOlapSpecificationFunction(DB2Parser.OlapSpecificationFunctionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#lagFunction}.
	 * @param ctx the parse tree
	 */
	void enterLagFunction(DB2Parser.LagFunctionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#lagFunction}.
	 * @param ctx the parse tree
	 */
	void exitLagFunction(DB2Parser.LagFunctionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#leadFunction}.
	 * @param ctx the parse tree
	 */
	void enterLeadFunction(DB2Parser.LeadFunctionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#leadFunction}.
	 * @param ctx the parse tree
	 */
	void exitLeadFunction(DB2Parser.LeadFunctionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#respectNullsClause}.
	 * @param ctx the parse tree
	 */
	void enterRespectNullsClause(DB2Parser.RespectNullsClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#respectNullsClause}.
	 * @param ctx the parse tree
	 */
	void exitRespectNullsClause(DB2Parser.RespectNullsClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#windowPartitionClause}.
	 * @param ctx the parse tree
	 */
	void enterWindowPartitionClause(DB2Parser.WindowPartitionClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#windowPartitionClause}.
	 * @param ctx the parse tree
	 */
	void exitWindowPartitionClause(DB2Parser.WindowPartitionClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#windowOrderClause}.
	 * @param ctx the parse tree
	 */
	void enterWindowOrderClause(DB2Parser.WindowOrderClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#windowOrderClause}.
	 * @param ctx the parse tree
	 */
	void exitWindowOrderClause(DB2Parser.WindowOrderClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#windowOrderClauseQualifier}.
	 * @param ctx the parse tree
	 */
	void enterWindowOrderClauseQualifier(DB2Parser.WindowOrderClauseQualifierContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#windowOrderClauseQualifier}.
	 * @param ctx the parse tree
	 */
	void exitWindowOrderClauseQualifier(DB2Parser.WindowOrderClauseQualifierContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#numberingSpecification}.
	 * @param ctx the parse tree
	 */
	void enterNumberingSpecification(DB2Parser.NumberingSpecificationContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#numberingSpecification}.
	 * @param ctx the parse tree
	 */
	void exitNumberingSpecification(DB2Parser.NumberingSpecificationContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#aggregationSpecification}.
	 * @param ctx the parse tree
	 */
	void enterAggregationSpecification(DB2Parser.AggregationSpecificationContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#aggregationSpecification}.
	 * @param ctx the parse tree
	 */
	void exitAggregationSpecification(DB2Parser.AggregationSpecificationContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#aggregateFunction}.
	 * @param ctx the parse tree
	 */
	void enterAggregateFunction(DB2Parser.AggregateFunctionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#aggregateFunction}.
	 * @param ctx the parse tree
	 */
	void exitAggregateFunction(DB2Parser.AggregateFunctionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#regressionFunction}.
	 * @param ctx the parse tree
	 */
	void enterRegressionFunction(DB2Parser.RegressionFunctionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#regressionFunction}.
	 * @param ctx the parse tree
	 */
	void exitRegressionFunction(DB2Parser.RegressionFunctionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#olapColumnFunction}.
	 * @param ctx the parse tree
	 */
	void enterOlapColumnFunction(DB2Parser.OlapColumnFunctionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#olapColumnFunction}.
	 * @param ctx the parse tree
	 */
	void exitOlapColumnFunction(DB2Parser.OlapColumnFunctionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#firstValueFunction}.
	 * @param ctx the parse tree
	 */
	void enterFirstValueFunction(DB2Parser.FirstValueFunctionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#firstValueFunction}.
	 * @param ctx the parse tree
	 */
	void exitFirstValueFunction(DB2Parser.FirstValueFunctionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#lastValueFunction}.
	 * @param ctx the parse tree
	 */
	void enterLastValueFunction(DB2Parser.LastValueFunctionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#lastValueFunction}.
	 * @param ctx the parse tree
	 */
	void exitLastValueFunction(DB2Parser.LastValueFunctionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#nthValueFunction}.
	 * @param ctx the parse tree
	 */
	void enterNthValueFunction(DB2Parser.NthValueFunctionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#nthValueFunction}.
	 * @param ctx the parse tree
	 */
	void exitNthValueFunction(DB2Parser.NthValueFunctionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#ratioToReportFunction}.
	 * @param ctx the parse tree
	 */
	void enterRatioToReportFunction(DB2Parser.RatioToReportFunctionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#ratioToReportFunction}.
	 * @param ctx the parse tree
	 */
	void exitRatioToReportFunction(DB2Parser.RatioToReportFunctionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#listaggFunction}.
	 * @param ctx the parse tree
	 */
	void enterListaggFunction(DB2Parser.ListaggFunctionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#listaggFunction}.
	 * @param ctx the parse tree
	 */
	void exitListaggFunction(DB2Parser.ListaggFunctionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#arrayaggFunction}.
	 * @param ctx the parse tree
	 */
	void enterArrayaggFunction(DB2Parser.ArrayaggFunctionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#arrayaggFunction}.
	 * @param ctx the parse tree
	 */
	void exitArrayaggFunction(DB2Parser.ArrayaggFunctionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#arrayaggOrdinaryFunction}.
	 * @param ctx the parse tree
	 */
	void enterArrayaggOrdinaryFunction(DB2Parser.ArrayaggOrdinaryFunctionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#arrayaggOrdinaryFunction}.
	 * @param ctx the parse tree
	 */
	void exitArrayaggOrdinaryFunction(DB2Parser.ArrayaggOrdinaryFunctionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#arrayaggAssociativeFunction}.
	 * @param ctx the parse tree
	 */
	void enterArrayaggAssociativeFunction(DB2Parser.ArrayaggAssociativeFunctionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#arrayaggAssociativeFunction}.
	 * @param ctx the parse tree
	 */
	void exitArrayaggAssociativeFunction(DB2Parser.ArrayaggAssociativeFunctionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#correlationFunction}.
	 * @param ctx the parse tree
	 */
	void enterCorrelationFunction(DB2Parser.CorrelationFunctionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#correlationFunction}.
	 * @param ctx the parse tree
	 */
	void exitCorrelationFunction(DB2Parser.CorrelationFunctionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#covarianceFunction}.
	 * @param ctx the parse tree
	 */
	void enterCovarianceFunction(DB2Parser.CovarianceFunctionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#covarianceFunction}.
	 * @param ctx the parse tree
	 */
	void exitCovarianceFunction(DB2Parser.CovarianceFunctionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#covarianceSampFunction}.
	 * @param ctx the parse tree
	 */
	void enterCovarianceSampFunction(DB2Parser.CovarianceSampFunctionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#covarianceSampFunction}.
	 * @param ctx the parse tree
	 */
	void exitCovarianceSampFunction(DB2Parser.CovarianceSampFunctionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#cumeDistFunction}.
	 * @param ctx the parse tree
	 */
	void enterCumeDistFunction(DB2Parser.CumeDistFunctionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#cumeDistFunction}.
	 * @param ctx the parse tree
	 */
	void exitCumeDistFunction(DB2Parser.CumeDistFunctionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#percentileContFunction}.
	 * @param ctx the parse tree
	 */
	void enterPercentileContFunction(DB2Parser.PercentileContFunctionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#percentileContFunction}.
	 * @param ctx the parse tree
	 */
	void exitPercentileContFunction(DB2Parser.PercentileContFunctionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#percentileDiscFunction}.
	 * @param ctx the parse tree
	 */
	void enterPercentileDiscFunction(DB2Parser.PercentileDiscFunctionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#percentileDiscFunction}.
	 * @param ctx the parse tree
	 */
	void exitPercentileDiscFunction(DB2Parser.PercentileDiscFunctionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#percentRankFunction}.
	 * @param ctx the parse tree
	 */
	void enterPercentRankFunction(DB2Parser.PercentRankFunctionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#percentRankFunction}.
	 * @param ctx the parse tree
	 */
	void exitPercentRankFunction(DB2Parser.PercentRankFunctionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#xmlaggFunction}.
	 * @param ctx the parse tree
	 */
	void enterXmlaggFunction(DB2Parser.XmlaggFunctionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#xmlaggFunction}.
	 * @param ctx the parse tree
	 */
	void exitXmlaggFunction(DB2Parser.XmlaggFunctionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#xmlaggOrderByClause}.
	 * @param ctx the parse tree
	 */
	void enterXmlaggOrderByClause(DB2Parser.XmlaggOrderByClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#xmlaggOrderByClause}.
	 * @param ctx the parse tree
	 */
	void exitXmlaggOrderByClause(DB2Parser.XmlaggOrderByClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#xmlaggOrderByOption}.
	 * @param ctx the parse tree
	 */
	void enterXmlaggOrderByOption(DB2Parser.XmlaggOrderByOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#xmlaggOrderByOption}.
	 * @param ctx the parse tree
	 */
	void exitXmlaggOrderByOption(DB2Parser.XmlaggOrderByOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#aggregateOrderByClause}.
	 * @param ctx the parse tree
	 */
	void enterAggregateOrderByClause(DB2Parser.AggregateOrderByClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#aggregateOrderByClause}.
	 * @param ctx the parse tree
	 */
	void exitAggregateOrderByClause(DB2Parser.AggregateOrderByClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#aggregateOrderByOption}.
	 * @param ctx the parse tree
	 */
	void enterAggregateOrderByOption(DB2Parser.AggregateOrderByOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#aggregateOrderByOption}.
	 * @param ctx the parse tree
	 */
	void exitAggregateOrderByOption(DB2Parser.AggregateOrderByOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#windowAggregationGroupClause}.
	 * @param ctx the parse tree
	 */
	void enterWindowAggregationGroupClause(DB2Parser.WindowAggregationGroupClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#windowAggregationGroupClause}.
	 * @param ctx the parse tree
	 */
	void exitWindowAggregationGroupClause(DB2Parser.WindowAggregationGroupClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#groupStart}.
	 * @param ctx the parse tree
	 */
	void enterGroupStart(DB2Parser.GroupStartContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#groupStart}.
	 * @param ctx the parse tree
	 */
	void exitGroupStart(DB2Parser.GroupStartContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#groupBetween}.
	 * @param ctx the parse tree
	 */
	void enterGroupBetween(DB2Parser.GroupBetweenContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#groupBetween}.
	 * @param ctx the parse tree
	 */
	void exitGroupBetween(DB2Parser.GroupBetweenContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#groupEnd}.
	 * @param ctx the parse tree
	 */
	void enterGroupEnd(DB2Parser.GroupEndContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#groupEnd}.
	 * @param ctx the parse tree
	 */
	void exitGroupEnd(DB2Parser.GroupEndContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#groupBound1}.
	 * @param ctx the parse tree
	 */
	void enterGroupBound1(DB2Parser.GroupBound1Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#groupBound1}.
	 * @param ctx the parse tree
	 */
	void exitGroupBound1(DB2Parser.GroupBound1Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#groupBound2}.
	 * @param ctx the parse tree
	 */
	void enterGroupBound2(DB2Parser.GroupBound2Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#groupBound2}.
	 * @param ctx the parse tree
	 */
	void exitGroupBound2(DB2Parser.GroupBound2Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#unboundedPreceding}.
	 * @param ctx the parse tree
	 */
	void enterUnboundedPreceding(DB2Parser.UnboundedPrecedingContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#unboundedPreceding}.
	 * @param ctx the parse tree
	 */
	void exitUnboundedPreceding(DB2Parser.UnboundedPrecedingContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#unboundedFollowing}.
	 * @param ctx the parse tree
	 */
	void enterUnboundedFollowing(DB2Parser.UnboundedFollowingContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#unboundedFollowing}.
	 * @param ctx the parse tree
	 */
	void exitUnboundedFollowing(DB2Parser.UnboundedFollowingContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#boundedPreceding}.
	 * @param ctx the parse tree
	 */
	void enterBoundedPreceding(DB2Parser.BoundedPrecedingContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#boundedPreceding}.
	 * @param ctx the parse tree
	 */
	void exitBoundedPreceding(DB2Parser.BoundedPrecedingContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#boundedFollowing}.
	 * @param ctx the parse tree
	 */
	void enterBoundedFollowing(DB2Parser.BoundedFollowingContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#boundedFollowing}.
	 * @param ctx the parse tree
	 */
	void exitBoundedFollowing(DB2Parser.BoundedFollowingContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#currentRow}.
	 * @param ctx the parse tree
	 */
	void enterCurrentRow(DB2Parser.CurrentRowContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#currentRow}.
	 * @param ctx the parse tree
	 */
	void exitCurrentRow(DB2Parser.CurrentRowContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#scalarFunction}.
	 * @param ctx the parse tree
	 */
	void enterScalarFunction(DB2Parser.ScalarFunctionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#scalarFunction}.
	 * @param ctx the parse tree
	 */
	void exitScalarFunction(DB2Parser.ScalarFunctionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#tableFunction}.
	 * @param ctx the parse tree
	 */
	void enterTableFunction(DB2Parser.TableFunctionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#tableFunction}.
	 * @param ctx the parse tree
	 */
	void exitTableFunction(DB2Parser.TableFunctionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#specialRegister}.
	 * @param ctx the parse tree
	 */
	void enterSpecialRegister(DB2Parser.SpecialRegisterContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#specialRegister}.
	 * @param ctx the parse tree
	 */
	void exitSpecialRegister(DB2Parser.SpecialRegisterContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#aiAnalogyFunction}.
	 * @param ctx the parse tree
	 */
	void enterAiAnalogyFunction(DB2Parser.AiAnalogyFunctionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#aiAnalogyFunction}.
	 * @param ctx the parse tree
	 */
	void exitAiAnalogyFunction(DB2Parser.AiAnalogyFunctionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#aiFunctionExpression}.
	 * @param ctx the parse tree
	 */
	void enterAiFunctionExpression(DB2Parser.AiFunctionExpressionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#aiFunctionExpression}.
	 * @param ctx the parse tree
	 */
	void exitAiFunctionExpression(DB2Parser.AiFunctionExpressionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#aiAnalogyFunctionSource}.
	 * @param ctx the parse tree
	 */
	void enterAiAnalogyFunctionSource(DB2Parser.AiAnalogyFunctionSourceContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#aiAnalogyFunctionSource}.
	 * @param ctx the parse tree
	 */
	void exitAiAnalogyFunctionSource(DB2Parser.AiAnalogyFunctionSourceContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#aiAnalogyFunctionTarget}.
	 * @param ctx the parse tree
	 */
	void enterAiAnalogyFunctionTarget(DB2Parser.AiAnalogyFunctionTargetContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#aiAnalogyFunctionTarget}.
	 * @param ctx the parse tree
	 */
	void exitAiAnalogyFunctionTarget(DB2Parser.AiAnalogyFunctionTargetContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#aiAnalogyFunctionSource1}.
	 * @param ctx the parse tree
	 */
	void enterAiAnalogyFunctionSource1(DB2Parser.AiAnalogyFunctionSource1Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#aiAnalogyFunctionSource1}.
	 * @param ctx the parse tree
	 */
	void exitAiAnalogyFunctionSource1(DB2Parser.AiAnalogyFunctionSource1Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#aiAnalogyFunctionSource2}.
	 * @param ctx the parse tree
	 */
	void enterAiAnalogyFunctionSource2(DB2Parser.AiAnalogyFunctionSource2Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#aiAnalogyFunctionSource2}.
	 * @param ctx the parse tree
	 */
	void exitAiAnalogyFunctionSource2(DB2Parser.AiAnalogyFunctionSource2Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#aiAnalogyFunctionTarget1}.
	 * @param ctx the parse tree
	 */
	void enterAiAnalogyFunctionTarget1(DB2Parser.AiAnalogyFunctionTarget1Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#aiAnalogyFunctionTarget1}.
	 * @param ctx the parse tree
	 */
	void exitAiAnalogyFunctionTarget1(DB2Parser.AiAnalogyFunctionTarget1Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#aiAnalogyFunctionTarget2}.
	 * @param ctx the parse tree
	 */
	void enterAiAnalogyFunctionTarget2(DB2Parser.AiAnalogyFunctionTarget2Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#aiAnalogyFunctionTarget2}.
	 * @param ctx the parse tree
	 */
	void exitAiAnalogyFunctionTarget2(DB2Parser.AiAnalogyFunctionTarget2Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#aiSemanticClusterFunction}.
	 * @param ctx the parse tree
	 */
	void enterAiSemanticClusterFunction(DB2Parser.AiSemanticClusterFunctionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#aiSemanticClusterFunction}.
	 * @param ctx the parse tree
	 */
	void exitAiSemanticClusterFunction(DB2Parser.AiSemanticClusterFunctionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#aiSemanticClusterMemberExpression}.
	 * @param ctx the parse tree
	 */
	void enterAiSemanticClusterMemberExpression(DB2Parser.AiSemanticClusterMemberExpressionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#aiSemanticClusterMemberExpression}.
	 * @param ctx the parse tree
	 */
	void exitAiSemanticClusterMemberExpression(DB2Parser.AiSemanticClusterMemberExpressionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#aiSemanticClusterClusteringExpression}.
	 * @param ctx the parse tree
	 */
	void enterAiSemanticClusterClusteringExpression(DB2Parser.AiSemanticClusterClusteringExpressionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#aiSemanticClusterClusteringExpression}.
	 * @param ctx the parse tree
	 */
	void exitAiSemanticClusterClusteringExpression(DB2Parser.AiSemanticClusterClusteringExpressionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#aiSimilarityFunction}.
	 * @param ctx the parse tree
	 */
	void enterAiSimilarityFunction(DB2Parser.AiSimilarityFunctionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#aiSimilarityFunction}.
	 * @param ctx the parse tree
	 */
	void exitAiSimilarityFunction(DB2Parser.AiSimilarityFunctionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#aiSimilarityExpression}.
	 * @param ctx the parse tree
	 */
	void enterAiSimilarityExpression(DB2Parser.AiSimilarityExpressionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#aiSimilarityExpression}.
	 * @param ctx the parse tree
	 */
	void exitAiSimilarityExpression(DB2Parser.AiSimilarityExpressionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#aiSimilarityExpression1}.
	 * @param ctx the parse tree
	 */
	void enterAiSimilarityExpression1(DB2Parser.AiSimilarityExpression1Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#aiSimilarityExpression1}.
	 * @param ctx the parse tree
	 */
	void exitAiSimilarityExpression1(DB2Parser.AiSimilarityExpression1Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#aiSimilarityExpression2}.
	 * @param ctx the parse tree
	 */
	void enterAiSimilarityExpression2(DB2Parser.AiSimilarityExpression2Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#aiSimilarityExpression2}.
	 * @param ctx the parse tree
	 */
	void exitAiSimilarityExpression2(DB2Parser.AiSimilarityExpression2Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#xmlelementFunction}.
	 * @param ctx the parse tree
	 */
	void enterXmlelementFunction(DB2Parser.XmlelementFunctionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#xmlelementFunction}.
	 * @param ctx the parse tree
	 */
	void exitXmlelementFunction(DB2Parser.XmlelementFunctionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#xmlforestFunction}.
	 * @param ctx the parse tree
	 */
	void enterXmlforestFunction(DB2Parser.XmlforestFunctionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#xmlforestFunction}.
	 * @param ctx the parse tree
	 */
	void exitXmlforestFunction(DB2Parser.XmlforestFunctionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#xmlmodifyFunction}.
	 * @param ctx the parse tree
	 */
	void enterXmlmodifyFunction(DB2Parser.XmlmodifyFunctionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#xmlmodifyFunction}.
	 * @param ctx the parse tree
	 */
	void exitXmlmodifyFunction(DB2Parser.XmlmodifyFunctionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#xmlpiFunction}.
	 * @param ctx the parse tree
	 */
	void enterXmlpiFunction(DB2Parser.XmlpiFunctionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#xmlpiFunction}.
	 * @param ctx the parse tree
	 */
	void exitXmlpiFunction(DB2Parser.XmlpiFunctionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#xmlqueryFunction}.
	 * @param ctx the parse tree
	 */
	void enterXmlqueryFunction(DB2Parser.XmlqueryFunctionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#xmlqueryFunction}.
	 * @param ctx the parse tree
	 */
	void exitXmlqueryFunction(DB2Parser.XmlqueryFunctionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#xmlattributesFunction}.
	 * @param ctx the parse tree
	 */
	void enterXmlattributesFunction(DB2Parser.XmlattributesFunctionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#xmlattributesFunction}.
	 * @param ctx the parse tree
	 */
	void exitXmlattributesFunction(DB2Parser.XmlattributesFunctionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#xmlserializeFunction}.
	 * @param ctx the parse tree
	 */
	void enterXmlserializeFunction(DB2Parser.XmlserializeFunctionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#xmlserializeFunction}.
	 * @param ctx the parse tree
	 */
	void exitXmlserializeFunction(DB2Parser.XmlserializeFunctionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#xmlnamespaceFunction}.
	 * @param ctx the parse tree
	 */
	void enterXmlnamespaceFunction(DB2Parser.XmlnamespaceFunctionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#xmlnamespaceFunction}.
	 * @param ctx the parse tree
	 */
	void exitXmlnamespaceFunction(DB2Parser.XmlnamespaceFunctionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#xmlnamespaceOption}.
	 * @param ctx the parse tree
	 */
	void enterXmlnamespaceOption(DB2Parser.XmlnamespaceOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#xmlnamespaceOption}.
	 * @param ctx the parse tree
	 */
	void exitXmlnamespaceOption(DB2Parser.XmlnamespaceOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#xmlserializeFunctionOptions}.
	 * @param ctx the parse tree
	 */
	void enterXmlserializeFunctionOptions(DB2Parser.XmlserializeFunctionOptionsContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#xmlserializeFunctionOptions}.
	 * @param ctx the parse tree
	 */
	void exitXmlserializeFunctionOptions(DB2Parser.XmlserializeFunctionOptionsContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#xmlFunctionOptionClause}.
	 * @param ctx the parse tree
	 */
	void enterXmlFunctionOptionClause(DB2Parser.XmlFunctionOptionClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#xmlFunctionOptionClause}.
	 * @param ctx the parse tree
	 */
	void exitXmlFunctionOptionClause(DB2Parser.XmlFunctionOptionClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#xmlFunctionOption}.
	 * @param ctx the parse tree
	 */
	void enterXmlFunctionOption(DB2Parser.XmlFunctionOptionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#xmlFunctionOption}.
	 * @param ctx the parse tree
	 */
	void exitXmlFunctionOption(DB2Parser.XmlFunctionOptionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#elementContentExpression}.
	 * @param ctx the parse tree
	 */
	void enterElementContentExpression(DB2Parser.ElementContentExpressionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#elementContentExpression}.
	 * @param ctx the parse tree
	 */
	void exitElementContentExpression(DB2Parser.ElementContentExpressionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#xqueryExpressionConstant}.
	 * @param ctx the parse tree
	 */
	void enterXqueryExpressionConstant(DB2Parser.XqueryExpressionConstantContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#xqueryExpressionConstant}.
	 * @param ctx the parse tree
	 */
	void exitXqueryExpressionConstant(DB2Parser.XqueryExpressionConstantContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#xqueryArgument}.
	 * @param ctx the parse tree
	 */
	void enterXqueryArgument(DB2Parser.XqueryArgumentContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#xqueryArgument}.
	 * @param ctx the parse tree
	 */
	void exitXqueryArgument(DB2Parser.XqueryArgumentContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#xmltableFunctionSpecification}.
	 * @param ctx the parse tree
	 */
	void enterXmltableFunctionSpecification(DB2Parser.XmltableFunctionSpecificationContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#xmltableFunctionSpecification}.
	 * @param ctx the parse tree
	 */
	void exitXmltableFunctionSpecification(DB2Parser.XmltableFunctionSpecificationContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#rowXqueryExpressionConstant}.
	 * @param ctx the parse tree
	 */
	void enterRowXqueryExpressionConstant(DB2Parser.RowXqueryExpressionConstantContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#rowXqueryExpressionConstant}.
	 * @param ctx the parse tree
	 */
	void exitRowXqueryExpressionConstant(DB2Parser.RowXqueryExpressionConstantContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#rowXqueryArgument}.
	 * @param ctx the parse tree
	 */
	void enterRowXqueryArgument(DB2Parser.RowXqueryArgumentContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#rowXqueryArgument}.
	 * @param ctx the parse tree
	 */
	void exitRowXqueryArgument(DB2Parser.RowXqueryArgumentContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#xqueryContextItemExpression}.
	 * @param ctx the parse tree
	 */
	void enterXqueryContextItemExpression(DB2Parser.XqueryContextItemExpressionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#xqueryContextItemExpression}.
	 * @param ctx the parse tree
	 */
	void exitXqueryContextItemExpression(DB2Parser.XqueryContextItemExpressionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#xqueryVariableExpression}.
	 * @param ctx the parse tree
	 */
	void enterXqueryVariableExpression(DB2Parser.XqueryVariableExpressionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#xqueryVariableExpression}.
	 * @param ctx the parse tree
	 */
	void exitXqueryVariableExpression(DB2Parser.XqueryVariableExpressionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#xmlTableRegularColumnDefinition}.
	 * @param ctx the parse tree
	 */
	void enterXmlTableRegularColumnDefinition(DB2Parser.XmlTableRegularColumnDefinitionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#xmlTableRegularColumnDefinition}.
	 * @param ctx the parse tree
	 */
	void exitXmlTableRegularColumnDefinition(DB2Parser.XmlTableRegularColumnDefinitionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#defaultClause}.
	 * @param ctx the parse tree
	 */
	void enterDefaultClause(DB2Parser.DefaultClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#defaultClause}.
	 * @param ctx the parse tree
	 */
	void exitDefaultClause(DB2Parser.DefaultClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#defaultClause1}.
	 * @param ctx the parse tree
	 */
	void enterDefaultClause1(DB2Parser.DefaultClause1Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#defaultClause1}.
	 * @param ctx the parse tree
	 */
	void exitDefaultClause1(DB2Parser.DefaultClause1Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#defaultClauseAllowables}.
	 * @param ctx the parse tree
	 */
	void enterDefaultClauseAllowables(DB2Parser.DefaultClauseAllowablesContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#defaultClauseAllowables}.
	 * @param ctx the parse tree
	 */
	void exitDefaultClauseAllowables(DB2Parser.DefaultClauseAllowablesContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#distinctTypeCastFunctionName}.
	 * @param ctx the parse tree
	 */
	void enterDistinctTypeCastFunctionName(DB2Parser.DistinctTypeCastFunctionNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#distinctTypeCastFunctionName}.
	 * @param ctx the parse tree
	 */
	void exitDistinctTypeCastFunctionName(DB2Parser.DistinctTypeCastFunctionNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#columnXqueryExpressionConstant}.
	 * @param ctx the parse tree
	 */
	void enterColumnXqueryExpressionConstant(DB2Parser.ColumnXqueryExpressionConstantContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#columnXqueryExpressionConstant}.
	 * @param ctx the parse tree
	 */
	void exitColumnXqueryExpressionConstant(DB2Parser.ColumnXqueryExpressionConstantContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#xmlTableOrdinalityColumnDefinition}.
	 * @param ctx the parse tree
	 */
	void enterXmlTableOrdinalityColumnDefinition(DB2Parser.XmlTableOrdinalityColumnDefinitionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#xmlTableOrdinalityColumnDefinition}.
	 * @param ctx the parse tree
	 */
	void exitXmlTableOrdinalityColumnDefinition(DB2Parser.XmlTableOrdinalityColumnDefinitionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#xmlnamespacesDeclaration}.
	 * @param ctx the parse tree
	 */
	void enterXmlnamespacesDeclaration(DB2Parser.XmlnamespacesDeclarationContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#xmlnamespacesDeclaration}.
	 * @param ctx the parse tree
	 */
	void exitXmlnamespacesDeclaration(DB2Parser.XmlnamespacesDeclarationContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#xmlnamespacesFunctionSpecification}.
	 * @param ctx the parse tree
	 */
	void enterXmlnamespacesFunctionSpecification(DB2Parser.XmlnamespacesFunctionSpecificationContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#xmlnamespacesFunctionSpecification}.
	 * @param ctx the parse tree
	 */
	void exitXmlnamespacesFunctionSpecification(DB2Parser.XmlnamespacesFunctionSpecificationContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#xmlnamespacesFunctionArguments}.
	 * @param ctx the parse tree
	 */
	void enterXmlnamespacesFunctionArguments(DB2Parser.XmlnamespacesFunctionArgumentsContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#xmlnamespacesFunctionArguments}.
	 * @param ctx the parse tree
	 */
	void exitXmlnamespacesFunctionArguments(DB2Parser.XmlnamespacesFunctionArgumentsContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#namespaceUri}.
	 * @param ctx the parse tree
	 */
	void enterNamespaceUri(DB2Parser.NamespaceUriContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#namespaceUri}.
	 * @param ctx the parse tree
	 */
	void exitNamespaceUri(DB2Parser.NamespaceUriContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#namespacePrefix}.
	 * @param ctx the parse tree
	 */
	void enterNamespacePrefix(DB2Parser.NamespacePrefixContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#namespacePrefix}.
	 * @param ctx the parse tree
	 */
	void exitNamespacePrefix(DB2Parser.NamespacePrefixContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#timeZoneSpecificExpression}.
	 * @param ctx the parse tree
	 */
	void enterTimeZoneSpecificExpression(DB2Parser.TimeZoneSpecificExpressionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#timeZoneSpecificExpression}.
	 * @param ctx the parse tree
	 */
	void exitTimeZoneSpecificExpression(DB2Parser.TimeZoneSpecificExpressionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#timeZoneExpressionSubset}.
	 * @param ctx the parse tree
	 */
	void enterTimeZoneExpressionSubset(DB2Parser.TimeZoneExpressionSubsetContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#timeZoneExpressionSubset}.
	 * @param ctx the parse tree
	 */
	void exitTimeZoneExpressionSubset(DB2Parser.TimeZoneExpressionSubsetContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#caseExpression}.
	 * @param ctx the parse tree
	 */
	void enterCaseExpression(DB2Parser.CaseExpressionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#caseExpression}.
	 * @param ctx the parse tree
	 */
	void exitCaseExpression(DB2Parser.CaseExpressionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#resultExpression}.
	 * @param ctx the parse tree
	 */
	void enterResultExpression(DB2Parser.ResultExpressionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#resultExpression}.
	 * @param ctx the parse tree
	 */
	void exitResultExpression(DB2Parser.ResultExpressionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#searchedWhenClause}.
	 * @param ctx the parse tree
	 */
	void enterSearchedWhenClause(DB2Parser.SearchedWhenClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#searchedWhenClause}.
	 * @param ctx the parse tree
	 */
	void exitSearchedWhenClause(DB2Parser.SearchedWhenClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#simpleWhenClause}.
	 * @param ctx the parse tree
	 */
	void enterSimpleWhenClause(DB2Parser.SimpleWhenClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#simpleWhenClause}.
	 * @param ctx the parse tree
	 */
	void exitSimpleWhenClause(DB2Parser.SimpleWhenClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#searchCondition}.
	 * @param ctx the parse tree
	 */
	void enterSearchCondition(DB2Parser.SearchConditionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#searchCondition}.
	 * @param ctx the parse tree
	 */
	void exitSearchCondition(DB2Parser.SearchConditionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#checkCondition}.
	 * @param ctx the parse tree
	 */
	void enterCheckCondition(DB2Parser.CheckConditionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#checkCondition}.
	 * @param ctx the parse tree
	 */
	void exitCheckCondition(DB2Parser.CheckConditionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#predicate}.
	 * @param ctx the parse tree
	 */
	void enterPredicate(DB2Parser.PredicateContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#predicate}.
	 * @param ctx the parse tree
	 */
	void exitPredicate(DB2Parser.PredicateContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#basicPredicate}.
	 * @param ctx the parse tree
	 */
	void enterBasicPredicate(DB2Parser.BasicPredicateContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#basicPredicate}.
	 * @param ctx the parse tree
	 */
	void exitBasicPredicate(DB2Parser.BasicPredicateContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#rowValueExpression}.
	 * @param ctx the parse tree
	 */
	void enterRowValueExpression(DB2Parser.RowValueExpressionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#rowValueExpression}.
	 * @param ctx the parse tree
	 */
	void exitRowValueExpression(DB2Parser.RowValueExpressionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#quantifiedPredicate}.
	 * @param ctx the parse tree
	 */
	void enterQuantifiedPredicate(DB2Parser.QuantifiedPredicateContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#quantifiedPredicate}.
	 * @param ctx the parse tree
	 */
	void exitQuantifiedPredicate(DB2Parser.QuantifiedPredicateContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#arrayExistsPredicate}.
	 * @param ctx the parse tree
	 */
	void enterArrayExistsPredicate(DB2Parser.ArrayExistsPredicateContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#arrayExistsPredicate}.
	 * @param ctx the parse tree
	 */
	void exitArrayExistsPredicate(DB2Parser.ArrayExistsPredicateContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#betweenPredicate}.
	 * @param ctx the parse tree
	 */
	void enterBetweenPredicate(DB2Parser.BetweenPredicateContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#betweenPredicate}.
	 * @param ctx the parse tree
	 */
	void exitBetweenPredicate(DB2Parser.BetweenPredicateContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#distinctPredicate}.
	 * @param ctx the parse tree
	 */
	void enterDistinctPredicate(DB2Parser.DistinctPredicateContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#distinctPredicate}.
	 * @param ctx the parse tree
	 */
	void exitDistinctPredicate(DB2Parser.DistinctPredicateContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#existsPredicate}.
	 * @param ctx the parse tree
	 */
	void enterExistsPredicate(DB2Parser.ExistsPredicateContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#existsPredicate}.
	 * @param ctx the parse tree
	 */
	void exitExistsPredicate(DB2Parser.ExistsPredicateContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#inPredicate}.
	 * @param ctx the parse tree
	 */
	void enterInPredicate(DB2Parser.InPredicateContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#inPredicate}.
	 * @param ctx the parse tree
	 */
	void exitInPredicate(DB2Parser.InPredicateContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#likePredicate}.
	 * @param ctx the parse tree
	 */
	void enterLikePredicate(DB2Parser.LikePredicateContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#likePredicate}.
	 * @param ctx the parse tree
	 */
	void exitLikePredicate(DB2Parser.LikePredicateContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#nullPredicate}.
	 * @param ctx the parse tree
	 */
	void enterNullPredicate(DB2Parser.NullPredicateContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#nullPredicate}.
	 * @param ctx the parse tree
	 */
	void exitNullPredicate(DB2Parser.NullPredicateContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#xmlExistsPredicate}.
	 * @param ctx the parse tree
	 */
	void enterXmlExistsPredicate(DB2Parser.XmlExistsPredicateContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#xmlExistsPredicate}.
	 * @param ctx the parse tree
	 */
	void exitXmlExistsPredicate(DB2Parser.XmlExistsPredicateContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#arrayExpression}.
	 * @param ctx the parse tree
	 */
	void enterArrayExpression(DB2Parser.ArrayExpressionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#arrayExpression}.
	 * @param ctx the parse tree
	 */
	void exitArrayExpression(DB2Parser.ArrayExpressionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#castSpecification}.
	 * @param ctx the parse tree
	 */
	void enterCastSpecification(DB2Parser.CastSpecificationContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#castSpecification}.
	 * @param ctx the parse tree
	 */
	void exitCastSpecification(DB2Parser.CastSpecificationContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#parameterMarker}.
	 * @param ctx the parse tree
	 */
	void enterParameterMarker(DB2Parser.ParameterMarkerContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#parameterMarker}.
	 * @param ctx the parse tree
	 */
	void exitParameterMarker(DB2Parser.ParameterMarkerContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#castDataType}.
	 * @param ctx the parse tree
	 */
	void enterCastDataType(DB2Parser.CastDataTypeContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#castDataType}.
	 * @param ctx the parse tree
	 */
	void exitCastDataType(DB2Parser.CastDataTypeContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#castBuiltInType}.
	 * @param ctx the parse tree
	 */
	void enterCastBuiltInType(DB2Parser.CastBuiltInTypeContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#castBuiltInType}.
	 * @param ctx the parse tree
	 */
	void exitCastBuiltInType(DB2Parser.CastBuiltInTypeContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#integerInParens}.
	 * @param ctx the parse tree
	 */
	void enterIntegerInParens(DB2Parser.IntegerInParensContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#integerInParens}.
	 * @param ctx the parse tree
	 */
	void exitIntegerInParens(DB2Parser.IntegerInParensContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#length}.
	 * @param ctx the parse tree
	 */
	void enterLength(DB2Parser.LengthContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#length}.
	 * @param ctx the parse tree
	 */
	void exitLength(DB2Parser.LengthContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#ccsidQualifier}.
	 * @param ctx the parse tree
	 */
	void enterCcsidQualifier(DB2Parser.CcsidQualifierContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#ccsidQualifier}.
	 * @param ctx the parse tree
	 */
	void exitCcsidQualifier(DB2Parser.CcsidQualifierContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#forDataQualifier}.
	 * @param ctx the parse tree
	 */
	void enterForDataQualifier(DB2Parser.ForDataQualifierContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#forDataQualifier}.
	 * @param ctx the parse tree
	 */
	void exitForDataQualifier(DB2Parser.ForDataQualifierContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#distinctTypeName}.
	 * @param ctx the parse tree
	 */
	void enterDistinctTypeName(DB2Parser.DistinctTypeNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#distinctTypeName}.
	 * @param ctx the parse tree
	 */
	void exitDistinctTypeName(DB2Parser.DistinctTypeNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#arrayType}.
	 * @param ctx the parse tree
	 */
	void enterArrayType(DB2Parser.ArrayTypeContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#arrayType}.
	 * @param ctx the parse tree
	 */
	void exitArrayType(DB2Parser.ArrayTypeContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#literal}.
	 * @param ctx the parse tree
	 */
	void enterLiteral(DB2Parser.LiteralContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#literal}.
	 * @param ctx the parse tree
	 */
	void exitLiteral(DB2Parser.LiteralContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#ccsidValue}.
	 * @param ctx the parse tree
	 */
	void enterCcsidValue(DB2Parser.CcsidValueContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#ccsidValue}.
	 * @param ctx the parse tree
	 */
	void exitCcsidValue(DB2Parser.CcsidValueContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#columnName}.
	 * @param ctx the parse tree
	 */
	void enterColumnName(DB2Parser.ColumnNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#columnName}.
	 * @param ctx the parse tree
	 */
	void exitColumnName(DB2Parser.ColumnNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#sourceColumnName}.
	 * @param ctx the parse tree
	 */
	void enterSourceColumnName(DB2Parser.SourceColumnNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#sourceColumnName}.
	 * @param ctx the parse tree
	 */
	void exitSourceColumnName(DB2Parser.SourceColumnNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#targetColumnName}.
	 * @param ctx the parse tree
	 */
	void enterTargetColumnName(DB2Parser.TargetColumnNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#targetColumnName}.
	 * @param ctx the parse tree
	 */
	void exitTargetColumnName(DB2Parser.TargetColumnNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#newColumnName}.
	 * @param ctx the parse tree
	 */
	void enterNewColumnName(DB2Parser.NewColumnNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#newColumnName}.
	 * @param ctx the parse tree
	 */
	void exitNewColumnName(DB2Parser.NewColumnNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#beginColumnName}.
	 * @param ctx the parse tree
	 */
	void enterBeginColumnName(DB2Parser.BeginColumnNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#beginColumnName}.
	 * @param ctx the parse tree
	 */
	void exitBeginColumnName(DB2Parser.BeginColumnNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#endColumnName}.
	 * @param ctx the parse tree
	 */
	void enterEndColumnName(DB2Parser.EndColumnNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#endColumnName}.
	 * @param ctx the parse tree
	 */
	void exitEndColumnName(DB2Parser.EndColumnNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#correlationName}.
	 * @param ctx the parse tree
	 */
	void enterCorrelationName(DB2Parser.CorrelationNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#correlationName}.
	 * @param ctx the parse tree
	 */
	void exitCorrelationName(DB2Parser.CorrelationNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#locationName}.
	 * @param ctx the parse tree
	 */
	void enterLocationName(DB2Parser.LocationNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#locationName}.
	 * @param ctx the parse tree
	 */
	void exitLocationName(DB2Parser.LocationNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#schemaName}.
	 * @param ctx the parse tree
	 */
	void enterSchemaName(DB2Parser.SchemaNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#schemaName}.
	 * @param ctx the parse tree
	 */
	void exitSchemaName(DB2Parser.SchemaNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#tableName}.
	 * @param ctx the parse tree
	 */
	void enterTableName(DB2Parser.TableNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#tableName}.
	 * @param ctx the parse tree
	 */
	void exitTableName(DB2Parser.TableNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#alterTableName}.
	 * @param ctx the parse tree
	 */
	void enterAlterTableName(DB2Parser.AlterTableNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#alterTableName}.
	 * @param ctx the parse tree
	 */
	void exitAlterTableName(DB2Parser.AlterTableNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#auxTableName}.
	 * @param ctx the parse tree
	 */
	void enterAuxTableName(DB2Parser.AuxTableNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#auxTableName}.
	 * @param ctx the parse tree
	 */
	void exitAuxTableName(DB2Parser.AuxTableNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#historyTableName}.
	 * @param ctx the parse tree
	 */
	void enterHistoryTableName(DB2Parser.HistoryTableNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#historyTableName}.
	 * @param ctx the parse tree
	 */
	void exitHistoryTableName(DB2Parser.HistoryTableNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#cloneTableName}.
	 * @param ctx the parse tree
	 */
	void enterCloneTableName(DB2Parser.CloneTableNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#cloneTableName}.
	 * @param ctx the parse tree
	 */
	void exitCloneTableName(DB2Parser.CloneTableNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#archiveTableName}.
	 * @param ctx the parse tree
	 */
	void enterArchiveTableName(DB2Parser.ArchiveTableNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#archiveTableName}.
	 * @param ctx the parse tree
	 */
	void exitArchiveTableName(DB2Parser.ArchiveTableNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#viewName}.
	 * @param ctx the parse tree
	 */
	void enterViewName(DB2Parser.ViewNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#viewName}.
	 * @param ctx the parse tree
	 */
	void exitViewName(DB2Parser.ViewNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#programName}.
	 * @param ctx the parse tree
	 */
	void enterProgramName(DB2Parser.ProgramNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#programName}.
	 * @param ctx the parse tree
	 */
	void exitProgramName(DB2Parser.ProgramNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#packageName}.
	 * @param ctx the parse tree
	 */
	void enterPackageName(DB2Parser.PackageNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#packageName}.
	 * @param ctx the parse tree
	 */
	void exitPackageName(DB2Parser.PackageNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#planName}.
	 * @param ctx the parse tree
	 */
	void enterPlanName(DB2Parser.PlanNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#planName}.
	 * @param ctx the parse tree
	 */
	void exitPlanName(DB2Parser.PlanNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#typeName}.
	 * @param ctx the parse tree
	 */
	void enterTypeName(DB2Parser.TypeNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#typeName}.
	 * @param ctx the parse tree
	 */
	void exitTypeName(DB2Parser.TypeNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#variableName}.
	 * @param ctx the parse tree
	 */
	void enterVariableName(DB2Parser.VariableNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#variableName}.
	 * @param ctx the parse tree
	 */
	void exitVariableName(DB2Parser.VariableNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#arrayTypeName}.
	 * @param ctx the parse tree
	 */
	void enterArrayTypeName(DB2Parser.ArrayTypeNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#arrayTypeName}.
	 * @param ctx the parse tree
	 */
	void exitArrayTypeName(DB2Parser.ArrayTypeNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#jarName}.
	 * @param ctx the parse tree
	 */
	void enterJarName(DB2Parser.JarNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#jarName}.
	 * @param ctx the parse tree
	 */
	void exitJarName(DB2Parser.JarNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#savepointName}.
	 * @param ctx the parse tree
	 */
	void enterSavepointName(DB2Parser.SavepointNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#savepointName}.
	 * @param ctx the parse tree
	 */
	void exitSavepointName(DB2Parser.SavepointNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#aliasName}.
	 * @param ctx the parse tree
	 */
	void enterAliasName(DB2Parser.AliasNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#aliasName}.
	 * @param ctx the parse tree
	 */
	void exitAliasName(DB2Parser.AliasNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#constraintName}.
	 * @param ctx the parse tree
	 */
	void enterConstraintName(DB2Parser.ConstraintNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#constraintName}.
	 * @param ctx the parse tree
	 */
	void exitConstraintName(DB2Parser.ConstraintNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#routineVersionID}.
	 * @param ctx the parse tree
	 */
	void enterRoutineVersionID(DB2Parser.RoutineVersionIDContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#routineVersionID}.
	 * @param ctx the parse tree
	 */
	void exitRoutineVersionID(DB2Parser.RoutineVersionIDContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#versionID}.
	 * @param ctx the parse tree
	 */
	void enterVersionID(DB2Parser.VersionIDContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#versionID}.
	 * @param ctx the parse tree
	 */
	void exitVersionID(DB2Parser.VersionIDContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#indexName}.
	 * @param ctx the parse tree
	 */
	void enterIndexName(DB2Parser.IndexNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#indexName}.
	 * @param ctx the parse tree
	 */
	void exitIndexName(DB2Parser.IndexNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#maskName}.
	 * @param ctx the parse tree
	 */
	void enterMaskName(DB2Parser.MaskNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#maskName}.
	 * @param ctx the parse tree
	 */
	void exitMaskName(DB2Parser.MaskNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#permissionName}.
	 * @param ctx the parse tree
	 */
	void enterPermissionName(DB2Parser.PermissionNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#permissionName}.
	 * @param ctx the parse tree
	 */
	void exitPermissionName(DB2Parser.PermissionNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#procedureName}.
	 * @param ctx the parse tree
	 */
	void enterProcedureName(DB2Parser.ProcedureNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#procedureName}.
	 * @param ctx the parse tree
	 */
	void exitProcedureName(DB2Parser.ProcedureNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#sequenceName}.
	 * @param ctx the parse tree
	 */
	void enterSequenceName(DB2Parser.SequenceNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#sequenceName}.
	 * @param ctx the parse tree
	 */
	void exitSequenceName(DB2Parser.SequenceNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#memberName}.
	 * @param ctx the parse tree
	 */
	void enterMemberName(DB2Parser.MemberNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#memberName}.
	 * @param ctx the parse tree
	 */
	void exitMemberName(DB2Parser.MemberNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#databaseName}.
	 * @param ctx the parse tree
	 */
	void enterDatabaseName(DB2Parser.DatabaseNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#databaseName}.
	 * @param ctx the parse tree
	 */
	void exitDatabaseName(DB2Parser.DatabaseNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#tablespaceName}.
	 * @param ctx the parse tree
	 */
	void enterTablespaceName(DB2Parser.TablespaceNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#tablespaceName}.
	 * @param ctx the parse tree
	 */
	void exitTablespaceName(DB2Parser.TablespaceNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#acceleratorName}.
	 * @param ctx the parse tree
	 */
	void enterAcceleratorName(DB2Parser.AcceleratorNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#acceleratorName}.
	 * @param ctx the parse tree
	 */
	void exitAcceleratorName(DB2Parser.AcceleratorNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#catalogName}.
	 * @param ctx the parse tree
	 */
	void enterCatalogName(DB2Parser.CatalogNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#catalogName}.
	 * @param ctx the parse tree
	 */
	void exitCatalogName(DB2Parser.CatalogNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#triggerName}.
	 * @param ctx the parse tree
	 */
	void enterTriggerName(DB2Parser.TriggerNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#triggerName}.
	 * @param ctx the parse tree
	 */
	void exitTriggerName(DB2Parser.TriggerNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#contextName}.
	 * @param ctx the parse tree
	 */
	void enterContextName(DB2Parser.ContextNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#contextName}.
	 * @param ctx the parse tree
	 */
	void exitContextName(DB2Parser.ContextNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#authorizationName}.
	 * @param ctx the parse tree
	 */
	void enterAuthorizationName(DB2Parser.AuthorizationNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#authorizationName}.
	 * @param ctx the parse tree
	 */
	void exitAuthorizationName(DB2Parser.AuthorizationNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#profileName}.
	 * @param ctx the parse tree
	 */
	void enterProfileName(DB2Parser.ProfileNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#profileName}.
	 * @param ctx the parse tree
	 */
	void exitProfileName(DB2Parser.ProfileNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#roleName}.
	 * @param ctx the parse tree
	 */
	void enterRoleName(DB2Parser.RoleNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#roleName}.
	 * @param ctx the parse tree
	 */
	void exitRoleName(DB2Parser.RoleNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#seclabelName}.
	 * @param ctx the parse tree
	 */
	void enterSeclabelName(DB2Parser.SeclabelNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#seclabelName}.
	 * @param ctx the parse tree
	 */
	void exitSeclabelName(DB2Parser.SeclabelNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#parameterName}.
	 * @param ctx the parse tree
	 */
	void enterParameterName(DB2Parser.ParameterNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#parameterName}.
	 * @param ctx the parse tree
	 */
	void exitParameterName(DB2Parser.ParameterNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#addressValue}.
	 * @param ctx the parse tree
	 */
	void enterAddressValue(DB2Parser.AddressValueContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#addressValue}.
	 * @param ctx the parse tree
	 */
	void exitAddressValue(DB2Parser.AddressValueContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#jobnameValue}.
	 * @param ctx the parse tree
	 */
	void enterJobnameValue(DB2Parser.JobnameValueContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#jobnameValue}.
	 * @param ctx the parse tree
	 */
	void exitJobnameValue(DB2Parser.JobnameValueContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#servauthValue}.
	 * @param ctx the parse tree
	 */
	void enterServauthValue(DB2Parser.ServauthValueContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#servauthValue}.
	 * @param ctx the parse tree
	 */
	void exitServauthValue(DB2Parser.ServauthValueContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#encryptionValue}.
	 * @param ctx the parse tree
	 */
	void enterEncryptionValue(DB2Parser.EncryptionValueContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#encryptionValue}.
	 * @param ctx the parse tree
	 */
	void exitEncryptionValue(DB2Parser.EncryptionValueContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#bpName}.
	 * @param ctx the parse tree
	 */
	void enterBpName(DB2Parser.BpNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#bpName}.
	 * @param ctx the parse tree
	 */
	void exitBpName(DB2Parser.BpNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#stogroupName}.
	 * @param ctx the parse tree
	 */
	void enterStogroupName(DB2Parser.StogroupNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#stogroupName}.
	 * @param ctx the parse tree
	 */
	void exitStogroupName(DB2Parser.StogroupNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#dcName}.
	 * @param ctx the parse tree
	 */
	void enterDcName(DB2Parser.DcNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#dcName}.
	 * @param ctx the parse tree
	 */
	void exitDcName(DB2Parser.DcNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#mcName}.
	 * @param ctx the parse tree
	 */
	void enterMcName(DB2Parser.McNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#mcName}.
	 * @param ctx the parse tree
	 */
	void exitMcName(DB2Parser.McNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#scName}.
	 * @param ctx the parse tree
	 */
	void enterScName(DB2Parser.ScNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#scName}.
	 * @param ctx the parse tree
	 */
	void exitScName(DB2Parser.ScNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#volumeID}.
	 * @param ctx the parse tree
	 */
	void enterVolumeID(DB2Parser.VolumeIDContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#volumeID}.
	 * @param ctx the parse tree
	 */
	void exitVolumeID(DB2Parser.VolumeIDContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#keyLabelName}.
	 * @param ctx the parse tree
	 */
	void enterKeyLabelName(DB2Parser.KeyLabelNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#keyLabelName}.
	 * @param ctx the parse tree
	 */
	void exitKeyLabelName(DB2Parser.KeyLabelNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#functionName}.
	 * @param ctx the parse tree
	 */
	void enterFunctionName(DB2Parser.FunctionNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#functionName}.
	 * @param ctx the parse tree
	 */
	void exitFunctionName(DB2Parser.FunctionNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#specificName}.
	 * @param ctx the parse tree
	 */
	void enterSpecificName(DB2Parser.SpecificNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#specificName}.
	 * @param ctx the parse tree
	 */
	void exitSpecificName(DB2Parser.SpecificNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#hostLabel}.
	 * @param ctx the parse tree
	 */
	void enterHostLabel(DB2Parser.HostLabelContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#hostLabel}.
	 * @param ctx the parse tree
	 */
	void exitHostLabel(DB2Parser.HostLabelContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#hostVariable}.
	 * @param ctx the parse tree
	 */
	void enterHostVariable(DB2Parser.HostVariableContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#hostVariable}.
	 * @param ctx the parse tree
	 */
	void exitHostVariable(DB2Parser.HostVariableContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#hostIdentifier}.
	 * @param ctx the parse tree
	 */
	void enterHostIdentifier(DB2Parser.HostIdentifierContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#hostIdentifier}.
	 * @param ctx the parse tree
	 */
	void exitHostIdentifier(DB2Parser.HostIdentifierContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#hostStructure}.
	 * @param ctx the parse tree
	 */
	void enterHostStructure(DB2Parser.HostStructureContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#hostStructure}.
	 * @param ctx the parse tree
	 */
	void exitHostStructure(DB2Parser.HostStructureContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#nullIndicator}.
	 * @param ctx the parse tree
	 */
	void enterNullIndicator(DB2Parser.NullIndicatorContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#nullIndicator}.
	 * @param ctx the parse tree
	 */
	void exitNullIndicator(DB2Parser.NullIndicatorContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#nullIndicatorStructure}.
	 * @param ctx the parse tree
	 */
	void enterNullIndicatorStructure(DB2Parser.NullIndicatorStructureContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#nullIndicatorStructure}.
	 * @param ctx the parse tree
	 */
	void exitNullIndicatorStructure(DB2Parser.NullIndicatorStructureContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#globalVariableName}.
	 * @param ctx the parse tree
	 */
	void enterGlobalVariableName(DB2Parser.GlobalVariableNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#globalVariableName}.
	 * @param ctx the parse tree
	 */
	void exitGlobalVariableName(DB2Parser.GlobalVariableNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#sqlParameterName}.
	 * @param ctx the parse tree
	 */
	void enterSqlParameterName(DB2Parser.SqlParameterNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#sqlParameterName}.
	 * @param ctx the parse tree
	 */
	void exitSqlParameterName(DB2Parser.SqlParameterNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#sqlVariableName}.
	 * @param ctx the parse tree
	 */
	void enterSqlVariableName(DB2Parser.SqlVariableNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#sqlVariableName}.
	 * @param ctx the parse tree
	 */
	void exitSqlVariableName(DB2Parser.SqlVariableNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#transitionVariableName}.
	 * @param ctx the parse tree
	 */
	void enterTransitionVariableName(DB2Parser.TransitionVariableNameContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#transitionVariableName}.
	 * @param ctx the parse tree
	 */
	void exitTransitionVariableName(DB2Parser.TransitionVariableNameContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#synonym}.
	 * @param ctx the parse tree
	 */
	void enterSynonym(DB2Parser.SynonymContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#synonym}.
	 * @param ctx the parse tree
	 */
	void exitSynonym(DB2Parser.SynonymContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#variable}.
	 * @param ctx the parse tree
	 */
	void enterVariable(DB2Parser.VariableContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#variable}.
	 * @param ctx the parse tree
	 */
	void exitVariable(DB2Parser.VariableContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#intoClause}.
	 * @param ctx the parse tree
	 */
	void enterIntoClause(DB2Parser.IntoClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#intoClause}.
	 * @param ctx the parse tree
	 */
	void exitIntoClause(DB2Parser.IntoClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#correlationClause}.
	 * @param ctx the parse tree
	 */
	void enterCorrelationClause(DB2Parser.CorrelationClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#correlationClause}.
	 * @param ctx the parse tree
	 */
	void exitCorrelationClause(DB2Parser.CorrelationClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#fromClause}.
	 * @param ctx the parse tree
	 */
	void enterFromClause(DB2Parser.FromClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#fromClause}.
	 * @param ctx the parse tree
	 */
	void exitFromClause(DB2Parser.FromClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#tableReference}.
	 * @param ctx the parse tree
	 */
	void enterTableReference(DB2Parser.TableReferenceContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#tableReference}.
	 * @param ctx the parse tree
	 */
	void exitTableReference(DB2Parser.TableReferenceContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#singleTableReference}.
	 * @param ctx the parse tree
	 */
	void enterSingleTableReference(DB2Parser.SingleTableReferenceContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#singleTableReference}.
	 * @param ctx the parse tree
	 */
	void exitSingleTableReference(DB2Parser.SingleTableReferenceContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#periodSpecification}.
	 * @param ctx the parse tree
	 */
	void enterPeriodSpecification(DB2Parser.PeriodSpecificationContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#periodSpecification}.
	 * @param ctx the parse tree
	 */
	void exitPeriodSpecification(DB2Parser.PeriodSpecificationContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#periodClause}.
	 * @param ctx the parse tree
	 */
	void enterPeriodClause(DB2Parser.PeriodClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#periodClause}.
	 * @param ctx the parse tree
	 */
	void exitPeriodClause(DB2Parser.PeriodClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#nestedTableExpression}.
	 * @param ctx the parse tree
	 */
	void enterNestedTableExpression(DB2Parser.NestedTableExpressionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#nestedTableExpression}.
	 * @param ctx the parse tree
	 */
	void exitNestedTableExpression(DB2Parser.NestedTableExpressionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#dataChangeTableReference}.
	 * @param ctx the parse tree
	 */
	void enterDataChangeTableReference(DB2Parser.DataChangeTableReferenceContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#dataChangeTableReference}.
	 * @param ctx the parse tree
	 */
	void exitDataChangeTableReference(DB2Parser.DataChangeTableReferenceContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#tableFunctionReference}.
	 * @param ctx the parse tree
	 */
	void enterTableFunctionReference(DB2Parser.TableFunctionReferenceContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#tableFunctionReference}.
	 * @param ctx the parse tree
	 */
	void exitTableFunctionReference(DB2Parser.TableFunctionReferenceContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#tableUdfCardinalityClause}.
	 * @param ctx the parse tree
	 */
	void enterTableUdfCardinalityClause(DB2Parser.TableUdfCardinalityClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#tableUdfCardinalityClause}.
	 * @param ctx the parse tree
	 */
	void exitTableUdfCardinalityClause(DB2Parser.TableUdfCardinalityClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#typedCorrelationClause}.
	 * @param ctx the parse tree
	 */
	void enterTypedCorrelationClause(DB2Parser.TypedCorrelationClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#typedCorrelationClause}.
	 * @param ctx the parse tree
	 */
	void exitTypedCorrelationClause(DB2Parser.TypedCorrelationClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#tableLocatorReference}.
	 * @param ctx the parse tree
	 */
	void enterTableLocatorReference(DB2Parser.TableLocatorReferenceContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#tableLocatorReference}.
	 * @param ctx the parse tree
	 */
	void exitTableLocatorReference(DB2Parser.TableLocatorReferenceContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#xmltableExpression}.
	 * @param ctx the parse tree
	 */
	void enterXmltableExpression(DB2Parser.XmltableExpressionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#xmltableExpression}.
	 * @param ctx the parse tree
	 */
	void exitXmltableExpression(DB2Parser.XmltableExpressionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#collectionDerivedTable}.
	 * @param ctx the parse tree
	 */
	void enterCollectionDerivedTable(DB2Parser.CollectionDerivedTableContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#collectionDerivedTable}.
	 * @param ctx the parse tree
	 */
	void exitCollectionDerivedTable(DB2Parser.CollectionDerivedTableContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#joinCondition}.
	 * @param ctx the parse tree
	 */
	void enterJoinCondition(DB2Parser.JoinConditionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#joinCondition}.
	 * @param ctx the parse tree
	 */
	void exitJoinCondition(DB2Parser.JoinConditionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#fullJoinExpression}.
	 * @param ctx the parse tree
	 */
	void enterFullJoinExpression(DB2Parser.FullJoinExpressionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#fullJoinExpression}.
	 * @param ctx the parse tree
	 */
	void exitFullJoinExpression(DB2Parser.FullJoinExpressionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#castFunction}.
	 * @param ctx the parse tree
	 */
	void enterCastFunction(DB2Parser.CastFunctionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#castFunction}.
	 * @param ctx the parse tree
	 */
	void exitCastFunction(DB2Parser.CastFunctionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#ordinaryArrayExpression}.
	 * @param ctx the parse tree
	 */
	void enterOrdinaryArrayExpression(DB2Parser.OrdinaryArrayExpressionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#ordinaryArrayExpression}.
	 * @param ctx the parse tree
	 */
	void exitOrdinaryArrayExpression(DB2Parser.OrdinaryArrayExpressionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#associativeArrayExpression}.
	 * @param ctx the parse tree
	 */
	void enterAssociativeArrayExpression(DB2Parser.AssociativeArrayExpressionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#associativeArrayExpression}.
	 * @param ctx the parse tree
	 */
	void exitAssociativeArrayExpression(DB2Parser.AssociativeArrayExpressionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#comparison}.
	 * @param ctx the parse tree
	 */
	void enterComparison(DB2Parser.ComparisonContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#comparison}.
	 * @param ctx the parse tree
	 */
	void exitComparison(DB2Parser.ComparisonContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#whereClause}.
	 * @param ctx the parse tree
	 */
	void enterWhereClause(DB2Parser.WhereClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#whereClause}.
	 * @param ctx the parse tree
	 */
	void exitWhereClause(DB2Parser.WhereClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#groupByClause}.
	 * @param ctx the parse tree
	 */
	void enterGroupByClause(DB2Parser.GroupByClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#groupByClause}.
	 * @param ctx the parse tree
	 */
	void exitGroupByClause(DB2Parser.GroupByClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#havingClause}.
	 * @param ctx the parse tree
	 */
	void enterHavingClause(DB2Parser.HavingClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#havingClause}.
	 * @param ctx the parse tree
	 */
	void exitHavingClause(DB2Parser.HavingClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#groupingExpression}.
	 * @param ctx the parse tree
	 */
	void enterGroupingExpression(DB2Parser.GroupingExpressionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#groupingExpression}.
	 * @param ctx the parse tree
	 */
	void exitGroupingExpression(DB2Parser.GroupingExpressionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#groupingSets}.
	 * @param ctx the parse tree
	 */
	void enterGroupingSets(DB2Parser.GroupingSetsContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#groupingSets}.
	 * @param ctx the parse tree
	 */
	void exitGroupingSets(DB2Parser.GroupingSetsContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#groupingSetsGroup}.
	 * @param ctx the parse tree
	 */
	void enterGroupingSetsGroup(DB2Parser.GroupingSetsGroupContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#groupingSetsGroup}.
	 * @param ctx the parse tree
	 */
	void exitGroupingSetsGroup(DB2Parser.GroupingSetsGroupContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#superGroups}.
	 * @param ctx the parse tree
	 */
	void enterSuperGroups(DB2Parser.SuperGroupsContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#superGroups}.
	 * @param ctx the parse tree
	 */
	void exitSuperGroups(DB2Parser.SuperGroupsContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#selectColumns}.
	 * @param ctx the parse tree
	 */
	void enterSelectColumns(DB2Parser.SelectColumnsContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#selectColumns}.
	 * @param ctx the parse tree
	 */
	void exitSelectColumns(DB2Parser.SelectColumnsContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#unpackedRow}.
	 * @param ctx the parse tree
	 */
	void enterUnpackedRow(DB2Parser.UnpackedRowContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#unpackedRow}.
	 * @param ctx the parse tree
	 */
	void exitUnpackedRow(DB2Parser.UnpackedRowContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#selectClause}.
	 * @param ctx the parse tree
	 */
	void enterSelectClause(DB2Parser.SelectClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#selectClause}.
	 * @param ctx the parse tree
	 */
	void exitSelectClause(DB2Parser.SelectClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#subSelect}.
	 * @param ctx the parse tree
	 */
	void enterSubSelect(DB2Parser.SubSelectContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#subSelect}.
	 * @param ctx the parse tree
	 */
	void exitSubSelect(DB2Parser.SubSelectContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#limitClause}.
	 * @param ctx the parse tree
	 */
	void enterLimitClause(DB2Parser.LimitClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#limitClause}.
	 * @param ctx the parse tree
	 */
	void exitLimitClause(DB2Parser.LimitClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#limitRowCount}.
	 * @param ctx the parse tree
	 */
	void enterLimitRowCount(DB2Parser.LimitRowCountContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#limitRowCount}.
	 * @param ctx the parse tree
	 */
	void exitLimitRowCount(DB2Parser.LimitRowCountContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#selectIntoStatement}.
	 * @param ctx the parse tree
	 */
	void enterSelectIntoStatement(DB2Parser.SelectIntoStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#selectIntoStatement}.
	 * @param ctx the parse tree
	 */
	void exitSelectIntoStatement(DB2Parser.SelectIntoStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#selectStatement}.
	 * @param ctx the parse tree
	 */
	void enterSelectStatement(DB2Parser.SelectStatementContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#selectStatement}.
	 * @param ctx the parse tree
	 */
	void exitSelectStatement(DB2Parser.SelectStatementContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#commonTableExpression}.
	 * @param ctx the parse tree
	 */
	void enterCommonTableExpression(DB2Parser.CommonTableExpressionContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#commonTableExpression}.
	 * @param ctx the parse tree
	 */
	void exitCommonTableExpression(DB2Parser.CommonTableExpressionContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#updateClause}.
	 * @param ctx the parse tree
	 */
	void enterUpdateClause(DB2Parser.UpdateClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#updateClause}.
	 * @param ctx the parse tree
	 */
	void exitUpdateClause(DB2Parser.UpdateClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#readOnlyClause}.
	 * @param ctx the parse tree
	 */
	void enterReadOnlyClause(DB2Parser.ReadOnlyClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#readOnlyClause}.
	 * @param ctx the parse tree
	 */
	void exitReadOnlyClause(DB2Parser.ReadOnlyClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#optimizeClause}.
	 * @param ctx the parse tree
	 */
	void enterOptimizeClause(DB2Parser.OptimizeClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#optimizeClause}.
	 * @param ctx the parse tree
	 */
	void exitOptimizeClause(DB2Parser.OptimizeClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#isolationClause}.
	 * @param ctx the parse tree
	 */
	void enterIsolationClause(DB2Parser.IsolationClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#isolationClause}.
	 * @param ctx the parse tree
	 */
	void exitIsolationClause(DB2Parser.IsolationClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#lockClause}.
	 * @param ctx the parse tree
	 */
	void enterLockClause(DB2Parser.LockClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#lockClause}.
	 * @param ctx the parse tree
	 */
	void exitLockClause(DB2Parser.LockClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#skipLockedDataClause}.
	 * @param ctx the parse tree
	 */
	void enterSkipLockedDataClause(DB2Parser.SkipLockedDataClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#skipLockedDataClause}.
	 * @param ctx the parse tree
	 */
	void exitSkipLockedDataClause(DB2Parser.SkipLockedDataClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#querynoClause}.
	 * @param ctx the parse tree
	 */
	void enterQuerynoClause(DB2Parser.QuerynoClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#querynoClause}.
	 * @param ctx the parse tree
	 */
	void exitQuerynoClause(DB2Parser.QuerynoClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#scalarFullSelect}.
	 * @param ctx the parse tree
	 */
	void enterScalarFullSelect(DB2Parser.ScalarFullSelectContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#scalarFullSelect}.
	 * @param ctx the parse tree
	 */
	void exitScalarFullSelect(DB2Parser.ScalarFullSelectContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#fullSelect}.
	 * @param ctx the parse tree
	 */
	void enterFullSelect(DB2Parser.FullSelectContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#fullSelect}.
	 * @param ctx the parse tree
	 */
	void exitFullSelect(DB2Parser.FullSelectContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#valuesClause}.
	 * @param ctx the parse tree
	 */
	void enterValuesClause(DB2Parser.ValuesClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#valuesClause}.
	 * @param ctx the parse tree
	 */
	void exitValuesClause(DB2Parser.ValuesClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#orderByClause}.
	 * @param ctx the parse tree
	 */
	void enterOrderByClause(DB2Parser.OrderByClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#orderByClause}.
	 * @param ctx the parse tree
	 */
	void exitOrderByClause(DB2Parser.OrderByClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#sortKey}.
	 * @param ctx the parse tree
	 */
	void enterSortKey(DB2Parser.SortKeyContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#sortKey}.
	 * @param ctx the parse tree
	 */
	void exitSortKey(DB2Parser.SortKeyContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#offsetClause}.
	 * @param ctx the parse tree
	 */
	void enterOffsetClause(DB2Parser.OffsetClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#offsetClause}.
	 * @param ctx the parse tree
	 */
	void exitOffsetClause(DB2Parser.OffsetClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#fetchClause}.
	 * @param ctx the parse tree
	 */
	void enterFetchClause(DB2Parser.FetchClauseContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#fetchClause}.
	 * @param ctx the parse tree
	 */
	void exitFetchClause(DB2Parser.FetchClauseContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#identifier}.
	 * @param ctx the parse tree
	 */
	void enterIdentifier(DB2Parser.IdentifierContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#identifier}.
	 * @param ctx the parse tree
	 */
	void exitIdentifier(DB2Parser.IdentifierContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#identifier1}.
	 * @param ctx the parse tree
	 */
	void enterIdentifier1(DB2Parser.Identifier1Context ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#identifier1}.
	 * @param ctx the parse tree
	 */
	void exitIdentifier1(DB2Parser.Identifier1Context ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#sqlidentifier}.
	 * @param ctx the parse tree
	 */
	void enterSqlidentifier(DB2Parser.SqlidentifierContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#sqlidentifier}.
	 * @param ctx the parse tree
	 */
	void exitSqlidentifier(DB2Parser.SqlidentifierContext ctx);
	/**
	 * Enter a parse tree produced by {@link DB2Parser#sqlKeyword}.
	 * @param ctx the parse tree
	 */
	void enterSqlKeyword(DB2Parser.SqlKeywordContext ctx);
	/**
	 * Exit a parse tree produced by {@link DB2Parser#sqlKeyword}.
	 * @param ctx the parse tree
	 */
	void exitSqlKeyword(DB2Parser.SqlKeywordContext ctx);
}