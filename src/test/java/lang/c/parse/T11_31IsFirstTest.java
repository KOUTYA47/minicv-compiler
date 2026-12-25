package lang.c.parse;

import org.junit.Test;
import org.junit.experimental.runners.Enclosed;
import org.junit.runner.RunWith;

import lang.FatalErrorException;
import lang.c.testhelpter.IsFirstTestHelper;

@RunWith(Enclosed.class)
public class T11_31IsFirstTest {

    public static class DeclBlockTest {
        IsFirstTestHelper<DeclBlock> helper = new IsFirstTestHelper<>(DeclBlock.class);

        @Test
        public void trueTest() throws FatalErrorException {
            String[] testDataArr = {
                    "{",
                    "{}",
                    "{ }",
                    "{ int a; }",
                    "{ const int c=1; }",
                    "{ int a; a=1; }",
            };
            helper.trueListTest(testDataArr);
        }

        @Test
        public void falseTest() throws FatalErrorException {
            String[] testDataArr = {
                    "int a;",
                    "a=1;",
                    "}",
                    "if(1) a=1;",
            };
            helper.falseListTest(testDataArr);
        }
    }
}
