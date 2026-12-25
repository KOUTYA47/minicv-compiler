package lang.c.parse;

import org.junit.Test;
import org.junit.experimental.runners.Enclosed;
import org.junit.runner.RunWith;

import lang.FatalErrorException;
import lang.c.testhelpter.ParseTestHelper;
import lang.c.testhelpter.TestDataAndErrMessage;

@RunWith(Enclosed.class)
public class T13_32ParseTest {

    public static class TypeItemTest {
        ParseTestHelper<TypeItem> helper = new ParseTestHelper<>(TypeItem.class);

        @Test
        public void accept() throws FatalErrorException {
            String[] ok = {
                    "int",       
                    "int*",      
                    "int[]",     
                    "int*[]",    
            };
            helper.parseAcceptListTest(ok);
        }

        @Test
        public void recoverable() throws FatalErrorException {
            TestDataAndErrMessage[] ng = {
                    new TestDataAndErrMessage("int[", "'[' の後ろは ']' が必要です"),
                    new TestDataAndErrMessage("int*[", "'[' の後ろは ']' が必要です"),
            };
            helper.throwsRejectListTest(ng);
        }
    }
    public static class TypeListTest {
        ParseTestHelper<TypeList> helper = new ParseTestHelper<>(TypeList.class);

        @Test
        public void accept() throws FatalErrorException {
            String[] ok = {
                    "int",                  
                    "int, int",             
                    "int, int, int",        
                    "int, int*",            
                    "int, int[]",           
                    "int*, int[], int*[]",  
            };
            helper.parseAcceptListTest(ok);
        }

        @Test
        public void recoverable() throws FatalErrorException {
            
            TestDataAndErrMessage[] ng = {
                    new TestDataAndErrMessage("int,", "',' の後ろは TypeItem が必要です"),
                    new TestDataAndErrMessage("int, int,", "',' の後ろは TypeItem が必要です"),
                    new TestDataAndErrMessage("int, void", "',' の後ろは TypeItem が必要です"),
                    new TestDataAndErrMessage("int, *", "',' の後ろは TypeItem が必要です"),
            };
            helper.parseRejectListTest(ng);
        }
    }

    public static class ArgItemTest {
        ParseTestHelper<ArgItem> helper = new ParseTestHelper<>(ArgItem.class);

        @Test
        public void accept() throws FatalErrorException {
            String[] ok = {
                    "int i_a",       
                    "int *ip_p",     
                    "int ia_arr[]",  
                    "int *ipa_p[]",  
            };
            helper.parseAcceptListTest(ok);
        }

        @Test
        public void warningCases() throws FatalErrorException {
            
            TestDataAndErrMessage[] ng = {
                    new TestDataAndErrMessage("int i_a[", "'[' の後ろは ']' が必要です"),
                    new TestDataAndErrMessage("int *ip_p[", "'[' の後ろは ']' が必要です"),
            };
            helper.throwsRejectListTest(ng);
        }

        @Test
        public void recoverableErrorCases() throws FatalErrorException {
            
            TestDataAndErrMessage[] ng = {
                    new TestDataAndErrMessage("int", "'int' の後ろは Ident が必要です"),
                    new TestDataAndErrMessage("int *", "'*' の後ろは Ident が必要です"),
            };
            helper.parseRejectListTest(ng);
        }
    }

    public static class ArgListTest {
        ParseTestHelper<ArgList> helper = new ParseTestHelper<>(ArgList.class);

        @Test
        public void accept() throws FatalErrorException {
            String[] ok = {
                    "int i_a",                       
                    "int i_a, int i_b",              
                    "int i_a, int i_b, int i_c",     
                    "int i_x, int *ip_y",            
                    "int i_n, int ia_arr[]",         
            };
            helper.parseAcceptListTest(ok);
        }

