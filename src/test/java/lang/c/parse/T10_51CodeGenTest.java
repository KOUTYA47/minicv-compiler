package lang.c.parse;

import org.junit.Ignore;
import org.junit.Test;
import org.junit.experimental.runners.Enclosed;
import org.junit.runner.RunWith;

import lang.FatalErrorException;
import lang.c.testhelpter.CodeGenTestHelper;

@RunWith(Enclosed.class)
public class T10_51CodeGenTest {

    public static class BasicNodeTest {
        @Test
        public void ident() throws FatalErrorException {
            CodeGenTestHelper<Ident> helper = new CodeGenTestHelper<>(Ident.class);
            String testData = "i_a";
            String[] expected = {
                    "  MOV #i_a, (SP)+"
            };
            helper.checkCodeGen(testData, expected);
        }

        @Test
        public void array() throws FatalErrorException {
            CodeGenTestHelper<Array> helper = new CodeGenTestHelper<>(Array.class);
            String testData = "[3]";
            String[] expected = {
                    "  MOV #3, (SP)+"
            };
            helper.checkCodeGen(testData, expected);
        }

        @Test
        public void variableArrayAddress() throws FatalErrorException {
            CodeGenTestHelper<Variable> helper = new CodeGenTestHelper<>(Variable.class);
            String testData = "ia_f[3]";
            String[] expected = {
                    "  MOV #ia_f, (SP)+",
                    "  MOV #3, (SP)+",
                    "  MOV -(SP), R0",
                    "  MOV -(SP), R1",
                    "  ADD R1, R0",
                    "  MOV R0, (SP)+"
            };
            helper.checkCodeGen(testData, expected);
        }

        @Test
        public void addressToValue() throws FatalErrorException {
            CodeGenTestHelper<AddressToValue> helper = new CodeGenTestHelper<>(AddressToValue.class);
            String testData = "i_a";
            String[] expected = {
                    "  MOV #i_a, (SP)+",
                    "  MOV -(SP), R0",
                    "  MOV (R0), (SP)+"
            };
            helper.checkCodeGen(testData, expected);
        }

        @Test
        public void primary() throws FatalErrorException {
            CodeGenTestHelper<Primary> helper = new CodeGenTestHelper<>(Primary.class);
            String testData = "i_a";
            String[] expected = {
                    "  MOV #i_a, (SP)+"
            };
            helper.checkCodeGen(testData, expected);
        }

        @Test
        public void primaryMult() throws FatalErrorException {
            CodeGenTestHelper<PrimaryMult> helper = new CodeGenTestHelper<>(PrimaryMult.class);
            String testData = "*ip_d";
            String[] expected = {
                    "  MOV #ip_d, (SP)+",
                    "  MOV -(SP), R0",
                    "  MOV (R0), (SP)+"
            };
            helper.checkCodeGen(testData, expected);
        }

        @Test
        public void factorAmp() throws FatalErrorException {
            CodeGenTestHelper<FactorAMP> helper = new CodeGenTestHelper<>(FactorAMP.class);
            String testData = "&1";
            String[] expected = {
                    "  MOV #1, (SP)+"
            };
            helper.checkCodeGen(testData, expected);
        }
    }

    public static class ConditionNodeTest {
        @Test
        public void conditionBlock() throws FatalErrorException {
            CodeGenTestHelper<ConditionBlock> helper = new CodeGenTestHelper<>(ConditionBlock.class);
            String testData = "(true)";
            String[] expected = {
                    "  MOV #0x0001, (SP)+"
            };
            helper.checkCodeGen(testData, expected);
        }

        @Test
        public void conditionFactor() throws FatalErrorException {
            CodeGenTestHelper<ConditionFactor> helper = new CodeGenTestHelper<>(ConditionFactor.class);
            String testData = "false";
            String[] expected = {
                    "  MOV #0x0000, (SP)+"
            };
            helper.checkCodeGen(testData, expected);
        }

        @Test
        public void conditionPrimary() throws FatalErrorException {
            CodeGenTestHelper<ConditionPrimary> helper = new CodeGenTestHelper<>(ConditionPrimary.class);
            String testData = "1 < 2";
            String[] expected = {
                    "  MOV #1, (SP)+",
                    "  MOV #2, (SP)+",
                    "  MOV -(SP), R0",
                    "  MOV -(SP), R1",
                    "  MOV #0x0001, R2",
                    "  CMP R0, R1",
                    "  BRN LT1",
                    "  CLR R2",
                    "LT1:",
                    "  MOV R2, (SP)+"
            };
            helper.checkCodeGen(testData, expected);
        }

        @Test
        public void conditionTerm() throws FatalErrorException {
            CodeGenTestHelper<ConditionTerm> helper = new CodeGenTestHelper<>(ConditionTerm.class);
            String testData = "true && false";
            String[] expected = {
                    "  MOV #0x0001, (SP)+",
                    "  MOV #0x0000, (SP)+",
                    "  MOV -(SP), R0",
                    "  MOV -(SP), R1",
                    "  AND R1, R0",
                    "  MOV R0, (SP)+"
            };
            helper.checkCodeGen(testData, expected);
        }

        @Test
        public void conditionNot() throws FatalErrorException {
            CodeGenTestHelper<ConditionNot> helper = new CodeGenTestHelper<>(ConditionNot.class);
            String testData = "!false";
            String[] expected = {
                    "  MOV #0x0000, (SP)+",
                    "  MOV -(SP), R0",
                    "  MOV #0x0001, R1",
                    "  CMP #0x0000, R0",
                    "  BRZ NOT1",
                    "  CLR R1",
                    "NOT1:",
                    "  MOV R1, (SP)+"
            };
            helper.checkCodeGen(testData, expected);
        }
    }

