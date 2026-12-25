// ============================================================
// T13 コード生成テスト検証プログラム
// 全テストケースを実行し、output で結果を出力する
//
// 期待される出力:
//   1: 42    (noArgFunction)
//   2: 5     (useParameter)
//   3: 7     (addTwoArgs)
//   4: 7     (subTwoArgs: 10-3=7, NOT -7)
//   5: 10    (returnFirstOfThree)
//   6: 30    (returnThirdOfThree)
//   7: 3     (callWithExpressionArg)
//   8: 100   (pointerArg)
//   9: 222   (swapPointers: x after swap)
//  10: 111   (swapPointers: y after swap)
//  11: 999   (arrayArgWithIndirection)
//  12: 100   (array: arr[3])
//  13: 888   (pointerArrayArg)
//  14: 9999  (sentinel: all done)
// ============================================================

// --- プロトタイプ宣言 ---

int fn_noarg();
int fn_id(int);
int fn_add(int, int);
int fn_sub(int, int);
int fn_first(int, int, int);
int fn_third(int, int, int);
void fn_void0();
void fn_void1(int);
void fn_void2(int, int);
void fn_void3(int, int, int);
void fn_setptr(int*);
void fn_swap(int*, int*);
int fn_arrget(int[]);
void fn_arrset(int[]);
void fn_ipaset(int*[]);

// --- 関数定義 ---

// Test: noArgFunction
func int fn_noarg()
{
    return 42;
}

// Test: useParameter / callWithExpressionArg
func int fn_id(int i_a)
{
    return i_a;
}

// Test: addTwoArgs
func int fn_add(int i_a, int i_b)
{
    return i_a + i_b;
}

// Test: subTwoArgs (非可換演算 - 引数順序の検証)
func int fn_sub(int i_a, int i_b)
{
    return i_a - i_b;
}

// Test: returnFirstOfThree
func int fn_first(int i_a, int i_b, int i_c)
{
    return i_a;
}

// Test: returnThirdOfThree
func int fn_third(int i_a, int i_b, int i_c)
{
    return i_c;
}

// Test: callNoArgFunction
func void fn_void0()
{
    return;
}

// Test: callWithOneArg
func void fn_void1(int i_a)
{
    return;
}

// Test: callWithTwoArgs
func void fn_void2(int i_a, int i_b)
{
    return;
}

// Test: callWithThreeArgs
func void fn_void3(int i_a, int i_b, int i_c)
{
    return;
}

// Test: pointerArg
func void fn_setptr(int *ip_p)
{
    *ip_p = 100;
    return;
}

// Test: swapPointers
func void fn_swap(int *ip_a, int *ip_b)
{
    int i_t;
    i_t = *ip_a;
    *ip_a = *ip_b;
    *ip_b = i_t;
    return;
}

// Test: arrayArgWithIndirection
func int fn_arrget(int ia_arr[])
{
    ia_arr[0] = 999;
    return ia_arr[0];
}

// Test: array
func void fn_arrset(int ia_arr[])
{
    ia_arr[3] = 100;
    return;
}

// Test: pointerArrayArg
func void fn_ipaset(int *ipa_arr[])
{
    *ipa_arr[0] = 888;
    return;
}

// --- メイン ---

func void main()
{
    int i_x;
    int i_y;
    int ia_data[10];
    int *ipa_data[5];

    // 1: noArgFunction (期待値: 42)
    i_x = fn_noarg();
    output i_x;
    input i_x;  // 入力待ち（デバッガ用）

    // 2: useParameter (期待値: 5)
    i_x = fn_id(5);
    output i_x;
    input i_x;  // 入力待ち（デバッガ用）

    // 3: addTwoArgs (期待値: 7)
    i_x = fn_add(3, 4);
    output i_x;
    input i_x;  // 入力待ち（デバッガ用）

    // 4: subTwoArgs (期待値: 7)  ※左から右にpushなら 10-3=7
    i_x = fn_sub(10, 3);
    output i_x;
    input i_x;  // 入力待ち（デバッガ用）

    // 5: returnFirstOfThree (期待値: 10)
    i_x = fn_first(10, 20, 30);
    output i_x;
    input i_x;  // 入力待ち（デバッガ用）

    // 6: returnThirdOfThree (期待値: 30)
    i_x = fn_third(10, 20, 30);
    output i_x;
    input i_x;  // 入力待ち（デバッガ用）

    // 7: callWithExpressionArg (期待値: 3)
    i_x = fn_id(1 + 2);
    output i_x;
    input i_x;  // 入力待ち（デバッガ用）

    // 8: pointerArg (期待値: 100)
    i_x = 0;
    call fn_setptr(&i_x);
    output i_x;
    input i_x;  // 入力待ち（デバッガ用）

    // 9-10: swapPointers (期待値: 222, 111)
    i_x = 111;
    i_y = 222;
    call fn_swap(&i_x, &i_y);
    output i_x;
    input i_x;  // 入力待ち（デバッガ用）
    output i_y;
    input i_x;  // 入力待ち（デバッガ用）

    // 11: arrayArgWithIndirection (期待値: 999)
    i_x = fn_arrget(ia_data);
    output i_x;
    input i_x;  // 入力待ち（デバッガ用）

    // 12: array (期待値: 100)
    call fn_arrset(ia_data);
    output ia_data[3];
    input i_x;  // 入力待ち（デバッガ用）

    // 13: pointerArrayArg (期待値: 888)
    ipa_data[0] = &i_y;
    call fn_ipaset(ipa_data);
    output i_y;
    input i_x;  // 入力待ち（デバッガ用）

    // void関数の呼び出し (クラッシュしなければOK)
    call fn_void0();
    call fn_void1(1);
    call fn_void2(1, 2);
    call fn_void3(1, 2, 3);

    // 14: sentinel (期待値: 9999)
    output 9999;

    return;
}
