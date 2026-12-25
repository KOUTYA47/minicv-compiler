package lang.c.parse;

// import org.junit.Ignore;
import org.junit.Test;
import org.junit.experimental.runners.Enclosed;
import org.junit.runner.RunWith;

import lang.FatalErrorException;
import lang.c.testhelpter.CodeGenTestHelper;

@RunWith(Enclosed.class)
public class T04_51CodeGenTest {

    // Test for "cv04"

    public static class ExpressionTest {
        CodeGenTestHelper<Expression> expressionHelper = new CodeGenTestHelper<Expression>(Expression.class);

        @Test
        public void intTest1() throws FatalErrorException {
            String testData = "i_a";
            String expected = """
                        MOV #i_a, (SP)+    ; i_aを呼び出す
                        MOV -(SP), R0
                        MOV (R0), (SP)+ ; i_aを関節参照してスタックに保存
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            expressionHelper.checkCodeGen(testData, expected);
        }

        @Test
        public void intTest2() throws FatalErrorException {
            String testData = "&i_b";
            String expected = """
                        MOV #i_b, (SP)+   ; i_bを呼び出す ident
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            expressionHelper.checkCodeGen(testData, expected);
        }

        @Test
        public void constlint1() throws FatalErrorException {
            String testData = "c_h";
            String expected = """
                        MOV #c_h, (SP)+
                        MOV -(SP), R0
                        MOV (R0), (SP)+
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            expressionHelper.checkCodeGen(testData, expected);
        }

        @Test
        public void pointerTest1() throws FatalErrorException {
            String testData = "ip_d";
            String expected = """
                        MOV #ip_d, (SP)+
                        MOV -(SP), R0
                        MOV (R0), (SP)+
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            expressionHelper.checkCodeGen(testData, expected);
        }

        @Test
        public void pointerTest2() throws FatalErrorException {
            String testData = "*ip_e";
            String expected = """
                        MOV #ip_e, (SP)+   ; ip_e の番地を積む（Ident）
                        MOV -(SP), R0      ; 取り出す（Variable 段）
                        MOV (R0), (SP)+
                        MOV -(SP), R0
                        MOV (R0), (SP)+    ; *ip_e の実データ値を積む
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            expressionHelper.checkCodeGen(testData, expected);
        }

        @Test
        public void arrayTest1() throws FatalErrorException {
            String testData = "ia_f[3]";
            String expected = """
                        MOV #ia_f, (SP)+   ; ia_f の基底番地（配列名の番地）を積む（Ident）
                        MOV #3, (SP)+
                        MOV -(SP), R0      ; 取り出す（配列要素アクセスの基底）
                        MOV -(SP), R1
                        ADD R1, R0         ; R0 = &ia_f[3]
                        MOV R0, (SP)+    ; 要素の値を積む
                        MOV -(SP), R0
                        MOV (R0), (SP)+
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            expressionHelper.checkCodeGen(testData, expected);
        }

        @Test
        public void arrayTest2() throws FatalErrorException {
            String testData = "&ia_f[3]";
            String expected = """
                        MOV #ia_f, (SP)+   ; ia_f の基底番地（配列名の番地）を積む（Ident）
                        MOV #3, (SP)+
                        MOV -(SP), R0      ; 取り出す（配列要素アクセスの基底）
                        MOV -(SP), R1
                        ADD R1, R0         ; R0 = &ia_f[3]
                        MOV R0, (SP)+    ; 要素の値を積む
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            expressionHelper.checkCodeGen(testData, expected);
        }

        @Test
        public void pointerArrayTest1() throws FatalErrorException {
            String testData = "ipa_g[3]";
            String expected = """
                        MOV #ipa_g, (SP)+  ; ipa_g の基底番地を積む（Ident）
                        MOV #3, (SP)+
                        MOV -(SP), R0      ; 取り出す
                        MOV -(SP), R1
                        ADD R1, R0         ; R0 = &ipa_g[3]
                        MOV R0, (SP)+    ; 要素（ポインタ値）を積む
                        MOV -(SP), R0
                        MOV (R0), (SP)+
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            expressionHelper.checkCodeGen(testData, expected);
        }

        @Test
        public void pointerArrayTest2() throws FatalErrorException {
            String testData = "*ipa_g[3]";
            String expected = """
                        MOV #ipa_g, (SP)+  ; ipa_g の基底番地を積む（Ident）
                        MOV #3, (SP)+
                        MOV -(SP), R0      ; 取り出す
                        MOV -(SP), R1
                        ADD R1, R0         ; R0 = &ipa_g[3]
                        MOV R0, (SP)+
                        MOV -(SP), R0
                        MOV (R0), (SP)+
                        MOV -(SP), R0
                        MOV (R0), (SP)+
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            expressionHelper.checkCodeGen(testData, expected);
        }
    }
}
