package lang.c.parse;

import org.junit.Ignore;
import org.junit.Test;
import org.junit.experimental.runners.Enclosed;
import org.junit.runner.RunWith;

import lang.FatalErrorException;
import lang.c.CType;
import lang.c.testhelpter.SemanticCheckTestHelper;
// import lang.c.testhelpter.TestDataAndCType;
import lang.c.testhelpter.TestDataAndCTypeAndConstant;
import lang.c.testhelpter.TestDataAndErrMessage;

@RunWith(Enclosed.class)
public class T04_41SemanticCheckTest {
    public static class IdentTest {
        SemanticCheckTestHelper<Ident> identHelper = new SemanticCheckTestHelper<Ident>(Ident.class);

        // リストを渡す typeテスト
        @Ignore
        @Test
        public void typeAndConstant() throws FatalErrorException {
            TestDataAndCTypeAndConstant[] ttList = {
                    new TestDataAndCTypeAndConstant("i_ABC", CType.T_int, false),
                    new TestDataAndCTypeAndConstant("ip_ABC", CType.T_pint, false),
                    new TestDataAndCTypeAndConstant("ia_ABC", CType.T_int_array, false),
                    new TestDataAndCTypeAndConstant("ipa_ABC", CType.T_pint_array, false),
                    new TestDataAndCTypeAndConstant("c_ABC", CType.T_int, true),
            };
            identHelper.typeAndConstantListTest(ttList);
        }

        @Test
        public void typeAndConstant1() throws FatalErrorException {
            TestDataAndCTypeAndConstant[] ttList = {
                    new TestDataAndCTypeAndConstant("i_a", CType.T_int, false),
                    new TestDataAndCTypeAndConstant("ip_d", CType.T_pint, false),
                    new TestDataAndCTypeAndConstant("ia_f", CType.T_int_array, false),
                    new TestDataAndCTypeAndConstant("ipa_g", CType.T_pint_array, false),
                    new TestDataAndCTypeAndConstant("c_h", CType.T_int, true),
            };
            identHelper.typeAndConstantListTest(ttList);
        }

        @Test
        public void trueTest() throws FatalErrorException {
            String[] testDataArr = {
                    "i_a", // 正当
                    "ip_d", // 正当
                    "ia_f", // 正当
                    "ipa_g", // 正当
            };
            identHelper.acceptListTest(testDataArr);
        }

        // @Ignore
        @Test
        public void falseTest() throws FatalErrorException {
            TestDataAndErrMessage[] teList = {
                    new TestDataAndErrMessage("aaa", "識別子 'aaa' は宣言されていません"),
            };
            identHelper.rejectListTest(teList);
        }

        @Ignore
        @Test
        public void falseTest1() throws FatalErrorException {
            TestDataAndErrMessage[] teList = {
                    new TestDataAndErrMessage("aaa", "変数名規則にマッチしません"),
            };
            identHelper.throwsListTest(teList);
        }
    }

    public static class VariableTest {
        SemanticCheckTestHelper<Variable> variableHelper = new SemanticCheckTestHelper<Variable>(Variable.class);

        // リストを渡す typeテスト
        @Test
        public void typeAndConstant() throws FatalErrorException {
            TestDataAndCTypeAndConstant[] ttList = {
                    new TestDataAndCTypeAndConstant("ia_f[123]", CType.T_int, false),
                    new TestDataAndCTypeAndConstant("ipa_g[123]", CType.T_pint, false),
            };
            variableHelper.typeAndConstantListTest(ttList);
        }
    }

    public static class PrimaryTest {
        SemanticCheckTestHelper<Primary> primaryHelper = new SemanticCheckTestHelper<Primary>(Primary.class);

        // リストを渡す typeテスト
        @Test
        public void typeAndConstant() throws FatalErrorException {
            TestDataAndCTypeAndConstant[] ttList = {
                    new TestDataAndCTypeAndConstant("*ip_d", CType.T_int, false),
                    new TestDataAndCTypeAndConstant("*ipa_g[123]", CType.T_int, false),
            };
            primaryHelper.typeAndConstantListTest(ttList);
        }
    }

    public static class FactirAMPTest {
        SemanticCheckTestHelper<FactorAMP> factorAmpHelper = new SemanticCheckTestHelper<FactorAMP>(FactorAMP.class);

