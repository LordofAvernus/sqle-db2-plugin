//go:build test_without_cgo
// +build test_without_cgo

package main

import (
	"context"
	"strings"
	"testing"

	"github.com/actiontech/dms/pkg/dms-common/i18nPkg"
	driverV2 "github.com/actiontech/sqle/sqle/driver/v2"
	"golang.org/x/text/language"

	"github.com/actiontech/sqle-db2-plugin/plocale"
)

func TestGenI18nRuleInfo(t *testing.T) {
	cases := []struct {
		name  string
		check func(t *testing.T, result driverV2.I18nRuleInfo)
	}{
		{
			name: "contains Chinese RuleInfo",
			check: func(t *testing.T, result driverV2.I18nRuleInfo) {
				info, ok := result[language.Chinese]
				if !ok || info == nil {
					t.Fatal("expected Chinese RuleInfo to exist")
				}
				if info.Desc == "" {
					t.Error("expected Chinese Desc to be non-empty")
				}
			},
		},
		{
			name: "contains English RuleInfo",
			check: func(t *testing.T, result driverV2.I18nRuleInfo) {
				info, ok := result[language.English]
				if !ok || info == nil {
					t.Fatal("expected English RuleInfo to exist")
				}
				if info.Desc == "" {
					t.Error("expected English Desc to be non-empty")
				}
			},
		},
		{
			name: "annotation is empty when nil",
			check: func(t *testing.T, result driverV2.I18nRuleInfo) {
				info := result[language.Chinese]
				if info.Annotation != "" {
					t.Errorf("expected Annotation to be empty, got %q", info.Annotation)
				}
			},
		},
		{
			name: "language tag count matches bundle",
			check: func(t *testing.T, result driverV2.I18nRuleInfo) {
				expected := len(plocale.Bundle.LanguageTags())
				if len(result) != expected {
					t.Errorf("expected %d language tags, got %d", expected, len(result))
				}
			},
		},
	}

	for _, tc := range cases {
		t.Run(tc.name, func(t *testing.T) {
			result := genI18nRuleInfo(plocale.Bundle, plocale.DB2DQL1Desc, nil, plocale.DB2RuleCategorySQLConvention)
			tc.check(t, result)
		})
	}
}

// Handler factory functions to replicate the handler logic from main() for testability.

func createDQL1Handler() func(ctx context.Context, rule *driverV2.Rule, rawSQL string, nextSQL []string) (i18nPkg.I18nStr, error) {
	return func(ctx context.Context, rule *driverV2.Rule, rawSQL string, nextSQL []string) (i18nPkg.I18nStr, error) {
		lowerSQL := strings.ToLower(rawSQL)
		if strings.Contains(lowerSQL, "select") &&
			!strings.Contains(lowerSQL, "where") {
			return plocale.Bundle.LocalizeAll(plocale.DB2DQL1Message), nil
		}
		return nil, nil
	}
}

func createDML1Handler() func(ctx context.Context, rule *driverV2.Rule, rawSQL string, nextSQL []string) (i18nPkg.I18nStr, error) {
	return func(ctx context.Context, rule *driverV2.Rule, rawSQL string, nextSQL []string) (i18nPkg.I18nStr, error) {
		lowerSQL := strings.ToLower(rawSQL)
		if strings.Contains(lowerSQL, "select") &&
			strings.Contains(lowerSQL, "*") {
			return plocale.Bundle.LocalizeAll(plocale.DB2DML1Message), nil
		}
		return nil, nil
	}
}

func createDML2Handler() func(ctx context.Context, rule *driverV2.Rule, rawSQL string, nextSQL []string) (i18nPkg.I18nStr, error) {
	return func(ctx context.Context, rule *driverV2.Rule, rawSQL string, nextSQL []string) (i18nPkg.I18nStr, error) {
		lowerSQL := strings.ToLower(strings.TrimSpace(rawSQL))
		if strings.HasPrefix(lowerSQL, "insert") &&
			!strings.Contains(lowerSQL, "(") {
			return plocale.Bundle.LocalizeAll(plocale.DB2DML2Message), nil
		}
		if strings.HasPrefix(lowerSQL, "insert") {
			idx := strings.Index(lowerSQL, "values")
			if idx > 0 {
				beforeValues := lowerSQL[len("insert"):idx]
				beforeValues = strings.TrimSpace(beforeValues)
				beforeValues = strings.TrimPrefix(beforeValues, "into")
				beforeValues = strings.TrimSpace(beforeValues)
				if !strings.Contains(beforeValues, "(") {
					return plocale.Bundle.LocalizeAll(plocale.DB2DML2Message), nil
				}
			}
		}
		return nil, nil
	}
}

