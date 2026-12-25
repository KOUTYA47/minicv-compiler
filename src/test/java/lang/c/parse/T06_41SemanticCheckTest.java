package lang.c.parse;

import org.junit.Ignore;
import org.junit.Test;
import org.junit.experimental.runners.Enclosed;
import org.junit.runner.RunWith;

import lang.FatalErrorException;
import lang.c.CType;
import lang.c.testhelpter.SemanticCheckTestHelper;
// import lang.c.testhelpter.TestDataAndCType;
import lang.c.testhelpter.TestDataAndCTypeAndConstant;
import lang.c.testhelpter.TestDataAndErrMessage;

@RunWith(Enclosed.class)
public class T06_41SemanticCheckTest {
    public static class ConditionTest {
        SemanticCheckTestHelper<Condition> ConditionHelper = new SemanticCheckTestHelper<Condition>(Condition.class);

        @Test
        public void trueTest() throws FatalErrorException {
            String[] testDataArr = {
                    "true",
                    "false",
                    "10<i_a",
                    "ia_f[0]<=i_b",
                    "i_b>*ip_d",
                    "i_c>=ia_f[3]",
                    "*ip_e==*ipa_g[0]",
                    "200!=100"
            };
            ConditionHelper.acceptListTest(testDataArr);
        }

        @Test
        public void typeTest() throws FatalErrorException {
            TestDataAndCTypeAndConstant[] ttList = {
                    new TestDataAndCTypeAndConstant("true", CType.T_bool, true),
                    new TestDataAndCTypeAndConstant("false", CType.T_bool, true),
                    new TestDataAndCTypeAndConstant("10<i_a", CType.T_bool, true),
                    new TestDataAndCTypeAndConstant("i_c>=ia_f[3]", CType.T_bool, true),
            };
            ConditionHelper.typeAndConstantListTest(ttList);
        }

        @Ignore
        @Test
        public void falseTest() throws FatalErrorException {
            TestDataAndErrMessage[] teList = {
                    new TestDataAndErrMessage("1 == &2", "左辺の型 [int] と右辺の型 [int*] が一致しないので比較できません"), // 不当
                    new TestDataAndErrMessage("1 < &2", "左辺の型 [int] と右辺の型 [int*] が一致しないので比較できません"), // 不当
                    new TestDataAndErrMessage("ip_a < 200", "左辺の型 [int*] と右辺の型 [int] が一致しないので比較できません"), // 不当
                    new TestDataAndErrMessage("*ipa_g[2] == ip_d", "左辺の型 [int] と右辺の型 [int*] が一致しないので比較できません"), // 不当
            };
            ConditionHelper.rejectListTest(teList);
        }

        @Test
        public void falseTest1() throws FatalErrorException {
            TestDataAndErrMessage[] teList = {
                    new TestDataAndErrMessage("1 == &2", "左辺の型 [int] と右辺の型 [int*] が一致しないので比較できません"), // 不当
                    new TestDataAndErrMessage("1 < &2", "左辺の型 [int] と右辺の型 [int*] が一致しないので比較できません"), // 不当
                    new TestDataAndErrMessage("ip_d < 200", "左辺の型 [int*] と右辺の型 [int] が一致しないので比較できません"), // 不当
                    new TestDataAndErrMessage("*ipa_g[2] == ip_d", "左辺の型 [int] と右辺の型 [int*] が一致しないので比較できません"), // 不当
            };
            ConditionHelper.throwsListTest(teList);
        }
    }

    public static class StatementInputTest {
        SemanticCheckTestHelper<StatementInput> StatementInputHelper = new SemanticCheckTestHelper<StatementInput>(
                StatementInput.class);

        @Test
        public void trueTest() throws FatalErrorException {
            String[] testDataArr = {
                    // (1) 整数型の扱い
                    "input i_a;", // 正当

                    // (2) ポインタ型の扱い
                    "input ip_d;", // 正当
                    "input *ip_e;", // 正当

                    // (3) 配列型の扱い
                    "input ia_f[10];", // 正当

                    // (4) ポインタ配列型の扱い
                    "input ipa_g[100];", // 正当
                    "input *ipa_g[10];", // 正当
            };
            StatementInputHelper.acceptListTest(testDataArr);
        }

        @Test
        public void falseTest() throws FatalErrorException {
            TestDataAndErrMessage[] teList = {
                    // (5) 定数には代入できないことの確認
                    new TestDataAndErrMessage("input c_h;", "定数には代入できません"), // 不当
            };
            StatementInputHelper.rejectListTest(teList);
        }
    }

    public static class StatementOutputTest {
        SemanticCheckTestHelper<StatementOutput> StatementOutputHelper = new SemanticCheckTestHelper<StatementOutput>(
                StatementOutput.class);

        @Test
        public void trueTest() throws FatalErrorException {
            String[] testDataArr = {
                    // (1) 整数型の扱い
                    "output i_a;", // 正当
                    "output &i_b;", // 正当
                    "output 100+200;", // 正当

                    // (2) ポインタ型の扱い
                    "output ip_d;", // 正当
                    "output *ip_e;", // 正当

                    // (3) 配列型の扱い
                    "output ia_f[10];", // 正当
                    "output &ia_f[10];", // 正当

                    // (4) ポインタ配列型の扱い
                    "output ipa_g[100];", // 正当
                    "output *ipa_g[200];", // 正当

                    // (5) 定数の扱い
                    "output c_h;", // 正当
            };
            StatementOutputHelper.acceptListTest(testDataArr);
        }
    }
}