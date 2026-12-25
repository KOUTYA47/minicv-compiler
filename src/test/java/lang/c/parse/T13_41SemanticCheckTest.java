package lang.c.parse;

import org.junit.Test;
import org.junit.experimental.runners.Enclosed;
import org.junit.runner.RunWith;

import lang.FatalErrorException;
import lang.c.testhelpter.SemanticCheckTestHelper;
import lang.c.testhelpter.TestDataAndErrMessage;

@RunWith(Enclosed.class)
public class T13_41SemanticCheckTest {

    public static class AcceptTest {
        SemanticCheckTestHelper<Program> helper = new SemanticCheckTestHelper<>(Program.class);

        @Test
        public void accept() throws FatalErrorException {
            String[] ok = {
                    //　引数0~1
                    "void f(int); func void f(int i_a){ return; } func void main(){ call f(1); return; }",
                    "void f(int*); func void f(int *ip_a){ return; } func void main(){ int i_x; call f(&i_x); return; }",
                    "void f(); void g(int); func void f(){ return; } func void g(int i_a){ return; } func void main(){ call f(); call g(1); return; }",
                    // 引数2
                    "void f(int, int); func void f(int i_a, int i_b){ return; } func void main(){ call f(1, 2); return; }",
                    "void f(int, int*); func void f(int i_a, int *ip_b){ return; } func void main(){ int i_x; call f(1, &i_x); return; }",
                    // 引数3
                    "void f(int, int, int); func void f(int i_a, int i_b, int i_c){ return; } func void main(){ call f(1, 2, 3); return; }",
                    // 返値あり
                    "int f(int); func int f(int i_a){ return i_a; } func void main(){ int i_x; i_x = f(1); return; }",
                    "int add(int, int); func int add(int i_a, int i_b){ return i_a; } func void main(){ int i_x; i_x = add(1, 2); return; }",
                    // ポインタ
                    "void set(int*); func void set(int *ip_p){ *ip_p = 1; return; } func void main(){ int i_x; call set(&i_x); return; }",
                    // 配列変数
                    "void f(int*); func void f(int *ip_arr){ return; } func void main(){ int ia_arr[10]; call f(&ia_arr[0]); return; }",
                    // 配列型引数（int[]）
                    "int f(int[]); func int f(int ia_arr[]){ ia_arr[3] = 100; return ia_arr[3]; } func void main(){ int ia_data[10]; call f(ia_data); return; }",
                    "int sum(int[], int); func int sum(int ia_arr[], int i_size){ return ia_arr[0]; } func void main(){ int ia_data[5]; int i_x; i_x = sum(ia_data, 5); return; }",
                    // int[]とint*の互換性（同じT_pintとして扱われる）
                    "void f(int*); func void f(int ia_arr[]){ return; } func void main(){ return; }",
                    "void f(int[]); func void f(int *ip_arr){ return; } func void main(){ return; }",
                    // ポインタ配列型引数（int*[]）
                    "void f(int*[]); func void f(int *ipa_arr[]){ return; } func void main(){ int *ipa_data[5]; call f(ipa_data); return; }",
                    // 配列引数を使った関数内での要素アクセス
                    "void f(int[]); func void f(int ia_arr[]){ int i_x; i_x = ia_arr[0]; ia_arr[1] = 10; return; } func void main(){ int ia_data[10]; call f(&ia_data[0]); return; }",
                    // 複数の配列引数
                    "void copy(int[], int[], int); func void copy(int ia_src[], int ia_dst[], int i_n){ ia_dst[0] = ia_src[0]; return; } func void main(){ int ia_a[5]; int ia_b[5]; call copy(ia_a, ia_b, 5); return; }",
                    // 仮引数を関数内で使用
                    "int f(int); func int f(int i_a){ int i_b; i_b = i_a + 1; return i_b; } func void main(){ return; }",
                    // 仮引数を条件式で使用
                    "int f(int); func int f(int i_a){ if((i_a > 0)){ return i_a; } return 0; } func void main(){ return; }",
                    // プロトタイプなしで定義のみ（呼び出し前に定義があれば可）
                    "func void f(int i_a){ return; } func void main(){ call f(1); return; }",
                    "func int add(int i_a, int i_b){ return i_a; } func void main(){ int i_x; i_x = add(1, 2); return; }",
            };
            helper.acceptListTest(ok);
        }

        @Test
        public void recursiveFunction() throws FatalErrorException {
            // 再帰関数呼び出し
            String[] ok = {
                    // 階乗（再帰）
                    "int fact(int); func int fact(int i_n){ if((i_n > 1)){ return i_n * fact(i_n - 1); } return 1; } func void main(){ int i_x; i_x = fact(5); return; }",
                    // 自己再帰（void）
                    "void countdown(int); func void countdown(int i_n){ if((i_n > 0)){ output i_n; call countdown(i_n - 1); } return; } func void main(){ call countdown(10); return; }",
            };
            helper.acceptListTest(ok);
        }

