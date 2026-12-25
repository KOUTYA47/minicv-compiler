package lang.c.parse;

import org.junit.Ignore;
import org.junit.Test;
import org.junit.experimental.runners.Enclosed;
import org.junit.runner.RunWith;

import lang.FatalErrorException;
import lang.c.testhelpter.ParseTestHelper;
import lang.c.testhelpter.ParseTestHelper2;
import lang.c.testhelpter.TestDataAndErrMessage;

@RunWith(Enclosed.class)
public class T10_32ParseTest {

    public static class ConstItemTest {
        ParseTestHelper<ConstItem> helper = new ParseTestHelper<ConstItem>(ConstItem.class);

        @Test
        public void accept() throws FatalErrorException {
            String[] ok = {
                    "a=10",
                    // "*b=20",
                    "*d=&40",
            };
            helper.parseAcceptListTest(ok);
        }

        @Test
        public void through() throws FatalErrorException {
            TestDataAndErrMessage[] ng = {
                    new TestDataAndErrMessage("* =10", "'*' の後ろは Ident が必要です"),
                    new TestDataAndErrMessage("a 10", "Ident の後ろは '=' が必要です"),
                    new TestDataAndErrMessage("a=;", "'=' の後ろは Number が必要です"),
                    new TestDataAndErrMessage("a=&b", "'&' の後ろは Number が必要です"),
                    new TestDataAndErrMessage("*b=20", "ポインタ定数の初期値には '&' が必要です"),
                    new TestDataAndErrMessage("c=&30", "int 定数の初期値に '&' は使えません"),
            };
            helper.parseRejectListTest(ng);
        }
    }

    public static class DeclItemTest {
        ParseTestHelper<DeclItem> helper = new ParseTestHelper<DeclItem>(DeclItem.class);

        @Test
        public void accept() throws FatalErrorException {
            String[] ok = {
                    "a",
                    "*b",
                    "c[10]",
                    "*d[20]", // 入れ子の conditionBlock
            };
            helper.parseAcceptListTest(ok);
        }

        @Test
        public void reject() throws FatalErrorException {
            TestDataAndErrMessage[] ng = {
                    // new TestDataAndErrMessage("* 10", "'*' の後ろは Ident が必要です"),
                    // new TestDataAndErrMessage("a[]", "'[' の後ろは Number が必要です"),
            };
            helper.parseRejectListTest(ng);
        }

        @Test
        public void reject1() throws FatalErrorException {
            TestDataAndErrMessage[] ng = {
                    new TestDataAndErrMessage("* 10", "'*' の後ろは Ident が必要です"),
                    new TestDataAndErrMessage("a[]", "'[' の後ろは Number が必要です"),
                    new TestDataAndErrMessage("a[10", "Number の後ろは ']' が必要です"),
            };
            helper.throwsRejectListTest(ng);
        }
    }

    public static class ConstDeclTest {
        ParseTestHelper<ConstDecl> helper = new ParseTestHelper<ConstDecl>(ConstDecl.class);

        @Test
        public void accept() throws FatalErrorException {
            String[] ok = {
                    "const int a = 1;",
                    "const int e=10, *f=&30;",
                    "const int a = 10;",
            };
            helper.parseAcceptListTest(ok);
        }

        @Test
        public void reject() throws FatalErrorException {
            TestDataAndErrMessage[] ng = {
                    new TestDataAndErrMessage("const int a=1", "ConstItem の後ろは ',' か ';' が必要です"),
                    new TestDataAndErrMessage("const int ;", "'int' の後ろは ConstItem が必要です"),
                    new TestDataAndErrMessage("const int e;", "Ident の後ろは '=' が必要です"),
                    new TestDataAndErrMessage("const int e 3;", "Ident の後ろは '=' が必要です"),
                    new TestDataAndErrMessage("const int g=&10;", "int 定数の初期値に '&' は使えません"),
            };
            helper.parseRejectListTest(ng);
        }

