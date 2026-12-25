package lang.c.parse;

import org.junit.Ignore;
import org.junit.Test;
import org.junit.experimental.runners.Enclosed;
import org.junit.runner.RunWith;

import lang.FatalErrorException;
import lang.c.testhelpter.ParseTestHelper;
import lang.c.testhelpter.ParseTestHelper2;
import lang.c.testhelpter.TestDataAndErrMessage;

@RunWith(Enclosed.class)
public class T07_32ParseTest {

    public static class StatementBlockTest {
        ParseTestHelper<StatementBlock> statementBlockHelper = new ParseTestHelper<StatementBlock>(
                StatementBlock.class);

        @Test
        public void accept() throws FatalErrorException {
            String[] testDataArr = {
                    "{ i_c = 1; i_b = 3; }", // 全部解釈されて accept
                    "{ input i_a; while (true) i_a = 1; }"
            };
            statementBlockHelper.parseAcceptListTest(testDataArr);
        }

        // @Ignore
        @Test
        public void reject() throws FatalErrorException {
            TestDataAndErrMessage[] arr = {
                    new TestDataAndErrMessage("{ i_a = 1; ip_b = &i_a;", "Statement の後ろは '}' が必要です"),
                    new TestDataAndErrMessage("{", "Statement の後ろは '}' が必要です")
            };
            statementBlockHelper.parseRejectListTest(arr);
        }

    }

    public static class ConditionBlockTest {
        ParseTestHelper<ConditionBlock> ConditionBlockHelper = new ParseTestHelper<ConditionBlock>(
                ConditionBlock.class);

        @Test
        public void trueTest() throws FatalErrorException {
            String[] testDataArr = {
                    "(true)",
                    "(i_a==1)",
                    "(false)",
                    "((true))"
            };
            ConditionBlockHelper.parseAcceptListTest(testDataArr);
        }

        @Ignore
        @Test
        public void falseTest() throws FatalErrorException {
            TestDataAndErrMessage[] arr = {
                    new TestDataAndErrMessage("(", "'(' のあとには Condition が必要です"),
                    new TestDataAndErrMessage("( true", "Condition の後ろは ')' が必要です"),
            };
            ConditionBlockHelper.parseRejectListTest(arr);
        }

        @Test
        public void falseTest1() throws FatalErrorException {
            TestDataAndErrMessage[] arr = {
                    new TestDataAndErrMessage("(", "'(' のあとには Condition が必要です"),
                    new TestDataAndErrMessage("( true", "Condition の後ろは ')' が必要です"),
            };
            ConditionBlockHelper.throwsRejectListTest(arr);
        }
    }

    public static class ConditionTest {
        ParseTestHelper<Condition> ConditionHelper = new ParseTestHelper<Condition>(
                Condition.class);

        @Test
        public void trueTest() throws FatalErrorException {
            String[] testDataArr = {
                    // "(true)",
                    // "(i_a==1)",
                    // "(false)",
                    "((true))"
            };
            ConditionHelper.parseAcceptListTest(testDataArr);
        }

        @Ignore
        @Test
        public void falseTest() throws FatalErrorException {
            TestDataAndErrMessage[] arr = {
                    new TestDataAndErrMessage("(", "'(' のあとには Condition が必要です"),
                    new TestDataAndErrMessage("( true", "Condition の後ろは ')' が必要です"),
            };
            ConditionHelper.parseRejectListTest(arr);
        }

        @Test
        public void falseTest1() throws FatalErrorException {
            TestDataAndErrMessage[] arr = {
                    new TestDataAndErrMessage("(", "'(' のあとには Condition が必要です"),
                    new TestDataAndErrMessage("( true", "Condition の後ろは ')' が必要です"),
            };
            ConditionHelper.throwsRejectListTest(arr);
        }
    }

    public static class StatementIfTest {
        ParseTestHelper<StatementIf> statementIfHelper = new ParseTestHelper<StatementIf>(StatementIf.class);

        @Test
        public void trueTest() throws FatalErrorException {
            String[] testDataArr = {
                    "if (true) { i_a=1; i_b=2; }",
                    "if (true) { i_a=1; i_b=2; } else { i_a=2; i_b=3;}",
                    "if (true) { i_a=1; i_b=2; } else if ( true ) { i_a=2; } else { i_a=3; }",
                    "if (true) { if (true) { if (true) { i_a=1; i_b=2; }}}",
                    "if (true) i_a=1;",
                    "if (true) i_a=1; else i_a=2;",
                    "if (true) if (true) if (true) i_a=3;",
            };
            statementIfHelper.parseAcceptListTest(testDataArr);
        }

        @Ignore
        @Test
        public void falseTest() throws FatalErrorException {
            TestDataAndErrMessage[] arr = {
                    new TestDataAndErrMessage("if i_a==1", "'if' の後ろは ConditionBlock が必要です"),
                    new TestDataAndErrMessage("if (true)", "ConditionBlock の後ろは Statement が必要です"),
                    new TestDataAndErrMessage("if (true) i_a=1; else", "'else' の後ろは Statement が必要です"),
            };
            statementIfHelper.parseRejectListTest(arr);
        }

        @Test
        public void falseTest1() throws FatalErrorException {
            TestDataAndErrMessage[] arr = {
                    new TestDataAndErrMessage("if i_a==1", "'if' の後ろは ConditionBlock が必要です"),
                    new TestDataAndErrMessage("if (true)", "ConditionBlock の後ろは Statement が必要です"),
                    new TestDataAndErrMessage("if (true) i_a=1; else", "'else' の後ろは Statement が必要です"),
            };
            statementIfHelper.throwsRejectListTest(arr);
        }
    }

    public static class StatementWhileTest {
        ParseTestHelper<StatementWhile> statementWhileHelper = new ParseTestHelper<StatementWhile>(
                StatementWhile.class);

        @Test
        public void trueTest() throws FatalErrorException {
            String[] testDataArr = {
                    "while (true) { i_a=1; }",
                    "while (true) { while (true) { i_a=1; i_b=2;} }",
                    // 以下は単独ステートメントも許す場合 (StatementBlock を使っている場合上手くやれば以下は自動的にできる)
                    "while (true) i_a=1;",
                    "while (true) while (true) while (true) i_a=1;",
            };
            statementWhileHelper.parseAcceptListTest(testDataArr);
        }

        @Ignore
        @Test
        public void falseTest() throws FatalErrorException {
            TestDataAndErrMessage[] arr = {
                    new TestDataAndErrMessage("while true) i_a=1;", "'while' の後ろは ConditionBlock が必要です"),
                    new TestDataAndErrMessage("while (true)", "ConditionBlock の後ろは Statement が必要です"),
                    new TestDataAndErrMessage("while (true { i_a=1; }", "Condition の後ろは ')' が必要です")
            };
            statementWhileHelper.parseRejectListTest(arr);
        }

        @Test
        public void falseTest1() throws FatalErrorException {
            TestDataAndErrMessage[] arr = {
                    new TestDataAndErrMessage("while true) i_a=1;", "'while' の後ろは ConditionBlock が必要です"),
                    new TestDataAndErrMessage("while (true)", "ConditionBlock の後ろは Statement が必要です"),
                    new TestDataAndErrMessage("while (true { i_a=1; }", "Condition の後ろは ')' が必要です")
            };
            statementWhileHelper.throwsRejectListTest(arr);
        }
    }
}