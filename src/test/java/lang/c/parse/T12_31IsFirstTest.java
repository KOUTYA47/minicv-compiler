package lang.c.parse;

import org.junit.Test;
import org.junit.experimental.runners.Enclosed;
import org.junit.runner.RunWith;

import lang.FatalErrorException;
import lang.c.testhelpter.IsFirstTestHelper;

@RunWith(Enclosed.class)
public class T12_31IsFirstTest {

    public static class FunctionTest {
        IsFirstTestHelper<Function> helper = new IsFirstTestHelper<>(Function.class);

        @Test
        public void trueTest() throws FatalErrorException {
            String[] ok = {
                    "func int f() { }",
                    "func void g() { return; }",
            };
            helper.trueListTest(ok);
        }

        @Test
        public void falseTest() throws FatalErrorException {
            String[] ng = {
                    "int f();",
                    "void f();",
                    "call f();",
                    "return;",
            };
            helper.falseListTest(ng);
        }
    }

    public static class VoidDeclTest {
        IsFirstTestHelper<VoidDecl> helper = new IsFirstTestHelper<>(VoidDecl.class);

        @Test
        public void trueTest() throws FatalErrorException {
            String[] ok = {
                    "void f();",
                    "void f(), g();",
            };
            helper.trueListTest(ok);
        }

        @Test
        public void falseTest() throws FatalErrorException {
            String[] ng = {
                    "int a;",
                    "const int c=1;",
                    "func void f() { }",
            };
            helper.falseListTest(ng);
        }
    }

    public static class StatementCallTest {
        IsFirstTestHelper<StatementCall> helper = new IsFirstTestHelper<>(StatementCall.class);

        @Test
        public void trueTest() throws FatalErrorException {
            String[] ok = {
                    "call f();",
            };
            helper.trueListTest(ok);
        }

        @Test
        public void falseTest() throws FatalErrorException {
            String[] ng = {
                    "f();",
                    "return;",
            };
            helper.falseListTest(ng);
        }
    }

    public static class StatementReturnTest {
        IsFirstTestHelper<StatementReturn> helper = new IsFirstTestHelper<>(StatementReturn.class);

        @Test
        public void trueTest() throws FatalErrorException {
            String[] ok = {
                    "return;",
                    "return 1;",
            };
            helper.trueListTest(ok);
        }

        @Test
        public void falseTest() throws FatalErrorException {
            String[] ng = {
                    "call f();",
                    "f();",
            };
            helper.falseListTest(ng);
        }
    }

    public static class DeclarationIsFirstTest {
        IsFirstTestHelper<Declaration> helper = new IsFirstTestHelper<Declaration>(Declaration.class);

        @Test
        public void accept() throws FatalErrorException {
            String[] ok = {
                    "int", // TK_INT
                    "const", // TK_CONST
                    "void", // TK_VOID
            };
            helper.trueListTest(ok);
        }

        @Test
        public void reject() throws FatalErrorException {
            String[] ng = {
                    "a = 30", // IDENT
                    "10", // 数字
                    ";", // セミコロン
                    ",", // カンマ
                    "(", // (
                    ")",
                    "=",
                    ",",
                    "&", // &
                    "" // EOF 即
            };
            helper.falseListTest(ng);
        }
    }

    public static class CallTest {
        IsFirstTestHelper<Call> helper = new IsFirstTestHelper<Call>(Call.class);

        @Test
        public void accept() throws FatalErrorException {
            String[] ok = {
                    "()", // TK_INT
                    "(", // TK_CONST
            };
            helper.trueListTest(ok);
        }

        @Test
        public void reject() throws FatalErrorException {
            String[] ng = {
                    "a = 30", // IDENT
                    "10", // 数字
                    ";", // セミコロン
                    ",", // カンマ
                    ")",
                    "=",
                    ",",
                    "&", // &
                    "", // EOF 即
                    "void",
                    "int",
                    "func",
                    "const",
            };
            helper.falseListTest(ng);
        }
    }

    public static class statementTest {
        IsFirstTestHelper<Statement> helper = new IsFirstTestHelper<Statement>(Statement.class);

        @Test
        public void accept() throws FatalErrorException {
            String[] ok = {
                    "call", // TK_INT
                    "return", // TK_CONST
            };
            helper.trueListTest(ok);
        }

        @Test
        public void reject() throws FatalErrorException {
            String[] ng = {
                    "10", // 数字
                    ";", // セミコロン
                    ",", // カンマ
                    ")",
                    "=",
                    ",",
                    "&", // &
                    "", // EOF 即
                    "void",
                    "int",
                    "func",
                    "const",
            };
            helper.falseListTest(ng);
        }
    }
}
