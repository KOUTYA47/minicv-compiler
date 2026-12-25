package lang.c.parse;

import org.junit.Test;
import org.junit.experimental.runners.Enclosed;
import org.junit.runner.RunWith;

import lang.FatalErrorException;
import lang.c.testhelpter.IsFirstTestHelper;

/**
 * Condition の isFirst() を論理演算子導入後の仕様で確認。
 * 先頭トークンとして許されるのは TRUE/FALSE, '(', '!', および式の先頭 (IDENT/NUM など)。
 */
@RunWith(Enclosed.class)
public class T10_31IsFirstTest {

    public static class DeclarationIsFirstTest {
        IsFirstTestHelper<Declaration> helper = new IsFirstTestHelper<Declaration>(Declaration.class);

        @Test
        public void accept() throws FatalErrorException {
            String[] ok = {
                    "int", // TK_INT
                    "const", // TK_CONST
                    "void", // TK_VOID
            };
            helper.trueListTest(ok);
        }

        @Test
        public void reject() throws FatalErrorException {
            String[] ng = {
                    "a = 30", // IDENT
                    "10", // 数字
                    ";", // セミコロン
                    ",", // カンマ
                    "(", // (
                    ")",
                    "=",
                    ",",
                    "&", // &
                    "" // EOF 即
            };
            helper.falseListTest(ng);
        }
    }

    public static class IntDeclIsFirstTest {
        IsFirstTestHelper<IntDecl> helper = new IsFirstTestHelper<IntDecl>(IntDecl.class);

        @Test
        public void accept() throws FatalErrorException {
            String[] ok = {
                    "int", // TK_INT
            };
            helper.trueListTest(ok);
        }

        @Test
        public void reject() throws FatalErrorException {
            String[] ng = {
                    "const", // TK_CONST
                    "a = 30", // IDENT
                    "10", // 数字
                    ";", // セミコロン
                    ",", // カンマ
                    "" // EOF 即
            };
            helper.falseListTest(ng);
        }
    }

    public static class ConstDeclIsFirstTest {
        IsFirstTestHelper<ConstDecl> helper = new IsFirstTestHelper<ConstDecl>(ConstDecl.class);

        @Test
        public void accept() throws FatalErrorException {
            String[] ok = {
                    "const", // TK_CONST
            };
            helper.trueListTest(ok);
        }

        @Test
        public void reject() throws FatalErrorException {
            String[] ng = {
                    "int", // TK_INT
                    "a = 30", // IDENT
                    "10", // 数字
                    ";", // セミコロン
                    ",", // カンマ
                    "" // EOF 即
            };
            helper.falseListTest(ng);
        }
    }

    public static class DeclItemIsFirstTest {
        IsFirstTestHelper<DeclItem> helper = new IsFirstTestHelper<DeclItem>(DeclItem.class);

        @Test
        public void accept() throws FatalErrorException {
            String[] ok = {
                    "*a", // TK_MULT
                    "a", // TK_IDENT
            };
            helper.trueListTest(ok);
        }

        @Test
        public void reject() throws FatalErrorException {
            String[] ng = {
                    "int", // TK_INT
                    "const", // TK_CONST
                    "10", // 数字
                    ";", // セミコロン
                    ",", // カンマ
                    "" // EOF 即
            };
            helper.falseListTest(ng);
        }
    }

    public static class ConstItemIsFirstTest {
        IsFirstTestHelper<ConstItem> helper = new IsFirstTestHelper<ConstItem>(ConstItem.class);

        @Test
        public void accept() throws FatalErrorException {
            String[] ok = {
                    "a=10", // IDENT
                    "*a=10", // TK_MULT
            };
            helper.trueListTest(ok);
        }

        @Test
        public void reject() throws FatalErrorException {
            String[] ng = {
                    "int", // TK_INT
                    "const", // TK_CONST
                    "10", // 数字
                    ";", // セミコロン
                    ",", // カンマ
                    "" // EOF 即
            };
            helper.falseListTest(ng);
        }
    }

