package lang.c.parse;

// import org.junit.Ignore;
import org.junit.Test;
import org.junit.experimental.runners.Enclosed;
import org.junit.runner.RunWith;

import lang.FatalErrorException;
import lang.c.testhelpter.CodeGenTestHelper;

@RunWith(Enclosed.class)
public class T03_51CodeGenTest {

    // Test for "cv03"

    public static class TermTest {
        CodeGenTestHelper<Term> termHelper = new CodeGenTestHelper<Term>(Term.class);

        @Test
        public void term1() throws FatalErrorException {
            String testData = "2 * 3";
            String expected = """
                        ;;; 予測の方に自分が予測コードを書く際に必要となる情報等は記入して良い
                        MOV #2, (SP)+  ;; SP=R6
                        MOV #3, (SP)+   ;; SP=R6
                        JSR MUL
                        SUB #2, SP  ;;スタックから引数分を引く
                        MOV R0, (SP)+
                    """;
            // ↑ """の横位置が先頭と考える．この場合 MOV の前に空白やタブがない判定になるためこのテストは失敗する
            termHelper.checkCodeGen(testData, expected);
        }

        @Test
        public void term2() throws FatalErrorException {
            String testData = "2 / 3";
            String expected = """
                        ;;; 予測の方に自分が予測コードを書く際に必要となる情報等は記入して良い
                        MOV #2, (SP)+  ;; SP=R6
                        MOV #3, (SP)+   ;; SP=R6
                        JSR DIV
                        SUB #2, SP  ;;スタックから引数分を引く
                        MOV R0, (SP)+
                    """;
            // ↑ """の横位置が先頭と考える．この場合 MOV の前に空白やタブがない判定になるためこのテストは失敗する
            termHelper.checkCodeGen(testData, expected);
        }
    }

    public static class PlusFactorTest {
        CodeGenTestHelper<PlusFactor> plusFactorHelper = new CodeGenTestHelper<PlusFactor>(PlusFactor.class);

        @Test
        public void plusFactor() throws FatalErrorException {
            String testData = "+2";
            String expected = """
                        MOV	#2, (SP)+  ;; Number が出力
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            plusFactorHelper.checkCodeGen(testData, expected);
        }
    }

    public static class MinusFactorTest {
        CodeGenTestHelper<MinusFactor> minusFactorHelper = new CodeGenTestHelper<MinusFactor>(MinusFactor.class);

        @Test
        public void minusFactor() throws FatalErrorException {
            String testData = "-2";
            String expected = """
                        MOV	#2, (SP)+  ;; Number が出力
                        MOV -(SP), R0
                        XOR #0xFFFF, R0
                        ADD #1, R0
                        MOV R0, (SP)+
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            minusFactorHelper.checkCodeGen(testData, expected);
        }
    }

    public static class UnsignedFactorTest {
        CodeGenTestHelper<UnsignedFactor> unsignedFactorHelper = new CodeGenTestHelper<UnsignedFactor>(
                UnsignedFactor.class);

        @Test
        public void unsignedFactor() throws FatalErrorException {
            String testData = "(1+2)";
            String expected = """
                        MOV	#1, (SP)+  ;; Number が出力
                        MOV #2, (SP)+
                        MOV -(SP), R0
                        MOV -(SP), R1
                        ADD R1, R0
                        MOV R0, (SP)+
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            unsignedFactorHelper.checkCodeGen(testData, expected);
        }
    }

    public static class ExpressionTest {
        CodeGenTestHelper<Expression> expressionHelper = new CodeGenTestHelper<Expression>(Expression.class);

        @Test
        public void expression1() throws FatalErrorException {
            String testData = "(1+2)*3";
            String expected = """
                        MOV	#1, (SP)+  ;; Number が出力
                        MOV	#2, (SP)+  ;; Number が出力
                        MOV	-(SP), R0  ;; ここから ExpressionAdd
                        MOV	-(SP), R1
                        ADD R1, R0
                        MOV R0, (SP)+
                        MOV #3, (SP)+
                        JSR MUL
                        SUB #2, SP  ;;スタックから引数分を引く
                        MOV R0, (SP)+
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            expressionHelper.checkCodeGen(testData, expected);
        }

