package lang.c.parse;

import org.junit.Ignore;
import org.junit.Test;
import org.junit.experimental.runners.Enclosed;
import org.junit.experimental.theories.suppliers.TestedOn;
import org.junit.runner.RunWith;

import lang.FatalErrorException;
import lang.c.testhelpter.ParseTestHelper;
import lang.c.testhelpter.TestDataAndErrMessage;

@RunWith(Enclosed.class)
public class T05_32ParseTest {

    public static class StatementAssignTest {
        ParseTestHelper<StatementAssign> StatementAssignHelper = new ParseTestHelper<StatementAssign>(
                StatementAssign.class);

        @Test
        public void trueTest() throws FatalErrorException {
            String[] testDataArr = {
                    "i_a = 0;",
                    "ip_d = &i_a;",
                    "*ip_d = 100;",
                    "ia_f[0] = 100;",
                    "ip_e = &ia_f[1];",
                    "ipa_g[2] = ip_d;",
                    "*ipa_g[2] = *ip_e;"
            };
            StatementAssignHelper.parseAcceptListTest(testDataArr);
        }

        @Ignore
        @Test
        public void falseTest() throws FatalErrorException {
            TestDataAndErrMessage[] arr = {
                    new TestDataAndErrMessage("i_a=0", "';' が見つかりませんでした"),
                    new TestDataAndErrMessage("i_a 0", "Primary の後ろは '=' が必要です"),
                    new TestDataAndErrMessage("i_a=;", "'=' の後ろは Expression が必要です"),
            };
            StatementAssignHelper.parseRejectListTest(arr);
        }

        @Test
        public void falseTest1() throws FatalErrorException {
            TestDataAndErrMessage[] arr = {
                    new TestDataAndErrMessage("i_a=0", "';' が見つかりませんでした"),
                    new TestDataAndErrMessage("i_a 0", "Primary の後ろは '=' が必要です"),
                    new TestDataAndErrMessage("i_a=;", "'=' の後ろは Expression が必要です"),
            };
            StatementAssignHelper.throwsRejectListTest(arr);
        }
    }

    public static class StatementInputTest {
        ParseTestHelper<StatementInput> StatementInputHelper = new ParseTestHelper<StatementInput>(
                StatementInput.class);

        @Test
        public void trueTest() throws FatalErrorException {
            String[] testDataArr = {
                    "input i_a;",
                    "input ip_d;",
                    "input *ip_d;",
                    "input ia_f[0];",
                    "input ipa_g[2];",
                    "input *ipa_g[2];"
            };
            StatementInputHelper.parseAcceptListTest(testDataArr);
        }

        @Ignore
        @Test
        public void falseTest() throws FatalErrorException {
            TestDataAndErrMessage[] arr = {
                    new TestDataAndErrMessage("input ;", "'input' の後ろは Primary が必要です"),
                    new TestDataAndErrMessage("input 100;", "'input' の後ろは Primary が必要です"),
                    new TestDataAndErrMessage("input i", "'input' の末尾は ';' が必要です"),
            };
            StatementInputHelper.parseRejectListTest(arr);
        }

        @Test
        public void falseTest1() throws FatalErrorException {
            TestDataAndErrMessage[] arr = {
                    new TestDataAndErrMessage("input ;", "'input' の後ろは Primary が必要です"),
                    new TestDataAndErrMessage("input 100;", "'input' の後ろは Primary が必要です"),
                    new TestDataAndErrMessage("input i_a", "'input' の末尾は ';' が必要です"),
            };
            StatementInputHelper.throwsRejectListTest(arr);
        }
    }

    public static class StatementOutputTest {
        ParseTestHelper<StatementOutput> StatementOutputHelper = new ParseTestHelper<StatementOutput>(
                StatementOutput.class);

        @Test
        public void trueTest() throws FatalErrorException {
            String[] testDataArr = {
                    "output i_a;",
                    "output 200;",
                    "output &ip_d;",
                    "output ip_d;",
                    "output *ip_d;",
                    "output ia_f[0];",
                    "output &ia_f[1];",
                    "output &ipa_g[2];",
                    "output ipa_g[2];",
                    "output *ipa_g[2];"
            };
            StatementOutputHelper.parseAcceptListTest(testDataArr);
        }

        @Ignore
        @Test
        public void falseTest() throws FatalErrorException {
            TestDataAndErrMessage[] arr = {
                    new TestDataAndErrMessage("output ;", "'output' の後ろは Expression が必要です"),
                    new TestDataAndErrMessage("output 100", "'output' の末尾は ';' が必要です"),
            };
            StatementOutputHelper.parseRejectListTest(arr);
        }

        @Test
        public void falseTest1() throws FatalErrorException {
            TestDataAndErrMessage[] arr = {
                    new TestDataAndErrMessage("output ;", "'output' の後ろは Expression が必要です"),
                    new TestDataAndErrMessage("output 100", "'output' の末尾は ';' が必要です"),
            };
            StatementOutputHelper.throwsRejectListTest(arr);
        }

    }

    public static class ProgramTest {
        ParseTestHelper<Program> ProgramHelper = new ParseTestHelper<Program>(Program.class);

        @Ignore
        @Test
        public void trueTest() throws FatalErrorException {
            String program = "input i_a;\n" +
                    "i_b = *ip_d + i_a;\n" +
                    "output i_b;";
            ProgramHelper.parseAcceptTest(program);
        }

        @Ignore
        @Test
        public void falseTest() throws FatalErrorException {
            TestDataAndErrMessage[] arr = {
                    new TestDataAndErrMessage("input i_a;  ;  i_b = *ip_d + i_a;  output i_b;", "プログラムの最後にゴミがあります") // statement
                                                                                                                    // が検出
            };
            ProgramHelper.parseRejectListTest(arr);
        }

        @Ignore
        @Test
        public void falseTest1() throws FatalErrorException {
            TestDataAndErrMessage[] arr = {
                    new TestDataAndErrMessage("input i_a;  ;  i_b = *ip_d + i_a;  output i_b;",
                            "プログラム内に不要なトークンがあります（読み飛ばして続行）") // statement
                    // が検出
            };
            ProgramHelper.throwsRejectListTest(arr);
        }
    }
}