func createDDL1Handler() func(ctx context.Context, rule *driverV2.Rule, rawSQL string, nextSQL []string) (i18nPkg.I18nStr, error) {
	return func(ctx context.Context, rule *driverV2.Rule, rawSQL string, nextSQL []string) (i18nPkg.I18nStr, error) {
		lowerSQL := strings.ToLower(rawSQL)
		if strings.Contains(lowerSQL, "drop") &&
			strings.Contains(lowerSQL, "table") {
			return plocale.Bundle.LocalizeAll(plocale.DB2DDL1Message), nil
		}
		return nil, nil
	}
}

func createDDL2Handler() func(ctx context.Context, rule *driverV2.Rule, rawSQL string, nextSQL []string) (i18nPkg.I18nStr, error) {
	return func(ctx context.Context, rule *driverV2.Rule, rawSQL string, nextSQL []string) (i18nPkg.I18nStr, error) {
		lowerSQL := strings.ToLower(rawSQL)
		if strings.Contains(lowerSQL, "truncate") {
			return plocale.Bundle.LocalizeAll(plocale.DB2DDL2Message), nil
		}
		return nil, nil
	}
}

func createDML3Handler() func(ctx context.Context, rule *driverV2.Rule, rawSQL string, nextSQL []string) (i18nPkg.I18nStr, error) {
	return func(ctx context.Context, rule *driverV2.Rule, rawSQL string, nextSQL []string) (i18nPkg.I18nStr, error) {
		lowerSQL := strings.ToLower(rawSQL)
		if strings.Contains(lowerSQL, "delete") &&
			!strings.Contains(lowerSQL, "where") {
			return plocale.Bundle.LocalizeAll(plocale.DB2DML3Message), nil
		}
		return nil, nil
	}
}

func createDML4Handler() func(ctx context.Context, rule *driverV2.Rule, rawSQL string, nextSQL []string) (i18nPkg.I18nStr, error) {
	return func(ctx context.Context, rule *driverV2.Rule, rawSQL string, nextSQL []string) (i18nPkg.I18nStr, error) {
		lowerSQL := strings.ToLower(rawSQL)
		if strings.Contains(lowerSQL, "update") &&
			!strings.Contains(lowerSQL, "where") {
			return plocale.Bundle.LocalizeAll(plocale.DB2DML4Message), nil
		}
		return nil, nil
	}
}

func TestRuleDQL1Handler(t *testing.T) {
	handler := createDQL1Handler()
	rule := &driverV2.Rule{Name: "db2_dql_1", Level: driverV2.RuleLevelError}

	cases := []struct {
		name        string
		sql         string
		expectNil   bool
		checkResult func(t *testing.T, result i18nPkg.I18nStr)
	}{
		{
			name:      "triggers on SELECT without WHERE",
			sql:       "SELECT * FROM t",
			expectNil: false,
			checkResult: func(t *testing.T, result i18nPkg.I18nStr) {
				if result == nil {
					t.Fatal("expected non-nil result")
				}
				if _, ok := result[language.Chinese]; !ok {
					t.Error("expected Chinese message in result")
				}
				if _, ok := result[language.English]; !ok {
					t.Error("expected English message in result")
				}
			},
		},
		{
			name:      "does not trigger on SELECT with WHERE",
			sql:       "SELECT * FROM t WHERE id=1",
			expectNil: true,
		},
		{
			name:      "does not trigger on non-SELECT",
			sql:       "INSERT INTO t VALUES(1)",
			expectNil: true,
		},
		{
			name:      "case insensitive lowercase select",
			sql:       "select * from t",
			expectNil: false,
			checkResult: func(t *testing.T, result i18nPkg.I18nStr) {
				if result == nil {
					t.Fatal("expected non-nil result for lowercase select")
				}
			},
		},
	}

	for _, tc := range cases {
		t.Run(tc.name, func(t *testing.T) {
			result, err := handler(context.Background(), rule, tc.sql, nil)
			if err != nil {
				t.Fatalf("unexpected error: %v", err)
			}
			if tc.expectNil {
				if result != nil {
					t.Errorf("expected nil result, got %v", result)
				}
			} else if tc.checkResult != nil {
				tc.checkResult(t, result)
			}
		})
	}
}