        @Test
        public void expression2() throws FatalErrorException {
            String testData = "1+2*3";
            String expected = """
                        MOV	#1, (SP)+  ;; Number が出力
                        MOV	#2, (SP)+  ;; Number が出力
                        MOV	#3, (SP)+  ;; Number が出力
                        JSR MUL
                        SUB #2, SP  ;;スタックから引数分を引く
                        MOV R0, (SP)+
                        MOV -(SP), R0
                        MOV -(SP), R1
                        ADD R1, R0
                        MOV R0, (SP)+
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            expressionHelper.checkCodeGen(testData, expected);
        }

        @Test
        public void expression3() throws FatalErrorException {
            String testData = "1/(2-3)";
            String expected = """
                        MOV	#1, (SP)+  ;; Number が出力
                        MOV	#2, (SP)+  ;; Number が出力
                        MOV	#3, (SP)+  ;; Number が出力
                        MOV	-(SP), R1 ;; ここから ExpressionSub
                        MOV	-(SP), R0
                        SUB	R1, R0
                        MOV	R0, (SP)+  ;; ここまで ExpressionSub
                        JSR DIV
                        SUB #2, SP  ;;スタックから引数分を引く
                        MOV R0, (SP)+
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            expressionHelper.checkCodeGen(testData, expected);
        }

        @Test
        public void expression4() throws FatalErrorException {
            String testData = "1/2-3";
            String expected = """
                        MOV	#1, (SP)+  ;; Number が出力
                        MOV	#2, (SP)+  ;; Number が出力
                        JSR DIV
                        SUB #2, SP  ;;スタックから引数分を引く
                        MOV R0, (SP)+
                        MOV #3, (SP)+
                        MOV -(SP), R1
                        MOV -(SP), R0
                        SUB R1, R0
                        MOV R0, (SP)+
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            expressionHelper.checkCodeGen(testData, expected);
        }

        @Test
        public void expression5() throws FatalErrorException {
            String testData = "(1+2)*3/-(4-5)";
            String expected = """
                        MOV	#1, (SP)+  ;; Number が出力
                        MOV	#2, (SP)+  ;; Number が出力
                        MOV	-(SP), R0  ;; ここから ExpressionAdd
                        MOV	-(SP), R1
                        ADD	R1, R0
                        MOV	R0, (SP)+  ;; ここまで ExpressionAdd
                        MOV	#3, (SP)+  ;; Number が出力
                        JSR MUL
                        SUB #2, SP  ;;スタックから引数分を引く
                        MOV R0, (SP)+
                        MOV #4, (SP)+
                        MOV #5, (SP)+
                        MOV -(SP), R1
                        MOV -(SP), R0
                        SUB R1, R0
                        MOV R0, (SP)+
                        MOV -(SP), R0
                        XOR #0xFFFF, R0
                        ADD #1, R0
                        MOV R0, (SP)+
                        JSR DIV
                        SUB #2, SP  ;;スタックから引数分を引く
                        MOV R0, (SP)+
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            expressionHelper.checkCodeGen(testData, expected);
        }

        @Test
        public void expression6() throws FatalErrorException {
            String testData = "+4--5++2";
            String expected = """
                        MOV	#4, (SP)+  ;; Number が出力
                        MOV	#5, (SP)+  ;; Number が出力
                        MOV -(SP),R0   ;; ここから MinusFactor
                        XOR #0xFFFF, R0
                        ADD #1, R0
                        MOV R0, (SP)+
                        MOV -(SP), R1
                        MOV -(SP), R0
                        SUB R1, R0
                        MOV R0, (SP)+
                        MOV #2, (SP)+
                        MOV -(SP), R0
                        MOV -(SP), R1
                        ADD R1, R0
                        MOV R0, (SP)+
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            expressionHelper.checkCodeGen(testData, expected);
        }
    }
}
