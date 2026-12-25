package lang.c.parse;

import org.junit.Test;
import org.junit.experimental.runners.Enclosed;
import org.junit.runner.RunWith;

import lang.FatalErrorException;
import lang.c.testhelpter.CodeGenTestHelper;

@RunWith(Enclosed.class)
public class T08_51CodeGenTest {

    public static class ConditionCodeGenTest {
        CodeGenTestHelper<Condition> helper = new CodeGenTestHelper<>(Condition.class);

        @Test
        public void orTest() throws FatalErrorException {
            String testData = "true || false";
            String expected = """
                        MOV #0x0001, (SP)+
                        MOV #0x0000, (SP)+
                        MOV -(SP), R0
                        MOV -(SP), R1
                        OR R1, R0
                        MOV R0, (SP)+
                    """;
            helper.checkCodeGen(testData, expected);
        }

        @Test
        public void andTest() throws FatalErrorException {
            String testData = "true && false";
            String expected = """
                        MOV #0x0001, (SP)+
                        MOV #0x0000, (SP)+
                        MOV -(SP), R0
                        MOV -(SP), R1
                        AND R1, R0
                        MOV R0, (SP)+
                    """;
            helper.checkCodeGen(testData, expected);
        }

        @Test
        public void notTest() throws FatalErrorException {
            String testData = "!false";
            String expected = """
                        MOV #0x0000, (SP)+
                        MOV -(SP), R0
                        MOV #0x0001, R1
                        CMP #0x0000, R0
                        BRZ NOT1
                        CLR R1
                    NOT1:
                        MOV R1, (SP)+
                    """;
            helper.checkCodeGen(testData, expected);
        }

        @Test
        public void Test1() throws FatalErrorException {
            String testData = "i_a<=70 && i_a > 50 || !false";
            String expected = """
                        MOV #i_a, (SP)+ ; Ident
                        MOV -(SP), R0   ; AddressToValue
                        MOV (R0), (SP)+ ; AddressToValue
                        MOV #70, (SP)+  ; Number: 数を積む
                        MOV -(SP), R0   ; ConditionLE
                        MOV -(SP), R1   ; ConditionLE
                        MOV #0x0001,R2  ; ConditionLE
                        CMP R0, R1      ; ConditionLE
                        BRN LE1         ; ConditionLE
                        BRZ LE1         ; ConditionLE
                        CLR R2          ; ConditionLE
                    LE1:                ; ConditionLE
                        MOV R2, (SP)+   ; ConditionLE
                        MOV #i_a, (SP)+ ; Ident: 数を積む
                        MOV -(SP), R0   ; AddressToValue
                        MOV (R0), (SP)+ ; AddressToValue
                        MOV #50, (SP)+  ; Number: 数を積む
                        MOV -(SP), R0   ; ConditionGT
                        MOV -(SP), R1   ; ConditionGT
                        MOV #0x0001,R2  ; ConditionGT
                        CMP R1, R0      ; ConditionGT
                        BRN GT1         ; ConditionGT
                        CLR R2          ; ConditionGT
                    GT1:                ; ConditionGT
                        MOV R2, (SP)+   ; ConditionGT
                        MOV -(SP), R0   ; ConditionAnd
                        MOV -(SP), R1   ; ConditionAnd
                        AND R1, R0      ; ConditionAnd
                        MOV R0, (SP)+   ; ConditionAnd
                        MOV #0x0000, (SP)+      ; ConditionFactor
                        MOV -(SP), R0   ; ConditionNot
                        MOV #0x0001, R1 ; ConditionNot
                        CMP #0x0000, R0 ; ConditionNot
                        BRZ NOT1        ; ConditionNot
                        CLR R1          ; ConditionNot
                    NOT1:               ; ConditionNot
                        MOV R1, (SP)+   ; ConditionNot
                        MOV -(SP), R0   ; ConditionOr
                        MOV -(SP), R1   ; ConditionOr
                        OR R1, R0       ; ConditionOr
                        MOV R0, (SP)+   ; ConditionOr
                    """;
            helper.checkCodeGen(testData, expected);
        }

        @Test
        public void Test2() throws FatalErrorException {
            String testData = "!(i_a<=70 || i_a > 50) && !false";
            String expected = """
                            MOV #i_a, (SP)+ ; Ident: 数を積む
                        MOV -(SP), R0   ; AddressToValue
                        MOV (R0), (SP)+ ; AddressToValue
                        MOV #70, (SP)+  ; Number: 数を積む
                        MOV -(SP), R0   ; ConditionLE
                        MOV -(SP), R1   ; ConditionLE
                        MOV #0x0001,R2  ; ConditionLE
                        CMP R0, R1      ; ConditionLE
                        BRN LE1         ; ConditionLE
                        BRZ LE1         ; ConditionLE
                        CLR R2          ; ConditionLE
                    LE1:                   ; ConditionLE
                        MOV R2, (SP)+   ; ConditionLE
                        MOV #i_a, (SP)+ ; Ident: 数を積む
                        MOV -(SP), R0   ; AddressToValue
                        MOV (R0), (SP)+ ; AddressToValue
                        MOV #50, (SP)+  ; Number: 数を積む
                        MOV -(SP), R0   ; ConditionGT
                        MOV -(SP), R1   ; ConditionGT
                        MOV #0x0001,R2  ; ConditionGT
                        CMP R1, R0      ; ConditionGT
                        BRN GT1         ; ConditionGT
                        CLR R2          ; ConditionGT
                    GT1:                   ; ConditionGT
                        MOV R2, (SP)+   ; ConditionGT
                        MOV -(SP), R0   ; ConditionOr
                        MOV -(SP), R1   ; ConditionOr
                        OR R1, R0       ; ConditionOr
                        MOV R0, (SP)+   ; ConditionOr
                        MOV -(SP), R0   ; ConditionNot
                        MOV #0x0001, R1 ; ConditionNot
                        CMP #0x0000, R0 ; ConditionNot
                        BRZ NOT1        ; ConditionNot
                        CLR R1          ; ConditionNot
                    NOT1:                  ; ConditionNot
                        MOV R1, (SP)+   ; ConditionNot
                        MOV #0x0000, (SP)+      ; ConditionFactor
                        MOV -(SP), R0   ; ConditionNot
                        MOV #0x0001, R1 ; ConditionNot
                        CMP #0x0000, R0 ; ConditionNot
                        BRZ NOT2        ; ConditionNot
                        CLR R1          ; ConditionNot
                    NOT2:                  ; ConditionNot
                        MOV R1, (SP)+   ; ConditionNot
                        MOV -(SP), R0   ; ConditionAnd
                        MOV -(SP), R1   ; ConditionAnd
                        AND R1, R0      ; ConditionAnd
                        MOV R0, (SP)+   ; ConditionAnd
                    """;
            helper.checkCodeGen(testData, expected);
        }
    }
}
