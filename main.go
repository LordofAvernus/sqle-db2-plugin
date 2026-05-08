package main

import (
	"context"
	"database/sql"
	"flag"
	"fmt"
	"strings"

	"github.com/actiontech/dms/pkg/dms-common/i18nPkg"
	driverV2 "github.com/actiontech/sqle/sqle/driver/v2"
	driver "github.com/actiontech/sqle/sqle/pkg/driver"
	"github.com/actiontech/sqle/sqle/pkg/params"
	"github.com/nicksnyder/go-i18n/v2/i18n"

	"github.com/actiontech/sqle-db2-plugin/plocale"
)

// DB2Dialector implements the driver.Dialector interface for IBM DB2.
type DB2Dialector struct {
	driver.BaseDialector
	databaseName string
}

func (d *DB2Dialector) String() string {
	return "DB2"
}

func (d *DB2Dialector) DatabaseAdditionalParam() params.Params {
	return params.Params{
		&params.Param{
			Key:   "database_name",
			Value: "",
			Desc:  "数据库名",
			Type:  params.ParamTypeString,
		},
	}
}

func (d *DB2Dialector) Open(dsn *driverV2.DSN) (*sql.DB, *sql.Conn, error) {
	dbName := dsn.AdditionalParams.GetParam("database_name").String()
	d.databaseName = dbName
	con := fmt.Sprintf("HOSTNAME=%v;DATABASE=%v;PORT=%v;UID=%v;PWD=%v",
		dsn.Host, dbName, dsn.Port, dsn.User, dsn.Password)
	return d.GetConn("go_ibm_db", con)
}

func (d *DB2Dialector) ShowDatabaseSQL() string {
	return fmt.Sprintf("select '%v' as name from SYSIBM.SYSDUMMY1", d.databaseName)
}

// genI18nRuleInfo generates I18nRuleInfo for all supported languages from the Bundle.
func genI18nRuleInfo(bundle *i18nPkg.Bundle, desc, annotation, category *i18n.Message) driverV2.I18nRuleInfo {
	result := make(driverV2.I18nRuleInfo, len(bundle.LanguageTags()))
	for _, langTag := range bundle.LanguageTags() {
		result[langTag] = &driverV2.RuleInfo{
			Desc:       bundle.LocalizeMsgByLang(langTag, desc),
			Annotation: bundle.LocalizeMsgByLang(langTag, annotation),
			Category:   bundle.LocalizeMsgByLang(langTag, category),
		}
	}
	return result
}

var version string
var printVersion = flag.Bool("version", false, "Print version & exit")

