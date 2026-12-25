package lang.c.parse;

import org.junit.Ignore;
import org.junit.Test;
import org.junit.experimental.runners.Enclosed;
import org.junit.runner.RunWith;

import lang.FatalErrorException;
import lang.c.testhelpter.SemanticCheckTestHelper;
import lang.c.testhelpter.TestDataAndErrMessage;

@RunWith(Enclosed.class)
public class T10_41SemanticCheckTest {
    public static class IntDeclTest {
        SemanticCheckTestHelper<IntDecl> helper = new SemanticCheckTestHelper<>(IntDecl.class);

        @Test
        public void duplicate() throws FatalErrorException {
            TestDataAndErrMessage[] ng = {
                    new TestDataAndErrMessage("int i_a, i_a;", "既に宣言されています"),
            };
            helper.rejectListTest(ng);
        }
    }

    public static class ConstDeclTest {
        SemanticCheckTestHelper<ConstDecl> helper = new SemanticCheckTestHelper<>(ConstDecl.class);

        @Test
        public void duplicate() throws FatalErrorException {
            TestDataAndErrMessage[] ng = {
                    new TestDataAndErrMessage("const int c_a=1, c_a=2;", "既に宣言されています"),
            };
            helper.rejectListTest(ng);
        }
    }

    @Ignore
    public static class ProgramTest {
        SemanticCheckTestHelper<Program> helper = new SemanticCheckTestHelper<>(Program.class);

        @Test
        public void trueTest() throws FatalErrorException {
            String[] testDataArr = {
                    // (1) 整数型の扱い
                    "int a, *b, c[10], *d[10];",
                    "const int e=10, *f=&30;",
            };
            helper.acceptListTest(testDataArr);
        }

        // @Ignore
        @Test
        public void duplicateAcrossDeclarations() throws FatalErrorException {
            TestDataAndErrMessage[] ng = {
                    new TestDataAndErrMessage("""
                                int a, *b, c[10], *d[10];
                                const int e=10, *f=&30;
                                const int a=10;
                                int *c;
                                int e[3];
                            """, "既に宣言されています"),
                    new TestDataAndErrMessage("""
                                int a, *b, c[10], *d[10];
                                const int e=10, *f=&30;
                                {*a=0;}
                            """, "'*' の後ろは T_pint [int] です"),
                    new TestDataAndErrMessage("""
                            int a, *b, c[10], *d[10];
                            const int e=10, *f=&30;
                            {a=*c;
                            b=a[4];
                            c=c;}
                            """, " '*' の後ろは T_pint [int[]] です"),
                    new TestDataAndErrMessage("""
                                int a, *b, c[10], *d[10];
                                const int e=10, *f=&30;
                                {a=b*2;}
                            """, "左辺の型[int*]と右辺の型[int]は掛け算できません"),
                    new TestDataAndErrMessage("""
                                int a, *b, c[10], *d[10];
                                const int e=10, *f=&30;
                                {a=c*2;}
                            """, "左辺の型[int[]]と右辺の型[int]は掛け算できません"),
                    new TestDataAndErrMessage("""
                                int a, *b, c[10], *d[10];
                                const int e=10, *f=&30;
                                {e=3;}
                            """, "定数には代入できません"),
                    new TestDataAndErrMessage("const int c_a=1; int c_a;", "既に宣言されています"),
            };
            helper.throwsListTest(ng);
        }
    }
}
