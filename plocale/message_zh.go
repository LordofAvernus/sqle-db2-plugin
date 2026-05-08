package plocale

import "github.com/nicksnyder/go-i18n/v2/i18n"

// 规则描述
var (
	DB2DQL1Desc = &i18n.Message{ID: "DB2DQL1Desc", Other: "禁止不带WHERE条件的查询"}
	DB2DML1Desc = &i18n.Message{ID: "DB2DML1Desc", Other: "禁止使用SELECT *"}
	DB2DML2Desc = &i18n.Message{ID: "DB2DML2Desc", Other: "INSERT语句必须指定列名"}
	DB2DDL1Desc = &i18n.Message{ID: "DB2DDL1Desc", Other: "禁止使用DROP TABLE语句"}
	DB2DDL2Desc = &i18n.Message{ID: "DB2DDL2Desc", Other: "禁止使用TRUNCATE TABLE语句"}
	DB2DML3Desc = &i18n.Message{ID: "DB2DML3Desc", Other: "禁止不带WHERE条件的DELETE语句"}
	DB2DML4Desc = &i18n.Message{ID: "DB2DML4Desc", Other: "禁止不带WHERE条件的UPDATE语句"}
)

// 规则分类
var (
	DB2RuleCategorySQLConvention = &i18n.Message{ID: "DB2RuleCategorySQLConvention", Other: "SQL规范"}
	DB2RuleCategoryDMLConvention = &i18n.Message{ID: "DB2RuleCategoryDMLConvention", Other: "DML规范"}
	DB2RuleCategoryDDLConvention = &i18n.Message{ID: "DB2RuleCategoryDDLConvention", Other: "DDL规范"}
)

// 审核结果消息
var (
	DB2DQL1Message = &i18n.Message{ID: "DB2DQL1Message", Other: "禁止不带WHERE条件的查询"}
	DB2DML1Message = &i18n.Message{ID: "DB2DML1Message", Other: "禁止使用SELECT *"}
	DB2DML2Message = &i18n.Message{ID: "DB2DML2Message", Other: "INSERT语句必须指定列名"}
	DB2DDL1Message = &i18n.Message{ID: "DB2DDL1Message", Other: "禁止使用DROP TABLE语句"}
	DB2DDL2Message = &i18n.Message{ID: "DB2DDL2Message", Other: "禁止使用TRUNCATE TABLE语句"}
	DB2DML3Message = &i18n.Message{ID: "DB2DML3Message", Other: "禁止不带WHERE条件的DELETE语句"}
	DB2DML4Message = &i18n.Message{ID: "DB2DML4Message", Other: "禁止不带WHERE条件的UPDATE语句"}
)