        @Test
        public void nonCommutativeOps() throws FatalErrorException {
            // 非可換演算（引数の順序が重要）
            String[] ok = {
                    // 減算: i_a - i_b
                    "int sub(int, int); func int sub(int i_a, int i_b){ return i_a - i_b; } func void main(){ int i_x; i_x = sub(10, 3); return; }",
                    // 除算: i_a / i_b
                    "int div(int, int); func int div(int i_a, int i_b){ return i_a / i_b; } func void main(){ int i_x; i_x = div(10, 2); return; }",
                    // 3引数で全パラメータ使用
                    "int f(int, int, int); func int f(int i_a, int i_b, int i_c){ return i_a - i_b + i_c; } func void main(){ int i_x; i_x = f(10, 3, 5); return; }",
            };
            helper.acceptListTest(ok);
        }

        @Test
        public void swapPattern() throws FatalErrorException {
            // ポインタ引数によるswapパターン
            String[] ok = {
                    "void swap(int*, int*); func void swap(int *ip_a, int *ip_b){ int i_t; i_t = *ip_a; *ip_a = *ip_b; *ip_b = i_t; return; } func void main(){ call swap(&i_a, &i_b); return; }",
            };
            helper.acceptListTest(ok);
        }

        @Test
        public void parameterInControlFlow() throws FatalErrorException {
            // 仮引数を制御フローで使用
            String[] ok = {
                    // while条件で使用
                    "void f(int); func void f(int i_n){ while((i_n > 0)){ output i_n; i_n = i_n - 1; } return; } func void main(){ call f(10); return; }",
                    // if-elseで使用
                    "int abs(int); func int abs(int i_a){ if((i_a > 0)){ return i_a; } else { return 0 - i_a; } } func void main(){ int i_x; i_x = abs(5); return; }",
                    // 配列引数をwhileでアクセス
                    "int sum(int[], int); func int sum(int ia_arr[], int i_n){ int i_s; int i_i; i_s = 0; i_i = 0; while((i_i < i_n)){ i_s = i_s + ia_arr[i_i]; i_i = i_i + 1; } return i_s; } func void main(){ int ia_data[5]; int i_x; i_x = sum(ia_data, 5); return; }",
            };
            helper.acceptListTest(ok);
        }

        @Test
        public void moreErrorCases() throws FatalErrorException {
            TestDataAndErrMessage[] ng = {
                    // void関数を式中で引数付き呼び出し
                    new TestDataAndErrMessage(
                            "void f(int); func void f(int i_a){ return; } func void main(){ int i_x; i_x = f(1); return; }",
                            "void 関数を式に使えません"),
                    // 引数の数: 3つ宣言、2つ呼び出し
                    new TestDataAndErrMessage(
                            "void f(int, int, int); func void f(int i_a, int i_b, int i_c){ return; } func void main(){ call f(1, 2); return; }",
                            "引数の数が一致しません"),
                    // 式中の関数呼び出しでも引数の数チェック（3つ宣言、1つ呼び出し）
                    new TestDataAndErrMessage(
                            "int f(int, int, int); func int f(int i_a, int i_b, int i_c){ return i_a; } func void main(){ int i_x; i_x = f(1); return; }",
                            "引数の数が一致しません"),
            };
            helper.throwsListTest(ng);
        }

