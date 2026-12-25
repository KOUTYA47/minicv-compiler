package lang.c.parse;

import org.junit.Ignore;
import org.junit.Test;
import org.junit.experimental.runners.Enclosed;
import org.junit.runner.RunWith;

import lang.FatalErrorException;
import lang.c.testhelpter.CodeGenTestHelper;

@RunWith(Enclosed.class)
public class T05_51CodeGenTest {

    public static class StatementAssignTest {
        CodeGenTestHelper<StatementAssign> statementAssignHelper = new CodeGenTestHelper<StatementAssign>(
                StatementAssign.class);

        @Test
        public void assignInt() throws FatalErrorException {
            String testData = "i_a=0;";
            String expected = """
                        MOV	#i_a, (SP)+ ;; Ident が出力
                        MOV #0,(SP)+ ;; Number が出力
                        MOV -(SP),R1 ;; StatementAssign: 右辺値取り出し
                        MOV -(SP),R0 ;; StatementAssign; 左辺番地取り出し
                        MOV	R1,(R0)  ;; StatementAssign; 代入実行
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            statementAssignHelper.checkCodeGen(testData, expected);
        }

        @Test
        public void assignPointer1() throws FatalErrorException {
            String testData = "ip_d=&1;";
            String expected = """
                        MOV	#ip_d, (SP)+ ;; Ident が出力
                        MOV #1,(SP)+ ;; Number が出力
                        MOV -(SP),R1 ;; StatementAssign: 右辺値取り出し
                        MOV -(SP),R0 ;; StatementAssign; 左辺番地取り出し
                        MOV	R1,(R0)  ;; StatementAssign; 代入実行
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            statementAssignHelper.checkCodeGen(testData, expected);
        }

        @Test
        public void assignPointer2() throws FatalErrorException {
            String testData = "*ip_d=1;";
            String expected = """
                        MOV	#ip_d, (SP)+ ;; Ident が出力
                        MOV	-(SP),R0   ;; PrimaryMult が出力
                        MOV	(R0),(SP)+ ;; PrimaryMult が出力
                        MOV #1,(SP)+ ;; Number が出力
                        MOV -(SP),R1 ;; StatementAssign: 右辺値取り出し
                        MOV -(SP),R0 ;; StatementAssign; 左辺番地取り出し
                        MOV	R1,(R0)  ;; StatementAssign; 代入実行
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            statementAssignHelper.checkCodeGen(testData, expected);
        }

        @Test
        public void assignArray() throws FatalErrorException {
            String testData = "ia_f[3]=1;";
            String expected = """
                        MOV	#ia_f, (SP)+ ;; Ident が出力
                        MOV #3, (SP)+   ;; Array が出力
                        MOV	-(SP),R0   ;; Variable が出力
                        MOV -(SP),R1    ;; Variable が出力
                        ADD R1, R0      ;; Variable が出力
                        MOV R0, (SP)+   ;; Variable が出力
                        MOV #1,(SP)+ ;; Number が出力
                        MOV -(SP),R1 ;; StatementAssign: 右辺値取り出し
                        MOV -(SP),R0 ;; StatementAssign; 左辺番地取り出し
                        MOV	R1,(R0)  ;; StatementAssign; 代入実行
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            statementAssignHelper.checkCodeGen(testData, expected);
        }

