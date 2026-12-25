package lang.c.parse;

import org.junit.Ignore;
import org.junit.Test;
import org.junit.experimental.runners.Enclosed;
import org.junit.runner.RunWith;

import lang.FatalErrorException;
import lang.c.testhelpter.CodeGenTestHelper;

@RunWith(Enclosed.class)
public class T11_51CodeGenTest {

    public static class DeclBlockEmptyTest {
        @Test
        public void emptyBlock() throws FatalErrorException {
            CodeGenTestHelper<DeclBlock> helper = new CodeGenTestHelper<>(DeclBlock.class);
            String testData = "{ }";
            String[] expected = {
                    "  MOV R4, (SP)+",
                    "  MOV SP, R4",
                    "  MOV R4, SP",
                    "  MOV -(SP), R4",
            };
            helper.checkCodeGen(testData, expected);
        }
    }

    public static class DeclBlockAssignTest {
        @Test
        public void localAssign() throws FatalErrorException {
            CodeGenTestHelper<DeclBlock> helper = new CodeGenTestHelper<>(DeclBlock.class);
            String testData = "{ int a; a=1; }";
            String[] expected = {
                    "  MOV R4, (SP)+",
                    "  MOV SP, R4",
                    "  ADD #1, SP",
                    "  MOV R4, R0",
                    "  MOV R0, (SP)+",
                    "  MOV #1, (SP)+",
                    "  MOV -(SP), R1",
                    "  MOV -(SP), R0",
                    "  MOV R1, (R0)",
                    "  MOV R4, SP",
                    "  MOV -(SP), R4",
            };
            helper.checkCodeGen(testData, expected);
        }
    }

    public static class DeclBlockConstInitTest {
        @Test
        public void localConstInitOffset0() throws FatalErrorException {
            CodeGenTestHelper<DeclBlock> helper = new CodeGenTestHelper<>(DeclBlock.class);
            String testData = "{ const int c=5; }";
            String[] expected = {
                    "  MOV R4, (SP)+",
                    "  MOV SP, R4",
                    "  ADD #1, SP",
                    "  MOV #5, R0",
                    "  MOV R4, R1",
                    "  MOV R0, (R1)",
                    "  MOV R4, SP",
                    "  MOV -(SP), R4",
            };
            helper.checkCodeGen(testData, expected);
        }

        @Test
        public void localConstInitOffset1() throws FatalErrorException {
            CodeGenTestHelper<DeclBlock> helper = new CodeGenTestHelper<>(DeclBlock.class);
            String testData = "{ int a; const int c=5; }";
            String[] expected = {
                    "  MOV R4, (SP)+",
                    "  MOV SP, R4",
                    "  ADD #2, SP",
                    "  MOV #5, R0",
                    "  MOV R4, R1",
                    "  ADD #1, R1",
                    "  MOV R0, (R1)",
                    "  MOV R4, SP",
                    "  MOV -(SP), R4",
            };
            helper.checkCodeGen(testData, expected);
        }
    }

    public static class DeclBlockArrayAssignTest {
        @Test
        public void localArrayAssign() throws FatalErrorException {
            CodeGenTestHelper<DeclBlock> helper = new CodeGenTestHelper<>(DeclBlock.class);
            String testData = "{ int a[3]; a[1]=2; }";
            String[] expected = {
                    "  MOV R4, (SP)+",
                    "  MOV SP, R4",
                    "  ADD #3, SP",
                    "  MOV R4, R0",
                    "  MOV R0, (SP)+",
                    "  MOV #1, (SP)+",
                    "  MOV -(SP), R0",
                    "  MOV -(SP), R1",
                    "  ADD R1, R0",
                    "  MOV R0, (SP)+",
                    "  MOV #2, (SP)+",
                    "  MOV -(SP), R1",
                    "  MOV -(SP), R0",
                    "  MOV R1, (R0)",
                    "  MOV R4, SP",
                    "  MOV -(SP), R4",
            };
            helper.checkCodeGen(testData, expected);
        }
    }