        @Test
        public void through() throws FatalErrorException {
            TestDataAndErrMessage[] ng = {
                    new TestDataAndErrMessage("const int a=1 b=2;", "ConstItem の後ろは ',' が必要です"),
                    new TestDataAndErrMessage("const a=1;", "'const' の後ろは 'int' が必要です"),
                    // new TestDataAndErrMessage("const int e 2;", "ConstItem の後ろには ',' か ';'
                    // が必要です"),
            };
            helper.throwsRejectListTest(ng);
        }
    }

    public static class IntDeclTest {
        ParseTestHelper<IntDecl> helper = new ParseTestHelper<IntDecl>(IntDecl.class);

        @Test
        public void accept() throws FatalErrorException {
            String[] ok = {
                    "int a;",
                    "int *a;",
                    "int a[10];",
                    "int a, *b, c[10], *d[10];"
            };
            helper.parseAcceptListTest(ok);
        }

        @Test
        public void reject() throws FatalErrorException {
            TestDataAndErrMessage[] ng = {
                    new TestDataAndErrMessage("int a", "DeclItem の後ろは ',' か ';' が必要です"),
                    new TestDataAndErrMessage("int *d[10]", "DeclItem の後ろは ',' か ';' が必要です"),
                    new TestDataAndErrMessage("int ;", "'int' の後ろは DeclItem が必要です"),
                    new TestDataAndErrMessage("int , a;", "'int' の後ろは DeclItem が必要です"),
                    new TestDataAndErrMessage("int a=3;", "DeclItem の後ろは ',' か ';' が必要です"),
                    new TestDataAndErrMessage("int 10;", "'int' の後ろは DeclItem が必要です"),
            };
            helper.parseRejectListTest(ng);
        }

        @Test
        public void through() throws FatalErrorException {
            TestDataAndErrMessage[] ng = {
                    new TestDataAndErrMessage("int a b;", "DeclItem の後ろは ',' が必要です"),
                    new TestDataAndErrMessage("int a *b;", "DeclItem の後ろは ',' が必要です"),
                    new TestDataAndErrMessage("int a, *b, c[10] *d[10];", "DeclItem の後ろは ',' が必要です"),

            };
            helper.throwsRejectListTest(ng);
        }
    }

    public static class DeclarationTest {
        ParseTestHelper<Declaration> helper = new ParseTestHelper<Declaration>(Declaration.class);

        @Test
        public void accept() throws FatalErrorException {
            String[] ok = {
                    "int a;",
                    "int *a;",
                    "int a[10];",
                    "int a, *b, c[10], *d[10];",
                    "const int a = 1;",
                    "const int e=10, *f=&30;",
            };
            helper.parseAcceptListTest(ok);
        }

    }

    public static class ProgramTest {
        ParseTestHelper<Program> helper = new ParseTestHelper<Program>(Program.class);

        @Test
        public void accept() throws FatalErrorException {
            String[] ok = {
                    "int a;",
                    "int *a;",
                    "int a[10];",
                    "int a, *b, c[10], *d[10];",
                    "const int a = 1;",
                    "const int e=10, *f=&30;",
            };
            helper.parseAcceptListTest(ok);
        }

        @Ignore
        @Test
        public void reject() throws FatalErrorException {
            TestDataAndErrMessage[] ng = {
                    new TestDataAndErrMessage("""
                            int a, *b, c[10], *d[10];
                            const int e=10, *f=&30;
                            z = 0;
                            """, "識別子 'z' は宣言されていません"),
                    new TestDataAndErrMessage("const int b=1; int b; ", "既に宣言されています"),
                    new TestDataAndErrMessage("int a, a; ", "既に宣言されています"),
                    new TestDataAndErrMessage("""
                                int a, *b, c[10], *d[10];
                                const int e=10, *f=&30;
                                const int a=10;
                                int e[3];
                            """, "既に宣言されています"),
                    new TestDataAndErrMessage("""
                                int a, *b, c[10], *d[10];
                                const int e=10, *f=&30;
                                int *c;
                            """, "既に宣言されています"),
                    new TestDataAndErrMessage("""
                                int a, *b, c[10], *d[10];
                                const int e=10, *f=&30;
                                int e[3];
                            """, "既に宣言されています"),

            };
            helper.throwsRejectListTest(ng);
        }
    }
}