func TestRuleDML1Handler(t *testing.T) {
	handler := createDML1Handler()
	rule := &driverV2.Rule{Name: "db2_dml_1", Level: driverV2.RuleLevelWarn}

	cases := []struct {
		name      string
		sql       string
		expectNil bool
	}{
		{"triggers on SELECT *", "SELECT * FROM t", false},
		{"does not trigger on explicit columns", "SELECT id, name FROM t", true},
		{"triggers on select * lowercase", "select * from t where id=1", false},
		{"does not trigger on non-SELECT", "INSERT INTO t(a) VALUES(1)", true},
	}

	for _, tc := range cases {
		t.Run(tc.name, func(t *testing.T) {
			result, err := handler(context.Background(), rule, tc.sql, nil)
			if err != nil {
				t.Fatalf("unexpected error: %v", err)
			}
			if tc.expectNil && result != nil {
				t.Errorf("expected nil result, got %v", result)
			}
			if !tc.expectNil && result == nil {
				t.Error("expected non-nil result")
			}
		})
	}
}

func TestRuleDML2Handler(t *testing.T) {
	handler := createDML2Handler()
	rule := &driverV2.Rule{Name: "db2_dml_2", Level: driverV2.RuleLevelWarn}

	cases := []struct {
		name      string
		sql       string
		expectNil bool
	}{
		{"triggers on INSERT without columns", "INSERT INTO t VALUES(1, 2)", false},
		{"does not trigger on INSERT with columns", "INSERT INTO t(a, b) VALUES(1, 2)", true},
		{"does not trigger on non-INSERT", "SELECT * FROM t", true},
	}

	for _, tc := range cases {
		t.Run(tc.name, func(t *testing.T) {
			result, err := handler(context.Background(), rule, tc.sql, nil)
			if err != nil {
				t.Fatalf("unexpected error: %v", err)
			}
			if tc.expectNil && result != nil {
				t.Errorf("expected nil result, got %v", result)
			}
			if !tc.expectNil && result == nil {
				t.Error("expected non-nil result")
			}
		})
	}
}

func TestRuleDDL1Handler(t *testing.T) {
	handler := createDDL1Handler()
	rule := &driverV2.Rule{Name: "db2_ddl_1", Level: driverV2.RuleLevelError}

	cases := []struct {
		name      string
		sql       string
		expectNil bool
	}{
		{"triggers on DROP TABLE", "DROP TABLE t", false},
		{"triggers on drop table lowercase", "drop table t", false},
		{"does not trigger on non-DROP", "SELECT * FROM t", true},
		{"does not trigger on DROP INDEX", "DROP INDEX idx1", true},
	}

	for _, tc := range cases {
		t.Run(tc.name, func(t *testing.T) {
			result, err := handler(context.Background(), rule, tc.sql, nil)
			if err != nil {
				t.Fatalf("unexpected error: %v", err)
			}
			if tc.expectNil && result != nil {
				t.Errorf("expected nil result, got %v", result)
			}
			if !tc.expectNil && result == nil {
				t.Error("expected non-nil result")
			}
		})
	}
}

