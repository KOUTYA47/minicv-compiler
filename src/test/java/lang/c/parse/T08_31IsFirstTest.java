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
public class T08_31IsFirstTest {

    public static class ConditionIsFirstTest {
        IsFirstTestHelper<Condition> helper = new IsFirstTestHelper<>(Condition.class);

        @Test
        public void accept() throws FatalErrorException {
            String[] ok = {
                    "true",          // TK_TRUE
                    "false",         // TK_FALSE
                    "(true)",        // conditionBlock
                    "!true",         // NOT 条件
                    "!(i_a<i_b)",    // NOT + 比較
                    "i_a==i_b",      // 式から始まる比較
                    "i_a",           // isFirst(Expression) を通るケース
                    "123"            // number から始まる式
            };
            helper.trueListTest(ok);
        }

        @Test
        public void reject() throws FatalErrorException {
            String[] ng = {
                    "+",        // 単項/二項演算子だけ
                    "||true",   // 先頭が OR
                    "&&true",   // 先頭が AND
                    "|",        // 単独 |
                    ""          // EOF 即
            };
            helper.falseListTest(ng);
        }
    }

    public static class ConditionOrIsFirstTest {
        IsFirstTestHelper<ConditionOr> helper = new IsFirstTestHelper<>(ConditionOr.class);

        @Test
        public void accept() throws FatalErrorException {
            helper.trueTest("||true");
        }

        @Test
        public void reject() throws FatalErrorException {
            String[] ng = { "&&true", "!true", "true" };
            helper.falseListTest(ng);
        }
    }

    public static class ConditionAndIsFirstTest {
        IsFirstTestHelper<ConditionAnd> helper = new IsFirstTestHelper<>(ConditionAnd.class);

        @Test
        public void accept() throws FatalErrorException {
            helper.trueTest("&&true");
        }

        @Test
        public void reject() throws FatalErrorException {
            String[] ng = { "||true", "!true", "true" };
            helper.falseListTest(ng);
        }
    }

    public static class ConditionNotIsFirstTest {
        IsFirstTestHelper<ConditionNot> helper = new IsFirstTestHelper<>(ConditionNot.class);

        @Test
        public void accept() throws FatalErrorException {
            String[] ok = { "!true", "(true)", "true", "i_a==i_b", "123" };
            helper.trueListTest(ok);
        }

        @Test
        public void reject() throws FatalErrorException {
            String[] ng = { "||true", "&&true", "+" };
            helper.falseListTest(ng);
        }
    }

    public static class ConditionBlockIsFirstTest {
        IsFirstTestHelper<ConditionBlock> helper = new IsFirstTestHelper<>(ConditionBlock.class);

        @Test
        public void accept() throws FatalErrorException {
            helper.trueTest("(true)");
        }

        @Test
        public void reject() throws FatalErrorException {
            String[] ng = { "true", "!true", "||true" };
            helper.falseListTest(ng);
        }
    }
}
