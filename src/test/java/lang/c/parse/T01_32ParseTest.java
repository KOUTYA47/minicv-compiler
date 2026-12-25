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
public class T01_32ParseTest {
    public static class NumberTest {
        ParseTestHelper<Number> numberHelper = new ParseTestHelper<Number>(Number.class);

        // Number 正当例
        @Test
        public void accept() throws FatalErrorException {
            String[] testDataArr = {
                    "255", "377"
            };
            numberHelper.parseAcceptListTest(testDataArr);
        }

        // Number 不当例
        @Test
        public void reject() throws FatalErrorException {
            // parse() は最初のTokenのエラーチェックをしていない(isFirst()がtrueの時しか実行しない)ため
            // 本来は以下のデータはテストできない．
            // 下記は，ParseTestHelper 側で，parse() のテストをする前にまず isFirst() が true か確認しており
            // false だった場合に出している FatalError をキャッチしてテストしている．
            TestDataAndErrMessage[] testDataArr = {
                    new TestDataAndErrMessage("+", "isFirst() が false です"),
                    new TestDataAndErrMessage("=", "isFirst() が false です"),
                    new TestDataAndErrMessage("@", "isFirst() が false です"),
            };
            numberHelper.parseRejectListTest(testDataArr);
        }
    }

    public static class FactorTest {
        ParseTestHelper<Factor> factorHelper = new ParseTestHelper<Factor>(Factor.class);

        // Factor 正当例
        @Test
        public void accept() throws FatalErrorException {
            String[] testDataArr = {
                    "255", "377"
            };
            factorHelper.parseAcceptListTest(testDataArr);
        }

        // Factor 不当例
        @Test
        public void reject() throws FatalErrorException {
            // parse() は最初のTokenのエラーチェックをしていない(isFirst()がtrueの時しか実行しない)ため
            // 本来は以下のデータはテストできない．
            // 下記は，ParseTestHelper 側で，parse() のテストをする前にまず isFirst() が true か確認しており
            // false だった場合に出している FatalError をキャッチしてテストしている．
            TestDataAndErrMessage[] testDataArr = {
                    // new TestDataAndErrMessage("+", "isFirst() が false です"),
                    new TestDataAndErrMessage("=", "isFirst() が false です"),
                    new TestDataAndErrMessage("@", "isFirst() が false です"),
            };
            factorHelper.parseRejectListTest(testDataArr);
        }
    }

    public static class TermTest {
        ParseTestHelper<Term> termHelper = new ParseTestHelper<Term>(Term.class);

        // Factor 正当例
        @Test
        public void accept() throws FatalErrorException {
            String[] testDataArr = {
                    "255", "377"
            };
            termHelper.parseAcceptListTest(testDataArr);
        }

        // Factor 不当例
        @Test
        public void reject() throws FatalErrorException {
            // parse() は最初のTokenのエラーチェックをしていない(isFirst()がtrueの時しか実行しない)ため
            // 本来は以下のデータはテストできない．
            // 下記は，ParseTestHelper 側で，parse() のテストをする前にまず isFirst() が true か確認しており
            // false だった場合に出している FatalError をキャッチしてテストしている．
            TestDataAndErrMessage[] testDataArr = {
                    // new TestDataAndErrMessage("+", "isFirst() が false です"),
                    new TestDataAndErrMessage("=", "isFirst() が false です"),
                    new TestDataAndErrMessage("@", "isFirst() が false です"),
            };
            termHelper.parseRejectListTest(testDataArr);
        }
    }

    public static class ExpressionSubTest {
        ParseTestHelper2<Term, ExpressionSub> expressionSubHelper = new ParseTestHelper2<Term, ExpressionSub>(
                Term.class, ExpressionSub.class);

        // ParseTestHelper<ExpressionAdd> expressionAddHelper = new
        // ParseTestHelper<ExpressionAdd>(ExpressionAdd.class);
        // //二項演算子のテストはこの宣言ではテストできない
        @Test
        public void accept() throws FatalErrorException {
            String[] testDataArr = {
                    "1-3", // 全部解釈されて accept
                    "1-3-434-3", // 全部解釈されて accept
            };
            expressionSubHelper.parseAcceptListTest(testDataArr);
        }

        @Ignore
        @Test
        public void reject() throws FatalErrorException {
            TestDataAndErrMessage[] arr = {
                    // new TestDataAndErrMessage("1", "これは正当例なのでこのデータのテストは失敗します"),
                    // new TestDataAndErrMessage("1+2-3", "TK_EOF"),
                    new TestDataAndErrMessage("1-#", "'-' の後ろには Term が必要です"),
            };
            expressionSubHelper.parseRejectListTest(arr);
        }

        @Test
        public void reject1() throws FatalErrorException {
            TestDataAndErrMessage[] arr = {
                    // new TestDataAndErrMessage("1", "これは正当例なのでこのデータのテストは失敗します"),
                    // new TestDataAndErrMessage("1+2-3", "TK_EOF"),
                    new TestDataAndErrMessage("1-#", "'-' の後ろには Term が必要です"),
            };
            expressionSubHelper.throwsRejectListTest(arr);
            ;
        }
    }

    public static class ExpressionTest {
        ParseTestHelper<Expression> expressionHelper = new ParseTestHelper<Expression>(Expression.class);

        // Expression 正当例
        // parse() は後ろに余計なTokenがあっても acceptされる（余計な Token の前までのToken が使われる) 点に注意
        @Test
        public void accept() throws FatalErrorException {
            String[] testDataArr = {
                    "2", // 全部解釈されて accept
                    "1+3-3+4-5", // 全部解釈されて accept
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
        @Ignore
        @Test
        public void reject() throws FatalErrorException {
            TestDataAndErrMessage[] arr = {
                    // new TestDataAndErrMessage("1", "これは正当例なのでこのデータのテストは失敗します"),
                    // new TestDataAndErrMessage("1+2-3", "TK_EOF"),
                    new TestDataAndErrMessage("1+2--3", "'-' の後ろには Term が必要です"),
            };
            expressionHelper.parseRejectListTest(arr);
        }
    }

    public static class ProgramTest {
        ParseTestHelper<Program> programHelper = new ParseTestHelper<Program>(Program.class);

        // Program 正当例
        @Ignore
        @Test
        public void accept() throws FatalErrorException {
            String[] testDataArr = {
                    "2", // 全部解釈されて accept
                    "1+3+434+3", // 全部解釈されて accept

            };
            programHelper.parseAcceptListTest(testDataArr);
        }

        // Program 不当例
        // parse() の Reject は，BNF 定義における「2つ目以降，必ず必要な項目」がない場合をチェックすること
        // CV00 では， program ::= expression EOF の EOFのチェックと，expressionAdd ::= PLUS terms
        // の term のチェックし
        // しかできない．
        // expression ::= term { expressionAdd | expressionSub } だから，expressionAdd や
        // expressionSub
        // がないことのテストをしたくなるかもしれないが
        // { } は繰り返し回数0を許すため，exppressionAdd が0個でも acceptされるため意味がない
        @Ignore
        @Test
        public void reject() throws FatalErrorException {
            TestDataAndErrMessage[] arr = {
                    // new TestDataAndErrMessage("1", "これは正当例なのでこのデータのテストは失敗します"),
                    new TestDataAndErrMessage("1+", "'+' の後ろには Term が必要です"),
                    // new TestDataAndErrMessage("1+2+3+4+5-", "プログラムの最後にゴミがあります"),
                    new TestDataAndErrMessage("2030###", "プログラムの最後にゴミがあります"),
            };
            programHelper.parseRejectListTest(arr);
        }
    }
}