    public static class StatementNodeTest {
        @Test
        public void statementAssign() throws FatalErrorException {
            CodeGenTestHelper<Statement> helper = new CodeGenTestHelper<>(Statement.class);
            String testData = "i_a=1;";
            String[] expected = {
                    "  MOV #i_a, (SP)+",
                    "  MOV #1, (SP)+",
                    "  MOV -(SP), R1",
                    "  MOV -(SP), R0",
                    "  MOV R1, (R0)"
            };
            helper.checkCodeGen(testData, expected);
        }

        @Test
        public void statementBlock() throws FatalErrorException {
            CodeGenTestHelper<StatementBlock> helper = new CodeGenTestHelper<>(StatementBlock.class);
            String testData = "{ i_a=1; }";
            String[] expected = {
                    "  MOV #i_a, (SP)+",
                    "  MOV #1, (SP)+",
                    "  MOV -(SP), R1",
                    "  MOV -(SP), R0",
                    "  MOV R1, (R0)"
            };
            helper.checkCodeGen(testData, expected);
        }
    }

    public static class DeclarationNodeTest {
        @Test
        public void declItem() throws FatalErrorException {
            CodeGenTestHelper<DeclItem> helper = new CodeGenTestHelper<>(DeclItem.class);
            String testData = "x";
            String[] expected = {
                    "x: .word 0"
            };
            helper.checkCodeGen(testData, expected);
        }

        @Test
        public void constItem() throws FatalErrorException {
            CodeGenTestHelper<ConstItem> helper = new CodeGenTestHelper<>(ConstItem.class);
            String testData = "c=1";
            String[] expected = {
                    "c: .word 1"
            };
            helper.checkCodeGen(testData, expected);
        }

        @Test
        public void intDecl() throws FatalErrorException {
            CodeGenTestHelper<IntDecl> helper = new CodeGenTestHelper<>(IntDecl.class);
            String testData = "int x;";
            String[] expected = {
                    "x: .word 0"
            };
            helper.checkCodeGen(testData, expected);
        }

        @Test
        public void constDecl() throws FatalErrorException {
            CodeGenTestHelper<ConstDecl> helper = new CodeGenTestHelper<>(ConstDecl.class);
            String testData = "const int c=1;";
            String[] expected = {
                    "c: .word 1"
            };
            helper.checkCodeGen(testData, expected);
        }

        @Test
        public void declaration() throws FatalErrorException {
            CodeGenTestHelper<Declaration> helper = new CodeGenTestHelper<>(Declaration.class);
            String testData = "int x;";
            String[] expected = {
                    "x: .word 0"
            };
            helper.checkCodeGen(testData, expected);
        }
    }

    public static class ProgramDeclTest {
        @Ignore
        @Test
        public void programWithDeclarationAndStatements() throws FatalErrorException {
            CodeGenTestHelper<Program> helper = new CodeGenTestHelper<>(Program.class);
            String testData = """
                    int a, *b, c[10], *d[10];
                    const int e=10, *f=&30;
                    a = 10;
                    *b = 3;
                    b = &a;
                    *b = 4;
                    c[9]=10;
                    *d[0]=10;
                    """;
            String[] expected = {
                    "  .=0x0100",
                    "  JMP __START",
                    "i_a: .word 100",
                    "i_b: .word 200",
                    "i_c: .word 250",
                    "ip_d: .word 0x0103",
                    "ip_e: .word 0x0109",
                    "ia_f: .blkw 4",
                    "ipa_g: .blkw 4",
                    "c_h: .word 400",
                    "a: .word 0",
                    "b: .word 0",
                    "c: .blkw 10",
                    "d: .blkw 10",
                    "e: .word 10",
                    "f: .word 30",
                    "__START:",
                    "  MOV #0x1000, SP",
                    "  MOV #a, (SP)+",
                    "  MOV #10, (SP)+",
                    "  MOV -(SP), R1",
                    "  MOV -(SP), R0",
                    "  MOV R1, (R0)",
                    "  MOV #b, (SP)+",
                    "  MOV -(SP), R0",
                    "  MOV (R0), (SP)+",
                    "  MOV #3, (SP)+",
                    "  MOV -(SP), R1",
                    "  MOV -(SP), R0",
                    "  MOV R1, (R0)",
                    "  MOV #b, (SP)+",
                    "  MOV #a, (SP)+",
                    "  MOV -(SP), R1",
                    "  MOV -(SP), R0",
                    "  MOV R1, (R0)",
                    "  MOV #b, (SP)+",
                    "  MOV -(SP), R0",
                    "  MOV (R0), (SP)+",
                    "  MOV #4, (SP)+",
                    "  MOV -(SP), R1",
                    "  MOV -(SP), R0",
                    "  MOV R1, (R0)",
                    "  MOV #c, (SP)+",
                    "  MOV #9, (SP)+",
                    "  MOV -(SP), R0",
                    "  MOV -(SP), R1",
                    "  ADD R1, R0",
                    "  MOV R0, (SP)+",
                    "  MOV #10, (SP)+",
                    "  MOV -(SP), R1",
                    "  MOV -(SP), R0",
                    "  MOV R1, (R0)",
                    "  MOV #d, (SP)+",
                    "  MOV #0, (SP)+",
                    "  MOV -(SP), R0",
                    "  MOV -(SP), R1",
                    "  ADD R1, R0",
                    "  MOV R0, (SP)+",
                    "  MOV -(SP), R0",
                    "  MOV (R0), (SP)+",
                    "  MOV #10, (SP)+",
                    "  MOV -(SP), R1",
                    "  MOV -(SP), R0",
                    "  MOV R1, (R0)",
                    "  HLT",
                    "  .end"
            };
            helper.checkCodeGen(testData, expected);
        }
    }
}
