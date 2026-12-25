package lang.c.parse;

import org.junit.Test;
import org.junit.experimental.runners.Enclosed;
import org.junit.runner.RunWith;

import lang.FatalErrorException;
import lang.c.testhelpter.ParseTestHelper;
import lang.c.testhelpter.ParseTestHelper2;
import lang.c.testhelpter.TestDataAndErrMessage;

@RunWith(Enclosed.class)
public class T06_32ParseTest {

    public static class ConditionLTTest {
        ParseTestHelper2<Expression, ConditionLT> ConditionLTHelper = new ParseTestHelper2<Expression, ConditionLT>(
                Expression.class, ConditionLT.class);

        @Test
        public void trueTest() throws FatalErrorException {
            String[] testDataArr = {
                    "10<i_c"
            };
            ConditionLTHelper.parseAcceptListTest(testDataArr);
        }

        @Test
        public void falseTest() throws FatalErrorException {
            TestDataAndErrMessage[] arr = {
                    new TestDataAndErrMessage("10<###", "'<' の後ろは Expression が必要です"),
            };
            ConditionLTHelper.parseRejectListTest(arr);
        }
    }

    public static class ConditionLETest {
        ParseTestHelper2<Expression, ConditionLE> ConditionLEHelper = new ParseTestHelper2<Expression, ConditionLE>(
                Expression.class, ConditionLE.class);

        @Test
        public void trueTest() throws FatalErrorException {
            String[] testDataArr = {
                    "10<=i_c"
            };
            ConditionLEHelper.parseAcceptListTest(testDataArr);
        }

        @Test
        public void falseTest() throws FatalErrorException {
            TestDataAndErrMessage[] arr = {
                    new TestDataAndErrMessage("10<=###", "'<=' の後ろは Expression が必要です"),
            };
            ConditionLEHelper.parseRejectListTest(arr);
        }
    }

    public static class ConditionGTTest {
        ParseTestHelper2<Expression, ConditionGT> ConditionGTHelper = new ParseTestHelper2<Expression, ConditionGT>(
                Expression.class, ConditionGT.class);

        @Test
        public void trueTest() throws FatalErrorException {
            String[] testDataArr = {
                    "10>i_c"
            };
            ConditionGTHelper.parseAcceptListTest(testDataArr);
        }

        @Test
        public void falseTest() throws FatalErrorException {
            TestDataAndErrMessage[] arr = {
                    new TestDataAndErrMessage("10>###", "'>' の後ろは Expression が必要です"),
            };
            ConditionGTHelper.parseRejectListTest(arr);
        }
    }

    public static class ConditionGETest {
        ParseTestHelper2<Expression, ConditionGE> ConditionGEHelper = new ParseTestHelper2<Expression, ConditionGE>(
                Expression.class, ConditionGE.class);

        @Test
        public void trueTest() throws FatalErrorException {
            String[] testDataArr = {
                    "10>=i_c"
            };
            ConditionGEHelper.parseAcceptListTest(testDataArr);
        }

        @Test
        public void falseTest() throws FatalErrorException {
            TestDataAndErrMessage[] arr = {
                    new TestDataAndErrMessage("10>=###", "'>=' の後ろは Expression が必要です"),
            };
            ConditionGEHelper.parseRejectListTest(arr);
        }
    }

    public static class ConditionEQTest {
        ParseTestHelper2<Expression, ConditionEQ> ConditionEQHelper = new ParseTestHelper2<Expression, ConditionEQ>(
                Expression.class, ConditionEQ.class);

        @Test
        public void trueTest() throws FatalErrorException {
            String[] testDataArr = {
                    "10==i_c"
            };
            ConditionEQHelper.parseAcceptListTest(testDataArr);
        }

        @Test
        public void falseTest() throws FatalErrorException {
            TestDataAndErrMessage[] arr = {
                    new TestDataAndErrMessage("10==###", "'==' の後ろは Expression が必要です"),
            };
            ConditionEQHelper.parseRejectListTest(arr);
        }
    }

    public static class ConditionNETest {
        ParseTestHelper2<Expression, ConditionNE> ConditionNEHelper = new ParseTestHelper2<Expression, ConditionNE>(
                Expression.class, ConditionNE.class);

        @Test
        public void trueTest() throws FatalErrorException {
            String[] testDataArr = {
                    "10!=i_c"
            };
            ConditionNEHelper.parseAcceptListTest(testDataArr);
        }

        @Test
        public void falseTest() throws FatalErrorException {
            TestDataAndErrMessage[] arr = {
                    new TestDataAndErrMessage("10!=###", "'!=' の後ろは Expression が必要です"),
            };
            ConditionNEHelper.parseRejectListTest(arr);
        }
    }

    public static class ConditionTest {
        ParseTestHelper<Condition> ConditionHelper = new ParseTestHelper<Condition>(Condition.class);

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
            ConditionHelper.parseAcceptListTest(testDataArr);
        }

        @Test
        public void falseTest() throws FatalErrorException {
            TestDataAndErrMessage[] arr = {
                    new TestDataAndErrMessage("10<","'<' の後ろは Expression が必要です"),
                    new TestDataAndErrMessage("ia_f[0]<=###","'<=' の後ろは Expression が必要です"),
                    new TestDataAndErrMessage("i_b>//","'>' の後ろは Expression が必要です"),
                    new TestDataAndErrMessage("i_c>=|||","'>=' の後ろは Expression が必要です"),
                    new TestDataAndErrMessage("*ip_e==%%%","'==' の後ろは Expression が必要です"),
                    new TestDataAndErrMessage("200!=","'!=' の後ろは Expression が必要です"),
            };
            ConditionHelper.parseRejectListTest(arr);
        }
    }
}