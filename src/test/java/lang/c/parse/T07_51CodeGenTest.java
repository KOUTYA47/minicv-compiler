package lang.c.parse;

import org.junit.Ignore;
import org.junit.Test;
import org.junit.experimental.runners.Enclosed;
import org.junit.runner.RunWith;

import lang.FatalErrorException;
import lang.c.testhelpter.CodeGenTestHelper;

@RunWith(Enclosed.class)
public class T07_51CodeGenTest {

    public static class StatementIfTest {
        CodeGenTestHelper<StatementIf> StatementIfHelper = new CodeGenTestHelper<StatementIf>(StatementIf.class);

        @Test
        public void ifTest1() throws FatalErrorException {
            String testData = "if (false) { i_a=3; }";
            String expected = """
                        MOV #0x0000, (SP)+
                        MOV -(SP), R0
                        CMP #0x0000, R0
                        BRZ IF_END1
                        MOV #i_a, (SP)+
                        MOV #3,(SP)+
                        MOV -(SP),R1
                        MOV -(SP),R0
                        MOV R1,(R0)
                    IF_END1:
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            StatementIfHelper.checkCodeGen(testData, expected);
        }

        @Test
        public void ifTest3() throws FatalErrorException {
            String testData = "if (true) { i_a=1; } else { i_a=2; }";
            String expected = """
                        MOV #0x0001, (SP)+
                        MOV -(SP), R0
                        CMP #0x0000, R0
                        BRZ IF_ELSE1
                        MOV #i_a, (SP)+
                        MOV #1,(SP)+
                        MOV -(SP),R1
                        MOV -(SP),R0
                        MOV R1,(R0)
                        JMP IF_END1
                    IF_ELSE1:
                        MOV #i_a, (SP)+
                        MOV #2,(SP)+
                        MOV -(SP),R1
                        MOV -(SP),R0
                        MOV R1,(R0)
                    IF_END1:
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            StatementIfHelper.checkCodeGen(testData, expected);
        }

        @Test
        public void ifTest4() throws FatalErrorException {
            String testData = """
                    if (true) {
                        i_a=0;
                    } else if (false) {
                        i_a=1;
                    } else {
                        i_a=2;
                    }
                    """;
            String expected = """
                        MOV #0x0001, (SP)+
                        MOV -(SP), R0
                        CMP #0x0000, R0
                        BRZ IF_ELSE1
                        MOV #i_a, (SP)+
                        MOV #0,(SP)+
                        MOV -(SP),R1
                        MOV -(SP),R0
                        MOV R1,(R0)
                        JMP IF_END1
                    IF_ELSE1:
                        MOV #0x0000, (SP)+
                        MOV -(SP), R0
                        CMP #0x0000, R0
                        BRZ IF_ELSE2
                        MOV #i_a, (SP)+
                        MOV #1,(SP)+
                        MOV -(SP),R1
                        MOV -(SP),R0
                        MOV R1,(R0)
                        JMP IF_END2
                    IF_ELSE2:
                        MOV #i_a, (SP)+
                        MOV #2,(SP)+
                        MOV -(SP),R1
                        MOV -(SP),R0
                        MOV R1,(R0)
                    IF_END2:
                    IF_END1:
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            StatementIfHelper.checkCodeGen(testData, expected);
        }

        @Test
        public void ifTest5() throws FatalErrorException {
            String testData = """
                    if (true) i_a=1;
                    else i_b=1;
                    """;
            String expected = """
                        MOV #0x0001, (SP)+
                        MOV -(SP), R0
                        CMP #0x0000, R0
                        BRZ IF_ELSE1
                        MOV #i_a, (SP)+
                        MOV #1,(SP)+
                        MOV -(SP),R1
                        MOV -(SP),R0
                        MOV R1,(R0)
                        JMP IF_END1
                    IF_ELSE1:
                        MOV #i_b, (SP)+
                        MOV #1,(SP)+
                        MOV -(SP),R1
                        MOV -(SP),R0
                        MOV R1,(R0)
                    IF_END1:
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            StatementIfHelper.checkCodeGen(testData, expected);
        }

