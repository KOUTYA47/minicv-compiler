package lang.c.parse;

import org.junit.Test;
import org.junit.experimental.runners.Enclosed;
import org.junit.runner.RunWith;

import lang.FatalErrorException;
import lang.c.CType;
import lang.c.testhelpter.SemanticCheckTestHelper;
import lang.c.testhelpter.TestDataAndCTypeAndConstant;
import lang.c.testhelpter.TestDataAndErrMessage;

@RunWith(Enclosed.class)
public class T08_41SemanticCheckTypeTest {

    public static class ConditionTypeTest {
        SemanticCheckTestHelper<Condition> helper = new SemanticCheckTestHelper<>(Condition.class);

        @Test
        public void boolResultAndConstantFlag() throws FatalErrorException {
            TestDataAndCTypeAndConstant[] cases = {
                    new TestDataAndCTypeAndConstant("true || false",      CType.T_bool, true),
                    new TestDataAndCTypeAndConstant("!(false && true)",   CType.T_bool, true),
                    new TestDataAndCTypeAndConstant("i_a == i_b",         CType.T_bool, true),
                    new TestDataAndCTypeAndConstant("i_a < i_b || true",  CType.T_bool, true)
            };
            helper.typeAndConstantListTest(cases);
        }
    }
}
