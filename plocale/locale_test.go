package plocale

import (
	"testing"

	"github.com/nicksnyder/go-i18n/v2/i18n"
	"golang.org/x/text/language"
)

func TestBundle(t *testing.T) {
	if Bundle == nil {
		t.Fatal("Bundle should not be nil")
	}

	cases := []struct {
		name     string
		lang     language.Tag
		msg      *i18n.Message
		expected string
	}{
		// DQL1
		{
			name:     "Chinese rule description DQL1",
			lang:     language.Chinese,
			msg:      DB2DQL1Desc,
			expected: "禁止不带WHERE条件的查询",
		},
		{
			name:     "English rule description DQL1",
			lang:     language.English,
			msg:      DB2DQL1Desc,
			expected: "Prohibit queries without WHERE clause",
		},
		{
			name:     "Chinese audit message DQL1",
			lang:     language.Chinese,
			msg:      DB2DQL1Message,
			expected: "禁止不带WHERE条件的查询",
		},
		{
			name:     "English audit message DQL1",
			lang:     language.English,
			msg:      DB2DQL1Message,
			expected: "Prohibit queries without WHERE clause",
		},
		// DML1
		{
			name:     "Chinese rule description DML1",
			lang:     language.Chinese,
			msg:      DB2DML1Desc,
			expected: "禁止使用SELECT *",
		},
		{
			name:     "English rule description DML1",
			lang:     language.English,
			msg:      DB2DML1Desc,
			expected: "Prohibit SELECT *",
		},
		// DML2
		{
			name:     "Chinese rule description DML2",
			lang:     language.Chinese,
			msg:      DB2DML2Desc,
			expected: "INSERT语句必须指定列名",
		},
		{
			name:     "English rule description DML2",
			lang:     language.English,
			msg:      DB2DML2Desc,
			expected: "INSERT statements must specify column names",
		},
		// DDL1
		{
			name:     "Chinese rule description DDL1",
			lang:     language.Chinese,
			msg:      DB2DDL1Desc,
			expected: "禁止使用DROP TABLE语句",
		},
		{
			name:     "English rule description DDL1",
			lang:     language.English,
			msg:      DB2DDL1Desc,
			expected: "Prohibit DROP TABLE statements",
		},
		// DDL2
		{
			name:     "Chinese rule description DDL2",
			lang:     language.Chinese,
			msg:      DB2DDL2Desc,
			expected: "禁止使用TRUNCATE TABLE语句",
		},
		{
			name:     "English rule description DDL2",
			lang:     language.English,
			msg:      DB2DDL2Desc,
			expected: "Prohibit TRUNCATE TABLE statements",
		},
		// DML3
		{
			name:     "Chinese rule description DML3",
			lang:     language.Chinese,
			msg:      DB2DML3Desc,
			expected: "禁止不带WHERE条件的DELETE语句",
		},
		{
			name:     "English rule description DML3",
			lang:     language.English,
			msg:      DB2DML3Desc,
			expected: "Prohibit DELETE without WHERE clause",
		},
		// DML4
		{
			name:     "Chinese rule description DML4",
			lang:     language.Chinese,
			msg:      DB2DML4Desc,
			expected: "禁止不带WHERE条件的UPDATE语句",
		},
		{
			name:     "English rule description DML4",
			lang:     language.English,
			msg:      DB2DML4Desc,
			expected: "Prohibit UPDATE without WHERE clause",
		},
		// Categories
		{
			name:     "Chinese SQL convention category",
			lang:     language.Chinese,
			msg:      DB2RuleCategorySQLConvention,
			expected: "SQL规范",
		},
		{
			name:     "English SQL convention category",
			lang:     language.English,
			msg:      DB2RuleCategorySQLConvention,
			expected: "SQL convention",
		},
		{
			name:     "Chinese DML convention category",
			lang:     language.Chinese,
			msg:      DB2RuleCategoryDMLConvention,
			expected: "DML规范",
		},
		{
			name:     "English DML convention category",
			lang:     language.English,
			msg:      DB2RuleCategoryDMLConvention,
			expected: "DML convention",
		},
		{
			name:     "Chinese DDL convention category",
			lang:     language.Chinese,
			msg:      DB2RuleCategoryDDLConvention,
			expected: "DDL规范",
		},
		{
			name:     "English DDL convention category",
			lang:     language.English,
			msg:      DB2RuleCategoryDDLConvention,
			expected: "DDL convention",
		},
	}

	for _, tc := range cases {
		t.Run(tc.name, func(t *testing.T) {
			got := Bundle.LocalizeMsgByLang(tc.lang, tc.msg)
			if got != tc.expected {
				t.Errorf("expected %q, got %q", tc.expected, got)
			}
		})
	}
}