        @Test
        public void assignPointerArray1() throws FatalErrorException {
            String testData = "ipa_g[3]=&3;";
            String expected = """
                        MOV	#ipa_g, (SP)+ ;; Ident が出力
                        MOV #3, (SP)+   ;; Array が出力
                        MOV	-(SP),R0   ;; Variable が出力
                        MOV -(SP),R1    ;; Variable が出力
                        ADD R1, R0      ;; Variable が出力
                        MOV R0, (SP)+   ;; Variable が出力
                        MOV #3,(SP)+ ;; Number が出力
                        MOV -(SP),R1 ;; StatementAssign: 右辺値取り出し
                        MOV -(SP),R0 ;; StatementAssign; 左辺番地取り出し
                        MOV	R1,(R0)  ;; StatementAssign; 代入実行
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            statementAssignHelper.checkCodeGen(testData, expected);
        }

        @Test
        public void assignPointerArray2() throws FatalErrorException {
            String testData = "*ipa_g[3]=3;";
            String expected = """
                        MOV	#ipa_g, (SP)+ ;; Ident が出力
                        MOV #3, (SP)+   ;; Array が出力
                        MOV	-(SP),R0   ;; Variable が出力
                        MOV -(SP),R1    ;; Variable が出力
                        ADD R1, R0      ;; Variable が出力
                        MOV R0, (SP)+   ;; Variable が出力
                        MOV	-(SP),R0   ;; PrimaryMult が出力
                        MOV	(R0),(SP)+ ;; PrimaryMult が出力
                        MOV #3,(SP)+ ;; Number が出力
                        MOV -(SP),R1 ;; StatementAssign: 右辺値取り出し
                        MOV -(SP),R0 ;; StatementAssign; 左辺番地取り出し
                        MOV	R1,(R0)  ;; StatementAssign; 代入実行
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            statementAssignHelper.checkCodeGen(testData, expected);
        }
    }

    public static class StatementInputTest {
        CodeGenTestHelper<StatementInput> statementInputHelper = new CodeGenTestHelper<StatementInput>(
                StatementInput.class);

        @Test
        public void assignInt() throws FatalErrorException {
            String testData = "input i_a;";
            String expected = """
                        MOV	#i_a, (SP)+ ;; Ident が出力
                        MOV -(SP),R0 ;; StatementInput; i_a番地取り出し
                        MOV #0xFFE0,R1 ;; StatementInput; MemoryI/OをR1へ
                        MOV	(R1),(R0)  ;; StatementInput; 代入実行
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            statementInputHelper.checkCodeGen(testData, expected);
        }

        @Test
        public void assignPointer1() throws FatalErrorException {
            String testData = "input ip_d;";
            String expected = """
                        MOV	#ip_d, (SP)+ ;; Ident が出力
                        MOV -(SP),R0 ;; StatementInput; i_a番地取り出し
                        MOV #0xFFE0,R1 ;; StatementInput; MemoryI/OをR1へ
                        MOV	(R1),(R0)  ;; StatementInput; 代入実行
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            statementInputHelper.checkCodeGen(testData, expected);
        }

        @Test
        public void assignPointer2() throws FatalErrorException {
            String testData = "input *ip_e;";
            String expected = """
                        MOV	#ip_e, (SP)+    ;; Ident が出力
                        MOV	-(SP),R0        ;; PrimaryMult が出力
                        MOV	(R0),(SP)+      ;; PrimaryMult が出力
                        MOV -(SP),R0        ;; StatementInput; 変数取り出し
                        MOV #0xFFE0,R1      ;; StatementInput; MemoryI/OをR1へ
                        MOV	(R1),(R0)       ;; StatementInput; 代入実行
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            statementInputHelper.checkCodeGen(testData, expected);
        }

        @Test
        public void assignArray() throws FatalErrorException {
            String testData = "input ia_f[3];";
            String expected = """
                        MOV	#ia_f, (SP)+    ;; Ident が出力
                        MOV #3, (SP)+       ;; Array が出力
                        MOV	-(SP),R0        ;; Variable が出力
                        MOV -(SP),R1        ;; Variable が出力
                        ADD R1, R0          ;; Variable が出力
                        MOV R0, (SP)+       ;; Variable が出力
                        MOV -(SP),R0        ;; StatementInput; 変数取り出し
                        MOV #0xFFE0,R1      ;; StatementInput; MemoryI/OをR1へ
                        MOV	(R1),(R0)       ;; StatementInput; 代入実行
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            statementInputHelper.checkCodeGen(testData, expected);
        }

