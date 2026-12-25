package lang.c.parse;

import org.junit.Test;
import org.junit.experimental.runners.Enclosed;
import org.junit.runner.RunWith;

import lang.FatalErrorException;
import lang.c.testhelpter.ParseTestHelper;
import lang.c.testhelpter.TestDataAndErrMessage;

@RunWith(Enclosed.class)
public class T11_32ParseTest {

    public static class DeclBlockTest {
        ParseTestHelper<DeclBlock> helper = new ParseTestHelper<>(DeclBlock.class);

        @Test
        public void accept() throws FatalErrorException {
            String[] ok = {
                    "{ }",
                    "{ int a; }",
                    "{ int a; int b; }",
                    "{ const int c=5; }",
                    "{ int a; const int c=2; a=c; }",
                    "{ int a; input a; output a; }",
                    "{ int a; if(true) a=2; else a=3; }",
                    "{ int a; while(true) a=4; }",
                    "{ int a; { a=1; } }",
            };
            helper.parseAcceptListTest(ok);
        }

        @Test
        public void reject() throws FatalErrorException {
            TestDataAndErrMessage[] ng = {
                    new TestDataAndErrMessage("{ int a; a=1;", "DeclBlock の終端は '}' が必要です"),
            };
            helper.parseRejectListTest(ng);
        }

        @Test
        public void recoverable() throws FatalErrorException {
            TestDataAndErrMessage[] ng = {

                    new TestDataAndErrMessage("{ int ; }", "'int' の後ろは DeclItem が必要です"),
                    new TestDataAndErrMessage("{ const int ; }", "'int' の後ろは ConstItem が必要です"),
                    new TestDataAndErrMessage("{ int a; a=; }", "'=' の後ろは Expression が必要です"),
                    new TestDataAndErrMessage("{ int a; a=1 }", "';' が見つかりませんでした"),
                    new TestDataAndErrMessage("{ int a; int a; }", "既に宣言されています"),
                    new TestDataAndErrMessage("{ const int c=1; const int c=2; }", "既に宣言されています"),
            };
            helper.throwsRejectListTest(ng);
        }
    }

    public static class ProgramTest {
        ParseTestHelper<Program> helper = new ParseTestHelper<>(Program.class);

        @Test
        public void accept() throws FatalErrorException {
            String[] ok = {
                    "{ int a; }",
                    "int g; { int a; a=1; }",
                    "int g; { int a; } { int b; b=2; }",
                    "int g; {int a;} {int a;}",
            };
            helper.parseAcceptListTest(ok);
        }

        @Test
        public void reject() throws FatalErrorException {
            TestDataAndErrMessage[] ng = {
                    new TestDataAndErrMessage("{int a;}{a=1;}", "識別子 'a' は宣言されていません"),
            };
            helper.throwsRejectListTest(ng);
        }
    }
}
