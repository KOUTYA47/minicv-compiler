package lang.c.parse;

import org.junit.Ignore;
import org.junit.Test;
import org.junit.experimental.runners.Enclosed;
import org.junit.runner.RunWith;

import lang.FatalErrorException;
import lang.c.testhelpter.CodeGenTestHelper;

@RunWith(Enclosed.class)
public class T02_51CodeGenTest {

    // Test for "cv00"
    public static class NumberTest {
        CodeGenTestHelper<Number> numberHelper = new CodeGenTestHelper<Number>(Number.class);

        @Test
        public void number0() throws FatalErrorException {
            String testData = "1";
            String expected = """
                        ;;; 予測の方に自分が予測コードを書く際に必要となる情報等は記入して良い
                        MOV #1, (SP)+   ;; Number で出力
                    """;
            // ↑ """の横位置が先頭と考える．コード・擬似コードは先頭に空白やタブが必要なことを思い出そう
            /*
             * 以下はMOV命令の先頭に空白タブがないと判定される！
             * String expected = """
             * ;;; 予測の方に自分が予測コードを書く際に必要となる情報等は記入して良い
             * MOV #1, (SP)+ ;; Number で出力
             * """;
             */
            numberHelper.checkCodeGen(testData, expected);
        }
    }

    public static class FactorTest {
        CodeGenTestHelper<Factor> factorHelper = new CodeGenTestHelper<Factor>(Factor.class);

        @Test
        public void factor0() throws FatalErrorException {
            String testData = "1";
            String expected = """
                        ;;; 予測の方に自分が予測コードを書く際に必要となる情報等は記入して良い
                        MOV #1, (SP)+   ;; Number で出力
                    """;
            // ↑ """の横位置が先頭と考える．コード・擬似コードは先頭に空白やタブが必要なことを思い出そう
            factorHelper.checkCodeGen(testData, expected);
        }

        @Test
        public void factor1() throws FatalErrorException {
            String testData = "&2";
            String expected = """
                        ;;; 予測の方に自分が予測コードを書く際に必要となる情報等は記入して良い
                        MOV #2, (SP)+   ;; Number で出力
                    """;
            // ↑ """の横位置が先頭と考える．コード・擬似コードは先頭に空白やタブが必要なことを思い出そう
            factorHelper.checkCodeGen(testData, expected);
        }
    }

    public static class TermTest {
        CodeGenTestHelper<Term> termHelper = new CodeGenTestHelper<Term>(Term.class);

        @Test
        public void term0() throws FatalErrorException {
            String testData = "1";
            String expected = """
                        ;;; 予測の方に自分が予測コードを書く際に必要となる情報等は記入して良い
                        MOV #1, (SP)+ ;; SP=R6
                    """;
            // ↑ """の横位置が先頭と考える．コード・擬似コードは先頭に空白やタブが必要なことを思い出そう
            termHelper.checkCodeGen(testData, expected);
        }

        // これは失敗するはず・Ignoreアノテーションをコメントにして，エラーを確認したら Ignoreアノテーションを有効に戻しておいてください
        @Ignore
        @Test
        public void term1() throws FatalErrorException {
            String testData = "1";
            String expected = """
                        ;;; 予測の方に自分が予測コードを書く際に必要となる情報等は記入して良い
                    MOV #1, (SP)+  ;; SP=R6
                    """;
            // ↑ """の横位置が先頭と考える．この場合 MOV の前に空白やタブがない判定になるためこのテストは失敗する
            termHelper.checkCodeGen(testData, expected);
        }
    }

    public static class ExpressionTest {
        CodeGenTestHelper<Expression> expressionHelper = new CodeGenTestHelper<Expression>(Expression.class);

