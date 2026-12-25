package lang.c.parse;

import org.junit.Test;
import org.junit.experimental.runners.Enclosed;
import org.junit.runner.RunWith;

import lang.FatalErrorException;
import lang.c.testhelpter.CodeGenTestHelper;

@RunWith(Enclosed.class)
public class T06_51CodeGenTest {

    public static class ConditionTest {
        CodeGenTestHelper<Condition> conditionHelper = new CodeGenTestHelper<Condition>(Condition.class);

        @Test
        public void trueTest() throws FatalErrorException {
            String testData = "true";
            String expected = """
                        MOV #0x0001, (SP)+ ;; Condition: true をスタックに積む
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            conditionHelper.checkCodeGen(testData, expected);
        }

        @Test
        public void falseTest() throws FatalErrorException {
            String testData = "false";
            String expected = """
                        MOV #0x0000, (SP)+ ;; Condition: false をスタックに積む
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            conditionHelper.checkCodeGen(testData, expected);
        }

        @Test
        public void LTTest1() throws FatalErrorException {
            String testData = "1 < 2";
            String expected = """
                        MOV #1, (SP)+       ;; ConditionLT: 左辺を積む
                        MOV #2, (SP)+       ;;    右辺を積む
                        MOV -(SP), R0       ;;    右辺をR0に
                        MOV -(SP), R1       ;;    左辺をR1に
                        MOV #0x0001, R2     ;;    R2に true を積む
                        CMP R0, R1          ;;    R1<R0  ==>>   R1-R0<0 (negativeか判定すればいい)
                        BRN LT1             ;;    R1<R0 なら LT1 に分岐
                        CLR R2              ;;    R2 を false に
                    LT1:                    ;;    true だったときのジャンプ先 (ここに飛ぶときは R2 は true)
                        MOV R2,(SP)+        ;;    真偽結果をスタックに積む
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            conditionHelper.checkCodeGen(testData, expected);
        }

        @Test
        public void LETest1() throws FatalErrorException {
            String testData = "1 <= 2";
            String expected = """
                        MOV #1, (SP)+       ;; ConditionLT: 左辺を積む
                        MOV #2, (SP)+       ;;    右辺を積む
                        MOV -(SP), R0       ;;    右辺をR0に
                        MOV -(SP), R1       ;;    左辺をR1に
                        MOV #0x0001, R2     ;;    R2に true を積む
                        CMP R0, R1          ;;    R1<R0  ==>>   R1-R0<0 (negativeか判定すればいい)
                        BRN LE1             ;;    R1<R0 なら LE1 に分岐
                        BRZ LE1             ;;    R1==R0 なら LE1 に分岐
                        CLR R2              ;;    R2 を false に
                    LE1:                    ;;    true だったときのジャンプ先 (ここに飛ぶときは R2 は true)
                        MOV R2,(SP)+        ;;    真偽結果をスタックに積む
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            conditionHelper.checkCodeGen(testData, expected);
        }

        @Test
        public void GTTest1() throws FatalErrorException {
            String testData = "1 > 2";
            String expected = """
                        MOV #1, (SP)+       ;; ConditionLT: 左辺を積む
                        MOV #2, (SP)+       ;;    右辺を積む
                        MOV -(SP), R0       ;;    右辺をR0に
                        MOV -(SP), R1       ;;    左辺をR1に
                        MOV #0x0001, R2     ;;    R2に true を積む
                        CMP R1, R0          ;;    R0<R1  ==>>   R0-R1<0 (negativeか判定すればいい)
                        BRN GT1             ;;    R1<R0 なら GT1 に分岐
                        CLR R2              ;;    R2 を false に
                    GT1:                    ;;    true だったときのジャンプ先 (ここに飛ぶときは R2 は true)
                        MOV R2,(SP)+        ;;    真偽結果をスタックに積む
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            conditionHelper.checkCodeGen(testData, expected);
        }
        @Test
        public void GETest1() throws FatalErrorException {
            String testData = "1 >= 2";
            String expected = """
                        MOV #1, (SP)+       ;; ConditionLT: 左辺を積む
                        MOV #2, (SP)+       ;;    右辺を積む
                        MOV -(SP), R0       ;;    右辺をR0に
                        MOV -(SP), R1       ;;    左辺をR1に
                        MOV #0x0001, R2     ;;    R2に true を積む
                        CMP R1, R0          ;;    R0<R1  ==>>   R0-R1<0 (negativeか判定すればいい)
                        BRN GE1             ;;    R1<R0 なら LT1 に分岐
                        BRZ GE1             ;;    R1==R0 なら LT1 に分岐
                        CLR R2              ;;    R2 を false に
                    GE1:                    ;;    true だったときのジャンプ先 (ここに飛ぶときは R2 は true)
                        MOV R2,(SP)+        ;;    真偽結果をスタックに積む
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            conditionHelper.checkCodeGen(testData, expected);
        }