        @Test
        public void assignPointerArray1() throws FatalErrorException {
            String testData = "input ipa_g[3];";
            String expected = """
                        MOV	#ipa_g, (SP)+   ;; Ident が出力
                        MOV #3, (SP)+       ;; Array が出力
                        MOV	-(SP),R0        ;; Variable が出力
                        MOV -(SP),R1        ;; Variable が出力
                        ADD R1, R0          ;; Variable が出力
                        MOV R0, (SP)+       ;; Variable が出力
                        MOV -(SP),R0        ;; StatementInput; 変数取り出し
                        MOV #0xFFE0,R1      ;; StatementInput; MemoryI/OをR1へ
                        MOV	(R1),(R0)       ;; StatementInput; 代入実行
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            statementInputHelper.checkCodeGen(testData, expected);
        }

        @Test
        public void assignPointerArray2() throws FatalErrorException {
            String testData = "input *ipa_g[3];";
            String expected = """
                        MOV	#ipa_g, (SP)+   ;; Ident が出力
                        MOV #3, (SP)+       ;; Array が出力
                        MOV	-(SP),R0        ;; Variable が出力
                        MOV -(SP),R1        ;; Variable が出力
                        ADD R1, R0          ;; Variable が出力
                        MOV R0, (SP)+       ;; Variable が出力
                        MOV	-(SP),R0        ;; PrimaryMult が出力
                        MOV	(R0),(SP)+      ;; PrimaryMult が出力
                        MOV -(SP),R0        ;; StatementInput; 変数取り出し
                        MOV #0xFFE0,R1      ;; StatementInput; MemoryI/OをR1へ
                        MOV	(R1),(R0)       ;; StatementInput; 代入実行
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            statementInputHelper.checkCodeGen(testData, expected);
        }

    }

    public static class StatementOutputTest {
        CodeGenTestHelper<StatementOutput> statementOutputHelper = new CodeGenTestHelper<StatementOutput>(
                StatementOutput.class);

        @Test
        public void assignInt1() throws FatalErrorException {
            String testData = "output i_a;";
            String expected = """
                        MOV	#i_a, (SP)+ ;; Ident が出力
                        MOV -(SP), R0   ;; AddressToValue が出力
                        MOV (R0), (SP)+ ;; AddressToValue が出力
                        MOV -(SP), R1   ;; StatementOutput; SP_top取り出し
                        MOV #0xFFE0,R0  ;; StatementOutput; MemoryI/OをR1へ
                        MOV	R1,(R0)   ;; StatementOutput; 代入実行
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            statementOutputHelper.checkCodeGen(testData, expected);
        }

        @Test
        public void assignInt2() throws FatalErrorException {
            String testData = "output &i_a;";
            String expected = """
                        MOV	#i_a, (SP)+ ;; Ident が出力
                        MOV -(SP), R1   ;; StatementOutput; SP_top取り出し
                        MOV #0xFFE0,R0  ;; StatementOutput; MemoryI/OをR1へ
                        MOV	R1,(R0)   ;; StatementOutput; 代入実行
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            statementOutputHelper.checkCodeGen(testData, expected);
        }

        @Test
        public void assignInt3() throws FatalErrorException {
            String testData = "output 100;";
            String expected = """
                        MOV #100, (SP)+ ;; Number が出力
                        MOV -(SP), R1   ;; StatementOutput; SP_top取り出し
                        MOV #0xFFE0,R0  ;; StatementOutput; MemoryI/OをR1へ
                        MOV	R1,(R0)   ;; StatementOutput; 代入実行
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            statementOutputHelper.checkCodeGen(testData, expected);
        }

        @Test
        public void assignPointer1() throws FatalErrorException {
            String testData = "output ip_d;";
            String expected = """
                        MOV	#ip_d, (SP)+ ;; Ident が出力
                        MOV -(SP), R0   ;; AddressToValue が出力
                        MOV (R0), (SP)+ ;; AddressToValue が出力
                        MOV -(SP), R1   ;; StatementOutput; SP_top取り出し
                        MOV #0xFFE0,R0  ;; StatementOutput; MemoryI/OをR1へ
                        MOV	R1,(R0)   ;; StatementOutput; 代入実行
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            statementOutputHelper.checkCodeGen(testData, expected);
        }