        @Test
        public void expression0() throws FatalErrorException {
            String testData = "7 - 2";
            String expected = """
                        MOV	#7, (SP)+  ;; Number が出力
                        MOV	#2, (SP)+  ;; Number が出力
                        MOV	-(SP), R1  ;; ここから ExpressionAdd
                        MOV	-(SP), R0
                        SUB R1, R0
                        MOV	R0, (SP)+  ;; ここまで ExpressionAdd
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            expressionHelper.checkCodeGen(testData, expected);
        }

        @Test
        public void expression1() throws FatalErrorException {
            String testData = "13 - 7 - 3";
            String expected = """
                        MOV	#13, (SP)+  ;; Number が出力
                        MOV	#7, (SP)+  ;; Number が出力
                        MOV	-(SP), R1  ;; ここから ExpressionAdd
                        MOV	-(SP), R0
                        SUB R1, R0
                        MOV	R0, (SP)+  ;; ここまで 13-7
                        MOV #3, (SP)+   ;; Number が出力
                        MOV -(SP), R1
                        MOV -(SP), R0
                        SUB R1, R0
                        MOV R0, (SP)+
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            expressionHelper.checkCodeGen(testData, expected);
        }

        @Test
        public void expression2() throws FatalErrorException {
            String testData = "13 - 7 + 3";
            String expected = """
                        MOV	#13, (SP)+  ;; Number が出力
                        MOV	#7, (SP)+  ;; Number が出力
                        MOV	-(SP), R1  ;; ここから ExpressionAdd
                        MOV	-(SP), R0
                        SUB R1, R0
                        MOV	R0, (SP)+  ;; ここまで 13-7
                        MOV #3, (SP)+   ;; Number が出力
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
            String testData = "13 + 7 + 3";
            String expected = """
                        MOV	#13, (SP)+  ;; Number が出力
                        MOV	#7, (SP)+  ;; Number が出力
                        MOV	-(SP), R0  ;; ここから ExpressionAdd
                        MOV	-(SP), R1
                        ADD R1, R0
                        MOV	R0, (SP)+  ;; ここまで 13-7
                        MOV #3, (SP)+   ;; Number が出力
                        MOV -(SP), R0
                        MOV -(SP), R1
                        ADD R1, R0
                        MOV R0, (SP)+
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            expressionHelper.checkCodeGen(testData, expected);
        }

        @Test
        public void expression4() throws FatalErrorException {
            String testData = "1+2-3+4-5";
            String expected = """
                        MOV	#1, (SP)+  ;; Number が出力
                        MOV	#2, (SP)+  ;; Number が出力
                        MOV	-(SP), R0  ;; ここから ExpressionAdd
                        MOV	-(SP), R1
                        ADD R1, R0
                        MOV	R0, (SP)+  ;; ここまで 13-7
                        MOV #3, (SP)+   ;; Number が出力
                        MOV -(SP), R1
                        MOV -(SP), R0
                        SUB R1, R0
                        MOV R0, (SP)+
                        MOV #4, (SP)+
                        MOV -(SP), R0
                        MOV -(SP), R1
                        ADD R1, R0
                        MOV R0, (SP)+
                        MOV #5, (SP)+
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
            String testData = "&3-1-&1";
            String expected = """
                        MOV	#3, (SP)+  ;; Number が出力
                        MOV	#1, (SP)+  ;; Number が出力
                        MOV	-(SP), R1  ;; ここから ExpressionAdd
                        MOV	-(SP), R0
                        SUB R1, R0
                        MOV	R0, (SP)+  ;; ここまで 13-7
                        MOV #1, (SP)+   ;; Number が出力
                        MOV -(SP), R1
                        MOV -(SP), R0
                        SUB R1, R0
                        MOV R0, (SP)+
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            expressionHelper.checkCodeGen(testData, expected);
        }
    }

    public static class ProgramTest {

        CodeGenTestHelper<Program> programHelper = new CodeGenTestHelper<Program>(Program.class);