func TestRuleDDL2Handler(t *testing.T) {
	handler := createDDL2Handler()
	rule := &driverV2.Rule{Name: "db2_ddl_2", Level: driverV2.RuleLevelError}

	cases := []struct {
		name      string
		sql       string
		expectNil bool
	}{
		{"triggers on TRUNCATE TABLE", "TRUNCATE TABLE t", false},
		{"triggers on truncate lowercase", "truncate table t immediate", false},
		{"does not trigger on non-TRUNCATE", "DELETE FROM t", true},
	}

	for _, tc := range cases {
		t.Run(tc.name, func(t *testing.T) {
			result, err := handler(context.Background(), rule, tc.sql, nil)
			if err != nil {
				t.Fatalf("unexpected error: %v", err)
			}
			if tc.expectNil && result != nil {
				t.Errorf("expected nil result, got %v", result)
			}
			if !tc.expectNil && result == nil {
				t.Error("expected non-nil result")
			}
		})
	}
}

func TestRuleDML3Handler(t *testing.T) {
	handler := createDML3Handler()
	rule := &driverV2.Rule{Name: "db2_dml_3", Level: driverV2.RuleLevelError}

	cases := []struct {
		name      string
		sql       string
		expectNil bool
	}{
		{"triggers on DELETE without WHERE", "DELETE FROM t", false},
		{"does not trigger on DELETE with WHERE", "DELETE FROM t WHERE id=1", true},
		{"does not trigger on non-DELETE", "SELECT * FROM t", true},
	}

	for _, tc := range cases {
		t.Run(tc.name, func(t *testing.T) {
			result, err := handler(context.Background(), rule, tc.sql, nil)
			if err != nil {
				t.Fatalf("unexpected error: %v", err)
			}
			if tc.expectNil && result != nil {
				t.Errorf("expected nil result, got %v", result)
			}
			if !tc.expectNil && result == nil {
				t.Error("expected non-nil result")
			}
		})
	}
}

func TestRuleDML4Handler(t *testing.T) {
	handler := createDML4Handler()
	rule := &driverV2.Rule{Name: "db2_dml_4", Level: driverV2.RuleLevelError}

	cases := []struct {
		name      string
		sql       string
		expectNil bool
	}{
		{"triggers on UPDATE without WHERE", "UPDATE t SET a=1", false},
		{"does not trigger on UPDATE with WHERE", "UPDATE t SET a=1 WHERE id=1", true},
		{"does not trigger on non-UPDATE", "SELECT * FROM t", true},
	}

	for _, tc := range cases {
		t.Run(tc.name, func(t *testing.T) {
			result, err := handler(context.Background(), rule, tc.sql, nil)
			if err != nil {
				t.Fatalf("unexpected error: %v", err)
			}
			if tc.expectNil && result != nil {
				t.Errorf("expected nil result, got %v", result)
			}
			if !tc.expectNil && result == nil {
				t.Error("expected non-nil result")
			}
		})
	}
}

func TestDB2Dialector(t *testing.T) {
	cases := []struct {
		name  string
		check func(t *testing.T, d *DB2Dialector)
	}{
		{
			name: "String returns DB2",
			check: func(t *testing.T, d *DB2Dialector) {
				if got := d.String(); got != "DB2" {
					t.Errorf("expected %q, got %q", "DB2", got)
				}
			},
		},
		{
			name: "DatabaseAdditionalParam contains database_name",
			check: func(t *testing.T, d *DB2Dialector) {
				ps := d.DatabaseAdditionalParam()
				found := false
				for _, p := range ps {
					if p.Key == "database_name" {
						found = true
						break
					}
				}
				if !found {
					t.Error("expected DatabaseAdditionalParam to contain 'database_name'")
				}
			},
		},
		{
			name: "ShowDatabaseSQL contains SYSIBM.SYSDUMMY1",
			check: func(t *testing.T, d *DB2Dialector) {
				sql := d.ShowDatabaseSQL()
				if !strings.Contains(sql, "SYSIBM.SYSDUMMY1") {
					t.Errorf("expected ShowDatabaseSQL to contain 'SYSIBM.SYSDUMMY1', got %q", sql)
				}
			},
		},
	}

	for _, tc := range cases {
		t.Run(tc.name, func(t *testing.T) {
			d := &DB2Dialector{}
			tc.check(t, d)
		})
	}
}