        @Test
        public void assignPointer2() throws FatalErrorException {
            String testData = "output *ip_e;";
            String expected = """
                        MOV	#ip_e, (SP)+    ;; Ident が出力
                        MOV	-(SP), R0       ;; PrimaryMult が出力
                        MOV	(R0), (SP)+     ;; PrimaryMult が出力
                        MOV -(SP), R0       ;; AddressToValue が出力
                        MOV (R0), (SP)+     ;; AddressToValue が出力
                        MOV -(SP), R1       ;; StatementOutput; 変数取り出し
                        MOV #0xFFE0, R0     ;; StatementOutput; MemoryI/OをR1へ
                        MOV	R1, (R0)        ;; StatementOutput; 代入実行
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            statementOutputHelper.checkCodeGen(testData, expected);
        }

        @Test
        public void assignArray1() throws FatalErrorException {
            String testData = "output ia_f[3];";
            String expected = """
                        MOV	#ia_f, (SP)+    ;; Ident が出力
                        MOV #3, (SP)+       ;; Array が出力
                        MOV	-(SP),R0        ;; Variable が出力
                        MOV -(SP),R1        ;; Variable が出力
                        ADD R1, R0          ;; Variable が出力
                        MOV R0, (SP)+       ;; Variable が出力
                        MOV -(SP), R0       ;; AddressToValue が出力
                        MOV (R0), (SP)+     ;; AddressToValue が出力
                        MOV -(SP), R1       ;; StatementOutput; 変数取り出し
                        MOV #0xFFE0,R0      ;; StatementOutput; MemoryI/OをR1へ
                        MOV	R1, (R0)        ;; StatementOutput; 代入実行
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            statementOutputHelper.checkCodeGen(testData, expected);
        }

        @Test
        public void assignArray2() throws FatalErrorException {
            String testData = "output &ia_f[3];";
            String expected = """
                        MOV	#ia_f, (SP)+    ;; Ident が出力
                        MOV #3, (SP)+       ;; Array が出力
                        MOV	-(SP),R0        ;; Variable が出力
                        MOV -(SP),R1        ;; Variable が出力
                        ADD R1, R0          ;; Variable が出力
                        MOV R0, (SP)+       ;; Variable が出力
                        MOV -(SP), R1       ;; StatementOutput; 変数取り出し
                        MOV #0xFFE0,R0      ;; StatementOutput; MemoryI/OをR1へ
                        MOV	R1, (R0)        ;; StatementOutput; 代入実行
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            statementOutputHelper.checkCodeGen(testData, expected);
        }

        @Test
        public void assignPointerArray1() throws FatalErrorException {
            String testData = "output ipa_g[3];";
            String expected = """
                        MOV	#ipa_g, (SP)+   ;; Ident が出力
                        MOV #3, (SP)+       ;; Array が出力
                        MOV	-(SP),R0        ;; Variable が出力
                        MOV -(SP),R1        ;; Variable が出力
                        ADD R1, R0          ;; Variable が出力
                        MOV R0, (SP)+       ;; Variable が出力
                        MOV -(SP), R0       ;; AddressToValue が出力
                        MOV (R0), (SP)+     ;; AddressToValue が出力
                        MOV -(SP), R1       ;; StatementOutput; 変数取り出し
                        MOV #0xFFE0, R0     ;; StatementOutput; MemoryI/OをR1へ
                        MOV	R1, (R0)        ;; StatementOutput; 代入実行
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            statementOutputHelper.checkCodeGen(testData, expected);
        }

        @Test
        public void assignPointerArray2() throws FatalErrorException {
            String testData = "output *ipa_g[3];";
            String expected = """
                        MOV	#ipa_g, (SP)+   ;; Ident が出力
                        MOV #3, (SP)+       ;; Array が出力
                        MOV	-(SP),R0        ;; Variable が出力
                        MOV -(SP),R1        ;; Variable が出力
                        ADD R1, R0          ;; Variable が出力
                        MOV R0, (SP)+       ;; Variable が出力
                        MOV	-(SP),R0        ;; PrimaryMult が出力
                        MOV	(R0),(SP)+      ;; PrimaryMult が出力
                        MOV -(SP), R0       ;; AddressToValue が出力
                        MOV (R0), (SP)+     ;; AddressToValue が出力
                        MOV -(SP), R1       ;; StatementOutput; 変数取り出し
                        MOV #0xFFE0, R0     ;; StatementOutput; MemoryI/OをR1へ
                        MOV	R1, (R0)        ;; StatementOutput; 代入実行
                    """;
            // ↑ """の横位置が先頭と考える．この場合 ADD や MOV が """" と同じか前にあると，その命令が先頭で先頭に空白やタブがない判定になる
            statementOutputHelper.checkCodeGen(testData, expected);
        }
    }

