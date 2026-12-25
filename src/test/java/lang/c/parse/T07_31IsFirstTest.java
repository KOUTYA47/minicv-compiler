package lang.c.parse;

import org.junit.Test;
import org.junit.experimental.runners.Enclosed;
import org.junit.runner.RunWith;

import lang.FatalErrorException;
import lang.c.testhelpter.IsFirstTestHelper;

@RunWith(Enclosed.class)
public class T07_31IsFirstTest {

    public static class StatementIfTest {
        IsFirstTestHelper<StatementIf> StatementIfHelper = new IsFirstTestHelper<StatementIf>(StatementIf.class);

        @Test
        public void trueTest() throws FatalErrorException {
            String[] testDataArr = { "if" };
            StatementIfHelper.trueListTest(testDataArr);
        }

        @Test
        public void falseTest() throws FatalErrorException {
            String[] testDataArr = { 
                "while"
            };
            StatementIfHelper.falseListTest(testDataArr);
        }
    }

    public static class StatementWhileTest {
        IsFirstTestHelper<StatementWhile> StatementWhileHelper = new IsFirstTestHelper<StatementWhile>(StatementWhile.class);

        @Test
        public void trueTest() throws FatalErrorException {
            String[] testDataArr = { "while" };
            StatementWhileHelper.trueListTest(testDataArr);
        }

        @Test
        public void falseTest() throws FatalErrorException {
            String[] testDataArr = { 
                "if"
            };
            StatementWhileHelper.falseListTest(testDataArr);
        }
    }

    public static class StatementBlockTest {
        IsFirstTestHelper<StatementBlock> StatementBlockHelper = new IsFirstTestHelper<StatementBlock>(StatementBlock.class);

        @Test
        public void trueTest() throws FatalErrorException {
            String[] testDataArr = { "{ input i_variable; }" };
            StatementBlockHelper.trueListTest(testDataArr);
        }

        @Test
        public void falseTest() throws FatalErrorException {
            String[] testDataArr = { 
                "input i_variable;"
            };
            StatementBlockHelper.falseListTest(testDataArr);
        }
    }

    public static class ConditionBlockTest {
        IsFirstTestHelper<ConditionBlock> ConditionBlockHelper = new IsFirstTestHelper<ConditionBlock>(ConditionBlock.class);

        @Test
        public void trueTest() throws FatalErrorException {
            String[] testDataArr = { "( i_a==1 )","( (i_a==1 ))" };
            ConditionBlockHelper.trueListTest(testDataArr);
        }

        @Test
        public void falseTest() throws FatalErrorException {
            String[] testDataArr = { 
                "i_a == 1"
            };
            ConditionBlockHelper.falseListTest(testDataArr);
        }
    }
}