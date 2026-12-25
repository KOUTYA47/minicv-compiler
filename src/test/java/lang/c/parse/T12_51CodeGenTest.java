package lang.c.parse;

import org.junit.Test;
import org.junit.experimental.runners.Enclosed;
import org.junit.runner.RunWith;
import lang.FatalErrorException;
import lang.c.testhelpter.CodeGenTestHelper;

@RunWith(Enclosed.class)
public class T12_51CodeGenTest {

    public static class ProgramTest {
        CodeGenTestHelper<Program> helper = new CodeGenTestHelper<Program>(Program.class);

        @Test
        public void return1() throws FatalErrorException {
            String testData = "func int f(){ return 1; } func void main(){ return; }";
            String[] expected = {
                    "  .= 0x0100",
                    "  JMP __START",
                    "i_a: .word 100",
                    "i_b: .word 200",
                    "i_c: .word 250",
                    "ip_d: .word 0x0103",
                    "ip_e: .word 0x0109",
                    "ia_f: .blkw 4",
                    "ipa_g: .blkw 4",
                    "c_h: .word 400",
                    "__f:",
                    "  MOV R4, (SP)+",
                    "  MOV SP, R4",
                    "  MOV #1, (SP)+",
                    "  MOV -(SP), R0",
                    "  JMP RET__f",
                    "RET__f:",
                    "  MOV R4, SP",
                    "  MOV -(SP), R4",
                    "  RET",
                    "__main:",
                    "  MOV R4, (SP)+",
                    "  MOV SP, R4",
                    "  JMP RET__main",
                    "RET__main:",
                    "  MOV R4, SP",
                    "  MOV -(SP), R4",
                    "  RET",
                    "__START:",
                    "  MOV #0x1000, SP",
                    "  JSR __main",
                    "  JMP __end",
                    "__end:",
                    "  HLT",
                    "  .end",
            };
            helper.checkCodeGen(testData, expected);
        }

        @Test
        public void call() throws FatalErrorException {
            String testData = "void f(); func void f(){ return; } func void main(){ call f(); return; }";
            String[] expected = {
                    "  .= 0x0100",
                    "  JMP __START",
                    "i_a: .word 100",
                    "i_b: .word 200",
                    "i_c: .word 250",
                    "ip_d: .word 0x0103",
                    "ip_e: .word 0x0109",
                    "ia_f: .blkw 4",
                    "ipa_g: .blkw 4",
                    "c_h: .word 400",
                    "__f:",
                    "  MOV R4, (SP)+",
                    "  MOV SP, R4",
                    "  JMP RET__f",
                    "RET__f:",
                    "  MOV R4, SP",
                    "  MOV -(SP), R4",
                    "  RET",
                    "__main:",
                    "  MOV R4, (SP)+",
                    "  MOV SP, R4",
                    "  JSR __f",
                    "  JMP RET__main",
                    "RET__main:",
                    "  MOV R4, SP",
                    "  MOV -(SP), R4",
                    "  RET",
                    "__START:",
                    "  MOV #0x1000, SP",
                    "  JSR __main",
                    "  JMP __end",
                    "__end:",
                    "  HLT",
                    "  .end",
            };
            helper.checkCodeGen(testData, expected);
        }

        @Test
        public void main() throws FatalErrorException {
            String testData = "func void main(){ return; }";
            String[] expected = {
                    "  .= 0x0100",
                    "  JMP __START",
                    "i_a: .word 100",
                    "i_b: .word 200",
                    "i_c: .word 250",
                    "ip_d: .word 0x0103",
                    "ip_e: .word 0x0109",
                    "ia_f: .blkw 4",
                    "ipa_g: .blkw 4",
                    "c_h: .word 400",
                    "__main:",
                    "  MOV R4, (SP)+",
                    "  MOV SP, R4",
                    "  JMP RET__main",
                    "RET__main:",
                    "  MOV R4, SP",
                    "  MOV -(SP), R4",
                    "  RET",
                    "__START:",
                    "  MOV #0x1000, SP",
                    "  JSR __main",
                    "  JMP __end",
                    "__end:",
                    "  HLT",
                    "  .end",
            };
            helper.checkCodeGen(testData, expected);
        }

        @Test
        public void call1() throws FatalErrorException {
            String testData = "int f(); func int f(){ return 1; } func void main(){ call f(); return; }";
            String[] expected = {
                    "  .= 0x0100",
                    "  JMP __START",
                    "i_a: .word 100",
                    "i_b: .word 200",
                    "i_c: .word 250",
                    "ip_d: .word 0x0103",
                    "ip_e: .word 0x0109",
                    "ia_f: .blkw 4",
                    "ipa_g: .blkw 4",
                    "c_h: .word 400",
                    "__f:",
                    "  MOV R4, (SP)+",
                    "  MOV SP, R4",
                    "  MOV #1, (SP)+",
                    "  MOV -(SP), R0",
                    "  JMP RET__f",
                    "RET__f:",
                    "  MOV R4, SP",
                    "  MOV -(SP), R4",
                    "  RET",
                    "__main:",
                    "  MOV R4, (SP)+",
                    "  MOV SP, R4",
                    "  JSR __f",
                    "  JMP RET__main",
                    "RET__main:",
                    "  MOV R4, SP",
                    "  MOV -(SP), R4",
                    "  RET",
                    "__START:",
                    "  MOV #0x1000, SP",
                    "  JSR __main",
                    "  JMP __end",
                    "__end:",
                    "  HLT",
                    "  .end",
            };
            helper.checkCodeGen(testData, expected);
        }

        @Test
        public void call2() throws FatalErrorException {
            String testData = "int f(); func int f(){ return 1; } func void main(){ int a;a= f(); return; }";
            String[] expected = {
                    "  .= 0x0100",
                    "  JMP __START",
                    "i_a: .word 100",
                    "i_b: .word 200",
                    "i_c: .word 250",
                    "ip_d: .word 0x0103",
                    "ip_e: .word 0x0109",
                    "ia_f: .blkw 4",
                    "ipa_g: .blkw 4",
                    "c_h: .word 400",
                    "__f:",
                    "  MOV R4, (SP)+",
                    "  MOV SP, R4",
                    "  MOV #1, (SP)+",
                    "  MOV -(SP), R0",
                    "  JMP RET__f",
                    "RET__f:",
                    "  MOV R4, SP",
                    "  MOV -(SP), R4",
                    "  RET",
                    "__main:",
                    "  MOV R4, (SP)+",
                    "  MOV SP, R4",
                    " ADD #1, SP",
                    " MOV R4, R0",
                    " MOV R0, (SP)+",
                    "  JSR __f",
                    " MOV R0, (SP)+",
                    " MOV -(SP), R1",
                    " MOV -(SP), R0",
                    " MOV R1, (R0)",
                    "  JMP RET__main",
                    "RET__main:",
                    "  MOV R4, SP",
                    "  MOV -(SP), R4",
                    "  RET",
                    "__START:",
                    "  MOV #0x1000, SP",
                    "  JSR __main",
                    "  JMP __end",
                    "__end:",
                    "  HLT",
                    "  .end",
            };
            helper.checkCodeGen(testData, expected);
        }
    }
}
