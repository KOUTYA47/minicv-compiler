package lang.c.parse;

import org.junit.Ignore;
import org.junit.Test;
import org.junit.experimental.runners.Enclosed;
import org.junit.runner.RunWith;

import lang.FatalErrorException;
import lang.c.testhelpter.IsFirstTestHelper;

@RunWith(Enclosed.class)
public class T02_31IsFirstTest {

    

    public static class FactorAMPTest {
        IsFirstTestHelper<FactorAMP> factorAMPHelper = new IsFirstTestHelper<FactorAMP>(FactorAMP.class);
        @Test
        public void trueTest() throws FatalErrorException {
            factorAMPHelper.test("&100",true);
            factorAMPHelper.test("&",true);
        }

        @Test
        public void falseTest() throws FatalErrorException {
            factorAMPHelper.test("-100",false);
            factorAMPHelper.test("20",false);
        }
    }

    public static class ExpressionTest {
        IsFirstTestHelper<Expression> expressionHelper = new IsFirstTestHelper<Expression>(Expression.class);

        @Test
        public void expression() throws FatalErrorException {
            String[] testDataArr = { "13", "11+2" };
            expressionHelper.trueListTest(testDataArr);
        }
        @Ignore
        @Test
        public void expressionFail() throws FatalErrorException {
            String[] testDataArr = { "+2", "=" };
            expressionHelper.falseListTest(testDataArr);
        }
    }

    public static class ProgramTest {
        IsFirstTestHelper<Program> programHelper = new IsFirstTestHelper<Program>(Program.class);
        @Ignore
        @Test
        public void program() throws FatalErrorException {
            String[] testDataArr = { "13", "11+2" };
            programHelper.trueListTest(testDataArr);
        }

        @Ignore
        @Test
        public void programFail() throws FatalErrorException {
            String[] testDataArr = { "+2", "=" };
            programHelper.falseListTest(testDataArr);
        }
    }
}