        @Test
        public void error() throws FatalErrorException {
            TestDataAndErrMessage[] ng = {
                    // 宣言は引数1つ、呼び出しは引数なし
                    new TestDataAndErrMessage(
                            "void f(int); func void f(int i_a){ return; } func void main(){ call f(); return; }",
                            "引数の数が一致しません"),
                    // 宣言は引数2つ、呼び出しは引数1つ
                    new TestDataAndErrMessage(
                            "void f(int, int); func void f(int i_a, int i_b){ return; } func void main(){ call f(1); return; }",
                            "引数の数が一致しません"),
                    // 宣言は引数なし、呼び出しは引数1つ
                    new TestDataAndErrMessage(
                            "void f(); func void f(){ return; } func void main(){ call f(1); return; }",
                            "引数の数が一致しません"),
                    // 宣言は引数1つ、呼び出しは引数2つ
                    new TestDataAndErrMessage(
                            "void f(int); func void f(int i_a){ return; } func void main(){ call f(1, 2); return; }",
                            "引数の数が一致しません"),
                    // 式中の関数呼び出しでも引数の数チェック
                    new TestDataAndErrMessage(
                            "int f(int); func int f(int i_a){ return i_a; } func void main(){ int i_x; i_x = f(); return; }",
                            "引数の数が一致しません"),
                    new TestDataAndErrMessage(
                            "int f(int); func int f(int i_a){ return i_a; } func void main(){ int i_x; i_x = f(1, 2); return; }",
                            "引数の数が一致しません"),
                    // int引数にポインタを渡す
                    new TestDataAndErrMessage(
                            "void f(int); func void f(int i_a){ return; } func void main(){ int i_x; call f(&i_x); return; }",
                            "引数の型が一致しません"),
                    // ポインタ引数にintを渡す
                    new TestDataAndErrMessage(
                            "void f(int*); func void f(int *ip_a){ return; } func void main(){ call f(1); return; }",
                            "引数の型が一致しません"),
                    // プロトタイプは引数1つ、定義は引数なし
                    new TestDataAndErrMessage(
                            "void f(int); func void f(){ return; } func void main(){ return; }",
                            "引数の数が一致しません"),
                    // プロトタイプは引数なし、定義は引数1つ
                    new TestDataAndErrMessage(
                            "void f(); func void f(int i_a){ return; } func void main(){ return; }",
                            "引数の数が一致しません"),
                    // プロトタイプは引数2つ、定義は引数1つ
                    new TestDataAndErrMessage(
                            "void f(int, int); func void f(int i_a){ return; } func void main(){ return; }",
                            "引数の数が一致しません"),
                    // プロトタイプはint、定義はint*
                    new TestDataAndErrMessage(
                            "void f(int); func void f(int *ip_a){ return; } func void main(){ return; }",
                            "引数の型が一致しません"),
                    // プロトタイプはint*、定義はint
                    new TestDataAndErrMessage(
                            "void f(int*); func void f(int i_a){ return; } func void main(){ return; }",
                            "引数の型が一致しません"),
                    // 同じ名前の仮引数
                    new TestDataAndErrMessage(
                            "func void f(int i_a, int i_a){ return; } func void main(){ return; }",
                            "仮引数 'i_a' は既に定義されています"),
                    // 配列引数に整数を渡す
                    new TestDataAndErrMessage(
                            "void f(int[]); func void f(int ia_arr[]){ return; } func void main(){ call f(1); return; }",
                            "引数の型が一致しません"),
                    // 整数引数に配列を渡す
                    new TestDataAndErrMessage(
                            "void f(int); func void f(int i_a){ return; } func void main(){ int ia_arr[10]; call f(ia_arr); return; }",
                            "引数の型が一致しません"),
                    // ポインタ配列引数にポインタを渡す
                    new TestDataAndErrMessage(
                            "void f(int*[]); func void f(int *ipa_arr[]){ return; } func void main(){ int i_x; call f(&i_x); return; }",
                            "引数の型が一致しません"),
                    // ポインタ配列引数に通常配列を渡す
                    new TestDataAndErrMessage(
                            "void f(int*[]); func void f(int *ipa_arr[]){ return; } func void main(){ int ia_arr[10]; call f(ia_arr); return; }",
                            "引数の型が一致しません"),
                    // プロトタイプがint*[]で定義がint[]（不一致）
                    new TestDataAndErrMessage(
                            "void f(int*[]); func void f(int ia_arr[]){ return; } func void main(){ return; }",
                            "引数の型が一致しません"),
                    // プロトタイプがint[]で定義がint*[]（不一致）
                    new TestDataAndErrMessage(
                            "void f(int[]); func void f(int *ipa_arr[]){ return; } func void main(){ return; }",
                            "引数の型が一致しません"),
            };
            helper.throwsListTest(ng);
        }

    }

    public static class CompatibilityTest {
        SemanticCheckTestHelper<Program> helper = new SemanticCheckTestHelper<>(Program.class);

        @Test
        public void noArgFunctions() throws FatalErrorException {
            String[] ok = {
                    // 引数なし関数のテストケース
                    "void f(); func void f(){ return; } func void main(){ return; }",
                    "int f(); func int f(){ return 1; } func void main(){ return; }",
                    "int *f(); func int *f(){ return &1; } func void main(){ return; }",
                    "void f(); func void f(){ call f(); return; } func void main(){ return; }",
                    "int f(); func int f(){ return 1; } func void g(){ call f(); return; } func void main(){ return; }",
            };
            helper.acceptListTest(ok);
        }

        @Test
        public void existingErrors() throws FatalErrorException {
            TestDataAndErrMessage[] ng = {
                    // 引数なし関数のエラーケース
                    new TestDataAndErrMessage(
                            "func int f(){ return g(); } func int g(){ return 1; } func void main(){ return; }",
                            "識別子 'g' は宣言されていません"),
                    new TestDataAndErrMessage(
                            "int f(); func void f(){ return; } func void main(){ return; }",
                            "宣言と定義の型が一致しません"),
                    new TestDataAndErrMessage(
                            "void f(); func void f(){ return 1; } func void main(){ return; }",
                            "void 関数で値を返せません"),
                    new TestDataAndErrMessage(
                            "int f(); func int f(){ int i_a; i_a=1; } func void main(){ return; }",
                            "return がありません"),
            };
            helper.throwsListTest(ng);
        }
    }
}
