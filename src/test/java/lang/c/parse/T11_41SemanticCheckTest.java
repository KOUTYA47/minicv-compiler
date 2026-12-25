package lang.c.parse;

import org.junit.Ignore;
import org.junit.Test;
import org.junit.experimental.runners.Enclosed;
import org.junit.runner.RunWith;

import lang.FatalErrorException;
import lang.c.testhelpter.SemanticCheckTestHelper;
import lang.c.testhelpter.TestDataAndErrMessage;

@Ignore
@RunWith(Enclosed.class)
public class T11_41SemanticCheckTest {

    public static class ProgramLocalScopeTest {
        SemanticCheckTestHelper<Program> helper = new SemanticCheckTestHelper<>(Program.class);

        @Test
        public void accept() throws FatalErrorException {
            String[] ok = {
                    "{ int a; a=1; }",
                    "int a; { int a; a=1; }",
                    "int g; { g=2; }",
                    "{ int a; int b; a=b; }",
                    "{ const int c=1; }",
                    "{ int a; const int c=2; a=c; }",
                    "const int a = 1; {int a; a=1;}",
                    "int b;{const int b = 2;}{b=3;}",

            };
            helper.acceptListTest(ok);
        }

        @Test
        public void constAssignInLocal() throws FatalErrorException {
            TestDataAndErrMessage[] ng = {
                    new TestDataAndErrMessage("{ const int c=1; c=2; }", "定数には代入できません"),
                    new TestDataAndErrMessage("{ int a; const int c=1; c=a; }", "定数には代入できません"),
                    new TestDataAndErrMessage("const int a=1;{a=2;}", "定数には代入できません"),
            };
            helper.throwsListTest(ng);
        }

    }
}