        // リストを渡す typeテスト
        @Test
        public void falseTest() throws FatalErrorException {
            TestDataAndErrMessage[] teList = {
                    new TestDataAndErrMessage("&*ip_a", "'&' の後ろに '*' が来てはいけません"),
            };
            factorAmpHelper.rejectListTest(teList);
        }
    }

    public static class ExpressionTest {
        SemanticCheckTestHelper<Expression> expressionHelper = new SemanticCheckTestHelper<Expression>(
                Expression.class);

        @Ignore
        @Test
        public void intFalseTest() throws FatalErrorException {
            TestDataAndErrMessage[] teList = {
                    new TestDataAndErrMessage("*i_a", "'*' の後ろは T_pint [int] です"), // エラーメッセージを自分の実装でのものに変更
                    new TestDataAndErrMessage("i_a[3]", "配列変数は T_int_array か T_pint_array です"), // エラーメッセージを自分の実装でのものに変更
                    new TestDataAndErrMessage("&10+&i_a", "左辺の型[int*]と右辺の型[int*]は足せません"), // ここはcv00の時点で(エラーの出力の枠組みが)実装済みなのでそのまま，，のはず
                    new TestDataAndErrMessage("10-&i_a", "左辺の型[int]から右辺の型[int*]は引けません"), // エラーメッセージを自分の実装でのものに変更
            };
            expressionHelper.rejectListTest(teList);
        }

        @Test
        public void intFalseTest1() throws FatalErrorException {
            TestDataAndErrMessage[] teList = {
                    new TestDataAndErrMessage("*i_a", "'*' の後ろは T_pint [int] です"), //
                    // エラーメッセージを自分の実装でのものに変更
                    // new TestDataAndErrMessage("i_a[3]", "配列変数は T_int_array か T_pint_array です"),
                    // // エラーメッセージを自分の実装でのものに変更
                    new TestDataAndErrMessage("&10+&i_a", "左辺の型[int*]と右辺の型[int*]は足せません"), // ここはcv00の時点で(エラーの出力の枠組みが)実装済みなのでそのまま，，のはず
                    new TestDataAndErrMessage("10-&i_a", "左辺の型[int]から右辺の型[int*]は引けません"), // エラーメッセージを自分の実装でのものに変更
            };
            expressionHelper.throwsListTest(teList);
        }

        @Ignore
        @Test
        public void pointerFalseTest() throws FatalErrorException {
            TestDataAndErrMessage[] teList = {
                    // (2) のテストを実装
                    new TestDataAndErrMessage("-ip_d", "'-' の後ろは T_int です[int*]"), // エラーメッセージを自分の実装でのものに変更
                    // new TestDataAndErrMessage("ip_d[3]", "配列変数は T_int_array か T_pint_array です"),
                    // // エラーメッセージを自分の実装でのものに変更
                    new TestDataAndErrMessage("&ip_e", "'&' の後ろは T_int でなければいけません"), // ここはcv00の時点で(エラーの出力の枠組みが)実装済みなのでそのまま，，のはず
                    new TestDataAndErrMessage("10 - ip_d", "左辺の型[int]から右辺の型[int*]は引けません"), // エラーメッセージを自分の実装でのものに変更
                    new TestDataAndErrMessage("*ip_e - &10", "左辺の型[int]から右辺の型[int*]は引けません"), // エラーメッセージを自分の実装でのものに変更
            };
            expressionHelper.rejectListTest(teList);
        }

        @Test
        public void pointerFalseTest1() throws FatalErrorException {
            TestDataAndErrMessage[] teList = {
                    // (2) のテストを実装
                    new TestDataAndErrMessage("-ip_d", "'-' の後ろは T_int です[int*]"), // エラーメッセージを自分の実装でのものに変更
                    // new TestDataAndErrMessage("ip_d[3]", "配列変数は T_int_array か T_pint_array です"),
                    // // エラーメッセージを自分の実装でのものに変更
                    new TestDataAndErrMessage("&ip_e", "'&' の後ろは T_int でなければいけません"), // ここはcv00の時点で(エラーの出力の枠組みが)実装済みなのでそのまま，，のはず
                    new TestDataAndErrMessage("10 - ip_d", "左辺の型[int]から右辺の型[int*]は引けません"), // エラーメッセージを自分の実装でのものに変更
                    new TestDataAndErrMessage("*ip_e - &10", "左辺の型[int]から右辺の型[int*]は引けません"), // エラーメッセージを自分の実装でのものに変更
            };
            expressionHelper.throwsListTest(teList);
        }