        @Ignore
        @Test
        public void program0() throws FatalErrorException {
            String testData = "1+2-3+4-5";
            // この期待コードを提示してもらって説明してもらうのでコメントを沢山記載しておこう
            String expected = """
                        .=0x0100
                        JMP __START
                    __START:
                        MOV #0x1000,SP
                    ;; Number;
                        MOV	#1, (SP)+  ;; Number が出力
                        MOV	#2, (SP)+  ;; Number が出力
                        MOV	-(SP), R0  ;; ここから ExpressionAdd
                        MOV	-(SP), R1
                        ADD R1, R0
                        MOV	R0, (SP)+  ;; ここまで 13-7
                        MOV #3, (SP)+   ;; Number が出力
                        MOV -(SP), R1
                        MOV -(SP), R0
                        SUB R1, R0
                        MOV R0, (SP)+
                        MOV #4, (SP)+
                        MOV -(SP), R0
                        MOV -(SP), R1
                        ADD R1, R0
                        MOV R0, (SP)+
                        MOV #5, (SP)+
                        MOV -(SP), R1
                        MOV -(SP), R0
                        SUB R1, R0
                        MOV R0, (SP)+
                    ;; これで 1+2-3+4-5 が終了
                        MOV -(SP), R0   ;; pop R0 (22)
                        HLT
                        .end
                    """;
            // ↑ """の横位置が先頭と考える．つまりこの行の""" と __START: の横位置が一致していないとテストが失敗する
            // ラベルは行先頭から書かないといけないこと．コード・擬似コードは先頭に空白やタブが必要なことを思い出そう

            // Check only code portion, not validate comments
            programHelper.checkCodeGen(testData, expected);
        }

        @Ignore
        @Test
        public void program1() throws FatalErrorException {
            String testData = "13 + 7 + 2 - 1";
            // この期待コードを提示してもらって説明してもらうのでコメントを沢山記載しておこう
            String expected = """
                        .=0x0100
                        JMP __START
                    __START:
                        MOV #0x1000,SP
                    ;; Number; ここで13を積む（このような解説コメントは入れていい）
                        MOV	#13, (SP)+  ;; push 13
                    ;; Number; 7を積む
                        MOV	#7, (SP)+   ;; push 7
                    ;; ここから，130+7 の演算  ExpressionAdd
                        MOV	-(SP), R0   ;; pop R0 (多分7)
                        MOV	-(SP), R1   ;; pop R1 (多分13)
                        ADD	R1, R0      ;; R0 += R1 (20)
                        MOV	R0, (SP)+   ;; push R0  (20)
                    ;; ここまでで，13+7 まで終わる
                    ;; ここから，20+2 の演算  ExpressionAdd
                    ;; 2を積む
                        MOV	#2, (SP)+   ;; push 2
                        MOV	-(SP), R0   ;; pop R0 (多分2)
                        MOV	-(SP), R1   ;; pop R1 (多分20)
                        ADD	R1, R0      ;; R0 += R1;  (22)
                        MOV	R0, (SP)+   ;; push R0 (22)
                    ;; これで 13+7+2 が終了
                    ;; ここから,22-1 の演算 ExpressionSub
                    ;; 1を積む
                        MOV #1, (SP)+   ;; push 1
                        MOV -(SP), R1   ;; pop R0 (多分1)
                        MOV -(SP), R0   ;; pop R1 (多分22)
                        SUB R1, R0      ;; R1 += R1; (21)
                        MOV R0, (SP)+   ;; push R1 (21)
                        MOV -(SP), R0   ;; pop R0 (22)
                        HLT
                        .end
                    """;
            // ↑ """の横位置が先頭と考える．つまりこの行の""" と __START: の横位置が一致していないとテストが失敗する
            // ラベルは行先頭から書かないといけないこと．コード・擬似コードは先頭に空白やタブが必要なことを思い出そう

            // Check only code portion, not validate comments
            programHelper.checkCodeGen(testData, expected);
        }
    }
}