        @Test
        public void ifTest6() throws FatalErrorException {
            String testData = "if (true) if (false) if (true) i_a=1;";
            String expected = """
                        MOV #0x0001, (SP)+
                        MOV -(SP), R0
                        CMP #0x0000, R0
                        BRZ IF_END1
                        MOV #0x0000, (SP)+
                        MOV -(SP), R0
                        CMP #0x0000, R0
                        BRZ IF_END2
                        MOV #0x0001, (SP)+
                        MOV -(SP), R0
                        CMP #0x0000, R0
                        BRZ IF_END3
                        MOV #i_a, (SP)+
                        MOV #1,(SP)+
                        MOV -(SP),R1
                        MOV -(SP),R0
                        MOV R1,(R0)
                    IF_END3:
                    IF_END2:
                    IF_END1:
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            StatementIfHelper.checkCodeGen(testData, expected);
        }
    }

    public static class StatementWhileTest {
        CodeGenTestHelper<StatementWhile> StatementWhileHelper = new CodeGenTestHelper<StatementWhile>(
                StatementWhile.class);

        @Test
        public void whileTest1() throws FatalErrorException {
            String testData = """
                    while (true) {
                        input i_a;
                        i_b = 4;
                    }
                    """;
            String expected = """
                    WHILE_BEGIN1:
                        MOV #0x0001, (SP)+
                        MOV -(SP), R0
                        CMP #0x0000, R0
                        BRZ WHILE_END1
                        MOV #i_a, (SP)+
                        MOV -(SP),R0
                        MOV #0xFFE0,R1
                        MOV (R1),(R0)
                        MOV #i_b, (SP)+
                        MOV #4,(SP)+
                        MOV -(SP),R1
                        MOV -(SP),R0
                        MOV R1,(R0)
                        JMP WHILE_BEGIN1
                    WHILE_END1:
                    """;
            StatementWhileHelper.checkCodeGen(testData, expected);
        }

        @Test
        public void whileTest2() throws FatalErrorException {
            String testData = """
                    while (true) {
                        while (false) {
                            output i_a;
                        }
                        i_a = 4;
                    }
                    """;
            String expected = """
                    WHILE_BEGIN1:
                        MOV #0x0001, (SP)+
                        MOV -(SP), R0
                        CMP #0x0000, R0
                        BRZ WHILE_END1
                    WHILE_BEGIN2:
                        MOV #0x0000, (SP)+
                        MOV -(SP), R0
                        CMP #0x0000, R0
                        BRZ WHILE_END2
                        MOV #i_a, (SP)+
                        MOV -(SP), R0
                        MOV (R0), (SP)+
                        MOV -(SP), R1
                        MOV #0xFFE0,R0
                        MOV R1,(R0)
                        JMP WHILE_BEGIN2
                    WHILE_END2:
                        MOV #i_a, (SP)+
                        MOV #4,(SP)+
                        MOV -(SP),R1
                        MOV -(SP),R0
                        MOV R1,(R0)
                        JMP WHILE_BEGIN1
                    WHILE_END1:
                    """;
            StatementWhileHelper.checkCodeGen(testData, expected);
        }

        @Test
        public void whileTest3() throws FatalErrorException {
            String testData = "while (false) i_a=1;";
            String expected = """
                    WHILE_BEGIN1:
                        MOV #0x0000, (SP)+
                        MOV -(SP), R0
                        CMP #0x0000, R0
                        BRZ WHILE_END1
                        MOV #i_a, (SP)+
                        MOV #1,(SP)+
                        MOV -(SP),R1
                        MOV -(SP),R0
                        MOV R1,(R0)
                        JMP WHILE_BEGIN1
                    WHILE_END1:
                    """;
            StatementWhileHelper.checkCodeGen(testData, expected);
        }
    }

    public static class ProgramTest {
        private final CodeGenTestHelper<Program> programHelper = new CodeGenTestHelper<Program>(Program.class);

        @Ignore
        @Test
        public void ifTest7() throws FatalErrorException {
            String testData = """
                    i_a = 54;
                    if (i_a == 3) {
                       i_a=0;
                    } else if (i_a == 4){	// キーワードelseifを導入した人は、そのように直すこと
                       i_a=1;
                    } else if (i_a ==54){	// キーワードelseifを導入した人は、そのように直すこと
                       i_a=2;
                    } else {
                       i_a=3;
                    }
                    """;
            String expected = """
                        .= 0x0100
                        JMP __START
                    i_a: .word 100
                    i_b: .word 200
                    i_c: .word 250
                    ip_d: .word 0x0103
                    ip_e: .word 0x0109
                    ia_f: .blkw 4
                    ipa_g: .blkw 4
                    c_h: .word 400
                    __START:
                        MOV #0x1000, SP ; Program:
                        MOV #i_a, (SP)+ ; Ident: 変数を積む
                        MOV #54, (SP)+  ; Number: 数を積む
                        MOV -(SP), R1   ; StatementAssign
                        MOV -(SP), R0   ; StatementAssign
                        MOV R1, (R0)    ; StatementAssign
                        MOV #i_a, (SP)+ ; Ident: 数を積む
                        MOV -(SP), R0   ; AddressToValue
                        MOV (R0), (SP)+ ; AddressToValue
                        MOV #3, (SP)+   ; Number: 数を積む
                        MOV -(SP), R0   ; ConditionEQ
                        MOV -(SP), R1   ; ConditionEQ
                        MOV #0x0001,R2  ; ConditionEQ
                        CMP R0, R1      ; ConditionEQ
                        BRZ EQ1         ; ConditionEQ
                        CLR R2          ; ConditionEQ
                    EQ1:                ; ConditionEQ
                        MOV R2, (SP)+   ; ConditionEQ
                        MOV -(SP), R0   ; StatementIf: 条件値を取り出す
                        CMP #0x0000, R0 ; StatementIf: false なら ELSE へ
                        BRZ IF_ELSE1    ; StatementIf: ELSE にジャンプ
                        MOV #i_a, (SP)+ ; Ident: 数を積む
                        MOV #0, (SP)+   ; Number: 数を積む
                        MOV -(SP), R1   ; StatementAssign
                        MOV -(SP), R0   ; StatementAssign
                        MOV R1, (R0)    ; StatementAssign
                        JMP IF_END1     ; StatementIf: 実行後は END へ
                    IF_ELSE1:           ; StatementIf: ELSE 開始
                        MOV #i_a, (SP)+ ; Ident: 数を積む
                        MOV -(SP), R0   ; AddressToValue
                        MOV (R0), (SP)+ ; AddressToValue
                        MOV #4, (SP)+   ; Number: 数を積む
                        MOV -(SP), R0   ; ConditionEQ
                        MOV -(SP), R1   ; ConditionEQ
                        MOV #0x0001,R2  ; ConditionEQ
                        CMP R0, R1      ; ConditionEQ
                        BRZ EQ2         ; ConditionEQ
                        CLR R2          ; ConditionEQ
                    EQ2:                ; ConditionEQ
                        MOV R2, (SP)+   ; ConditionEQ
                        MOV -(SP), R0   ; StatementIf: 条件値を取り出す
                        CMP #0x0000, R0 ; StatementIf: false なら ELSE へ
                        BRZ IF_ELSE2    ; StatementIf: ELSE にジャンプ
                        MOV #i_a, (SP)+ ; Ident: 数を積む
                        MOV #1, (SP)+   ; Number: 数を積む
                        MOV -(SP), R1   ; StatementAssign
                        MOV -(SP), R0   ; StatementAssign
                        MOV R1, (R0)    ; StatementAssign
                        JMP IF_END2     ; StatementIf: 実行後は END へ
                    IF_ELSE2:                       ; StatementIf: ELSE 開始
                        MOV #i_a, (SP)+ ; Ident: 数を積む
                        MOV -(SP), R0   ; AddressToValue
                        MOV (R0), (SP)+ ; AddressToValue
                        MOV #54, (SP)+  ; Number: 数を積む
                        MOV -(SP), R0   ; ConditionEQ
                        MOV -(SP), R1   ; ConditionEQ
                        MOV #0x0001,R2  ; ConditionEQ
                        CMP R0, R1      ; ConditionEQ
                        BRZ EQ3         ; ConditionEQ:
                        CLR R2          ; ConditionEQ:
                    EQ3:                ; ConditionEQ
                        MOV R2, (SP)+   ; ConditionEQ
                        MOV -(SP), R0   ; StatementIf
                        CMP #0x0000, R0 ; StatementIf: false なら ELSE へ
                        BRZ IF_ELSE3    ; StatementIf: ELSE にジャンプ
                        MOV #i_a, (SP)+ ; Ident: 数を積む
                        MOV #2, (SP)+   ; Number: 数を積む
                        MOV -(SP), R1   ; StatementAssign
                        MOV -(SP), R0   ; StatementAssign
                        MOV R1, (R0)    ; StatementAssign
                        JMP IF_END3     ; StatementIf: 実行後は END へ
                    IF_ELSE3:           ; StatementIf: ELSE 開始
                        MOV #i_a, (SP)+ ; Ident: 数を積む
                        MOV #3, (SP)+   ; Number: 数を積む
                        MOV -(SP), R1   ; StatementAssign
                        MOV -(SP), R0   ; StatementAssign
                        MOV R1, (R0)    ; StatementAssign
                    IF_END3:            ; StatementIf: 終了ラベル
                    IF_END2:            ; StatementIf: 終了ラベル
                    IF_END1:            ; StatementIf: 終了ラベル
                        HLT
                        .end
                    """;
            programHelper.checkCodeGen(testData, expected);
        }

        @Ignore
        @Test
        public void ifTest8() throws FatalErrorException {
            String testData = """
                    if (false) {
                        i_a=3;
                    }

                    if (false) {
                        i_a=3;
                    }

                    if (true) {
                       i_a=1;
                    } else {
                       i_a=2;
                    }
                    """;
            String expected = """
                       .= 0x0100
                        JMP __START
                    i_a: .word 100
                    i_b: .word 200
                    i_c: .word 250
                    ip_d: .word 0x0103
                    ip_e: .word 0x0109
                    ia_f: .blkw 4
                    ipa_g: .blkw 4
                    c_h: .word 400
                    __START:
                        MOV #0x1000, SP
                        MOV #0x0000, (SP)+      ; condition: falseを積む
                        MOV -(SP), R0           ; StatementIf: 条件値を取り出す
                        CMP #0x0000, R0         ; StatementIf: falseならENDへ
                        BRZ IF_END1             ; StatementIf: ENDにジャンプ
                        MOV #i_a, (SP)+         ; Ident: 変数を積む
                        MOV #3, (SP)+           ; Number: 数を積む
                        MOV -(SP), R1           ; StatementAssign
                        MOV -(SP), R0           ; StatementAssign
                        MOV R1, (R0)            ; StatementAssign
                    IF_END1:                    ; StatementIf: 終了ラベル
                        MOV #0x0000, (SP)+      ; condition: falseを積む
                        MOV -(SP), R0           ; StatementIf: 条件値を取り出す
                        CMP #0x0000, R0         ; StatementIf: false なら END へ
                        BRZ IF_END2             ; StatementIf: END にジャンプ
                        MOV #i_a, (SP)+         ; Ident: 変数を積む
                        MOV #3, (SP)+           ; Number: 数を積む
                        MOV -(SP), R1           ; StatementAssign
                        MOV -(SP), R0           ; StatementAssign
                        MOV R1, (R0)            ; StatementAssign
                    IF_END2:                    ; StatementIf: 終了ラベル
                        MOV #0x0001, (SP)+      ; condition: trueを積む
                        MOV -(SP), R0           ; StatementIf: 条件値を取り出す
                        CMP #0x0000, R0         ; StatementIf: falseならELSEへ
                        BRZ IF_ELSE3            ; StatementIf: ELSEにジャンプ
                        MOV #i_a, (SP)+         ; Ident: 変数を積む
                        MOV #1, (SP)+           ; Number: 数を積む
                        MOV -(SP), R1           ; StatementAssign
                        MOV -(SP), R0           ; StatementAssign
                        MOV R1, (R0)            ; StatementAssign
                        JMP IF_END3             ; StatementIf: 実行後はENDへ
                    IF_ELSE3:                   ; StatementIf: ELSE開始
                        MOV #i_a, (SP)+         ; Ident: 変数を積む
                        MOV #2, (SP)+           ; Number: 数を積む
                        MOV -(SP), R1           ; StatementAssign
                        MOV -(SP), R0           ; StatementAssign
                        MOV R1, (R0)            ; StatementAssign
                    IF_END3:                    ; StatementIf: 終了ラベル
                        HLT
                        .end
                    """;
            programHelper.checkCodeGen(testData, expected);
        }

        @Ignore
        @Test
        public void whileTest5() throws FatalErrorException {
            String testData = """
                    i_b = 1;
                    while (i_b == 1) {
                        input i_a;
                        i_b = 4;
                    }
                    while (true) {
                       input i_a;
                       while (false) {
                          output i_a;
                       }
                       i_a=4;
                    }
                    """;
            String expected = """
                        .= 0x0100
                        JMP __START
                    i_a: .word 100
                    i_b: .word 200
                    i_c: .word 250
                    ip_d: .word 0x0103
                    ip_e: .word 0x0109
                    ia_f: .blkw 4
                    ipa_g: .blkw 4
                    c_h: .word 400
                    __START:
                        MOV #0x1000, SP
                        MOV #i_b, (SP)+ ; Ident: 変数を積む
                        MOV #1, (SP)+   ; Number: 数を積む
                        MOV -(SP), R1   ; StatementAssign
                        MOV -(SP), R0   ; StatementAssign
                        MOV R1, (R0)    ; StatementAssign
                    WHILE_BEGIN1:           ; StatementWhile: ループ開始
                        MOV #i_b, (SP)+ ; Ident: 変数を積む
                        MOV -(SP), R0   ; AddressToValue
                        MOV (R0), (SP)+ ; AddressToValue
                        MOV #1, (SP)+   ; Number: 数を積む
                        MOV -(SP), R0   ; ConditionEQ
                        MOV -(SP), R1   ; ConditionEQ
                        MOV #0x0001,R2  ; ConditionEQ
                        CMP R0, R1      ; ConditionEQ
                        BRZ EQ1 ; ConditionEQ
                        CLR R2  ; ConditionEQ
                    EQ1:                    ; ConditionEQ
                        MOV R2, (SP)+   ; ConditionEQ
                        MOV -(SP), R0   ; StatementWhile: 条件値を取り出す
                        CMP #0x0000, R0 ; StatementWhile: false なら終了へ
                        BRZ WHILE_END1  ; StatementWhile: 終了ラベルへ
                        MOV #i_a, (SP)+ ; Ident: 変数を積む
                        MOV -(SP), R0   ; StatementInput: 代入先番地の取り出し
                        MOV #0xFFE0, R1 ; StatementInput: 入力MemoryI/O番号
                        MOV (R1), (R0)  ; StatementInput: 代入実行
                        MOV #i_b, (SP)+ ; Ident: 変数を積む
                        MOV #4, (SP)+   ; Number: 数を積む
                        MOV -(SP), R1   ; StatementAssign
                        MOV -(SP), R0   ; StatementAssign
                        MOV R1, (R0)    ; StatementAssign
                        JMP WHILE_BEGIN1        ; StatementWhile: 先頭へ
                    WHILE_END1:                     ; StatementWhile: ループ終了
                    WHILE_BEGIN2:                   ; StatementWhile: ループ開始
                        MOV #0x0001, (SP)+      ; condition: trueを積む
                        MOV -(SP), R0   ; StatementWhile: 条件値を取り出す
                        CMP #0x0000, R0 ; StatementWhile: false なら終了へ
                        BRZ WHILE_END2  ; StatementWhile: 終了ラベルへ
                        MOV #i_a, (SP)+ ; Ident: 変数を積む
                        MOV -(SP), R0   ; StatementInput: 代入先番地の取り出し
                        MOV #0xFFE0, R1 ; StatementInput: 入力MemoryI/O番号
                        MOV (R1), (R0)  ; StatementInput: 代入実行
                    WHILE_BEGIN3:                   ; StatementWhile: ループ開始
                        MOV #0x0000, (SP)+      ; condition: falseを積む
                        MOV -(SP), R0   ; StatementWhile: 条件値を取り出す
                        CMP #0x0000, R0 ; StatementWhile: false なら終了へ
                        BRZ WHILE_END3  ; StatementWhile: 終了ラベルへ
                        MOV #i_a, (SP)+ ; Ident: 変数を積む
                        MOV -(SP), R0   ; AddressToValue
                        MOV (R0), (SP)+ ; AddressToValue
                        MOV -(SP), R1   ; StatementOutput: 出力値の取り出し
                        MOV #0xFFE0, R0 ; StatementOutput: 入力MemoryI/O番号
                        MOV R1, (R0)    ; StatementOutput: 代入実行
                        JMP WHILE_BEGIN3        ; StatementWhile: 先頭へ
                    WHILE_END3:                     ; StatementWhile: ループ終了
                        MOV #i_a, (SP)+ ; Ident: 変数を積む
                        MOV #4, (SP)+   ; Number: 数を積む
                        MOV -(SP), R1   ; StatementAssign
                        MOV -(SP), R0   ; StatementAssign
                        MOV R1, (R0)    ; StatementAssign
                        JMP WHILE_BEGIN2        ; StatementWhile: 先頭へ
                    WHILE_END2:                     ; StatementWhile: ループ終了
                        HLT
                        .end
                    """;
            programHelper.checkCodeGen(testData, expected);
        }
    }
}