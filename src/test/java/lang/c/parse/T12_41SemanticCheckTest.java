package lang.c.parse;

import org.junit.Test;
import org.junit.experimental.runners.Enclosed;
import org.junit.runner.RunWith;

import lang.FatalErrorException;
import lang.c.testhelpter.SemanticCheckTestHelper;
import lang.c.testhelpter.TestDataAndErrMessage;

@RunWith(Enclosed.class)
public class T12_41SemanticCheckTest {

        public static class ProgramFunctionTest {
                SemanticCheckTestHelper<Program> helper = new SemanticCheckTestHelper<>(Program.class);

                @Test
                public void accept() throws FatalErrorException {
                        String[] ok = {
                                        "void f(); func void f(){ return; } func void main(){ return; }",
                                        "int f(); func int f(){ return 1; } func void main(){ return; }",
                                        "int *f(); func int *f(){ return &1; } func void main(){ return; }",
                                        "void f(); func void f(){ call f(); return; } func void main(){ return; }",
                                        "int f(); func int f(){ return 1; } func void g(){ call f(); return; } func void main(){ return; }",
                        };
                        helper.acceptListTest(ok);
                }

                @Test
                public void recoverable() throws FatalErrorException {
                        TestDataAndErrMessage[] ng = {
                                        new TestDataAndErrMessage(
                                                        "func int f(){ return g(); } func int g(){ return 1; } func void main(){ return; }",
                                                        "識別子 'g' は宣言されていません"),
                                        new TestDataAndErrMessage(
                                                        "func void g(){ call f(); return; } func int f(){ return 1; } func void main(){ return; }",
                                                        "識別子 'f' は宣言されていません"),
                                        new TestDataAndErrMessage(
                                                        "int f(); func void f(){ return; } func void main(){ return; }",
                                                        "宣言と定義の型が一致しません"),
                                        new TestDataAndErrMessage(
                                                        "int *f(); func int f(){ return 1; } func void main(){ return; }",
                                                        "宣言と定義の型が一致しません"),
                                        new TestDataAndErrMessage(
                                                        "void f(); func void f(){ return 1; } func void main(){ return; }",
                                                        "void 関数で値を返せません"),
                                        new TestDataAndErrMessage(
                                                        "int f(); func int f(){ int a; a=1; } func void main(){ return; }",
                                                        "return がありません"),
                                        new TestDataAndErrMessage(
                                                        "int *f(); func int *f(){ return 1; } func void main(){ return; }",
                                                        "return の型が一致しません"),
                                        new TestDataAndErrMessage(
                                                        "void f(); func void f(){ return; } func int g(){ return f(); } func void main(){ return; }",
                                                        "void 関数を式に使えません"),
                                        new TestDataAndErrMessage(
                                                        "int f(); func int f(){ return 1; } func void g(){ f()=3; return; } func void main(){ return; }",
                                                        "関数呼び出しは左辺に使えません"),
                        };
                        helper.throwsListTest(ng);
                }
        }
}