    public static class DeclBlockLocalDeclTest {
        @Test
        public void localDeclsAndConstInit() throws FatalErrorException {
            CodeGenTestHelper<DeclBlock> helper = new CodeGenTestHelper<>(DeclBlock.class);
            String testData = "{ int a; int *p; int b[3]; int *q[2]; const int c=5, *d=&7; }";
            String[] expected = {
                    "  MOV R4, (SP)+      ; DeclBlock",
                    "  MOV SP, R4         ; DeclBlock",
                    "  ADD #9, SP         ; DeclBlock",
                    "  MOV #5, R0         ; ConstItem(local)",
                    "  MOV R4, R1         ; ConstItem(local)",
                    "  ADD #7, R1         ; ConstItem(local)",
                    "  MOV R0, (R1)       ; ConstItem(local)",
                    "  MOV #7, R0         ; ConstItem(local)",
                    "  MOV R4, R1         ; ConstItem(local)",
                    "  ADD #8, R1         ; ConstItem(local)",
                    "  MOV R0, (R1)       ; ConstItem(local)",
                    "  MOV R4, SP         ; DeclBlock",
                    "  MOV -(SP), R4      ; DeclBlock",
            };
            helper.checkCodeGen(testData, expected);
        }
    }

    public static class DeclBlockPointerArrayAssignTest {
        @Test
        public void localPointerAndArrayAssign() throws FatalErrorException {
            CodeGenTestHelper<DeclBlock> helper = new CodeGenTestHelper<>(DeclBlock.class);
            String testData = "{ int a; int *p; int b[2]; p=&a; b[1]=a; }";
            String[] expected = {
                    "  MOV R4, (SP)+      ; DeclBlock",
                    "  MOV SP, R4         ; DeclBlock",
                    "  ADD #4, SP         ; DeclBlock",
                    "  MOV R4, R0         ; Ident (p)",
                    "  ADD #1, R0         ; Ident (p)",
                    "  MOV R0, (SP)+      ; Ident (p)",
                    "  MOV R4, R0         ; Ident (a)",
                    "  MOV R0, (SP)+      ; Ident (a)",
                    "  MOV -(SP), R1      ; StatementAssign",
                    "  MOV -(SP), R0      ; StatementAssign",
                    "  MOV R1, (R0)       ; StatementAssign",
                    "  MOV R4, R0         ; Ident (b)",
                    "  ADD #2, R0         ; Ident (b)",
                    "  MOV R0, (SP)+      ; Ident (b)",
                    "  MOV #1, (SP)+      ; Number",
                    "  MOV -(SP), R0      ; Variable",
                    "  MOV -(SP), R1      ; Variable",
                    "  ADD R1, R0         ; Variable",
                    "  MOV R0, (SP)+      ; Variable",
                    "  MOV R4, R0         ; Ident (a)",
                    "  MOV R0, (SP)+      ; Ident (a)",
                    "  MOV -(SP), R0      ; AddressToValue",
                    "  MOV (R0), (SP)+    ; AddressToValue",
                    "  MOV -(SP), R1      ; StatementAssign",
                    "  MOV -(SP), R0      ; StatementAssign",
                    "  MOV R1, (R0)       ; StatementAssign",
                    "  MOV R4, SP         ; DeclBlock",
                    "  MOV -(SP), R4      ; DeclBlock",
            };
            helper.checkCodeGen(testData, expected);
        }
    }

