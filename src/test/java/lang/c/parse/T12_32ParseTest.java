package lang.c.parse;

import org.junit.Test;
import org.junit.experimental.runners.Enclosed;
import org.junit.runner.RunWith;

import lang.FatalErrorException;
import lang.c.testhelpter.ParseTestHelper;
import lang.c.testhelpter.TestDataAndErrMessage;

@RunWith(Enclosed.class)
public class T12_32ParseTest {

    public static class DeclItemTest {
        ParseTestHelper<DeclItem> helper = new ParseTestHelper<>(DeclItem.class);

        @Test
        public void accept() throws FatalErrorException {
            String[] ok = {
                    "f()",
                    "*p()",
                    "a",
                    "b[3]",
            };
            helper.parseAcceptListTest(ok);
        }

        @Test
        public void recoverable() throws FatalErrorException {
            TestDataAndErrMessage[] ng = {
                    new TestDataAndErrMessage("f(", "'(' の後ろは ')' が必要です"),
                    new TestDataAndErrMessage("*()", "'*' の後ろは Ident が必要です"),
                    new TestDataAndErrMessage("a[", "'[' の後ろは Number が必要です"),
                    new TestDataAndErrMessage("a[1", "Number の後ろは ']' が必要です"),
            };
            helper.throwsRejectListTest(ng);
        }
    }

    public static class VoidDeclTest {
        ParseTestHelper<VoidDecl> helper = new ParseTestHelper<>(VoidDecl.class);

        @Test
        public void accept() throws FatalErrorException {
            String[] ok = {
                    "void f();",
                    "void f(), g();",
            };
            helper.parseAcceptListTest(ok);
        }

        @Test
        public void recoverable() throws FatalErrorException {
            TestDataAndErrMessage[] ng = {
                    new TestDataAndErrMessage("void ;", "'void' の後ろは Ident が必要です"),
                    new TestDataAndErrMessage("void f;", "Ident の後ろは '(' が必要です"),
                    new TestDataAndErrMessage("void f(),;", "'void' の後ろは Ident が必要です"),
                    new TestDataAndErrMessage("void f(", "'(' の後ろは ')' が必要です"),
                    new TestDataAndErrMessage("void f()", "';' が見つかりませんでした"),
            };
            helper.throwsRejectListTest(ng);
        }
    }

    public static class FunctionTest {
        ParseTestHelper<Function> helper = new ParseTestHelper<>(Function.class);

        @Test
        public void accept() throws FatalErrorException {
            String[] ok = {
                    "func int f(){ return 1; }",
                    "func int *p(){ return &1; }",
                    "func void g(){ return; }",
            };
            helper.parseAcceptListTest(ok);
        }

        @Test
        public void recoverable() throws FatalErrorException {
            TestDataAndErrMessage[] ng = {
                    new TestDataAndErrMessage("func int (){ }", "型の後ろは Ident が必要です"),
                    new TestDataAndErrMessage("func int *(){ }", "型の後ろは Ident が必要です"),
                    new TestDataAndErrMessage("func int f( { }", "'(' の後ろは ')' が必要です"),
                    new TestDataAndErrMessage("func int f { }", "Ident の後ろは '(' が必要です"),
                    new TestDataAndErrMessage("func int f()", "')' の後ろは DeclBlock が必要です"),
                    new TestDataAndErrMessage("func f(){ }", "'func' の後ろは 'int' か 'void' が必要です"),
            };
            helper.throwsRejectListTest(ng);
        }
    }

    public static class CallTest {
        ParseTestHelper<Call> helper = new ParseTestHelper<>(Call.class);

        @Test
        public void accept() throws FatalErrorException {
            String[] ok = {
                    "()",
            };
            helper.parseAcceptListTest(ok);
        }

        @Test
        public void recoverable() throws FatalErrorException {
            TestDataAndErrMessage[] ng = {
                    new TestDataAndErrMessage("(", "'(' の後ろは ')' が必要です"),
            };
            helper.throwsRejectListTest(ng);
        }
    }

    public static class StatementCallTest {
        ParseTestHelper<StatementCall> helper = new ParseTestHelper<>(StatementCall.class);

        @Test
        public void accept() throws FatalErrorException {
            String[] ok = {
                    "call f();",
            };
            helper.parseAcceptListTest(ok);
        }

        @Test
        public void recoverable() throws FatalErrorException {
            TestDataAndErrMessage[] ng = {
                    new TestDataAndErrMessage("call ;", "'call' の後ろは Ident が必要です"),
                    new TestDataAndErrMessage("call f(", "'(' の後ろは ')' が必要です"),
                    new TestDataAndErrMessage("call f()", "';' が見つかりませんでした"),
                    // new TestDataAndErrMessage("call f", "Ident の後ろは '(' が必要です"),
            };
            helper.throwsRejectListTest(ng);
        }
    }

    public static class StatementReturnTest {
        ParseTestHelper<StatementReturn> helper = new ParseTestHelper<>(StatementReturn.class);

        @Test
        public void accept() throws FatalErrorException {
            String[] ok = {
                    "return;",
                    "return 1;",
            };
            helper.parseAcceptListTest(ok);
        }

        @Test
        public void recoverable() throws FatalErrorException {
            TestDataAndErrMessage[] ng = {
                    new TestDataAndErrMessage("return", "';' が見つかりませんでした"),
            };
            helper.throwsRejectListTest(ng);
        }
    }

    public static class VariableCallTest {
        ParseTestHelper<Variable> helper = new ParseTestHelper<>(Variable.class);

        @Test
        public void accept() throws FatalErrorException {
            String[] ok = {
                    "f()",
                    "g()",
            };
            helper.parseAcceptListTest(ok);
        }

        @Test
        public void recoverable() throws FatalErrorException {
            TestDataAndErrMessage[] ng = {
                    new TestDataAndErrMessage("f(", "'(' の後ろは ')' が必要です"),
            };
            helper.throwsRejectListTest(ng);
        }
    }

    public static class ProgramTest {
        ParseTestHelper<Program> helper = new ParseTestHelper<>(Program.class);

        @Test
        public void accept() throws FatalErrorException {
            String[] ok = {
                    "void f(); func void f(){ return; }",
                    "int f(); func int f(){ return 1; } func void g(){ return; }",
            };
            helper.parseAcceptListTest(ok);
        }
    }
}