    public static class ConditionIsFirstTest {
        IsFirstTestHelper<Condition> helper = new IsFirstTestHelper<Condition>(Condition.class);

        @Test
        public void accept() throws FatalErrorException {
            String[] ok = {
                    "true", // TRUE
                    "false", // FALSE
                    "(", // (
                    "!true", // NOT
                    "a", // IDENT
                    "1", // NUM
            };
            helper.trueListTest(ok);
        }

        @Test
        public void reject() throws FatalErrorException {
            String[] ng = {
                    ";", // セミコロン
                    ",", // カンマ
                    // "&", // &
                    "" // EOF 即
            };
            helper.falseListTest(ng);
        }
    }

    public static class ConditionOrIsFirstTest {
        IsFirstTestHelper<ConditionOr> helper = new IsFirstTestHelper<ConditionOr>(ConditionOr.class);

        @Test
        public void accept() throws FatalErrorException {
            String[] ok = {
                    "|| false", // TRUE
            };
            helper.trueListTest(ok);
        }

        @Test
        public void reject() throws FatalErrorException {
            String[] ng = {
                    ";", // セミコロン
                    ",", // カンマ
                    "&", // &
                    "" // EOF 即
            };
            helper.falseListTest(ng);
        }
    }

    public static class ConditionAndIsFirstTest {
        IsFirstTestHelper<ConditionAnd> helper = new IsFirstTestHelper<ConditionAnd>(ConditionAnd.class);

        @Test
        public void accept() throws FatalErrorException {
            String[] ok = {
                    "&& false", // TRUE
            };
            helper.trueListTest(ok);
        }

        @Test
        public void reject() throws FatalErrorException {
            String[] ng = {
                    ";", // セミコロン
                    ",", // カンマ
                    "&", // &
                    "", // EOF 即
                    "true",
                    "false",
                    "!"
            };
            helper.falseListTest(ng);
        }
    }

    public static class ConditionNotIsFirstTest {
        IsFirstTestHelper<ConditionNot> helper = new IsFirstTestHelper<ConditionNot>(ConditionNot.class);

        @Test
        public void accept() throws FatalErrorException {
            String[] ok = {
                    "true", // TRUE
                    "false", // FALSE
                    "(", // (
                    "!true", // NOT
                    "a", // IDENT
                    "1", // NUM
            };
            helper.trueListTest(ok);
        }

        @Test
        public void reject() throws FatalErrorException {
            String[] ng = {
                    ";", // セミコロン
                    ",", // カンマ
                    // "&", // &
                    "" // EOF 即
            };
            helper.falseListTest(ng);
        }
    }

    public static class ConditionPrimaryIsFirstTest {
        IsFirstTestHelper<ConditionPrimary> helper = new IsFirstTestHelper<ConditionPrimary>(ConditionPrimary.class);

        @Test
        public void accept() throws FatalErrorException {
            String[] ok = {
                    "a < 1", // IDENT
                    "1 < 2", // NUM
            };
            helper.trueListTest(ok);
        }

        @Test
        public void reject() throws FatalErrorException {
            String[] ng = {
                    ";", // セミコロン
                    ",", // カンマ
                    // "&", // &
                    "" // EOF 即
            };
            helper.falseListTest(ng);
        }
    }

    public static class ConditionBlockIsFirstTest {
        IsFirstTestHelper<ConditionBlock> helper = new IsFirstTestHelper<ConditionBlock>(ConditionBlock.class);

        @Test
        public void accept() throws FatalErrorException {
            String[] ok = {
                    "(true)", // (
                    "(a < 1)", // (
            };
            helper.trueListTest(ok);
        }

        @Test
        public void reject() throws FatalErrorException {
            String[] ng = {
                    ";", // セミコロン
                    ",", // カンマ
                    "&", // &
                    "" // EOF 即
            };
            helper.falseListTest(ng);
        }
    }
}