    @Ignore
    public static class ProgramGlobalLocalMixTest {
        @Test
        public void mixedExpressionUsesLocalAndGlobal() throws FatalErrorException {
            CodeGenTestHelper<Program> helper = new CodeGenTestHelper<>(Program.class);
            String testData = "int g; { int a; a=g+a; }";
            String[] expected = {
                    "  .=0x0100           ; Program",
                    "  JMP __START        ; Program",
                    "i_a: .word 100       ; Program",
                    "i_b: .word 200       ; Program",
                    "i_c: .word 250       ; Program",
                    "ip_d: .word 0x0103   ; Program",
                    "ip_e: .word 0x0109   ; Program",
                    "ia_f: .blkw 4        ; Program",
                    "ipa_g: .blkw 4       ; Program",
                    "c_h: .word 400       ; Program",
                    "g: .word 0           ; DeclItem",
                    "__START:             ; Program",
                    "  MOV #0x1000, SP    ; Program",
                    "  MOV R4, (SP)+      ; DeclBlock",
                    "  MOV SP, R4         ; DeclBlock",
                    "  ADD #1, SP         ; DeclBlock",
                    "  MOV R4, R0         ; Ident (local a)",
                    "  MOV R0, (SP)+      ; Ident (local a)",
                    "  MOV #g, (SP)+      ; Ident (global g)",
                    "  MOV -(SP), R0      ; AddressToValue",
                    "  MOV (R0), (SP)+    ; AddressToValue",
                    "  MOV R4, R0         ; Ident (local a)",
                    "  MOV R0, (SP)+      ; Ident (local a)",
                    "  MOV -(SP), R0      ; AddressToValue",
                    "  MOV (R0), (SP)+    ; AddressToValue",
                    "  MOV -(SP), R0      ; ExpressionAdd",
                    "  MOV -(SP), R1      ; ExpressionAdd",
                    "  ADD R1, R0         ; ExpressionAdd",
                    "  MOV R0, (SP)+      ; ExpressionAdd",
                    "  MOV -(SP), R1      ; StatementAssign",
                    "  MOV -(SP), R0      ; StatementAssign",
                    "  MOV R1, (R0)       ; StatementAssign",
                    "  MOV R4, SP         ; DeclBlock",
                    "  MOV -(SP), R4      ; DeclBlock",
                    "  HLT                ; Program",
                    "  .end               ; Program",
            };
            helper.checkCodeGen(testData, expected);
        }

        @Test
        public void localShadowsGlobal() throws FatalErrorException {
            CodeGenTestHelper<Program> helper = new CodeGenTestHelper<>(Program.class);
            String testData = "int a; { int a; a=1; } { a=2; }";
            String[] expected = {
                    "  .=0x0100           ; Program",
                    "  JMP __START        ; Program",
                    "i_a: .word 100       ; Program",
                    "i_b: .word 200       ; Program",
                    "i_c: .word 250       ; Program",
                    "ip_d: .word 0x0103   ; Program",
                    "ip_e: .word 0x0109   ; Program",
                    "ia_f: .blkw 4        ; Program",
                    "ipa_g: .blkw 4       ; Program",
                    "c_h: .word 400       ; Program",
                    "a: .word 0           ; DeclItem",
                    "__START:             ; Program",
                    "  MOV #0x1000, SP    ; Program",
                    "  MOV R4, (SP)+      ; DeclBlock",
                    "  MOV SP, R4         ; DeclBlock",
                    "  ADD #1, SP         ; DeclBlock",
                    "  MOV R4, R0         ; Ident (local)",
                    "  MOV R0, (SP)+      ; Ident (local)",
                    "  MOV #1, (SP)+      ; Number",
                    "  MOV -(SP), R1      ; StatementAssign",
                    "  MOV -(SP), R0      ; StatementAssign",
                    "  MOV R1, (R0)       ; StatementAssign",
                    "  MOV R4, SP         ; DeclBlock",
                    "  MOV -(SP), R4      ; DeclBlock",
                    "  MOV R4, (SP)+      ; DeclBlock",
                    "  MOV SP, R4         ; DeclBlock",
                    "  MOV #a, (SP)+      ; Ident (global)",
                    "  MOV #2, (SP)+      ; Number",
                    "  MOV -(SP), R1      ; StatementAssign",
                    "  MOV -(SP), R0      ; StatementAssign",
                    "  MOV R1, (R0)       ; StatementAssign",
                    "  MOV R4, SP         ; DeclBlock",
                    "  MOV -(SP), R4      ; DeclBlock",
                    "  HLT                ; Program",
                    "  .end               ; Program",
            };
            helper.checkCodeGen(testData, expected);

        }
    }

}