        @Test
        public void recoverable() throws FatalErrorException {
            
            TestDataAndErrMessage[] ng = {
                    new TestDataAndErrMessage("int i_a,", "',' の後ろは ArgItem が必要です"),
                    new TestDataAndErrMessage("int i_a, int i_b,", "',' の後ろは ArgItem が必要です"),
                    new TestDataAndErrMessage("int i_a, void", "',' の後ろは ArgItem が必要です"),
                    new TestDataAndErrMessage("int i_a, *ip", "',' の後ろは ArgItem が必要です"),
                    new TestDataAndErrMessage("int i_a, i_b", "',' の後ろは ArgItem が必要です"),
            };
            helper.parseRejectListTest(ng);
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
                    "func int f(int i_a){ return i_a; }",
                    "func void g(int i_x){ return; }",
                    "func int add(int i_a, int i_b){ return i_a; }",
                    "func int calc(int i_a, int i_b, int i_c){ return 0; }",
                    "func void set(int *ip_p){ return; }",
                    "func int *getPtr(int *ip_p){ return ip_p; }",
                    "func void print(int ia_arr[]){ return; }",
                    "func int calc(int i_n, int *ip_p, int ia_arr[]){ return 0; }",
            };
            helper.parseAcceptListTest(ok);
        }

        @Test
        public void recoverable() throws FatalErrorException {
            TestDataAndErrMessage[] ng = {
                    // new TestDataAndErrMessage("func f(){ }", "'func' の後ろは 'int' か 'void' が必要です"),
                    // new TestDataAndErrMessage("func (){ }", "'func' の後ろは 'int' か 'void' が必要です"),
                    // new TestDataAndErrMessage("func int (){ }", "型の後ろは Ident が必要です"),
                    // new TestDataAndErrMessage("func int *(){ }", "型の後ろは Ident が必要です"),
                    // new TestDataAndErrMessage("func void (){ }", "型の後ろは Ident が必要です"),
                    // new TestDataAndErrMessage("func int f{ }", "Ident の後ろは '(' が必要です"),
                    // new TestDataAndErrMessage("func int f({ }", "'(' の後ろは ')' が必要です"),
                    new TestDataAndErrMessage("func int f(int i_a{ }", "'(' の後ろは ')' が必要です"),
                    new TestDataAndErrMessage("func int f(int){ return 0; }", "'int' の後ろは Ident が必要です"),
                    new TestDataAndErrMessage("func int f(int *){ return 0; }", "'*' の後ろは Ident が必要です"),
                    new TestDataAndErrMessage("func int f(int i_a,){ return 0; }", "',' の後ろは ArgItem が必要です"),
                    new TestDataAndErrMessage("func int f(int i_a, ){ return 0; }", "',' の後ろは ArgItem が必要です"),
                    // new TestDataAndErrMessage("func int f()", "')' の後ろは DeclBlock が必要です"),
                    new TestDataAndErrMessage("func int f(int i_a)", "')' の後ろは DeclBlock が必要です"),
            };
            helper.throwsRejectListTest(ng);
        }
    }

    public static class CallTest {
        ParseTestHelper<Call> helper = new ParseTestHelper<>(Call.class);

        @Test
        public void accept() throws FatalErrorException {
            String[] ok = {
                    // "()",           
                    "(1)",          
                    "(1, 2)",       
                    "(1, 2, 3)",    
                    "(1 + 2)",      
                    "(1, 2 + 3)",   
                    "(*ip_d)",
                    "(&i_a)",
                    "(2*3)",
                    "(ia_f[2])"
            };
            helper.parseAcceptListTest(ok);
        }

        @Test
        public void warningCases() throws FatalErrorException {
            
            TestDataAndErrMessage[] ng = {
                    new TestDataAndErrMessage("(", "'(' の後ろは ')' が必要です"),
                    new TestDataAndErrMessage("(1", "'(' の後ろは ')' が必要です"),
                    new TestDataAndErrMessage("(1, 2", "'(' の後ろは ')' が必要です"),
                    new TestDataAndErrMessage("(,)", "'(' の後ろは ')' が必要です"),
            };
            helper.throwsRejectListTest(ng);
        }

        @Test
        public void recoverableErrorCases() throws FatalErrorException {
            
            TestDataAndErrMessage[] ng = {
                    new TestDataAndErrMessage("(1,)", "',' の後ろは Expression が必要です"),
                    new TestDataAndErrMessage("(1, )", "',' の後ろは Expression が必要です"),
                    new TestDataAndErrMessage("(1, 2,)", "',' の後ろは Expression が必要です"),
            };
            helper.parseRejectListTest(ng);
        }
    }

    public static class StatementCallTest {
        ParseTestHelper<StatementCall> helper = new ParseTestHelper<>(StatementCall.class);

        @Test
        public void accept() throws FatalErrorException {
            String[] ok = {
                    "call f();",            
                    "call f(1);",           
                    "call f(1, 2);",        
                    "call f(1, 2, 3);",     
                    "call f(1 + 2);",       
                    "call f(1, 2 * 3);",    
            };
            helper.parseAcceptListTest(ok);
        }

        @Test
        public void recoverable() throws FatalErrorException {
            TestDataAndErrMessage[] ng = {
                    // new TestDataAndErrMessage("call ;", "'call' の後ろは Ident が必要です"),
                    // new TestDataAndErrMessage("call ()", "'call' の後ろは Ident が必要です"),
                    new TestDataAndErrMessage("call f(1+2,);", "',' の後ろは Expression が必要です"),
                    new TestDataAndErrMessage("call f(,);", "'(' の後ろは ')' が必要です"),
                    new TestDataAndErrMessage("call f(1+2,1)", "';' が見つかりませんでした")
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
                    "void f(int);",
                    "void f(int, int);",
                    "void f(int, int, int);",
                    "void f(int*);",
                    "void f(int[]);",
                    "void f(int*[]);",
                    "void f(int, int*);",
                    "void f(int, int*, int[]);",
                    "void f(int), g(int, int);",
                    "void f(), g(int), h(int, int*);",
            };
            helper.parseAcceptListTest(ok);
        }

        @Test
        public void recoverable() throws FatalErrorException {
            TestDataAndErrMessage[] ng = {
                    // new TestDataAndErrMessage("void ;", "'void' の後ろは Ident が必要です"),
                    // new TestDataAndErrMessage("void ();", "'void' の後ろは Ident が必要です"),
                    // new TestDataAndErrMessage("void f;", "Ident の後ろは '(' が必要です"),
                    // new TestDataAndErrMessage("void f(;", "'(' の後ろは ')' が必要です"),
                    new TestDataAndErrMessage("void f(int;", "'(' の後ろは ')' が必要です"),
                    new TestDataAndErrMessage("void f(int,);", "',' の後ろは TypeItem が必要です"),
                    new TestDataAndErrMessage("void f(int, void);", "',' の後ろは TypeItem が必要です"),
                    // new TestDataAndErrMessage("void f()", "';' が見つかりませんでした"),
                    new TestDataAndErrMessage("void f(int)", "';' が見つかりませんでした"),
                    new TestDataAndErrMessage("void f(),;", "'void' の後ろは Ident が必要です"),
                    new TestDataAndErrMessage("void f(),g", "Ident の後ろは '(' が必要です"),
                    new TestDataAndErrMessage("void f(),g(;", "'(' の後ろは ')' が必要です"),
                    new TestDataAndErrMessage("void f(),g(int,);", "',' の後ろは TypeItem が必要です")
            };
            helper.throwsRejectListTest(ng);
        }
    }

    public static class DeclItemTest {
        ParseTestHelper<DeclItem> helper = new ParseTestHelper<>(DeclItem.class);

        @Test
        public void accept() throws FatalErrorException {
            String[] ok = {
                    "a",
                    "b[3]",
                    "*p",
                    "*arr[10]",
                    "f()",
                    "*p()",
                    "f(int)",
                    "f(int, int)",
                    "f(int, int, int)",
                    "f(int*)",
                    "f(int[])",
                    "f(int*[])",
                    "*p(int, int*)",
                    "*p(int, int*, int[])",
            };
            helper.parseAcceptListTest(ok);
        }

        @Test
        public void recoverable() throws FatalErrorException {
            TestDataAndErrMessage[] ng = { 
                    // new TestDataAndErrMessage("*()", "'*' の後ろは Ident が必要です"),
                    // new TestDataAndErrMessage("*", "'*' の後ろは Ident が必要です"),
                    // new TestDataAndErrMessage("a[", "'[' の後ろは Number が必要です"),
                    // new TestDataAndErrMessage("a[]", "'[' の後ろは Number が必要です"),
                    // new TestDataAndErrMessage("a[3", "Number の後ろは ']' が必要です"),
                    // new TestDataAndErrMessage("f(", "'(' の後ろは ')' が必要です"),
                    new TestDataAndErrMessage("f(int", "'(' の後ろは ')' が必要です"),
                    new TestDataAndErrMessage("f(int,)", "',' の後ろは TypeItem が必要です"),
                    new TestDataAndErrMessage("f(int, )", "',' の後ろは TypeItem が必要です"),
                    new TestDataAndErrMessage("f(int, void)", "',' の後ろは TypeItem が必要です"),
            };
            helper.throwsRejectListTest(ng);
        }
    }

    public static class VariableTest {
        ParseTestHelper<Variable> helper = new ParseTestHelper<>(Variable.class);

        @Test
        public void accept() throws FatalErrorException {
            String[] ok = {
                    "f()",
                    "f(1)",
                    "f(1, 2)",
                    "f(1, 2, 3)",
                    "f(1 + 2)",
                    "f(1, 2 * 3)",
                    "f(1 + 2, 3 - 4, 5 * 6)",
            };
            helper.parseAcceptListTest(ok);
        }

        @Test
        public void warningCases() throws FatalErrorException {
            
            TestDataAndErrMessage[] ng = {
                    new TestDataAndErrMessage("f(", "'(' の後ろは ')' が必要です"),
                    new TestDataAndErrMessage("f(1", "'(' の後ろは ')' が必要です"),
                    new TestDataAndErrMessage("f(1, 2", "'(' の後ろは ')' が必要です"),
            };
            helper.throwsRejectListTest(ng);
        }

        @Test
        public void recoverableErrorCases() throws FatalErrorException {
            
            TestDataAndErrMessage[] ng = {
                    new TestDataAndErrMessage("f(1,)", "',' の後ろは Expression が必要です"),
                    new TestDataAndErrMessage("f(1, )", "',' の後ろは Expression が必要です"),
                    new TestDataAndErrMessage("f(1, 2,)", "',' の後ろは Expression が必要です"),
            };
            helper.parseRejectListTest(ng);
        }
    }

    public static class ProgramTest {
        ParseTestHelper<Program> helper = new ParseTestHelper<>(Program.class);

        @Test
        public void accept() throws FatalErrorException {
            String[] ok = {
                    "func void f(){ return; }",
                    "void f(); func void f(){ return; }",
                    "int f(); func int f(){ return 1; }",
                    "void f(int); func void f(int i_a){ return; }",
                    "int f(int); func int f(int i_a){ return i_a; }",
                    "int add(int, int); func int add(int i_a, int i_b){ return i_a; }",
                    "void swap(int*, int*); func void swap(int *ip_a, int *ip_b){ return; }",
                    "int calc(int, int, int); func int calc(int i_a, int i_b, int i_c){ return 0; }",
                    "void print(int[]); func void print(int ia_arr[]){ return; }",
                    "int sum(int[], int); func int sum(int ia_arr[], int i_n){ return 0; }",
                    "void f(int); void g(int, int); func void f(int i_x){ return; } func void g(int i_a, int i_b){ return; }",
                    "func void f(int i_a){ return; } func int g(int i_x, int i_y){ return 0; }",
            };
            helper.parseAcceptListTest(ok);
        }

        @Test
        public void callErrors() throws FatalErrorException {
            
            TestDataAndErrMessage[] ng = {
                    new TestDataAndErrMessage(
                            "void f(); func void f(){ return; } func void main(){ call f; }",
                            "Ident の後ろは '(' が必要です"),
                    new TestDataAndErrMessage(
                            "void f(); func void f(){ return; } func void main(){ call f(; }",
                            "'(' の後ろは ')' が必要です"),
                    new TestDataAndErrMessage(
                            "void f(int); func void f(int i_a){ return; } func void main(){ call f(1; }",
                            "'(' の後ろは ')' が必要です"),
                    new TestDataAndErrMessage(
                            "void f(int, int); func void f(int i_a, int i_b){ return; } func void main(){ call f(1,); }",
                            "',' の後ろは Expression が必要です"),
                    new TestDataAndErrMessage(
                            "void f(); func void f(){ return; } func void main(){ call f() }",
                            "';' が見つかりませんでした"),
                    new TestDataAndErrMessage(
                            "void f(int); func void f(int i_a){ return; } func void main(){ call f(1) }",
                            "';' が見つかりませんでした"),
            };
            helper.throwsRejectListTest(ng);
        }
    }
}
