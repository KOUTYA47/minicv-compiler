package lang.c.parse;

import org.junit.Ignore;
import org.junit.Test;
import org.junit.experimental.runners.Enclosed;
import org.junit.runner.RunWith;

import lang.FatalErrorException;
import lang.c.testhelpter.ParseTestHelper;
import lang.c.testhelpter.TestDataAndErrMessage;

@RunWith(Enclosed.class)
public class T04_32ParseTest {

    public static class ArrayTest {
        ParseTestHelper<Array> arrayeHelper = new ParseTestHelper<Array>(Array.class);

        @Test
        public void trueTest() throws FatalErrorException {
            String[] testDataArr = {
                    "[100]",
                    "[ia_f]",
                    "[*ipa_g]",
                    "[ia_f[i_c]]"
            };
            arrayeHelper.parseAcceptListTest(testDataArr);
        }

        // @Ignore
        @Test
        public void falseTest() throws FatalErrorException {
            TestDataAndErrMessage[] arr = {
                    // new TestDataAndErrMessage("[100", "']' が最後まで見つかりませんでした"),
                    new TestDataAndErrMessage("[]", "'[' の後ろには Expression が必要です"),
            };
            arrayeHelper.parseRejectListTest(arr);
        }

        @Test
        public void falseTest1() throws FatalErrorException {
            TestDataAndErrMessage[] arr = {
                    new TestDataAndErrMessage("[100", "']' が最後まで見つかりませんでした"),
                    // new TestDataAndErrMessage("[]", "'[' の後ろには Expression が必要です"),
            };
            arrayeHelper.throwsRejectListTest(arr);
        }
    }

    public static class VariableTest {
        ParseTestHelper<Variable> variableHelper = new ParseTestHelper<Variable>(Variable.class);

        @Test
        public void trueTest() throws FatalErrorException {
            String[] testDataArr = {
                    "i_c",
                    "ia_f[100]",
                    "ip_d",
                    // "ipa_g[ip_b]"
                    "ipa_g[ip_d]"
            };
            variableHelper.parseAcceptListTest(testDataArr);
        }

        // @Ignore
        @Test
        public void falseTest() throws FatalErrorException {
            TestDataAndErrMessage[] arr = {
                    // new TestDataAndErrMessage("ia_b[100", "']' が最後まで見つかりませんでした"),
                    // new TestDataAndErrMessage("ipa_c[]", "'[' の後ろには Expression が必要です"),
                    new TestDataAndErrMessage("ipa_g[]", "'[' の後ろには Expression が必要です"),
            };
            variableHelper.parseRejectListTest(arr);
        }

        @Test
        public void falseTest1() throws FatalErrorException {
            TestDataAndErrMessage[] arr = {
                    // new TestDataAndErrMessage("ia_b[100", "']' が最後まで見つかりませんでした"),
                    new TestDataAndErrMessage("ia_f[100", "']' が最後まで見つかりませんでした"),
                    // new TestDataAndErrMessage("ipa_c[]", "'[' の後ろには Expression が必要です"),
            };
            variableHelper.throwsRejectListTest(arr);
        }
    }

    public static class PrimaryTest {
        ParseTestHelper<Primary> primaryHelper = new ParseTestHelper<Primary>(Primary.class);

        @Test
        public void trueTest() throws FatalErrorException {
            String[] testDataArr = {
                    // "ip_a",
                    "ip_e",
                    "ia_f[100]",
                    "*ip_d",
                    "*ipa_g[ip_d]"
            };
            primaryHelper.parseAcceptListTest(testDataArr);
        }

        @Test
        public void falseTest() throws FatalErrorException {
            TestDataAndErrMessage[] arr = {
                    new TestDataAndErrMessage("*12", "'*' の後ろには Variable が必要です"),
                    new TestDataAndErrMessage("ipa_g[]", "'[' の後ろには Expression が必要です"),
            };
            primaryHelper.parseRejectListTest(arr);
        }
    }

    public static class FactorAMPTest {
        ParseTestHelper<FactorAMP> factorAmpHelper = new ParseTestHelper<FactorAMP>(FactorAMP.class);

        @Test
        public void falseTest() throws FatalErrorException {
            TestDataAndErrMessage[] arr = {
                    new TestDataAndErrMessage("&*ip_a", "'&' の後ろに '*' が来てはいけません"),
            };
            factorAmpHelper.parseRejectListTest(arr);
        }
    }

    public static class ExpressionTest {
        ParseTestHelper<Expression> expressionHelper = new ParseTestHelper<Expression>(Expression.class);

        // Expression 正当例
        // parse() は後ろに余計なTokenがあっても acceptされる（余計な Token の前までのToken が使われる) 点に注意
        @Test
        public void trueTest() throws FatalErrorException {
            String[] testDataArr = {
                    // "i+a", // parseは通る
                    "i_a+i_b",
                    // "*ip_a-*ipa[i_c]", // 全部解釈されて accept
                    "*ip_e-*ipa_g[i_c]", // 全部解釈されて accept
                    // "i[b]", // 全部解釈されて accept
                    "ia_f[i_b]", // 全部解釈されて accept
                    // "12[4]",
                    // "*aaa**bbb"
            };
            expressionHelper.parseAcceptListTest(testDataArr);
        }

        // Expression 不当例
        // parse() の Reject は，BNF 定義における「2つ目以降，必ず必要な項目」がない場合をチェックすること
        // CV00 では， program ::= expression EOF の EOFのチェックと，expressionAdd ::= PLUS terms
        // の term のチェックし
        // しかできない．
        // expression ::= term { expressionAdd } だから，expressionAdd
        // がないことのテストをしたくなるかもしれないが
        // { } は繰り返し回数0を許すため，exppressionAdd が0個でも acceptされるため意味がない

        @Test
        public void falsetest() throws FatalErrorException {
            TestDataAndErrMessage[] arr = {
                    new TestDataAndErrMessage("i_a[", "'[' の後ろには Expression が必要です"),
                    // new TestDataAndErrMessage("bbb[200", "']' が最後まで見つかりませんでした"),
                    // new TestDataAndErrMessage("*aaa****bbb", "'*' の後ろには Variable が必要です"),
                    // new TestDataAndErrMessage("(aaa-bbb", "Expression の後には ')' が必要です"),
            };
            expressionHelper.parseRejectListTest(arr);
        }

        @Test
        public void falsetest1() throws FatalErrorException {
            TestDataAndErrMessage[] arr = {
                    // new TestDataAndErrMessage("i_a[", "'[' の後ろには Expression が必要です"),
                    // new TestDataAndErrMessage("bbb[200", "']' が最後まで見つかりませんでした"),
                    // new TestDataAndErrMessage("*aaa****bbb", "'*' の後ろには Variable が必要です"),
                    // new TestDataAndErrMessage("(aaa-bbb", "Expression の後には ')' が必要です"),
                    new TestDataAndErrMessage("ia_f[200", "']' が最後まで見つかりませんでした"),
                    new TestDataAndErrMessage("*i_a****i_b", "'*' の後ろには Variable が必要です"),
                    new TestDataAndErrMessage("(i_c-i_b", "Expression の後には ')' が必要です"),
            };
            expressionHelper.throwsRejectListTest(arr);
        }
    }
}