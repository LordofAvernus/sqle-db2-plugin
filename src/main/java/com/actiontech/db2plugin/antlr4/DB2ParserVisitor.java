// Generated from C:/actiontech_java/db2plugin/src/main/antlr4\DB2Parser.g4 by ANTLR 4.12.0
package com.actiontech.db2plugin.antlr4;
import org.antlr.v4.runtime.tree.ParseTreeVisitor;

/**
 * This interface defines a complete generic visitor for a parse tree produced
 * by {@link DB2Parser}.
 *
 * @param <T> The return type of the visit operation. Use {@link Void} for
 * operations with no return type.
 */
public interface DB2ParserVisitor<T> extends ParseTreeVisitor<T> {
	/**
	 * Visit a parse tree produced by {@link DB2Parser#startRule}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitStartRule(DB2Parser.StartRuleContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#sqlStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSqlStatement(DB2Parser.SqlStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#query}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitQuery(DB2Parser.QueryContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#cursorName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCursorName(DB2Parser.CursorNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#statementName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitStatementName(DB2Parser.StatementNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#descriptorName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDescriptorName(DB2Parser.DescriptorNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#holdability}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitHoldability(DB2Parser.HoldabilityContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#returnability}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitReturnability(DB2Parser.ReturnabilityContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#rowsetPositioning}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRowsetPositioning(DB2Parser.RowsetPositioningContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#notNullPhrase}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitNotNullPhrase(DB2Parser.NotNullPhraseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#allocateCursorStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAllocateCursorStatement(DB2Parser.AllocateCursorStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#rsLocatorVariable}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRsLocatorVariable(DB2Parser.RsLocatorVariableContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#alterDatabaseStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAlterDatabaseStatement(DB2Parser.AlterDatabaseStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#alterFunctionStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAlterFunctionStatement(DB2Parser.AlterFunctionStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#alterFunctionStatementExternal}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAlterFunctionStatementExternal(DB2Parser.AlterFunctionStatementExternalContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#alterFunctionStatementCompiledSqlScalar}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAlterFunctionStatementCompiledSqlScalar(DB2Parser.AlterFunctionStatementCompiledSqlScalarContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#alterWhichFunction1}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAlterWhichFunction1(DB2Parser.AlterWhichFunction1Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#alterWhichFunction2}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAlterWhichFunction2(DB2Parser.AlterWhichFunction2Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#functionCompiledSqlScalarRoutineSpecification}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFunctionCompiledSqlScalarRoutineSpecification(DB2Parser.FunctionCompiledSqlScalarRoutineSpecificationContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#alterFunctionStatementInlineSqlScalar}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAlterFunctionStatementInlineSqlScalar(DB2Parser.AlterFunctionStatementInlineSqlScalarContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#alterFunctionStatementSqlTable}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAlterFunctionStatementSqlTable(DB2Parser.AlterFunctionStatementSqlTableContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#functionReturnsClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFunctionReturnsClause(DB2Parser.FunctionReturnsClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#functionDesignator1}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFunctionDesignator1(DB2Parser.FunctionDesignator1Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#functionDesignator2}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFunctionDesignator2(DB2Parser.FunctionDesignator2Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#alterIndexStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAlterIndexStatement(DB2Parser.AlterIndexStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#alterMaskStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAlterMaskStatement(DB2Parser.AlterMaskStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#alterPermissionStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAlterPermissionStatement(DB2Parser.AlterPermissionStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#alterProcedureStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAlterProcedureStatement(DB2Parser.AlterProcedureStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#alterProcedureSQLPLStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAlterProcedureSQLPLStatement(DB2Parser.AlterProcedureSQLPLStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#alterWhichProcedureSQLPL1}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAlterWhichProcedureSQLPL1(DB2Parser.AlterWhichProcedureSQLPL1Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#alterWhichProcedureSQLPL2}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAlterWhichProcedureSQLPL2(DB2Parser.AlterWhichProcedureSQLPL2Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#applicationCompatibilityPhrase}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitApplicationCompatibilityPhrase(DB2Parser.ApplicationCompatibilityPhraseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#alterSequenceStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAlterSequenceStatement(DB2Parser.AlterSequenceStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#alterStogroupStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAlterStogroupStatement(DB2Parser.AlterStogroupStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#alterTableStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAlterTableStatement(DB2Parser.AlterTableStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#alterTablespaceStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAlterTablespaceStatement(DB2Parser.AlterTablespaceStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#alterTriggerStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAlterTriggerStatement(DB2Parser.AlterTriggerStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#alterTrustedContextStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAlterTrustedContextStatement(DB2Parser.AlterTrustedContextStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#alterViewStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAlterViewStatement(DB2Parser.AlterViewStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#associateLocatorsStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAssociateLocatorsStatement(DB2Parser.AssociateLocatorsStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#beginDeclareSectionStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitBeginDeclareSectionStatement(DB2Parser.BeginDeclareSectionStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#callStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCallStatement(DB2Parser.CallStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#closeStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCloseStatement(DB2Parser.CloseStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#commentStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCommentStatement(DB2Parser.CommentStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#commitStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCommitStatement(DB2Parser.CommitStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#connectStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitConnectStatement(DB2Parser.ConnectStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#createAliasStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCreateAliasStatement(DB2Parser.CreateAliasStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#createAuxiliaryTableStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCreateAuxiliaryTableStatement(DB2Parser.CreateAuxiliaryTableStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#createSchemaStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCreateSchemaStatement(DB2Parser.CreateSchemaStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#authorizationClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAuthorizationClause(DB2Parser.AuthorizationClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#createDatabaseStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCreateDatabaseStatement(DB2Parser.CreateDatabaseStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#createFunctionStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCreateFunctionStatement(DB2Parser.CreateFunctionStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#createFunctionStatementExternalScalar}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCreateFunctionStatementExternalScalar(DB2Parser.CreateFunctionStatementExternalScalarContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#createFunctionStatementExternalScalarReturnsPhrase}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCreateFunctionStatementExternalScalarReturnsPhrase(DB2Parser.CreateFunctionStatementExternalScalarReturnsPhraseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#createFunctionStatementExternalTable}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCreateFunctionStatementExternalTable(DB2Parser.CreateFunctionStatementExternalTableContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#createFunctionStatementExternalTableReturnsPhrase}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCreateFunctionStatementExternalTableReturnsPhrase(DB2Parser.CreateFunctionStatementExternalTableReturnsPhraseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#externalTableFunctionColumn}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitExternalTableFunctionColumn(DB2Parser.ExternalTableFunctionColumnContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#createFunctionStatementSourced}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCreateFunctionStatementSourced(DB2Parser.CreateFunctionStatementSourcedContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#createFunctionStatementSourcedReturnsPhrase}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCreateFunctionStatementSourcedReturnsPhrase(DB2Parser.CreateFunctionStatementSourcedReturnsPhraseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#createFunctionStatementSourcedSourcePhrase}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCreateFunctionStatementSourcedSourcePhrase(DB2Parser.CreateFunctionStatementSourcedSourcePhraseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#createFunctionStatementInlineSqlScalar}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCreateFunctionStatementInlineSqlScalar(DB2Parser.CreateFunctionStatementInlineSqlScalarContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#createFunctionStatementCompiledSqlScalar}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCreateFunctionStatementCompiledSqlScalar(DB2Parser.CreateFunctionStatementCompiledSqlScalarContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#createFunctionStatementSqlTable}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCreateFunctionStatementSqlTable(DB2Parser.CreateFunctionStatementSqlTableContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#createGlobalTemporaryTableStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCreateGlobalTemporaryTableStatement(DB2Parser.CreateGlobalTemporaryTableStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#createIndexStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCreateIndexStatement(DB2Parser.CreateIndexStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#createLobTablespaceStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCreateLobTablespaceStatement(DB2Parser.CreateLobTablespaceStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#createMaskStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCreateMaskStatement(DB2Parser.CreateMaskStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#createPermissionStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCreatePermissionStatement(DB2Parser.CreatePermissionStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#createProcedureSQLPLStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCreateProcedureSQLPLStatement(DB2Parser.CreateProcedureSQLPLStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#sqlRoutineBody}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSqlRoutineBody(DB2Parser.SqlRoutineBodyContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#obfuscatedStatementText}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitObfuscatedStatementText(DB2Parser.ObfuscatedStatementTextContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#probablySQLPL}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitProbablySQLPL(DB2Parser.ProbablySQLPLContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#createProcedureStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCreateProcedureStatement(DB2Parser.CreateProcedureStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#createRoleStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCreateRoleStatement(DB2Parser.CreateRoleStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#createSequenceStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCreateSequenceStatement(DB2Parser.CreateSequenceStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#createStogroupStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCreateStogroupStatement(DB2Parser.CreateStogroupStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#createTableStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCreateTableStatement(DB2Parser.CreateTableStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#createTableOptions}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCreateTableOptions(DB2Parser.CreateTableOptionsContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#createTablespaceStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCreateTablespaceStatement(DB2Parser.CreateTablespaceStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#createTriggerStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCreateTriggerStatement(DB2Parser.CreateTriggerStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#createTrustedContextStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCreateTrustedContextStatement(DB2Parser.CreateTrustedContextStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#createTypeArrayStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCreateTypeArrayStatement(DB2Parser.CreateTypeArrayStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#createTypeDistinctStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCreateTypeDistinctStatement(DB2Parser.CreateTypeDistinctStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#createVariableStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCreateVariableStatement(DB2Parser.CreateVariableStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#createViewStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCreateViewStatement(DB2Parser.CreateViewStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#declareCursorStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDeclareCursorStatement(DB2Parser.DeclareCursorStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#declareGlobalTemporaryTableStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDeclareGlobalTemporaryTableStatement(DB2Parser.DeclareGlobalTemporaryTableStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#declareTableStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDeclareTableStatement(DB2Parser.DeclareTableStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#declareStatementStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDeclareStatementStatement(DB2Parser.DeclareStatementStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#declareVariableStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDeclareVariableStatement(DB2Parser.DeclareVariableStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#deleteStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDeleteStatement(DB2Parser.DeleteStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#describeStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDescribeStatement(DB2Parser.DescribeStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#describeCursorStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDescribeCursorStatement(DB2Parser.DescribeCursorStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#describeInputStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDescribeInputStatement(DB2Parser.DescribeInputStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#describeOutputStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDescribeOutputStatement(DB2Parser.DescribeOutputStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#describeProcedureStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDescribeProcedureStatement(DB2Parser.DescribeProcedureStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#describeTableStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDescribeTableStatement(DB2Parser.DescribeTableStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#dropStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDropStatement(DB2Parser.DropStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#endDeclareSectionStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitEndDeclareSectionStatement(DB2Parser.EndDeclareSectionStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#exchangeStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitExchangeStatement(DB2Parser.ExchangeStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#executeStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitExecuteStatement(DB2Parser.ExecuteStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#executeImmediateStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitExecuteImmediateStatement(DB2Parser.ExecuteImmediateStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#explainStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitExplainStatement(DB2Parser.ExplainStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#fetchStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFetchStatement(DB2Parser.FetchStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#freeLocatorStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFreeLocatorStatement(DB2Parser.FreeLocatorStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#getDiagnosticsStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitGetDiagnosticsStatement(DB2Parser.GetDiagnosticsStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#grantStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitGrantStatement(DB2Parser.GrantStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#holdLocatorStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitHoldLocatorStatement(DB2Parser.HoldLocatorStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#includeStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitIncludeStatement(DB2Parser.IncludeStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#insertStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitInsertStatement(DB2Parser.InsertStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#valueItem}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitValueItem(DB2Parser.ValueItemContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#labelStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitLabelStatement(DB2Parser.LabelStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#lockTableStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitLockTableStatement(DB2Parser.LockTableStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#mergeStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMergeStatement(DB2Parser.MergeStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#openStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitOpenStatement(DB2Parser.OpenStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#prepareStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPrepareStatement(DB2Parser.PrepareStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#refreshTableStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRefreshTableStatement(DB2Parser.RefreshTableStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#releaseConnectionStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitReleaseConnectionStatement(DB2Parser.ReleaseConnectionStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#releaseSavepointStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitReleaseSavepointStatement(DB2Parser.ReleaseSavepointStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#renameStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRenameStatement(DB2Parser.RenameStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#revokeStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRevokeStatement(DB2Parser.RevokeStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#rollbackStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRollbackStatement(DB2Parser.RollbackStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#savepointStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSavepointStatement(DB2Parser.SavepointStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#setAssignmentStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSetAssignmentStatement(DB2Parser.SetAssignmentStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#setConnectionStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSetConnectionStatement(DB2Parser.SetConnectionStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#setEncryptionPasswordStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSetEncryptionPasswordStatement(DB2Parser.SetEncryptionPasswordStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#setPathStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSetPathStatement(DB2Parser.SetPathStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#setSchemaStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSetSchemaStatement(DB2Parser.SetSchemaStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#setSessionTimezoneStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSetSessionTimezoneStatement(DB2Parser.SetSessionTimezoneStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#setSpecialRegisterStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSetSpecialRegisterStatement(DB2Parser.SetSpecialRegisterStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#signalStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSignalStatement(DB2Parser.SignalStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#transferOwnershipStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTransferOwnershipStatement(DB2Parser.TransferOwnershipStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#truncateStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTruncateStatement(DB2Parser.TruncateStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#updateStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitUpdateStatement(DB2Parser.UpdateStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#valuesStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitValuesStatement(DB2Parser.ValuesStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#valuesIntoStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitValuesIntoStatement(DB2Parser.ValuesIntoStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#wheneverStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitWheneverStatement(DB2Parser.WheneverStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#valuesIntoTargetVariable}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitValuesIntoTargetVariable(DB2Parser.ValuesIntoTargetVariableContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#ownedObject}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitOwnedObject(DB2Parser.OwnedObjectContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#newOwner}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitNewOwner(DB2Parser.NewOwnerContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#grantCollectionStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitGrantCollectionStatement(DB2Parser.GrantCollectionStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#grantDatabaseStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitGrantDatabaseStatement(DB2Parser.GrantDatabaseStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#grantFunctionOrProcedureStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitGrantFunctionOrProcedureStatement(DB2Parser.GrantFunctionOrProcedureStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#grantPackageStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitGrantPackageStatement(DB2Parser.GrantPackageStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#grantPlanStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitGrantPlanStatement(DB2Parser.GrantPlanStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#grantSchemaStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitGrantSchemaStatement(DB2Parser.GrantSchemaStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#grantSequenceStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitGrantSequenceStatement(DB2Parser.GrantSequenceStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#grantSystemStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitGrantSystemStatement(DB2Parser.GrantSystemStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#grantTableStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitGrantTableStatement(DB2Parser.GrantTableStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#grantTypeOrJarStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitGrantTypeOrJarStatement(DB2Parser.GrantTypeOrJarStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#grantVariableStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitGrantVariableStatement(DB2Parser.GrantVariableStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#grantUseOfStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitGrantUseOfStatement(DB2Parser.GrantUseOfStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#revokeCollectionStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRevokeCollectionStatement(DB2Parser.RevokeCollectionStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#revokeDatabaseStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRevokeDatabaseStatement(DB2Parser.RevokeDatabaseStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#revokeFunctionOrProcedureStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRevokeFunctionOrProcedureStatement(DB2Parser.RevokeFunctionOrProcedureStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#revokePackageStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRevokePackageStatement(DB2Parser.RevokePackageStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#revokePlanStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRevokePlanStatement(DB2Parser.RevokePlanStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#revokeSchemaStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRevokeSchemaStatement(DB2Parser.RevokeSchemaStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#revokeSequenceStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRevokeSequenceStatement(DB2Parser.RevokeSequenceStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#revokeSystemStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRevokeSystemStatement(DB2Parser.RevokeSystemStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#revokeTableStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRevokeTableStatement(DB2Parser.RevokeTableStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#revokeTypeOrJarStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRevokeTypeOrJarStatement(DB2Parser.RevokeTypeOrJarStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#revokeVariableStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRevokeVariableStatement(DB2Parser.RevokeVariableStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#revokeUseOfStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRevokeUseOfStatement(DB2Parser.RevokeUseOfStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#grantUseOfTarget}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitGrantUseOfTarget(DB2Parser.GrantUseOfTargetContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#grantVariableAuthority}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitGrantVariableAuthority(DB2Parser.GrantVariableAuthorityContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#grantTableAuthority}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitGrantTableAuthority(DB2Parser.GrantTableAuthorityContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#grantSystemAuthority}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitGrantSystemAuthority(DB2Parser.GrantSystemAuthorityContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#grantSequenceAuthority}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitGrantSequenceAuthority(DB2Parser.GrantSequenceAuthorityContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#grantSchemaAuthority}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitGrantSchemaAuthority(DB2Parser.GrantSchemaAuthorityContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#grantPlanAuthority}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitGrantPlanAuthority(DB2Parser.GrantPlanAuthorityContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#grantPackageAuthority}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitGrantPackageAuthority(DB2Parser.GrantPackageAuthorityContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#packageSpecification}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPackageSpecification(DB2Parser.PackageSpecificationContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#functionSpecification}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFunctionSpecification(DB2Parser.FunctionSpecificationContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#grantee}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitGrantee(DB2Parser.GranteeContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#withGrantOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitWithGrantOption(DB2Parser.WithGrantOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#revokeByOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRevokeByOption(DB2Parser.RevokeByOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#revokeDependentPrivilegesOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRevokeDependentPrivilegesOption(DB2Parser.RevokeDependentPrivilegesOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#grantDatabaseAuthority}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitGrantDatabaseAuthority(DB2Parser.GrantDatabaseAuthorityContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#statementInformation}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitStatementInformation(DB2Parser.StatementInformationContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#statementInformationVariableEquate}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitStatementInformationVariableEquate(DB2Parser.StatementInformationVariableEquateContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#statementInformationItemName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitStatementInformationItemName(DB2Parser.StatementInformationItemNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#conditionInformation}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitConditionInformation(DB2Parser.ConditionInformationContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#conditionInformationVariableEquate}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitConditionInformationVariableEquate(DB2Parser.ConditionInformationVariableEquateContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#conditionInformationItemName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitConditionInformationItemName(DB2Parser.ConditionInformationItemNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#connectionInformationItemName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitConnectionInformationItemName(DB2Parser.ConnectionInformationItemNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#combinedInformation}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCombinedInformation(DB2Parser.CombinedInformationContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#combinedInformationOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCombinedInformationOption(DB2Parser.CombinedInformationOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#fetchOrientation}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFetchOrientation(DB2Parser.FetchOrientationContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#rowPositioned}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRowPositioned(DB2Parser.RowPositionedContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#rowsetPositioned}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRowsetPositioned(DB2Parser.RowsetPositionedContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#singleRowFetch}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSingleRowFetch(DB2Parser.SingleRowFetchContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#fetchTargetVariable}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFetchTargetVariable(DB2Parser.FetchTargetVariableContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#multipleRowFetch}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMultipleRowFetch(DB2Parser.MultipleRowFetchContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#multipleRowFetchForClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMultipleRowFetchForClause(DB2Parser.MultipleRowFetchForClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#multipleRowFetchIntoClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMultipleRowFetchIntoClause(DB2Parser.MultipleRowFetchIntoClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#explainPlanClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitExplainPlanClause(DB2Parser.ExplainPlanClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#explainStmtcacheClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitExplainStmtcacheClause(DB2Parser.ExplainStmtcacheClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#explainPackageClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitExplainPackageClause(DB2Parser.ExplainPackageClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#explainStabilizedDynamicQueryClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitExplainStabilizedDynamicQueryClause(DB2Parser.ExplainStabilizedDynamicQueryClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#packageScopeSpecification}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPackageScopeSpecification(DB2Parser.PackageScopeSpecificationContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#collectionName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCollectionName(DB2Parser.CollectionNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#packageScopePackageName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPackageScopePackageName(DB2Parser.PackageScopePackageNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#versionName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitVersionName(DB2Parser.VersionNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#sourceRowData}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSourceRowData(DB2Parser.SourceRowDataContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#aliasDesignation}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAliasDesignation(DB2Parser.AliasDesignationContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#dropDatabaseClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDropDatabaseClause(DB2Parser.DropDatabaseClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#dropSchemaClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDropSchemaClause(DB2Parser.DropSchemaClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#dropFunctionClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDropFunctionClause(DB2Parser.DropFunctionClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#dropIndexClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDropIndexClause(DB2Parser.DropIndexClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#dropMaskClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDropMaskClause(DB2Parser.DropMaskClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#dropPackageClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDropPackageClause(DB2Parser.DropPackageClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#dropPermissionClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDropPermissionClause(DB2Parser.DropPermissionClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#dropProcedureClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDropProcedureClause(DB2Parser.DropProcedureClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#dropRoleClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDropRoleClause(DB2Parser.DropRoleClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#dropSequenceClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDropSequenceClause(DB2Parser.DropSequenceClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#dropStogroupClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDropStogroupClause(DB2Parser.DropStogroupClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#dropSynonymClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDropSynonymClause(DB2Parser.DropSynonymClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#dropTableClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDropTableClause(DB2Parser.DropTableClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#dropTablespaceClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDropTablespaceClause(DB2Parser.DropTablespaceClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#dropTriggerClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDropTriggerClause(DB2Parser.DropTriggerClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#dropTrustedContextClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDropTrustedContextClause(DB2Parser.DropTrustedContextClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#dropTypeClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDropTypeClause(DB2Parser.DropTypeClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#dropVariableClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDropVariableClause(DB2Parser.DropVariableClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#dropViewClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDropViewClause(DB2Parser.DropViewClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#packageDesignator}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPackageDesignator(DB2Parser.PackageDesignatorContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#describeUsingOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDescribeUsingOption(DB2Parser.DescribeUsingOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#declareGlobalTemporaryTableLikeClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDeclareGlobalTemporaryTableLikeClause(DB2Parser.DeclareGlobalTemporaryTableLikeClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#onCommitClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitOnCommitClause(DB2Parser.OnCommitClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#loggedWithRollbackClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitLoggedWithRollbackClause(DB2Parser.LoggedWithRollbackClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#createViewCheckOptionClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCreateViewCheckOptionClause(DB2Parser.CreateViewCheckOptionClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#trustedContextDefaultRoleClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTrustedContextDefaultRoleClause(DB2Parser.TrustedContextDefaultRoleClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#trustedContextEnableDisableClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTrustedContextEnableDisableClause(DB2Parser.TrustedContextEnableDisableClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#trustedContextDefaultSecurityLabelClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTrustedContextDefaultSecurityLabelClause(DB2Parser.TrustedContextDefaultSecurityLabelClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#trustedContextAttributesClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTrustedContextAttributesClause(DB2Parser.TrustedContextAttributesClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#trustedContextWithUseForClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTrustedContextWithUseForClause(DB2Parser.TrustedContextWithUseForClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#trustedContextAttribute1}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTrustedContextAttribute1(DB2Parser.TrustedContextAttribute1Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#trustedContextAttribute2}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTrustedContextAttribute2(DB2Parser.TrustedContextAttribute2Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#trustedContextUseFor}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTrustedContextUseFor(DB2Parser.TrustedContextUseForContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#userOptions}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitUserOptions(DB2Parser.UserOptionsContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#triggerDefinition}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTriggerDefinition(DB2Parser.TriggerDefinitionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#triggerActivationTime}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTriggerActivationTime(DB2Parser.TriggerActivationTimeContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#triggerEvent}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTriggerEvent(DB2Parser.TriggerEventContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#triggerGranularity}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTriggerGranularity(DB2Parser.TriggerGranularityContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#triggeredAction}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTriggeredAction(DB2Parser.TriggeredActionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#sqlTriggerBody}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSqlTriggerBody(DB2Parser.SqlTriggerBodyContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#triggeredSqlStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTriggeredSqlStatement(DB2Parser.TriggeredSqlStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#triggerDefinitionOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTriggerDefinitionOption(DB2Parser.TriggerDefinitionOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#createTableInClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCreateTableInClause(DB2Parser.CreateTableInClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#customVolatileClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCustomVolatileClause(DB2Parser.CustomVolatileClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#createTableColumnDefinition}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCreateTableColumnDefinition(DB2Parser.CreateTableColumnDefinitionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#editprocClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitEditprocClause(DB2Parser.EditprocClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#validprocClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitValidprocClause(DB2Parser.ValidprocClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#auditClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAuditClause(DB2Parser.AuditClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#obidClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitObidClause(DB2Parser.ObidClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#dataCaptureClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDataCaptureClause(DB2Parser.DataCaptureClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#restrictOnDropClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRestrictOnDropClause(DB2Parser.RestrictOnDropClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#ccsidClause1}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCcsidClause1(DB2Parser.CcsidClause1Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#ccsidClause2}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCcsidClause2(DB2Parser.CcsidClause2Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#cardinalityClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCardinalityClause(DB2Parser.CardinalityClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#appendClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAppendClause(DB2Parser.AppendClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#memberClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMemberClause(DB2Parser.MemberClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#trackmodClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTrackmodClause(DB2Parser.TrackmodClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#pagenumClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPagenumClause(DB2Parser.PagenumClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#fieldprocClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFieldprocClause(DB2Parser.FieldprocClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#asSecurityLabelClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAsSecurityLabelClause(DB2Parser.AsSecurityLabelClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#implicitlyHiddenClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitImplicitlyHiddenClause(DB2Parser.ImplicitlyHiddenClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#inlineLengthClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitInlineLengthClause(DB2Parser.InlineLengthClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#copyOptions}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCopyOptions(DB2Parser.CopyOptionsContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#copyOptionIdentity}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCopyOptionIdentity(DB2Parser.CopyOptionIdentityContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#copyOptionRowChangeTimestamp}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCopyOptionRowChangeTimestamp(DB2Parser.CopyOptionRowChangeTimestampContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#copyOptionColumnDefaults}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCopyOptionColumnDefaults(DB2Parser.CopyOptionColumnDefaultsContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#copyOptionXmlTypeModifiers}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCopyOptionXmlTypeModifiers(DB2Parser.CopyOptionXmlTypeModifiersContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#asResultTable}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAsResultTable(DB2Parser.AsResultTableContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#declareGlobalTemporaryTableAsResultTable}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDeclareGlobalTemporaryTableAsResultTable(DB2Parser.DeclareGlobalTemporaryTableAsResultTableContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#createTableMaterializedQueryDefinition}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCreateTableMaterializedQueryDefinition(DB2Parser.CreateTableMaterializedQueryDefinitionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#createTableColumnConstraint}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCreateTableColumnConstraint(DB2Parser.CreateTableColumnConstraintContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#organizationClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitOrganizationClause(DB2Parser.OrganizationClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#createGlobalTemporaryTableColumnDefinition}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCreateGlobalTemporaryTableColumnDefinition(DB2Parser.CreateGlobalTemporaryTableColumnDefinitionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#declareGlobalTemporaryTableColumnDefinition}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDeclareGlobalTemporaryTableColumnDefinition(DB2Parser.DeclareGlobalTemporaryTableColumnDefinitionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#parameterDeclaration1}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitParameterDeclaration1(DB2Parser.ParameterDeclaration1Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#parameterDeclaration2}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitParameterDeclaration2(DB2Parser.ParameterDeclaration2Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#parameterDeclaration3}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitParameterDeclaration3(DB2Parser.ParameterDeclaration3Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#createFunctionStatementExternalScalarOptions}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCreateFunctionStatementExternalScalarOptions(DB2Parser.CreateFunctionStatementExternalScalarOptionsContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#externalNameOption1}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitExternalNameOption1(DB2Parser.ExternalNameOption1Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#externalNameOption2}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitExternalNameOption2(DB2Parser.ExternalNameOption2Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#dynamicResultSetOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDynamicResultSetOption(DB2Parser.DynamicResultSetOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#languageOption1}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitLanguageOption1(DB2Parser.LanguageOption1Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#languageOption2}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitLanguageOption2(DB2Parser.LanguageOption2Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#languageOption3}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitLanguageOption3(DB2Parser.LanguageOption3Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#languageOption4}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitLanguageOption4(DB2Parser.LanguageOption4Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#languageOption5}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitLanguageOption5(DB2Parser.LanguageOption5Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#parameterStyleOption1}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitParameterStyleOption1(DB2Parser.ParameterStyleOption1Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#parameterStyleOption2}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitParameterStyleOption2(DB2Parser.ParameterStyleOption2Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#parameterStyleOption3}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitParameterStyleOption3(DB2Parser.ParameterStyleOption3Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#deterministicOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDeterministicOption(DB2Parser.DeterministicOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#fencedOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFencedOption(DB2Parser.FencedOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#nullInputOption1}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitNullInputOption1(DB2Parser.NullInputOption1Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#nullInputOption2}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitNullInputOption2(DB2Parser.NullInputOption2Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#nullInputOption3}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitNullInputOption3(DB2Parser.NullInputOption3Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#nullInputOption4}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitNullInputOption4(DB2Parser.NullInputOption4Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#debugOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDebugOption(DB2Parser.DebugOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#sqlDataOption1}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSqlDataOption1(DB2Parser.SqlDataOption1Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#sqlDataOption2}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSqlDataOption2(DB2Parser.SqlDataOption2Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#sqlDataOption3}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSqlDataOption3(DB2Parser.SqlDataOption3Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#sqlDataOption4}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSqlDataOption4(DB2Parser.SqlDataOption4Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#externalActionOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitExternalActionOption(DB2Parser.ExternalActionOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#packagePathOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPackagePathOption(DB2Parser.PackagePathOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#scratchpadOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitScratchpadOption(DB2Parser.ScratchpadOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#finalCallOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFinalCallOption(DB2Parser.FinalCallOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#parallelOption1}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitParallelOption1(DB2Parser.ParallelOption1Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#parallelOption2}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitParallelOption2(DB2Parser.ParallelOption2Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#dbinfoOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDbinfoOption(DB2Parser.DbinfoOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#cardinalityOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCardinalityOption(DB2Parser.CardinalityOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#collectionIdOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCollectionIdOption(DB2Parser.CollectionIdOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#wlmEnvironmentOption1}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitWlmEnvironmentOption1(DB2Parser.WlmEnvironmentOption1Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#wlmEnvironmentOption2}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitWlmEnvironmentOption2(DB2Parser.WlmEnvironmentOption2Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#wlmEnvironmentOption3}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitWlmEnvironmentOption3(DB2Parser.WlmEnvironmentOption3Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#asuTimeOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAsuTimeOption(DB2Parser.AsuTimeOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#stayResidentOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitStayResidentOption(DB2Parser.StayResidentOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#programTypeOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitProgramTypeOption(DB2Parser.ProgramTypeOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#securityOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSecurityOption(DB2Parser.SecurityOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#stopAfterFailureOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitStopAfterFailureOption(DB2Parser.StopAfterFailureOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#runOptionsOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRunOptionsOption(DB2Parser.RunOptionsOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#commitOnReturnOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCommitOnReturnOption(DB2Parser.CommitOnReturnOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#specialRegistersOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSpecialRegistersOption(DB2Parser.SpecialRegistersOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#specialRegistersOption2}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSpecialRegistersOption2(DB2Parser.SpecialRegistersOption2Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#dispatchOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDispatchOption(DB2Parser.DispatchOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#securedOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSecuredOption(DB2Parser.SecuredOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#specificNameOption1}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSpecificNameOption1(DB2Parser.SpecificNameOption1Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#specificNameOption2}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSpecificNameOption2(DB2Parser.SpecificNameOption2Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#parameterOption1}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitParameterOption1(DB2Parser.ParameterOption1Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#parameterOption2}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitParameterOption2(DB2Parser.ParameterOption2Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#createFunctionStatementExternalTableOptions}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCreateFunctionStatementExternalTableOptions(DB2Parser.CreateFunctionStatementExternalTableOptionsContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#createFunctionStatementSourcedOptions}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCreateFunctionStatementSourcedOptions(DB2Parser.CreateFunctionStatementSourcedOptionsContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#inlineSqlScalarFunctionDefinition}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitInlineSqlScalarFunctionDefinition(DB2Parser.InlineSqlScalarFunctionDefinitionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#createFunctionStatementInlineSqlScalarOptions}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCreateFunctionStatementInlineSqlScalarOptions(DB2Parser.CreateFunctionStatementInlineSqlScalarOptionsContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#compiledSqlScalarFunctionDefinition}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCompiledSqlScalarFunctionDefinition(DB2Parser.CompiledSqlScalarFunctionDefinitionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#createFunctionStatementCompiledSqlScalarOptions}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCreateFunctionStatementCompiledSqlScalarOptions(DB2Parser.CreateFunctionStatementCompiledSqlScalarOptionsContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#sqlTableFunctionDefinition}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSqlTableFunctionDefinition(DB2Parser.SqlTableFunctionDefinitionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#createFunctionStatementSqlTableOptions}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCreateFunctionStatementSqlTableOptions(DB2Parser.CreateFunctionStatementSqlTableOptionsContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#sequenceAlias}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSequenceAlias(DB2Parser.SequenceAliasContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#tableAlias}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTableAlias(DB2Parser.TableAliasContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#authorization}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAuthorization(DB2Parser.AuthorizationContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#searchedDelete}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSearchedDelete(DB2Parser.SearchedDeleteContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#positionedDelete}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPositionedDelete(DB2Parser.PositionedDeleteContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#searchedUpdate}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSearchedUpdate(DB2Parser.SearchedUpdateContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#positionedUpdate}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPositionedUpdate(DB2Parser.PositionedUpdateContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#sourceValues}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSourceValues(DB2Parser.SourceValuesContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#valuesSingleRow}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitValuesSingleRow(DB2Parser.ValuesSingleRowContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#valuesMultipleRow}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitValuesMultipleRow(DB2Parser.ValuesMultipleRowContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#matchingCondition}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMatchingCondition(DB2Parser.MatchingConditionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#modificationOperation}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitModificationOperation(DB2Parser.ModificationOperationContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#assignmentClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAssignmentClause(DB2Parser.AssignmentClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#setAssignmentClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSetAssignmentClause(DB2Parser.SetAssignmentClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#setAssignmentTargetVariable}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSetAssignmentTargetVariable(DB2Parser.SetAssignmentTargetVariableContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#updateOperation}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitUpdateOperation(DB2Parser.UpdateOperationContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#deleteOperation}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDeleteOperation(DB2Parser.DeleteOperationContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#insertOperation}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitInsertOperation(DB2Parser.InsertOperationContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#signalInformation}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSignalInformation(DB2Parser.SignalInformationContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#valuesList1}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitValuesList1(DB2Parser.ValuesList1Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#valuesList2}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitValuesList2(DB2Parser.ValuesList2Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#valuesList3}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitValuesList3(DB2Parser.ValuesList3Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#valuesList4}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitValuesList4(DB2Parser.ValuesList4Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#includeColumns}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitIncludeColumns(DB2Parser.IncludeColumnsContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#multipleRowInsert}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMultipleRowInsert(DB2Parser.MultipleRowInsertContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#regenerateClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRegenerateClause(DB2Parser.RegenerateClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#alterIndexOptions}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAlterIndexOptions(DB2Parser.AlterIndexOptionsContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#bufferpoolOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitBufferpoolOption(DB2Parser.BufferpoolOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#closeOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCloseOption(DB2Parser.CloseOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#copyOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCopyOption(DB2Parser.CopyOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#dssizeOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDssizeOption(DB2Parser.DssizeOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#piecesizeOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPiecesizeOption(DB2Parser.PiecesizeOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#clusterOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitClusterOption(DB2Parser.ClusterOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#paddedOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPaddedOption(DB2Parser.PaddedOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#compressOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCompressOption(DB2Parser.CompressOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#defineOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDefineOption(DB2Parser.DefineOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#locksizeOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitLocksizeOption(DB2Parser.LocksizeOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#lockmaxOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitLockmaxOption(DB2Parser.LockmaxOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#enableDisableOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitEnableDisableOption(DB2Parser.EnableDisableOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#loggedOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitLoggedOption(DB2Parser.LoggedOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#notAtomicPhrase}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitNotAtomicPhrase(DB2Parser.NotAtomicPhraseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#alterIndexPartitionOptions}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAlterIndexPartitionOptions(DB2Parser.AlterIndexPartitionOptionsContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#usingSpecification1}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitUsingSpecification1(DB2Parser.UsingSpecification1Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#freeSpecification}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFreeSpecification(DB2Parser.FreeSpecificationContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#gbpcacheSpecification}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitGbpcacheSpecification(DB2Parser.GbpcacheSpecificationContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#partitionElement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPartitionElement(DB2Parser.PartitionElementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#applCompatValue}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitApplCompatValue(DB2Parser.ApplCompatValueContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#functionLevel}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFunctionLevel(DB2Parser.FunctionLevelContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#functionParameterType}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFunctionParameterType(DB2Parser.FunctionParameterTypeContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#functionDataType}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFunctionDataType(DB2Parser.FunctionDataTypeContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#functionBuiltInType}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFunctionBuiltInType(DB2Parser.FunctionBuiltInTypeContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#procedureBuiltinType}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitProcedureBuiltinType(DB2Parser.ProcedureBuiltinTypeContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#createTypeArrayBuiltinType}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCreateTypeArrayBuiltinType(DB2Parser.CreateTypeArrayBuiltinTypeContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#createTypeArrayBuiltinType2}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCreateTypeArrayBuiltinType2(DB2Parser.CreateTypeArrayBuiltinType2Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#createVariableBuiltInType}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCreateVariableBuiltInType(DB2Parser.CreateVariableBuiltInTypeContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#sourceDataType}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSourceDataType(DB2Parser.SourceDataTypeContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#functionExternalOptionList}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFunctionExternalOptionList(DB2Parser.FunctionExternalOptionListContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#functionCompiledSqlScalarOptionList}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFunctionCompiledSqlScalarOptionList(DB2Parser.FunctionCompiledSqlScalarOptionListContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#functionInlineSqlScalarOptionList}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFunctionInlineSqlScalarOptionList(DB2Parser.FunctionInlineSqlScalarOptionListContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#functionSqlTableOptionList}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFunctionSqlTableOptionList(DB2Parser.FunctionSqlTableOptionListContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#procedureOptionList}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitProcedureOptionList(DB2Parser.ProcedureOptionListContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#createProcedureOptionList}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCreateProcedureOptionList(DB2Parser.CreateProcedureOptionListContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#procedureSQLPLOptionList}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitProcedureSQLPLOptionList(DB2Parser.ProcedureSQLPLOptionListContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#versionOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitVersionOption(DB2Parser.VersionOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#commitOnReturnOptionSQLPL}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCommitOnReturnOptionSQLPL(DB2Parser.CommitOnReturnOptionSQLPLContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#schemaQualifierOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSchemaQualifierOption(DB2Parser.SchemaQualifierOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#currentDataOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCurrentDataOption(DB2Parser.CurrentDataOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#immediateWriteOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitImmediateWriteOption(DB2Parser.ImmediateWriteOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#explainOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitExplainOption(DB2Parser.ExplainOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#reoptOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitReoptOption(DB2Parser.ReoptOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#packageOwnerOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPackageOwnerOption(DB2Parser.PackageOwnerOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#deferPrepareOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDeferPrepareOption(DB2Parser.DeferPrepareOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#degreeOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDegreeOption(DB2Parser.DegreeOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#dynamicRulesOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDynamicRulesOption(DB2Parser.DynamicRulesOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#concurrentAccessOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitConcurrentAccessOption(DB2Parser.ConcurrentAccessOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#applicationEncodingOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitApplicationEncodingOption(DB2Parser.ApplicationEncodingOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#isolationLevelOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitIsolationLevelOption(DB2Parser.IsolationLevelOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#keepDynamicOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitKeepDynamicOption(DB2Parser.KeepDynamicOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#opthintOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitOpthintOption(DB2Parser.OpthintOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#sqlPathOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSqlPathOption(DB2Parser.SqlPathOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#sqlPathOptionItem}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSqlPathOptionItem(DB2Parser.SqlPathOptionItemContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#queryAccelerationOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitQueryAccelerationOption(DB2Parser.QueryAccelerationOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#queryAccelerationOptionItem}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitQueryAccelerationOptionItem(DB2Parser.QueryAccelerationOptionItemContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#getAccelArchiveOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitGetAccelArchiveOption(DB2Parser.GetAccelArchiveOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#accelerationOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAccelerationOption(DB2Parser.AccelerationOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#releaseAtOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitReleaseAtOption(DB2Parser.ReleaseAtOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#businessTimeSensitiveOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitBusinessTimeSensitiveOption(DB2Parser.BusinessTimeSensitiveOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#systemTimeSensitiveOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSystemTimeSensitiveOption(DB2Parser.SystemTimeSensitiveOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#archiveSensitiveOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitArchiveSensitiveOption(DB2Parser.ArchiveSensitiveOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#applcompatOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitApplcompatOption(DB2Parser.ApplcompatOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#validateOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitValidateOption(DB2Parser.ValidateOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#roundingOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRoundingOption(DB2Parser.RoundingOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#roundingOptionItem}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRoundingOptionItem(DB2Parser.RoundingOptionItemContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#dateFormatOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDateFormatOption(DB2Parser.DateFormatOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#dateTimeFormatOptionItem}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDateTimeFormatOptionItem(DB2Parser.DateTimeFormatOptionItemContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#timeFormatOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTimeFormatOption(DB2Parser.TimeFormatOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#decimalOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDecimalOption(DB2Parser.DecimalOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#forUpdateOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitForUpdateOption(DB2Parser.ForUpdateOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#concentrateStatementsOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitConcentrateStatementsOption(DB2Parser.ConcentrateStatementsOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#acceleratorOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAcceleratorOption(DB2Parser.AcceleratorOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#procedureDataType}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitProcedureDataType(DB2Parser.ProcedureDataTypeContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#alterSequenceOptionList}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAlterSequenceOptionList(DB2Parser.AlterSequenceOptionListContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#createSequenceOptionList}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCreateSequenceOptionList(DB2Parser.CreateSequenceOptionListContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#asTypeOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAsTypeOption(DB2Parser.AsTypeOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#startOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitStartOption(DB2Parser.StartOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#restartOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRestartOption(DB2Parser.RestartOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#incrementOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitIncrementOption(DB2Parser.IncrementOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#minvalueOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMinvalueOption(DB2Parser.MinvalueOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#maxvalueOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMaxvalueOption(DB2Parser.MaxvalueOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#cycleOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCycleOption(DB2Parser.CycleOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#cacheOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCacheOption(DB2Parser.CacheOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#orderOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitOrderOption(DB2Parser.OrderOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#keyLabelOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitKeyLabelOption(DB2Parser.KeyLabelOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#dataclasOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDataclasOption(DB2Parser.DataclasOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#mgmtclasOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMgmtclasOption(DB2Parser.MgmtclasOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#storclasOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitStorclasOption(DB2Parser.StorclasOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#alterStogroupOptionList}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAlterStogroupOptionList(DB2Parser.AlterStogroupOptionListContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#alterTableOptionList}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAlterTableOptionList(DB2Parser.AlterTableOptionListContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#alterTablespaceOptionList}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAlterTablespaceOptionList(DB2Parser.AlterTablespaceOptionListContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#createTablespaceOptionList}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCreateTablespaceOptionList(DB2Parser.CreateTablespaceOptionListContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#trustedContextOptionList}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTrustedContextOptionList(DB2Parser.TrustedContextOptionListContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#databaseOptionList}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDatabaseOptionList(DB2Parser.DatabaseOptionListContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#createIndexOptionList}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCreateIndexOptionList(DB2Parser.CreateIndexOptionListContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#createLobTablespaceOptionList}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCreateLobTablespaceOptionList(DB2Parser.CreateLobTablespaceOptionListContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#inDatabaseOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitInDatabaseOption(DB2Parser.InDatabaseOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#segsizeOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSegsizeOption(DB2Parser.SegsizeOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#numpartsOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitNumpartsOption(DB2Parser.NumpartsOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#partitionByGrowthSpecification}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPartitionByGrowthSpecification(DB2Parser.PartitionByGrowthSpecificationContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#partitionByRangeSpecification}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPartitionByRangeSpecification(DB2Parser.PartitionByRangeSpecificationContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#partitionByRangePartitionPhrase}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPartitionByRangePartitionPhrase(DB2Parser.PartitionByRangePartitionPhraseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#insertAlgorithmOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitInsertAlgorithmOption(DB2Parser.InsertAlgorithmOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#maxrowsOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMaxrowsOption(DB2Parser.MaxrowsOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#maxpartitionsOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMaxpartitionsOption(DB2Parser.MaxpartitionsOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#usingSpecification2}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitUsingSpecification2(DB2Parser.UsingSpecification2Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#stogroupOptions}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitStogroupOptions(DB2Parser.StogroupOptionsContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#xmlIndexSpecification}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitXmlIndexSpecification(DB2Parser.XmlIndexSpecificationContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#xmlPatternClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitXmlPatternClause(DB2Parser.XmlPatternClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#alterAttributesOptions}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAlterAttributesOptions(DB2Parser.AlterAttributesOptionsContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#addAttributesOptions}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAddAttributesOptions(DB2Parser.AddAttributesOptionsContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#dropAttributesOptions}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDropAttributesOptions(DB2Parser.DropAttributesOptionsContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#includeColumnPhrase}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitIncludeColumnPhrase(DB2Parser.IncludeColumnPhraseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#userClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitUserClause(DB2Parser.UserClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#userClauseAddOptions}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitUserClauseAddOptions(DB2Parser.UserClauseAddOptionsContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#userClauseReplaceOptions}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitUserClauseReplaceOptions(DB2Parser.UserClauseReplaceOptionsContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#userClauseDropOptions}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitUserClauseDropOptions(DB2Parser.UserClauseDropOptionsContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#useOptions}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitUseOptions(DB2Parser.UseOptionsContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#alterPartitionClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAlterPartitionClause(DB2Parser.AlterPartitionClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#usingBlock}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitUsingBlock(DB2Parser.UsingBlockContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#freeBlock}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFreeBlock(DB2Parser.FreeBlockContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#moveTableClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMoveTableClause(DB2Parser.MoveTableClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#gbpcacheBlock}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitGbpcacheBlock(DB2Parser.GbpcacheBlockContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#aliasDesignator}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAliasDesignator(DB2Parser.AliasDesignatorContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#multipleColumnList}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMultipleColumnList(DB2Parser.MultipleColumnListContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#functionDesignator}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFunctionDesignator(DB2Parser.FunctionDesignatorContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#parameterType}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitParameterType(DB2Parser.ParameterTypeContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#alterTableColumnDefinitionOptionList1}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAlterTableColumnDefinitionOptionList1(DB2Parser.AlterTableColumnDefinitionOptionList1Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#alterTableColumnDefinitionOptionList2}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAlterTableColumnDefinitionOptionList2(DB2Parser.AlterTableColumnDefinitionOptionList2Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#columnConstraint}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitColumnConstraint(DB2Parser.ColumnConstraintContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#generatedClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitGeneratedClause(DB2Parser.GeneratedClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#generatedClause2}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitGeneratedClause2(DB2Parser.GeneratedClause2Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#asIdentityClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAsIdentityClause(DB2Parser.AsIdentityClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#asIdentityClauseOptionList}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAsIdentityClauseOptionList(DB2Parser.AsIdentityClauseOptionListContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#asRowChangeTimestampClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAsRowChangeTimestampClause(DB2Parser.AsRowChangeTimestampClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#asRowTransactionStartIDClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAsRowTransactionStartIDClause(DB2Parser.AsRowTransactionStartIDClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#asRowTransactionTimestampClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAsRowTransactionTimestampClause(DB2Parser.AsRowTransactionTimestampClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#asGeneratedExpressionClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAsGeneratedExpressionClause(DB2Parser.AsGeneratedExpressionClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#nonDeterministicExpression}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitNonDeterministicExpression(DB2Parser.NonDeterministicExpressionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#nonDeterministicExpressionSessionVariable}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitNonDeterministicExpressionSessionVariable(DB2Parser.NonDeterministicExpressionSessionVariableContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#columnAlteration}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitColumnAlteration(DB2Parser.ColumnAlterationContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#columnAlterationOptionList}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitColumnAlterationOptionList(DB2Parser.ColumnAlterationOptionListContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#alteredDataType}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAlteredDataType(DB2Parser.AlteredDataTypeContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#dataType}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDataType(DB2Parser.DataTypeContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#builtInType}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitBuiltInType(DB2Parser.BuiltInTypeContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#sequenceDataType}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSequenceDataType(DB2Parser.SequenceDataTypeContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#sequenceBuiltInType}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSequenceBuiltInType(DB2Parser.SequenceBuiltInTypeContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#sqlDataType}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSqlDataType(DB2Parser.SqlDataTypeContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#xmlTypeModifier}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitXmlTypeModifier(DB2Parser.XmlTypeModifierContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#xmlSchemaSpecification}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitXmlSchemaSpecification(DB2Parser.XmlSchemaSpecificationContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#xmlElementName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitXmlElementName(DB2Parser.XmlElementNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#piName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPiName(DB2Parser.PiNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#registeredXmlSchemaName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRegisteredXmlSchemaName(DB2Parser.RegisteredXmlSchemaNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#targetNamespace}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTargetNamespace(DB2Parser.TargetNamespaceContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#schemaLocation}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSchemaLocation(DB2Parser.SchemaLocationContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#identityAlteration}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitIdentityAlteration(DB2Parser.IdentityAlterationContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#uniqueConstraint}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitUniqueConstraint(DB2Parser.UniqueConstraintContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#referentialConstraint}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitReferentialConstraint(DB2Parser.ReferentialConstraintContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#referencesClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitReferencesClause(DB2Parser.ReferencesClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#checkConstraint}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCheckConstraint(DB2Parser.CheckConstraintContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#partitioningClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPartitioningClause(DB2Parser.PartitioningClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#partitionExpression}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPartitionExpression(DB2Parser.PartitionExpressionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#partitionLimitKey}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPartitionLimitKey(DB2Parser.PartitionLimitKeyContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#partitioningPhrase}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPartitioningPhrase(DB2Parser.PartitioningPhraseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#partitionHashSpace}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPartitionHashSpace(DB2Parser.PartitionHashSpaceContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#alterHashOrganization}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAlterHashOrganization(DB2Parser.AlterHashOrganizationContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#alterRowOrganization}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAlterRowOrganization(DB2Parser.AlterRowOrganizationContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#partitioningClauseElement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPartitioningClauseElement(DB2Parser.PartitioningClauseElementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#partitionClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPartitionClause(DB2Parser.PartitionClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#rotatePartitionClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRotatePartitionClause(DB2Parser.RotatePartitionClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#extraRowOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitExtraRowOption(DB2Parser.ExtraRowOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#materializedQueryDefinition}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMaterializedQueryDefinition(DB2Parser.MaterializedQueryDefinitionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#materializedQueryAlteration}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMaterializedQueryAlteration(DB2Parser.MaterializedQueryAlterationContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#refreshableTableOptions}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRefreshableTableOptions(DB2Parser.RefreshableTableOptionsContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#dataInitiallyDeferredPhrase}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDataInitiallyDeferredPhrase(DB2Parser.DataInitiallyDeferredPhraseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#refreshDeferredPhrase}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRefreshDeferredPhrase(DB2Parser.RefreshDeferredPhraseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#refreshableTableOptionsList}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRefreshableTableOptionsList(DB2Parser.RefreshableTableOptionsListContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#materializedQueryTableAlteration}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMaterializedQueryTableAlteration(DB2Parser.MaterializedQueryTableAlterationContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#periodDefinition}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPeriodDefinition(DB2Parser.PeriodDefinitionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#alterTableColumnDefinition}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAlterTableColumnDefinition(DB2Parser.AlterTableColumnDefinitionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#externalProgramName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitExternalProgramName(DB2Parser.ExternalProgramNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#packagePath}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPackagePath(DB2Parser.PackagePathContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#collectionID}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCollectionID(DB2Parser.CollectionIDContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#runTimeOptions}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRunTimeOptions(DB2Parser.RunTimeOptionsContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#comparisonOperator}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitComparisonOperator(DB2Parser.ComparisonOperatorContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#operator}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitOperator(DB2Parser.OperatorContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#expression}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitExpression(DB2Parser.ExpressionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#keyExpression}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitKeyExpression(DB2Parser.KeyExpressionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#rowChangeExpression}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRowChangeExpression(DB2Parser.RowChangeExpressionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#sequenceReference}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSequenceReference(DB2Parser.SequenceReferenceContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#functionInvocation}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFunctionInvocation(DB2Parser.FunctionInvocationContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#scalarFunctionInvocation}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitScalarFunctionInvocation(DB2Parser.ScalarFunctionInvocationContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#aggregateFunctionInvocation}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAggregateFunctionInvocation(DB2Parser.AggregateFunctionInvocationContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#expr}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitExpr(DB2Parser.ExprContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#regressionFunctionInvocation}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRegressionFunctionInvocation(DB2Parser.RegressionFunctionInvocationContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#externalFunctionInvocation}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitExternalFunctionInvocation(DB2Parser.ExternalFunctionInvocationContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#labeledDuration}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitLabeledDuration(DB2Parser.LabeledDurationContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#durationSuffix}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDurationSuffix(DB2Parser.DurationSuffixContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#xmlCastSpecification}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitXmlCastSpecification(DB2Parser.XmlCastSpecificationContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#xmlParseSpecification}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitXmlParseSpecification(DB2Parser.XmlParseSpecificationContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#arrayElementSpecification}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitArrayElementSpecification(DB2Parser.ArrayElementSpecificationContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#arrayIndex}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitArrayIndex(DB2Parser.ArrayIndexContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#arrayConstructor}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitArrayConstructor(DB2Parser.ArrayConstructorContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#olapSpecification}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitOlapSpecification(DB2Parser.OlapSpecificationContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#orderedOlapSpecification}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitOrderedOlapSpecification(DB2Parser.OrderedOlapSpecificationContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#olapSpecificationFunction}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitOlapSpecificationFunction(DB2Parser.OlapSpecificationFunctionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#lagFunction}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitLagFunction(DB2Parser.LagFunctionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#leadFunction}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitLeadFunction(DB2Parser.LeadFunctionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#respectNullsClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRespectNullsClause(DB2Parser.RespectNullsClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#windowPartitionClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitWindowPartitionClause(DB2Parser.WindowPartitionClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#windowOrderClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitWindowOrderClause(DB2Parser.WindowOrderClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#windowOrderClauseQualifier}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitWindowOrderClauseQualifier(DB2Parser.WindowOrderClauseQualifierContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#numberingSpecification}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitNumberingSpecification(DB2Parser.NumberingSpecificationContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#aggregationSpecification}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAggregationSpecification(DB2Parser.AggregationSpecificationContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#aggregateFunction}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAggregateFunction(DB2Parser.AggregateFunctionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#regressionFunction}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRegressionFunction(DB2Parser.RegressionFunctionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#olapColumnFunction}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitOlapColumnFunction(DB2Parser.OlapColumnFunctionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#firstValueFunction}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFirstValueFunction(DB2Parser.FirstValueFunctionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#lastValueFunction}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitLastValueFunction(DB2Parser.LastValueFunctionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#nthValueFunction}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitNthValueFunction(DB2Parser.NthValueFunctionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#ratioToReportFunction}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRatioToReportFunction(DB2Parser.RatioToReportFunctionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#listaggFunction}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitListaggFunction(DB2Parser.ListaggFunctionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#arrayaggFunction}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitArrayaggFunction(DB2Parser.ArrayaggFunctionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#arrayaggOrdinaryFunction}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitArrayaggOrdinaryFunction(DB2Parser.ArrayaggOrdinaryFunctionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#arrayaggAssociativeFunction}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitArrayaggAssociativeFunction(DB2Parser.ArrayaggAssociativeFunctionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#correlationFunction}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCorrelationFunction(DB2Parser.CorrelationFunctionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#covarianceFunction}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCovarianceFunction(DB2Parser.CovarianceFunctionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#covarianceSampFunction}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCovarianceSampFunction(DB2Parser.CovarianceSampFunctionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#cumeDistFunction}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCumeDistFunction(DB2Parser.CumeDistFunctionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#percentileContFunction}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPercentileContFunction(DB2Parser.PercentileContFunctionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#percentileDiscFunction}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPercentileDiscFunction(DB2Parser.PercentileDiscFunctionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#percentRankFunction}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPercentRankFunction(DB2Parser.PercentRankFunctionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#xmlaggFunction}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitXmlaggFunction(DB2Parser.XmlaggFunctionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#xmlaggOrderByClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitXmlaggOrderByClause(DB2Parser.XmlaggOrderByClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#xmlaggOrderByOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitXmlaggOrderByOption(DB2Parser.XmlaggOrderByOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#aggregateOrderByClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAggregateOrderByClause(DB2Parser.AggregateOrderByClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#aggregateOrderByOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAggregateOrderByOption(DB2Parser.AggregateOrderByOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#windowAggregationGroupClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitWindowAggregationGroupClause(DB2Parser.WindowAggregationGroupClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#groupStart}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitGroupStart(DB2Parser.GroupStartContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#groupBetween}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitGroupBetween(DB2Parser.GroupBetweenContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#groupEnd}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitGroupEnd(DB2Parser.GroupEndContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#groupBound1}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitGroupBound1(DB2Parser.GroupBound1Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#groupBound2}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitGroupBound2(DB2Parser.GroupBound2Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#unboundedPreceding}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitUnboundedPreceding(DB2Parser.UnboundedPrecedingContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#unboundedFollowing}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitUnboundedFollowing(DB2Parser.UnboundedFollowingContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#boundedPreceding}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitBoundedPreceding(DB2Parser.BoundedPrecedingContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#boundedFollowing}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitBoundedFollowing(DB2Parser.BoundedFollowingContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#currentRow}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCurrentRow(DB2Parser.CurrentRowContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#scalarFunction}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitScalarFunction(DB2Parser.ScalarFunctionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#tableFunction}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTableFunction(DB2Parser.TableFunctionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#specialRegister}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSpecialRegister(DB2Parser.SpecialRegisterContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#aiAnalogyFunction}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAiAnalogyFunction(DB2Parser.AiAnalogyFunctionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#aiFunctionExpression}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAiFunctionExpression(DB2Parser.AiFunctionExpressionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#aiAnalogyFunctionSource}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAiAnalogyFunctionSource(DB2Parser.AiAnalogyFunctionSourceContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#aiAnalogyFunctionTarget}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAiAnalogyFunctionTarget(DB2Parser.AiAnalogyFunctionTargetContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#aiAnalogyFunctionSource1}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAiAnalogyFunctionSource1(DB2Parser.AiAnalogyFunctionSource1Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#aiAnalogyFunctionSource2}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAiAnalogyFunctionSource2(DB2Parser.AiAnalogyFunctionSource2Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#aiAnalogyFunctionTarget1}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAiAnalogyFunctionTarget1(DB2Parser.AiAnalogyFunctionTarget1Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#aiAnalogyFunctionTarget2}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAiAnalogyFunctionTarget2(DB2Parser.AiAnalogyFunctionTarget2Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#aiSemanticClusterFunction}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAiSemanticClusterFunction(DB2Parser.AiSemanticClusterFunctionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#aiSemanticClusterMemberExpression}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAiSemanticClusterMemberExpression(DB2Parser.AiSemanticClusterMemberExpressionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#aiSemanticClusterClusteringExpression}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAiSemanticClusterClusteringExpression(DB2Parser.AiSemanticClusterClusteringExpressionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#aiSimilarityFunction}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAiSimilarityFunction(DB2Parser.AiSimilarityFunctionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#aiSimilarityExpression}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAiSimilarityExpression(DB2Parser.AiSimilarityExpressionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#aiSimilarityExpression1}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAiSimilarityExpression1(DB2Parser.AiSimilarityExpression1Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#aiSimilarityExpression2}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAiSimilarityExpression2(DB2Parser.AiSimilarityExpression2Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#xmlelementFunction}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitXmlelementFunction(DB2Parser.XmlelementFunctionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#xmlforestFunction}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitXmlforestFunction(DB2Parser.XmlforestFunctionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#xmlmodifyFunction}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitXmlmodifyFunction(DB2Parser.XmlmodifyFunctionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#xmlpiFunction}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitXmlpiFunction(DB2Parser.XmlpiFunctionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#xmlqueryFunction}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitXmlqueryFunction(DB2Parser.XmlqueryFunctionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#xmlattributesFunction}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitXmlattributesFunction(DB2Parser.XmlattributesFunctionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#xmlserializeFunction}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitXmlserializeFunction(DB2Parser.XmlserializeFunctionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#xmlnamespaceFunction}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitXmlnamespaceFunction(DB2Parser.XmlnamespaceFunctionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#xmlnamespaceOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitXmlnamespaceOption(DB2Parser.XmlnamespaceOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#xmlserializeFunctionOptions}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitXmlserializeFunctionOptions(DB2Parser.XmlserializeFunctionOptionsContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#xmlFunctionOptionClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitXmlFunctionOptionClause(DB2Parser.XmlFunctionOptionClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#xmlFunctionOption}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitXmlFunctionOption(DB2Parser.XmlFunctionOptionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#elementContentExpression}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitElementContentExpression(DB2Parser.ElementContentExpressionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#xqueryExpressionConstant}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitXqueryExpressionConstant(DB2Parser.XqueryExpressionConstantContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#xqueryArgument}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitXqueryArgument(DB2Parser.XqueryArgumentContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#xmltableFunctionSpecification}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitXmltableFunctionSpecification(DB2Parser.XmltableFunctionSpecificationContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#rowXqueryExpressionConstant}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRowXqueryExpressionConstant(DB2Parser.RowXqueryExpressionConstantContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#rowXqueryArgument}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRowXqueryArgument(DB2Parser.RowXqueryArgumentContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#xqueryContextItemExpression}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitXqueryContextItemExpression(DB2Parser.XqueryContextItemExpressionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#xqueryVariableExpression}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitXqueryVariableExpression(DB2Parser.XqueryVariableExpressionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#xmlTableRegularColumnDefinition}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitXmlTableRegularColumnDefinition(DB2Parser.XmlTableRegularColumnDefinitionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#defaultClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDefaultClause(DB2Parser.DefaultClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#defaultClause1}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDefaultClause1(DB2Parser.DefaultClause1Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#defaultClauseAllowables}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDefaultClauseAllowables(DB2Parser.DefaultClauseAllowablesContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#distinctTypeCastFunctionName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDistinctTypeCastFunctionName(DB2Parser.DistinctTypeCastFunctionNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#columnXqueryExpressionConstant}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitColumnXqueryExpressionConstant(DB2Parser.ColumnXqueryExpressionConstantContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#xmlTableOrdinalityColumnDefinition}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitXmlTableOrdinalityColumnDefinition(DB2Parser.XmlTableOrdinalityColumnDefinitionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#xmlnamespacesDeclaration}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitXmlnamespacesDeclaration(DB2Parser.XmlnamespacesDeclarationContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#xmlnamespacesFunctionSpecification}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitXmlnamespacesFunctionSpecification(DB2Parser.XmlnamespacesFunctionSpecificationContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#xmlnamespacesFunctionArguments}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitXmlnamespacesFunctionArguments(DB2Parser.XmlnamespacesFunctionArgumentsContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#namespaceUri}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitNamespaceUri(DB2Parser.NamespaceUriContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#namespacePrefix}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitNamespacePrefix(DB2Parser.NamespacePrefixContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#timeZoneSpecificExpression}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTimeZoneSpecificExpression(DB2Parser.TimeZoneSpecificExpressionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#timeZoneExpressionSubset}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTimeZoneExpressionSubset(DB2Parser.TimeZoneExpressionSubsetContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#caseExpression}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCaseExpression(DB2Parser.CaseExpressionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#resultExpression}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitResultExpression(DB2Parser.ResultExpressionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#searchedWhenClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSearchedWhenClause(DB2Parser.SearchedWhenClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#simpleWhenClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSimpleWhenClause(DB2Parser.SimpleWhenClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#searchCondition}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSearchCondition(DB2Parser.SearchConditionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#checkCondition}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCheckCondition(DB2Parser.CheckConditionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#predicate}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPredicate(DB2Parser.PredicateContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#basicPredicate}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitBasicPredicate(DB2Parser.BasicPredicateContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#rowValueExpression}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRowValueExpression(DB2Parser.RowValueExpressionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#quantifiedPredicate}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitQuantifiedPredicate(DB2Parser.QuantifiedPredicateContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#arrayExistsPredicate}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitArrayExistsPredicate(DB2Parser.ArrayExistsPredicateContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#betweenPredicate}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitBetweenPredicate(DB2Parser.BetweenPredicateContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#distinctPredicate}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDistinctPredicate(DB2Parser.DistinctPredicateContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#existsPredicate}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitExistsPredicate(DB2Parser.ExistsPredicateContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#inPredicate}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitInPredicate(DB2Parser.InPredicateContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#likePredicate}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitLikePredicate(DB2Parser.LikePredicateContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#nullPredicate}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitNullPredicate(DB2Parser.NullPredicateContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#xmlExistsPredicate}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitXmlExistsPredicate(DB2Parser.XmlExistsPredicateContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#arrayExpression}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitArrayExpression(DB2Parser.ArrayExpressionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#castSpecification}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCastSpecification(DB2Parser.CastSpecificationContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#parameterMarker}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitParameterMarker(DB2Parser.ParameterMarkerContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#castDataType}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCastDataType(DB2Parser.CastDataTypeContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#castBuiltInType}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCastBuiltInType(DB2Parser.CastBuiltInTypeContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#integerInParens}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitIntegerInParens(DB2Parser.IntegerInParensContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#length}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitLength(DB2Parser.LengthContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#ccsidQualifier}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCcsidQualifier(DB2Parser.CcsidQualifierContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#forDataQualifier}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitForDataQualifier(DB2Parser.ForDataQualifierContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#distinctTypeName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDistinctTypeName(DB2Parser.DistinctTypeNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#arrayType}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitArrayType(DB2Parser.ArrayTypeContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#literal}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitLiteral(DB2Parser.LiteralContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#ccsidValue}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCcsidValue(DB2Parser.CcsidValueContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#columnName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitColumnName(DB2Parser.ColumnNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#sourceColumnName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSourceColumnName(DB2Parser.SourceColumnNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#targetColumnName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTargetColumnName(DB2Parser.TargetColumnNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#newColumnName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitNewColumnName(DB2Parser.NewColumnNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#beginColumnName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitBeginColumnName(DB2Parser.BeginColumnNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#endColumnName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitEndColumnName(DB2Parser.EndColumnNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#correlationName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCorrelationName(DB2Parser.CorrelationNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#locationName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitLocationName(DB2Parser.LocationNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#schemaName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSchemaName(DB2Parser.SchemaNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#tableName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTableName(DB2Parser.TableNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#alterTableName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAlterTableName(DB2Parser.AlterTableNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#auxTableName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAuxTableName(DB2Parser.AuxTableNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#historyTableName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitHistoryTableName(DB2Parser.HistoryTableNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#cloneTableName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCloneTableName(DB2Parser.CloneTableNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#archiveTableName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitArchiveTableName(DB2Parser.ArchiveTableNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#viewName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitViewName(DB2Parser.ViewNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#programName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitProgramName(DB2Parser.ProgramNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#packageName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPackageName(DB2Parser.PackageNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#planName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPlanName(DB2Parser.PlanNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#typeName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTypeName(DB2Parser.TypeNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#variableName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitVariableName(DB2Parser.VariableNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#arrayTypeName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitArrayTypeName(DB2Parser.ArrayTypeNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#jarName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitJarName(DB2Parser.JarNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#savepointName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSavepointName(DB2Parser.SavepointNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#aliasName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAliasName(DB2Parser.AliasNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#constraintName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitConstraintName(DB2Parser.ConstraintNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#routineVersionID}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRoutineVersionID(DB2Parser.RoutineVersionIDContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#versionID}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitVersionID(DB2Parser.VersionIDContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#indexName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitIndexName(DB2Parser.IndexNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#maskName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMaskName(DB2Parser.MaskNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#permissionName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPermissionName(DB2Parser.PermissionNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#procedureName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitProcedureName(DB2Parser.ProcedureNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#sequenceName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSequenceName(DB2Parser.SequenceNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#memberName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMemberName(DB2Parser.MemberNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#databaseName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDatabaseName(DB2Parser.DatabaseNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#tablespaceName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTablespaceName(DB2Parser.TablespaceNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#acceleratorName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAcceleratorName(DB2Parser.AcceleratorNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#catalogName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCatalogName(DB2Parser.CatalogNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#triggerName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTriggerName(DB2Parser.TriggerNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#contextName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitContextName(DB2Parser.ContextNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#authorizationName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAuthorizationName(DB2Parser.AuthorizationNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#profileName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitProfileName(DB2Parser.ProfileNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#roleName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitRoleName(DB2Parser.RoleNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#seclabelName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSeclabelName(DB2Parser.SeclabelNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#parameterName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitParameterName(DB2Parser.ParameterNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#addressValue}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAddressValue(DB2Parser.AddressValueContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#jobnameValue}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitJobnameValue(DB2Parser.JobnameValueContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#servauthValue}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitServauthValue(DB2Parser.ServauthValueContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#encryptionValue}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitEncryptionValue(DB2Parser.EncryptionValueContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#bpName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitBpName(DB2Parser.BpNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#stogroupName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitStogroupName(DB2Parser.StogroupNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#dcName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDcName(DB2Parser.DcNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#mcName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitMcName(DB2Parser.McNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#scName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitScName(DB2Parser.ScNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#volumeID}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitVolumeID(DB2Parser.VolumeIDContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#keyLabelName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitKeyLabelName(DB2Parser.KeyLabelNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#functionName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFunctionName(DB2Parser.FunctionNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#specificName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSpecificName(DB2Parser.SpecificNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#hostLabel}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitHostLabel(DB2Parser.HostLabelContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#hostVariable}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitHostVariable(DB2Parser.HostVariableContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#hostIdentifier}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitHostIdentifier(DB2Parser.HostIdentifierContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#hostStructure}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitHostStructure(DB2Parser.HostStructureContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#nullIndicator}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitNullIndicator(DB2Parser.NullIndicatorContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#nullIndicatorStructure}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitNullIndicatorStructure(DB2Parser.NullIndicatorStructureContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#globalVariableName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitGlobalVariableName(DB2Parser.GlobalVariableNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#sqlParameterName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSqlParameterName(DB2Parser.SqlParameterNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#sqlVariableName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSqlVariableName(DB2Parser.SqlVariableNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#transitionVariableName}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTransitionVariableName(DB2Parser.TransitionVariableNameContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#synonym}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSynonym(DB2Parser.SynonymContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#variable}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitVariable(DB2Parser.VariableContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#intoClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitIntoClause(DB2Parser.IntoClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#correlationClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCorrelationClause(DB2Parser.CorrelationClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#fromClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFromClause(DB2Parser.FromClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#tableReference}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTableReference(DB2Parser.TableReferenceContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#singleTableReference}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSingleTableReference(DB2Parser.SingleTableReferenceContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#periodSpecification}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPeriodSpecification(DB2Parser.PeriodSpecificationContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#periodClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitPeriodClause(DB2Parser.PeriodClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#nestedTableExpression}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitNestedTableExpression(DB2Parser.NestedTableExpressionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#dataChangeTableReference}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitDataChangeTableReference(DB2Parser.DataChangeTableReferenceContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#tableFunctionReference}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTableFunctionReference(DB2Parser.TableFunctionReferenceContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#tableUdfCardinalityClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTableUdfCardinalityClause(DB2Parser.TableUdfCardinalityClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#typedCorrelationClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTypedCorrelationClause(DB2Parser.TypedCorrelationClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#tableLocatorReference}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitTableLocatorReference(DB2Parser.TableLocatorReferenceContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#xmltableExpression}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitXmltableExpression(DB2Parser.XmltableExpressionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#collectionDerivedTable}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCollectionDerivedTable(DB2Parser.CollectionDerivedTableContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#joinCondition}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitJoinCondition(DB2Parser.JoinConditionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#fullJoinExpression}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFullJoinExpression(DB2Parser.FullJoinExpressionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#castFunction}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCastFunction(DB2Parser.CastFunctionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#ordinaryArrayExpression}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitOrdinaryArrayExpression(DB2Parser.OrdinaryArrayExpressionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#associativeArrayExpression}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitAssociativeArrayExpression(DB2Parser.AssociativeArrayExpressionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#comparison}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitComparison(DB2Parser.ComparisonContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#whereClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitWhereClause(DB2Parser.WhereClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#groupByClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitGroupByClause(DB2Parser.GroupByClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#havingClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitHavingClause(DB2Parser.HavingClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#groupingExpression}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitGroupingExpression(DB2Parser.GroupingExpressionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#groupingSets}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitGroupingSets(DB2Parser.GroupingSetsContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#groupingSetsGroup}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitGroupingSetsGroup(DB2Parser.GroupingSetsGroupContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#superGroups}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSuperGroups(DB2Parser.SuperGroupsContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#selectColumns}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSelectColumns(DB2Parser.SelectColumnsContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#unpackedRow}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitUnpackedRow(DB2Parser.UnpackedRowContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#selectClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSelectClause(DB2Parser.SelectClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#subSelect}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSubSelect(DB2Parser.SubSelectContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#limitClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitLimitClause(DB2Parser.LimitClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#limitRowCount}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitLimitRowCount(DB2Parser.LimitRowCountContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#selectIntoStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSelectIntoStatement(DB2Parser.SelectIntoStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#selectStatement}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSelectStatement(DB2Parser.SelectStatementContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#commonTableExpression}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitCommonTableExpression(DB2Parser.CommonTableExpressionContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#updateClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitUpdateClause(DB2Parser.UpdateClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#readOnlyClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitReadOnlyClause(DB2Parser.ReadOnlyClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#optimizeClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitOptimizeClause(DB2Parser.OptimizeClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#isolationClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitIsolationClause(DB2Parser.IsolationClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#lockClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitLockClause(DB2Parser.LockClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#skipLockedDataClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSkipLockedDataClause(DB2Parser.SkipLockedDataClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#querynoClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitQuerynoClause(DB2Parser.QuerynoClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#scalarFullSelect}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitScalarFullSelect(DB2Parser.ScalarFullSelectContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#fullSelect}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFullSelect(DB2Parser.FullSelectContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#valuesClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitValuesClause(DB2Parser.ValuesClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#orderByClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitOrderByClause(DB2Parser.OrderByClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#sortKey}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSortKey(DB2Parser.SortKeyContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#offsetClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitOffsetClause(DB2Parser.OffsetClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#fetchClause}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitFetchClause(DB2Parser.FetchClauseContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#identifier}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitIdentifier(DB2Parser.IdentifierContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#identifier1}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitIdentifier1(DB2Parser.Identifier1Context ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#sqlidentifier}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSqlidentifier(DB2Parser.SqlidentifierContext ctx);
	/**
	 * Visit a parse tree produced by {@link DB2Parser#sqlKeyword}.
	 * @param ctx the parse tree
	 * @return the visitor result
	 */
	T visitSqlKeyword(DB2Parser.SqlKeywordContext ctx);
}