func main() {
	flag.Parse()

	if *printVersion {
		fmt.Println(version)
		return
	}

	b := driver.NewDriverBuilder(&DB2Dialector{})

	// Rule db2_dql_1: Prohibit queries without WHERE clause
	ruleDQL1 := &driverV2.Rule{
		Name:         "db2_dql_1",
		Level:        driverV2.RuleLevelError,
		I18nRuleInfo: genI18nRuleInfo(plocale.Bundle, plocale.DB2DQL1Desc, nil, plocale.DB2RuleCategorySQLConvention),
	}
	ruleDQL1Handler := func(ctx context.Context, rule *driverV2.Rule, rawSQL string, nextSQL []string) (i18nPkg.I18nStr, error) {
		lowerSQL := strings.ToLower(rawSQL)
		if strings.Contains(lowerSQL, "select") &&
			!strings.Contains(lowerSQL, "where") {
			return plocale.Bundle.LocalizeAll(plocale.DB2DQL1Message), nil
		}
		return nil, nil
	}
	b.AddRule(ruleDQL1, ruleDQL1Handler)

	// Rule db2_dml_1: Prohibit SELECT *
	ruleDML1 := &driverV2.Rule{
		Name:         "db2_dml_1",
		Level:        driverV2.RuleLevelWarn,
		I18nRuleInfo: genI18nRuleInfo(plocale.Bundle, plocale.DB2DML1Desc, nil, plocale.DB2RuleCategoryDMLConvention),
	}
	ruleDML1Handler := func(ctx context.Context, rule *driverV2.Rule, rawSQL string, nextSQL []string) (i18nPkg.I18nStr, error) {
		lowerSQL := strings.ToLower(rawSQL)
		if strings.Contains(lowerSQL, "select") &&
			strings.Contains(lowerSQL, "*") {
			return plocale.Bundle.LocalizeAll(plocale.DB2DML1Message), nil
		}
		return nil, nil
	}
	b.AddRule(ruleDML1, ruleDML1Handler)

	// Rule db2_dml_2: INSERT statements must specify column names
	ruleDML2 := &driverV2.Rule{
		Name:         "db2_dml_2",
		Level:        driverV2.RuleLevelWarn,
		I18nRuleInfo: genI18nRuleInfo(plocale.Bundle, plocale.DB2DML2Desc, nil, plocale.DB2RuleCategoryDMLConvention),
	}
	ruleDML2Handler := func(ctx context.Context, rule *driverV2.Rule, rawSQL string, nextSQL []string) (i18nPkg.I18nStr, error) {
		lowerSQL := strings.ToLower(strings.TrimSpace(rawSQL))
		if strings.HasPrefix(lowerSQL, "insert") &&
			!strings.Contains(lowerSQL, "(") {
			return plocale.Bundle.LocalizeAll(plocale.DB2DML2Message), nil
		}
		// Check for INSERT INTO table VALUES pattern (no column list between table name and VALUES)
		if strings.HasPrefix(lowerSQL, "insert") {
			idx := strings.Index(lowerSQL, "values")
			if idx > 0 {
				beforeValues := lowerSQL[len("insert"):idx]
				beforeValues = strings.TrimSpace(beforeValues)
				// Remove "into" keyword
				beforeValues = strings.TrimPrefix(beforeValues, "into")
				beforeValues = strings.TrimSpace(beforeValues)
				// If there's no "(" between table name and VALUES, columns are not specified
				if !strings.Contains(beforeValues, "(") {
					return plocale.Bundle.LocalizeAll(plocale.DB2DML2Message), nil
				}
			}
		}
		return nil, nil
	}
	b.AddRule(ruleDML2, ruleDML2Handler)

	// Rule db2_ddl_1: Prohibit DROP TABLE statements
	ruleDDL1 := &driverV2.Rule{
		Name:         "db2_ddl_1",
		Level:        driverV2.RuleLevelError,
		I18nRuleInfo: genI18nRuleInfo(plocale.Bundle, plocale.DB2DDL1Desc, nil, plocale.DB2RuleCategoryDDLConvention),
	}
	ruleDDL1Handler := func(ctx context.Context, rule *driverV2.Rule, rawSQL string, nextSQL []string) (i18nPkg.I18nStr, error) {
		lowerSQL := strings.ToLower(rawSQL)
		if strings.Contains(lowerSQL, "drop") &&
			strings.Contains(lowerSQL, "table") {
			return plocale.Bundle.LocalizeAll(plocale.DB2DDL1Message), nil
		}
		return nil, nil
	}
	b.AddRule(ruleDDL1, ruleDDL1Handler)

	// Rule db2_ddl_2: Prohibit TRUNCATE TABLE statements
	ruleDDL2 := &driverV2.Rule{
		Name:         "db2_ddl_2",
		Level:        driverV2.RuleLevelError,
		I18nRuleInfo: genI18nRuleInfo(plocale.Bundle, plocale.DB2DDL2Desc, nil, plocale.DB2RuleCategoryDDLConvention),
	}
	ruleDDL2Handler := func(ctx context.Context, rule *driverV2.Rule, rawSQL string, nextSQL []string) (i18nPkg.I18nStr, error) {
		lowerSQL := strings.ToLower(rawSQL)
		if strings.Contains(lowerSQL, "truncate") {
			return plocale.Bundle.LocalizeAll(plocale.DB2DDL2Message), nil
		}
		return nil, nil
	}
	b.AddRule(ruleDDL2, ruleDDL2Handler)

	// Rule db2_dml_3: Prohibit DELETE without WHERE clause
	ruleDML3 := &driverV2.Rule{
		Name:         "db2_dml_3",
		Level:        driverV2.RuleLevelError,
		I18nRuleInfo: genI18nRuleInfo(plocale.Bundle, plocale.DB2DML3Desc, nil, plocale.DB2RuleCategoryDMLConvention),
	}
	ruleDML3Handler := func(ctx context.Context, rule *driverV2.Rule, rawSQL string, nextSQL []string) (i18nPkg.I18nStr, error) {
		lowerSQL := strings.ToLower(rawSQL)
		if strings.Contains(lowerSQL, "delete") &&
			!strings.Contains(lowerSQL, "where") {
			return plocale.Bundle.LocalizeAll(plocale.DB2DML3Message), nil
		}
		return nil, nil
	}
	b.AddRule(ruleDML3, ruleDML3Handler)

	// Rule db2_dml_4: Prohibit UPDATE without WHERE clause
	ruleDML4 := &driverV2.Rule{
		Name:         "db2_dml_4",
		Level:        driverV2.RuleLevelError,
		I18nRuleInfo: genI18nRuleInfo(plocale.Bundle, plocale.DB2DML4Desc, nil, plocale.DB2RuleCategoryDMLConvention),
	}
	ruleDML4Handler := func(ctx context.Context, rule *driverV2.Rule, rawSQL string, nextSQL []string) (i18nPkg.I18nStr, error) {
		lowerSQL := strings.ToLower(rawSQL)
		if strings.Contains(lowerSQL, "update") &&
			!strings.Contains(lowerSQL, "where") {
			return plocale.Bundle.LocalizeAll(plocale.DB2DML4Message), nil
		}
		return nil, nil
	}
	b.AddRule(ruleDML4, ruleDML4Handler)

	b.SetEnableOptionalModule(
		driverV2.OptionalModuleQuery,
		driverV2.OptionalModuleI18n,
	)
	b.Serve(driver.NewDriverImpl)
}