    public static class ProgramTest {

        CodeGenTestHelper<Program> programHelper = new CodeGenTestHelper<Program>(Program.class);

        @Ignore
        @Test
        public void program1() throws FatalErrorException {
            String testData = """
                    input i_a;             // 正当program1()
                    i_b = i_a + 155;
                    output i_b;
                    """;
            // この期待コードを提示してもらって説明してもらうのでコメントを沢山記載しておこう
            String expected = """
                        .=0x0100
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
                        MOV #0x1000,SP
                    ;; Number;
                        MOV	#i_a, (SP)+ ;; Ident が出力
                        MOV -(SP),R0 ;; StatementInput; i_a番地取り出し
                        MOV #0xFFE0,R1 ;; StatementInput; MemoryI/OをR1へ
                        MOV	(R1),(R0)  ;; StatementInput; 代入実行
                    ;; input i_a; が終了;
                        MOV	#i_b, (SP)+ ;; Ident が出力
                        MOV #i_a, (SP)+ ;; Ident が出力
                        MOV -(SP), R0   ;; AddressToValue が出力
                        MOV (R0), (SP)+ ;; AddressToValue が出力
                        MOV #155, (SP)+ ;; Number が出力
                        MOV -(SP), R0   ;; ExpressionAdd が出力
                        MOV -(SP), R1   ;; ExpressionAdd が出力
                        ADD R1, R0      ;; ExpressionAdd が出力
                        MOV R0, (SP)+   ;; ExpressionAdd が出力
                        MOV -(SP),R1 ;; StatementAssign: 右辺値取り出し
                        MOV -(SP),R0 ;; StatementAssign; 左辺番地取り出し
                        MOV	R1,(R0)  ;; StatementAssign; 代入実行
                    ;; i_b = i_a + 155; が終了
                        MOV	#i_b, (SP)+ ;; Ident が出力
                        MOV -(SP), R0   ;; AddressToValue が出力
                        MOV (R0), (SP)+ ;; AddressToValue が出力
                        MOV -(SP), R1   ;; StatementOutput; SP_top取り出し
                        MOV #0xFFE0,R0  ;; StatementOutput; MemoryI/OをR1へ
                        MOV	R1,(R0)   ;; StatementOutput; 代入実行
                    ;; これで output i_b が終了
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
        public void program2() throws FatalErrorException {
            String testData = """
                    ip_d = &i_a;           // 正当program2()
                    input *ip_d;
                    output i_a;
                    """;
            // この期待コードを提示してもらって説明してもらうのでコメントを沢山記載しておこう
            String expected = """
                        .=0x0100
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
                        MOV #0x1000,SP
                    ;; Number; ip_d = &i_a;
                        MOV	#ip_d, (SP)+ ;; Ident が出力
                        MOV #i_a,(SP)+ ;; Number が出力
                        MOV -(SP),R1 ;; StatementAssign: 右辺値取り出し
                        MOV -(SP),R0 ;; StatementAssign; 左辺番地取り出し
                        MOV	R1,(R0)  ;; StatementAssign; 代入実行
                    ;; ここまでで，ip_d = &i_a; まで終わる
                    ;; ここから，input *ip_d; の入力
                        MOV	#ip_d, (SP)+    ;; Ident が出力
                        MOV	-(SP),R0        ;; PrimaryMult が出力
                        MOV	(R0),(SP)+      ;; PrimaryMult が出力
                        MOV -(SP),R0        ;; StatementInput; 変数取り出し
                        MOV #0xFFE0,R1      ;; StatementInput; MemoryI/OをR1へ
                        MOV	(R1),(R0)       ;; StatementInput; 代入実行
                    ;; これで input *ip_d; が終了
                    ;; ここから,output i_a の出力
                        MOV	#i_a, (SP)+ ;; Ident が出力
                        MOV -(SP), R0   ;; AddressToValue が出力
                        MOV (R0), (SP)+ ;; AddressToValue が出力
                        MOV -(SP), R1   ;; StatementOutput; SP_top取り出し
                        MOV #0xFFE0,R0  ;; StatementOutput; MemoryI/OをR1へ
                        MOV	R1,(R0)   ;; StatementOutput; 代入実行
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