        @Ignore
        @Test
        public void intArrayFalseTest() throws FatalErrorException {
            TestDataAndErrMessage[] teList = {
                    // (3) のテストを実施
                    // new TestDataAndErrMessage("ia_f", "T_int_array と T_pint_array は値として使用できません"),
                    // // エラーメッセージを自分の実装でのものに変更
                    new TestDataAndErrMessage("*ia_f", "'*' の後ろは T_pint [int[]] です"), // エラーメッセージを自分の実装でのものに変更
                    new TestDataAndErrMessage("ia_f[3] - &1", "左辺の型[int]から右辺の型[int*]は引けません"), // エラーメッセージを自分の実装でのものに変更
                    new TestDataAndErrMessage("1 - &ia_f[3]", "左辺の型[int]から右辺の型[int*]は引けません"), // エラーメッセージを自分の実装でのものに変更
            };
            expressionHelper.rejectListTest(teList);
        }

        @Test
        public void intArrayFalseTest1() throws FatalErrorException {
            TestDataAndErrMessage[] teList = {
                    // (3) のテストを実施
                    // new TestDataAndErrMessage("ia_f", "T_int_array と T_pint_array は値として使用できません"),
                    // // エラーメッセージを自分の実装でのものに変更
                    new TestDataAndErrMessage("*ia_f", "'*' の後ろは T_pint [int[]] です"), // エラーメッセージを自分の実装でのものに変更
                    new TestDataAndErrMessage("ia_f[3] - &1", "左辺の型[int]から右辺の型[int*]は引けません"), // エラーメッセージを自分の実装でのものに変更
                    new TestDataAndErrMessage("1 - &ia_f[3]", "左辺の型[int]から右辺の型[int*]は引けません"), // エラーメッセージを自分の実装でのものに変更
            };
            expressionHelper.throwsListTest(teList);
        }

        @Ignore
        @Test
        public void pointerArrayFalseTest() throws FatalErrorException {
            TestDataAndErrMessage[] teList = {
                    // (4) のテストを実施
                    // new TestDataAndErrMessage("ipa_g", "T_int_array と T_pint_array
                    // は値として使用できません"), // エラーメッセージを自分の実装でのものに変更
                    new TestDataAndErrMessage("*ipa_g", "'*' の後ろは T_pint [int*[]] です"), // エラーメッセージを自分の実装でのものに変更
                    new TestDataAndErrMessage("ipa_g[3] + ipa_g[1]", "左辺の型[int*]と右辺の型[int*]は足せません"), // ここはcv00の時点で(エラーの出力の枠組みが)実装済みなのでそのまま，，のはず
                    new TestDataAndErrMessage("*ipa_g[2] - &100", "左辺の型[int]から右辺の型[int*]は引けません"), // ここはcv00の時点で(エラーの出力の枠組みが)実装済みなのでそのまま，，のはず
            };
            expressionHelper.rejectListTest(teList);
        }

        @Test
        public void pointerArrayFalseTest1() throws FatalErrorException {
            TestDataAndErrMessage[] teList = {
                    // (4) のテストを実施
                    // new TestDataAndErrMessage("ipa_g", "T_int_array と T_pint_array
                    // は値として使用できません"), // エラーメッセージを自分の実装でのものに変更
                    new TestDataAndErrMessage("*ipa_g", "'*' の後ろは T_pint [int*[]] です"), // エラーメッセージを自分の実装でのものに変更
                    new TestDataAndErrMessage("ipa_g[3] + ipa_g[1]", "左辺の型[int*]と右辺の型[int*]は足せません"), // ここはcv00の時点で(エラーの出力の枠組みが)実装済みなのでそのまま，，のはず
                    new TestDataAndErrMessage("*ipa_g[2] - &100", "左辺の型[int]から右辺の型[int*]は引けません"), // ここはcv00の時点で(エラーの出力の枠組みが)実装済みなのでそのまま，，のはず
            };
            expressionHelper.throwsListTest(teList);
        }
    }

}