        @Test
        public void EQTest1() throws FatalErrorException {
            String testData = "1 == 2";
            String expected = """
                        MOV #1, (SP)+       ;; ConditionLT: 左辺を積む
                        MOV #2, (SP)+       ;;    右辺を積む
                        MOV -(SP), R0       ;;    右辺をR0に
                        MOV -(SP), R1       ;;    左辺をR1に
                        MOV #0x0001, R2     ;;    R2に true を積む
                        CMP R0, R1          ;;    R1<R0  ==>>   R1-R0<0 (negativeか判定すればいい)
                        BRZ EQ1             ;;    R1==R0 なら LT1 に分岐
                        CLR R2              ;;    R2 を false に
                    EQ1:                    ;;    true だったときのジャンプ先 (ここに飛ぶときは R2 は true)
                        MOV R2,(SP)+        ;;    真偽結果をスタックに積む
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            conditionHelper.checkCodeGen(testData, expected);
        }

        @Test
        public void NETest1() throws FatalErrorException {
            String testData = "1 != 2";
            String expected = """
                        MOV #1, (SP)+       ;; ConditionLT: 左辺を積む
                        MOV #2, (SP)+       ;;    右辺を積む
                        MOV -(SP), R0       ;;    右辺をR0に
                        MOV -(SP), R1       ;;    左辺をR1に
                        MOV #0x0000, R2     ;;    R2に false を積む
                        CMP R0, R1          ;;    R1<R0  ==>>   R1-R0<0 (negativeか判定すればいい)
                        BRZ NE1             ;;    R1==R0 なら LT1 に分岐
                        MOV #0x0001, R2              ;;    R2 を true に
                    NE1:                    ;;    true だったときのジャンプ先 (ここに飛ぶときは R2 は true)
                        MOV R2,(SP)+        ;;    真偽結果をスタックに積む
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            conditionHelper.checkCodeGen(testData, expected);
        }

        @Test
        public void LTTest2() throws FatalErrorException {
            String testData = "i_a < 3";
            String expected = """
                        MOV #i_a, (SP)+       ;; ConditionLT: 左辺を積む
                        MOV -(SP), R0
                        MOV (R0), (SP)+
                        MOV #3, (SP)+       ;;    右辺を積む
                        MOV -(SP), R0       ;;    右辺をR0に
                        MOV -(SP), R1       ;;    左辺をR1に
                        MOV #0x0001, R2     ;;    R2に true を積む
                        CMP R0, R1          ;;    R1<R0  ==>>   R1-R0<0 (negativeか判定すればいい)
                        BRN LT1             ;;    R1<R0 なら LT1 に分岐
                        CLR R2              ;;    R2 を false に
                    LT1:                    ;;    true だったときのジャンプ先 (ここに飛ぶときは R2 は true)
                        MOV R2,(SP)+        ;;    真偽結果をスタックに積む
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            conditionHelper.checkCodeGen(testData, expected);
        }

        @Test
        public void GTTest2() throws FatalErrorException {
            String testData = "10 > *ip_d";
            String expected = """
                        MOV #10, (SP)+       ;; ConditionLT: 左辺を積む
                        MOV #ip_d, (SP)+       ;;    右辺を積む
                        MOV -(SP), R0      ; 取り出す（Variable 段）
                        MOV (R0), (SP)+
                        MOV -(SP), R0
                        MOV (R0), (SP)+    ; *ip_e の実データ値を積む
                        MOV -(SP), R0       ;;    右辺をR0に
                        MOV -(SP), R1       ;;    左辺をR1に
                        MOV #0x0001, R2     ;;    R2に true を積む
                        CMP R1, R0          ;;    R1<R0  ==>>   R1-R0<0 (negativeか判定すればいい)
                        BRN GT1             ;;    R1<R0 なら LT1 に分岐
                        CLR R2              ;;    R2 を false に
                    GT1:                    ;;    true だったときのジャンプ先 (ここに飛ぶときは R2 は true)
                        MOV R2,(SP)+        ;;    真偽結果をスタックに積む
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            conditionHelper.checkCodeGen(testData, expected);
        }

        @Test
        public void EQTest2() throws FatalErrorException {
            String testData = "ia_f[1] == 4";
            String expected = """
                        MOV #ia_f, (SP)+       ;; ConditionEQ: 左辺を積む
                        MOV #1, (SP)+
                        MOV -(SP), R0      ; 取り出す（配列要素アクセスの基底）
                        MOV -(SP), R1
                        ADD R1, R0         ; R0 = &ia_a[1]
                        MOV R0, (SP)+       ; 要素の値を積む
                        MOV -(SP), R0
                        MOV (R0), (SP)+
                        MOV #4, (SP)+       ;;    右辺を積む
                        MOV -(SP), R0       ;;    右辺をR0に
                        MOV -(SP), R1       ;;    左辺をR1に
                        MOV #0x0001, R2     ;;    R2に true を積む
                        CMP R0, R1          ;;    R1<R0  ==>>   R1-R0<0 (negativeか判定すればいい)
                        BRZ EQ1             ;;    R1==R0 なら LT1 に分岐
                        CLR R2              ;;    R2 を false に
                    EQ1:                    ;;    true だったときのジャンプ先 (ここに飛ぶときは R2 は true)
                        MOV R2,(SP)+        ;;    真偽結果をスタックに積む
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            conditionHelper.checkCodeGen(testData, expected);
        }
    }
}