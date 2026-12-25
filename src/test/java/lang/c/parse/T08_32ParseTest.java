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
public class T08_32ParseTest {

    public static class ConditionPrimaryTest {
        ParseTestHelper<ConditionPrimary> helper = new ParseTestHelper<>(ConditionPrimary.class);

        @Test
        public void accept() throws FatalErrorException {
            String[] ok = {
                    "i_a==i_b",
                    "i_a+i_b <= i_c-1",
                    "i_a*i_b!=c_h",
                    "(i_a+i_b) >= (i_c-i_a)" // 両辺とも括弧付き式
            };
            helper.parseAcceptListTest(ok);
        }

        @Test
        public void reject() throws FatalErrorException {
            TestDataAndErrMessage[] ng = {
                    new TestDataAndErrMessage("i_a", "比較演算子が必要です"),
                    new TestDataAndErrMessage("i_a ==", "'==' の後ろは Expression が必要です")
            };
            helper.parseRejectListTest(ng);
        }
    }

    public static class ConditionFactorTest {
        ParseTestHelper<ConditionFactor> helper = new ParseTestHelper<>(ConditionFactor.class);

        @Test
        public void accept() throws FatalErrorException {
            String[] ok = {
                    "(true)",
                    "(false)",
                    "(i_a < i_b)",
                    "((i_a>i_b)||(i_c==i_a))", // 入れ子の conditionBlock
                    "true",
                    "i_a > i_b"
            };
            helper.parseAcceptListTest(ok);
        }

        @Ignore
        @Test
        public void reject() throws FatalErrorException {
            TestDataAndErrMessage[] ng = {
                    new TestDataAndErrMessage("(true", "Condition の後ろは ')' が必要です"),
                    new TestDataAndErrMessage("()", "'(' のあとには Condition が必要です")
            };
            helper.parseRejectListTest(ng);
        }

        @Test
        public void reject1() throws FatalErrorException {
            TestDataAndErrMessage[] ng = {
                    new TestDataAndErrMessage("(true", "Condition の後ろは ')' が必要です"),
                    new TestDataAndErrMessage("()", "'(' のあとには Condition が必要です")
            };
            helper.throwsRejectListTest(ng);
        }
    }

    public static class ConditionNotTest {
        ParseTestHelper<ConditionNot> helper = new ParseTestHelper<>(ConditionNot.class);

        @Test
        public void accept() throws FatalErrorException {
            String[] ok = {
                    "!true",
                    "!!false",
                    "!(i_a<i_b)",
                    "!(true||false)",
                    "true"
            };
            helper.parseAcceptListTest(ok);
        }

        @Test
        public void reject() throws FatalErrorException {
            TestDataAndErrMessage[] ng = {
                    new TestDataAndErrMessage("!+", "'!' の後ろには ConditionNot か ConditionFactor が必要です"),
                    new TestDataAndErrMessage("!", "'!' の後ろには ConditionNot か ConditionFactor が必要です")
            };
            helper.parseRejectListTest(ng);
        }
    }

    public static class ConditionAndTest {
        ParseTestHelper2<ConditionNot, ConditionAnd> helper = new ParseTestHelper2<ConditionNot, ConditionAnd>(
                ConditionNot.class, ConditionAnd.class);

        @Test
        public void accept() throws FatalErrorException {
            String[] ok = {
                    "true&&false",
                    "!true&&false",
                    "(i_a<i_b)&&!(i_c==i_a)",
                    "true&&false&&true"
            };
            helper.parseAcceptListTest(ok);
        }

        @Test
        public void reject() throws FatalErrorException {
            TestDataAndErrMessage[] ng = {
                    new TestDataAndErrMessage("true&&||false", "'&&' の後ろには ConditionNot が必要です")
            };
            helper.parseRejectListTest(ng);
        }
    }

    public static class ConditionOrTest {
        ParseTestHelper2<ConditionTerm, ConditionOr> helper = new ParseTestHelper2<>(ConditionTerm.class,
                ConditionOr.class);

        @Test
        public void accept() throws FatalErrorException {
            String[] ok = {
                    "true||false",
                    "true||false&&true", // 優先度: && が内側
                    "(i_a<i_b)||!(i_c==i_a)",
                    "true || false || true"
            };
            helper.parseAcceptListTest(ok);
        }

        @Test
        public void reject() throws FatalErrorException {
            TestDataAndErrMessage[] ng = {
                    new TestDataAndErrMessage("true||&&false", "'||' の後ろには ConditionTerm が必要です")
            };
            helper.parseRejectListTest(ng);
        }
    }

    public static class ConditionTopTest {
        ParseTestHelper<Condition> helper = new ParseTestHelper<>(Condition.class);

        @Test
        public void accept() throws FatalErrorException {
            String[] ok = {
                    "true||false&&true",
                    "!(true||false)&&i_a==i_b",
                    "((i_a<i_b)||(i_c==i_a))&&true"
            };
            helper.parseAcceptListTest(ok);
        }

        @Test
        public void reject() throws FatalErrorException {
            TestDataAndErrMessage[] ng = {
                    new TestDataAndErrMessage("true||", "'||' の後ろには ConditionTerm が必要です")
            };
            helper.parseRejectListTest(ng);
        }
    }
}
