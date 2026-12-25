package lang.c.parse;

import org.junit.Test;

import lang.FatalErrorException;
import lang.c.testhelpter.CodeGenTestHelper;

/**
 * 関数の引数のコード生成テスト
 *
 * 関数引数に関するコード生成をテストする。
 *
 * テスト項目:
 * 1. 引数付き関数呼び出し（実引数をスタックに積む）
 * 2. 引数付き関数定義（仮引数へのアクセス）
 * 3. 関数呼び出し後のスタッククリーンアップ
 * 4. 複数引数のスタック配置
 * 5. ポインタ引数、配列引数
 */
public class T13_51CodeGenTest {
  CodeGenTestHelper<Program> helper = new CodeGenTestHelper<>(Program.class);

  // 引数1つの関数

  @Test
  public void callWithOneArg() throws FatalErrorException {
    // 引数1つの関数呼び出し
    // 実引数をスタックに積んでからJSR、戻ったらSPを1減らす
    String testData = "void f(int); func void f(int i_a){ return; } func void main(){ call f(1); return; }";
    String expected = """
          .= 0x0100
          JMP __START
        ; グローバル変数領域（テストヘルパーが追加）
        i_a: .word 100
        i_b: .word 200
        i_c: .word 250
        ip_d: .word 0x0103
        ip_e: .word 0x0109
        ia_f: .blkw 4
        ipa_g: .blkw 4
        c_h: .word 400
        ; 関数f
        __f:
          MOV R4, (SP)+       ; 旧R4退避
          MOV SP, R4          ; フレームポインタ設定
          JMP RET__f          ; return
        RET__f:
          MOV R4, SP          ; ローカル領域破棄
          MOV -(SP), R4       ; 旧R4復帰
          RET
        ; 関数main
        __main:
          MOV R4, (SP)+
          MOV SP, R4
          MOV #1, (SP)+       ; 引数をスタックに積む
          JSR __f             ; 関数呼び出し
          SUB #1, SP          ; スタッククリーンアップ（引数1つ分）
          JMP RET__main
        RET__main:
          MOV R4, SP
          MOV -(SP), R4
          RET
        __START:
          MOV #0x1000, SP
          JSR __main
          JMP __end
        __end:
          HLT
          .end
        """;
    helper.checkCodeGen(testData, expected);
  }

  @Test
  public void useParameter() throws FatalErrorException {
    // 仮引数を使用して値を返す
    String testData = "int f(int); func int f(int i_a){ return i_a; } func void main(){ int i_x; i_x = f(5); return; }";
    String expected = """
          .= 0x0100
          JMP __START
        i_a: .word 100
        i_b: .word 200
        i_c: .word 250
        ip_d: .word 0x0103
        ip_e: .word 0x0109
        ia_f: .blkw 4
        ipa_g: .blkw 4
        c_h: .word 400
        __f:
          MOV R4, (SP)+
          MOV SP, R4
        ; i_aを参照（R4 - 3 の位置）
         MOV R4, R0
         SUB #3, R0
         MOV R0, (SP)+        ; Ident: アドレスをスタックに積む
         MOV -(SP), R0        ; AddressToValue: アドレスを取り出す
         MOV (R0), (SP)+      ; AddressToValue: 間接参照して値をスタックに積む
          MOV -(SP), R0       ; return値をR0に
          JMP RET__f
        RET__f:
          MOV R4, SP
          MOV -(SP), R4
          RET
        __main:
          MOV R4, (SP)+
          MOV SP, R4
         ADD #1, SP           ; ローカル変数i_x
         MOV R4, R0
         MOV R0, (SP)+        ; i_xのアドレス
          MOV #5, (SP)+       ; 引数5
          JSR __f
          SUB #1, SP          ; スタッククリーンアップ
         MOV R0, (SP)+        ; 返却値
         MOV -(SP), R1
         MOV -(SP), R0
         MOV R1, (R0)
          JMP RET__main
        RET__main:
          MOV R4, SP
          MOV -(SP), R4
          RET
        __START:
          MOV #0x1000, SP
          JSR __main
          JMP __end
        __end:
          HLT
          .end
        """;
    helper.checkCodeGen(testData, expected);
  }

  @Test
  public void array() throws FatalErrorException {
    // 配列引数に代入して同じ要素を返す
    String testData = "int f(int[]); func int f(int ia_arr[]){ ia_arr[3] = 100; return ia_arr[3]; } func void main(){ int ia_data[10]; call f(ia_data); return; }";
    String expected = """
          .= 0x0100
          JMP __START
        i_a: .word 100
        i_b: .word 200
        i_c: .word 250
        ip_d: .word 0x0103
        ip_e: .word 0x0109
        ia_f: .blkw 4
        ipa_g: .blkw 4
        c_h: .word 400
        __f:
          MOV R4, (SP)+
          MOV SP, R4
         MOV R4, R0
         SUB #3, R0
         MOV R0, (SP)+
         MOV #3, (SP)+
         MOV -(SP), R0
         MOV -(SP), R1
         MOV (R1), R1         ; 配列引数の実アドレスを取得
         ADD R1, R0
         MOV R0, (SP)+
         MOV #100, (SP)+
         MOV -(SP), R1
         MOV -(SP), R0
         MOV R1, (R0)
         MOV R4, R0
         SUB #3, R0
         MOV R0, (SP)+
         MOV #3, (SP)+
         MOV -(SP), R0
         MOV -(SP), R1
         MOV (R1), R1         ; 配列引数の実アドレスを取得
         ADD R1, R0
         MOV R0, (SP)+
         MOV -(SP), R0
         MOV (R0), (SP)+
          MOV -(SP), R0
          JMP RET__f
        RET__f:
          MOV R4, SP
          MOV -(SP), R4
          RET
        __main:
          MOV R4, (SP)+
          MOV SP, R4
         ADD #10, SP
         MOV R4, R0
         MOV R0, (SP)+
          JSR __f
          SUB #1, SP
          JMP RET__main
        RET__main:
          MOV R4, SP
          MOV -(SP), R4
          RET
        __START:
          MOV #0x1000, SP
          JSR __main
          JMP __end
        __end:
          HLT
          .end
        """;
    helper.checkCodeGen(testData, expected);
  }

  // 引数2つの関数

  @Test
  public void callWithTwoArgs() throws FatalErrorException {
    // 引数2つの関数呼び出し
    // 左から右の順で積む
    String testData = "void f(int, int); func void f(int i_a, int i_b){ return; } func void main(){ call f(1, 2); return; }";
    String expected = """
          .= 0x0100
          JMP __START
        i_a: .word 100
        i_b: .word 200
        i_c: .word 250
        ip_d: .word 0x0103
        ip_e: .word 0x0109
        ia_f: .blkw 4
        ipa_g: .blkw 4
        c_h: .word 400
        __f:
          MOV R4, (SP)+
          MOV SP, R4
          JMP RET__f
        RET__f:
          MOV R4, SP
          MOV -(SP), R4
          RET
        __main:
          MOV R4, (SP)+
          MOV SP, R4
          MOV #1, (SP)+       ; 第1引数を積む
          MOV #2, (SP)+       ; 第2引数を積む
          JSR __f
          SUB #2, SP          ; スタッククリーンアップ（引数2つ分）
          JMP RET__main
        RET__main:
          MOV R4, SP
          MOV -(SP), R4
          RET
        __START:
          MOV #0x1000, SP
          JSR __main
          JMP __end
        __end:
          HLT
          .end
        """;
    helper.checkCodeGen(testData, expected);
  }

  @Test
  public void addTwoArgs() throws FatalErrorException {
    // 2つの引数を加算して返す
    String testData = "int add(int, int); func int add(int i_a, int i_b){ return i_a + i_b; } func void main(){ int i_x; i_x = add(3, 4); return; }";
    String expected = """
          .= 0x0100
          JMP __START
        i_a: .word 100
        i_b: .word 200
        i_c: .word 250
        ip_d: .word 0x0103
        ip_e: .word 0x0109
        ia_f: .blkw 4
        ipa_g: .blkw 4
        c_h: .word 400
        __add:
          MOV R4, (SP)+
          MOV SP, R4
        ; i_a (R4 - 4)
         MOV R4, R0
         SUB #4, R0
         MOV R0, (SP)+        ; Ident: アドレスをスタックに積む
         MOV -(SP), R0        ; AddressToValue: アドレスを取り出す
         MOV (R0), (SP)+      ; AddressToValue: 間接参照して値をスタックに積む
        ; i_b (R4 - 3)
         MOV R4, R0
         SUB #3, R0
         MOV R0, (SP)+        ; Ident: アドレスをスタックに積む
         MOV -(SP), R0        ; AddressToValue: アドレスを取り出す
         MOV (R0), (SP)+      ; AddressToValue: 間接参照して値をスタックに積む
        ; i_a + i_b
         MOV -(SP), R0        ; ExpressionAdd: 右(i_b)を取り出す
         MOV -(SP), R1        ; ExpressionAdd: 左(i_a)を取り出す
         ADD R1, R0
         MOV R0, (SP)+
          MOV -(SP), R0
          JMP RET__add
        RET__add:
          MOV R4, SP
          MOV -(SP), R4
          RET
        __main:
          MOV R4, (SP)+
          MOV SP, R4
         ADD #1, SP
         MOV R4, R0
         MOV R0, (SP)+
          MOV #3, (SP)+       ; 第1引数
          MOV #4, (SP)+       ; 第2引数
          JSR __add
          SUB #2, SP
         MOV R0, (SP)+
         MOV -(SP), R1
         MOV -(SP), R0
         MOV R1, (R0)
          JMP RET__main
        RET__main:
          MOV R4, SP
          MOV -(SP), R4
          RET
        __START:
          MOV #0x1000, SP
          JSR __main
          JMP __end
        __end:
          HLT
          .end
        """;
    helper.checkCodeGen(testData, expected);
  }

  // 引数3つの関数

  @Test
  public void callWithThreeArgs() throws FatalErrorException {
    String testData = "void f(int, int, int); func void f(int i_a, int i_b, int i_c){ return; } func void main(){ call f(1, 2, 3); return; }";
    String expected = """
          .= 0x0100
          JMP __START
        i_a: .word 100
        i_b: .word 200
        i_c: .word 250
        ip_d: .word 0x0103
        ip_e: .word 0x0109
        ia_f: .blkw 4
        ipa_g: .blkw 4
        c_h: .word 400
        __f:
          MOV R4, (SP)+
          MOV SP, R4
          JMP RET__f
        RET__f:
          MOV R4, SP
          MOV -(SP), R4
          RET
        __main:
          MOV R4, (SP)+
          MOV SP, R4
          MOV #1, (SP)+       ; 第1引数
          MOV #2, (SP)+       ; 第2引数
          MOV #3, (SP)+       ; 第3引数
          JSR __f
          SUB #3, SP          ; スタッククリーンアップ（引数3つ分）
          JMP RET__main
        RET__main:
          MOV R4, SP
          MOV -(SP), R4
          RET
        __START:
          MOV #0x1000, SP
          JSR __main
          JMP __end
        __end:
          HLT
          .end
        """;
    helper.checkCodeGen(testData, expected);
  }

  // 引数なし関数との互換性

  @Test
  public void noArgFunction() throws FatalErrorException {
    // 引数なし関数が動作すること
    String testData = "func int f(){ return 1; } func void main(){ return; }";
    String expected = """
          .= 0x0100
          JMP __START
        i_a: .word 100
        i_b: .word 200
        i_c: .word 250
        ip_d: .word 0x0103
        ip_e: .word 0x0109
        ia_f: .blkw 4
        ipa_g: .blkw 4
        c_h: .word 400
        __f:
          MOV R4, (SP)+
          MOV SP, R4
          MOV #1, (SP)+
          MOV -(SP), R0
          JMP RET__f
        RET__f:
          MOV R4, SP
          MOV -(SP), R4
          RET
        __main:
          MOV R4, (SP)+
          MOV SP, R4
          JMP RET__main
        RET__main:
          MOV R4, SP
          MOV -(SP), R4
          RET
        __START:
          MOV #0x1000, SP
          JSR __main
          JMP __end
        __end:
          HLT
          .end
        """;
    helper.checkCodeGen(testData, expected);
  }

  @Test
  public void callNoArgFunction() throws FatalErrorException {
    // 引数なし関数呼び出し（SUB命令なし）
    String testData = "void f(); func void f(){ return; } func void main(){ call f(); return; }";
    String expected = """
          .= 0x0100
          JMP __START
        i_a: .word 100
        i_b: .word 200
        i_c: .word 250
        ip_d: .word 0x0103
        ip_e: .word 0x0109
        ia_f: .blkw 4
        ipa_g: .blkw 4
        c_h: .word 400
        __f:
          MOV R4, (SP)+
          MOV SP, R4
          JMP RET__f
        RET__f:
          MOV R4, SP
          MOV -(SP), R4
          RET
        __main:
          MOV R4, (SP)+
          MOV SP, R4
          JSR __f
        ; 引数なしなのでSUB命令なし
          JMP RET__main
        RET__main:
          MOV R4, SP
          MOV -(SP), R4
          RET
        __START:
          MOV #0x1000, SP
          JSR __main
          JMP __end
        __end:
          HLT
          .end
        """;
    helper.checkCodeGen(testData, expected);
  }

  // 配列型引数
  @Test
  public void callWithExpressionArg() throws FatalErrorException {
    // 引数に式を渡す
    String testData = "void f(int); func void f(int i_a){ return; } func void main(){ call f(1 + 2); return; }";
    String expected = """
          .= 0x0100
          JMP __START
        i_a: .word 100
        i_b: .word 200
        i_c: .word 250
        ip_d: .word 0x0103
        ip_e: .word 0x0109
        ia_f: .blkw 4
        ipa_g: .blkw 4
        c_h: .word 400
        __f:
          MOV R4, (SP)+
          MOV SP, R4
          JMP RET__f
        RET__f:
          MOV R4, SP
          MOV -(SP), R4
          RET
        __main:
          MOV R4, (SP)+
          MOV SP, R4
        ; 1 + 2 を計算してスタックに積む
          MOV #1, (SP)+
          MOV #2, (SP)+
         MOV -(SP), R0        ; ExpressionAdd: 右を取り出す
         MOV -(SP), R1        ; ExpressionAdd: 左を取り出す
         ADD R1, R0
         MOV R0, (SP)+
          JSR __f
          SUB #1, SP
          JMP RET__main
        RET__main:
          MOV R4, SP
          MOV -(SP), R4
          RET
        __START:
          MOV #0x1000, SP
          JSR __main
          JMP __end
        __end:
          HLT
          .end
        """;
    helper.checkCodeGen(testData, expected);
  }

  // 配列引数（間接参照が必要なケース）- グローバル配列ia_fを使用
  @Test
  public void arrayArgWithIndirection() throws FatalErrorException {
    // 配列引数への代入と参照（配列引数は間接参照が必要）
    // グローバルia_fを使用
    String testData = "int f(int[]); func int f(int ia_arr[]){ ia_arr[0] = 999; return ia_arr[0]; } func void main(){ i_a = f(ia_f); return; }";
    String expected = """
          .= 0x0100
          JMP __START
        i_a: .word 100
        i_b: .word 200
        i_c: .word 250
        ip_d: .word 0x0103
        ip_e: .word 0x0109
        ia_f: .blkw 4
        ipa_g: .blkw 4
        c_h: .word 400
        __f:
          MOV R4, (SP)+
          MOV SP, R4
        ; ia_arr[0] = 999 (左辺)
         MOV R4, R0
         SUB #3, R0
         MOV R0, (SP)+
         MOV #0, (SP)+
         MOV -(SP), R0
         MOV -(SP), R1
         MOV (R1), R1         ; 配列引数の実アドレスを取得（間接参照）
         ADD R1, R0
         MOV R0, (SP)+
         MOV #999, (SP)+
         MOV -(SP), R1
         MOV -(SP), R0
         MOV R1, (R0)
        ; return ia_arr[0] (右辺)
         MOV R4, R0
         SUB #3, R0
         MOV R0, (SP)+
         MOV #0, (SP)+
         MOV -(SP), R0
         MOV -(SP), R1
         MOV (R1), R1         ; 配列引数の実アドレスを取得（間接参照）
         ADD R1, R0
         MOV R0, (SP)+
         MOV -(SP), R0
         MOV (R0), (SP)+
          MOV -(SP), R0
          JMP RET__f
        RET__f:
          MOV R4, SP
          MOV -(SP), R4
          RET
        __main:
          MOV R4, (SP)+
          MOV SP, R4
         MOV #i_a, (SP)+
         MOV #ia_f, (SP)+
          JSR __f
          SUB #1, SP
         MOV R0, (SP)+
         MOV -(SP), R1
         MOV -(SP), R0
         MOV R1, (R0)
          JMP RET__main
        RET__main:
          MOV R4, SP
          MOV -(SP), R4
          RET
        __START:
          MOV #0x1000, SP
          JSR __main
          JMP __end
        __end:
          HLT
          .end
        """;
    helper.checkCodeGen(testData, expected);
  }

  // ポインタ配列引数（*ipa_arr[i]形式）- グローバル配列ipa_gを使用
  // ipa_g[0]=0x0102(i_aのアドレス), ipa_g[1]=0x0103(i_bのアドレス)で初期化済み
  @Test
  public void pointerArrayArg() throws FatalErrorException {
    // ポインタ配列引数への代入（*ipa_arr[0] = value形式）
    // ipa_g[0]は既にi_aのアドレス(0x0102)で初期化されている
    String testData = "void f(int*[]); func void f(int *ipa_arr[]){ *ipa_arr[0] = 999; return; } func void main(){ call f(ipa_g); return; }";
    String expected = """
          .= 0x0100
          JMP __START
        i_a: .word 100
        i_b: .word 200
        i_c: .word 250
        ip_d: .word 0x0103
        ip_e: .word 0x0109
        ia_f: .blkw 4
        ipa_g: .blkw 4
        c_h: .word 400
        __f:
          MOV R4, (SP)+
          MOV SP, R4
        ; *ipa_arr[0] = 999
         MOV R4, R0
         SUB #3, R0
         MOV R0, (SP)+
         MOV #0, (SP)+
         MOV -(SP), R0
         MOV -(SP), R1
         MOV (R1), R1         ; 配列引数の実アドレスを取得
         ADD R1, R0
         MOV R0, (SP)+
         MOV -(SP), R0
         MOV (R0), (SP)+      ; PrimaryMult: ipa_arr[0]の値（ポインタ）を取得
         MOV #999, (SP)+
         MOV -(SP), R1
         MOV -(SP), R0
         MOV R1, (R0)         ; ポインタの指す先に代入
          JMP RET__f
        RET__f:
          MOV R4, SP
          MOV -(SP), R4
          RET
        __main:
          MOV R4, (SP)+
          MOV SP, R4
        ; call f(ipa_g)
         MOV #ipa_g, (SP)+
          JSR __f
          SUB #1, SP
          JMP RET__main
        RET__main:
          MOV R4, SP
          MOV -(SP), R4
          RET
        __START:
          MOV #0x1000, SP
          JSR __main
          JMP __end
        __end:
          HLT
          .end
        """;
    helper.checkCodeGen(testData, expected);
  }

  // 非可換演算（減算）で引数プッシュ順序を検証
  @Test
  public void subTwoArgs() throws FatalErrorException {
    // sub(10, 3) → 左から右に積む → i_a=10, i_b=3 → return i_a - i_b = 7
    String testData = "int sub(int, int); func int sub(int i_a, int i_b){ return i_a - i_b; } func void main(){ int i_x; i_x = sub(10, 3); return; }";
    String expected = """
          .= 0x0100
          JMP __START
        i_a: .word 100
        i_b: .word 200
        i_c: .word 250
        ip_d: .word 0x0103
        ip_e: .word 0x0109
        ia_f: .blkw 4
        ipa_g: .blkw 4
        c_h: .word 400
        __sub:
          MOV R4, (SP)+
          MOV SP, R4
        ; i_a (R4 - 4)
         MOV R4, R0
         SUB #4, R0
         MOV R0, (SP)+
         MOV -(SP), R0
         MOV (R0), (SP)+
        ; i_b (R4 - 3)
         MOV R4, R0
         SUB #3, R0
         MOV R0, (SP)+
         MOV -(SP), R0
         MOV (R0), (SP)+
        ; i_a - i_b
         MOV -(SP), R1        ; ExpressionSub: 右(i_b)を取り出す
         MOV -(SP), R0        ; ExpressionSub: 左(i_a)を取り出す
         SUB R1, R0
         MOV R0, (SP)+
          MOV -(SP), R0
          JMP RET__sub
        RET__sub:
          MOV R4, SP
          MOV -(SP), R4
          RET
        __main:
          MOV R4, (SP)+
          MOV SP, R4
         ADD #1, SP
         MOV R4, R0
         MOV R0, (SP)+
          MOV #10, (SP)+      ; 第1引数
          MOV #3, (SP)+       ; 第2引数
          JSR __sub
          SUB #2, SP
         MOV R0, (SP)+
         MOV -(SP), R1
         MOV -(SP), R0
         MOV R1, (R0)
          JMP RET__main
        RET__main:
          MOV R4, SP
          MOV -(SP), R4
          RET
        __START:
          MOV #0x1000, SP
          JSR __main
          JMP __end
        __end:
          HLT
          .end
        """;
    helper.checkCodeGen(testData, expected);
  }

  // 3引数関数のオフセット検証

  @Test
  public void returnFirstOfThree() throws FatalErrorException {
    // 3引数関数で最初のパラメータ(R4-5)を返す
    String testData = "int first(int, int, int); func int first(int i_a, int i_b, int i_c){ return i_a; } func void main(){ int i_x; i_x = first(10, 20, 30); return; }";
    String expected = """
          .= 0x0100
          JMP __START
        i_a: .word 100
        i_b: .word 200
        i_c: .word 250
        ip_d: .word 0x0103
        ip_e: .word 0x0109
        ia_f: .blkw 4
        ipa_g: .blkw 4
        c_h: .word 400
        __first:
          MOV R4, (SP)+
          MOV SP, R4
        ; i_a (R4 - 5)
         MOV R4, R0
         SUB #5, R0
         MOV R0, (SP)+
         MOV -(SP), R0
         MOV (R0), (SP)+
          MOV -(SP), R0
          JMP RET__first
        RET__first:
          MOV R4, SP
          MOV -(SP), R4
          RET
        __main:
          MOV R4, (SP)+
          MOV SP, R4
         ADD #1, SP
         MOV R4, R0
         MOV R0, (SP)+
          MOV #10, (SP)+
          MOV #20, (SP)+
          MOV #30, (SP)+
          JSR __first
          SUB #3, SP
         MOV R0, (SP)+
         MOV -(SP), R1
         MOV -(SP), R0
         MOV R1, (R0)
          JMP RET__main
        RET__main:
          MOV R4, SP
          MOV -(SP), R4
          RET
        __START:
          MOV #0x1000, SP
          JSR __main
          JMP __end
        __end:
          HLT
          .end
        """;
    helper.checkCodeGen(testData, expected);
  }

  @Test
  public void returnThirdOfThree() throws FatalErrorException {
    // 3引数関数で最後のパラメータ(R4-3)を返す
    String testData = "int third(int, int, int); func int third(int i_a, int i_b, int i_c){ return i_c; } func void main(){ int i_x; i_x = third(10, 20, 30); return; }";
    String expected = """
          .= 0x0100
          JMP __START
        i_a: .word 100
        i_b: .word 200
        i_c: .word 250
        ip_d: .word 0x0103
        ip_e: .word 0x0109
        ia_f: .blkw 4
        ipa_g: .blkw 4
        c_h: .word 400
        __third:
          MOV R4, (SP)+
          MOV SP, R4
        ; i_c (R4 - 3)
         MOV R4, R0
         SUB #3, R0
         MOV R0, (SP)+
         MOV -(SP), R0
         MOV (R0), (SP)+
          MOV -(SP), R0
          JMP RET__third
        RET__third:
          MOV R4, SP
          MOV -(SP), R4
          RET
        __main:
          MOV R4, (SP)+
          MOV SP, R4
         ADD #1, SP
         MOV R4, R0
         MOV R0, (SP)+
          MOV #10, (SP)+
          MOV #20, (SP)+
          MOV #30, (SP)+
          JSR __third
          SUB #3, SP
         MOV R0, (SP)+
         MOV -(SP), R1
         MOV -(SP), R0
         MOV R1, (R0)
          JMP RET__main
        RET__main:
          MOV R4, SP
          MOV -(SP), R4
          RET
        __START:
          MOV #0x1000, SP
          JSR __main
          JMP __end
        __end:
          HLT
          .end
        """;
    helper.checkCodeGen(testData, expected);
  }

  // swapパターン（ポインタ引数による値の交換）

  @Test
  public void swapPointers() throws FatalErrorException {
    // swap(&i_a, &i_b) でポインタ引数を使った値の交換
    String testData = "void swap(int*, int*); func void swap(int *ip_a, int *ip_b){ int i_t; i_t = *ip_a; *ip_a = *ip_b; *ip_b = i_t; return; } func void main(){ call swap(&i_a, &i_b); return; }";
    String expected = """
          .= 0x0100
          JMP __START
        i_a: .word 100
        i_b: .word 200
        i_c: .word 250
        ip_d: .word 0x0103
        ip_e: .word 0x0109
        ia_f: .blkw 4
        ipa_g: .blkw 4
        c_h: .word 400
        __swap:
          MOV R4, (SP)+
          MOV SP, R4
         ADD #1, SP
        ; i_t = *ip_a
         MOV R4, R0
         MOV R0, (SP)+
         MOV R4, R0
         SUB #4, R0
         MOV R0, (SP)+
         MOV -(SP), R0
         MOV (R0), (SP)+
         MOV -(SP), R0
         MOV (R0), (SP)+
         MOV -(SP), R1
         MOV -(SP), R0
         MOV R1, (R0)
        ; *ip_a = *ip_b
         MOV R4, R0
         SUB #4, R0
         MOV R0, (SP)+
         MOV -(SP), R0
         MOV (R0), (SP)+
         MOV R4, R0
         SUB #3, R0
         MOV R0, (SP)+
         MOV -(SP), R0
         MOV (R0), (SP)+
         MOV -(SP), R0
         MOV (R0), (SP)+
         MOV -(SP), R1
         MOV -(SP), R0
         MOV R1, (R0)
        ; *ip_b = i_t
         MOV R4, R0
         SUB #3, R0
         MOV R0, (SP)+
         MOV -(SP), R0
         MOV (R0), (SP)+
         MOV R4, R0
         MOV R0, (SP)+
         MOV -(SP), R0
         MOV (R0), (SP)+
         MOV -(SP), R1
         MOV -(SP), R0
         MOV R1, (R0)
          JMP RET__swap
        RET__swap:
          MOV R4, SP
          MOV -(SP), R4
          RET
        __main:
          MOV R4, (SP)+
          MOV SP, R4
         MOV #i_a, (SP)+
         MOV #i_b, (SP)+
          JSR __swap
          SUB #2, SP
          JMP RET__main
        RET__main:
          MOV R4, SP
          MOV -(SP), R4
          RET
        __START:
          MOV #0x1000, SP
          JSR __main
          JMP __end
        __end:
          HLT
          .end
        """;
    helper.checkCodeGen(testData, expected);
  }

  // ポインタ引数
  @Test
  public void pointerArg() throws FatalErrorException {
    // ポインタ引数への間接参照代入（*ip_ptr = value形式）
    String testData = "void f(int*); func void f(int *ip_ptr){ *ip_ptr = 100; return; } func void main(){ call f(&i_a); return; }";
    String expected = """
          .= 0x0100
          JMP __START
        i_a: .word 100
        i_b: .word 200
        i_c: .word 250
        ip_d: .word 0x0103
        ip_e: .word 0x0109
        ia_f: .blkw 4
        ipa_g: .blkw 4
        c_h: .word 400
        __f:
          MOV R4, (SP)+
          MOV SP, R4
        ; *ip_ptr = 100
         MOV R4, R0
         SUB #3, R0
         MOV R0, (SP)+
         MOV -(SP), R0
         MOV (R0), (SP)+      ; PrimaryMult: ip_ptrの値（アドレス）を取得
         MOV #100, (SP)+
         MOV -(SP), R1
         MOV -(SP), R0
         MOV R1, (R0)         ; ポインタの指す先に代入
          JMP RET__f
        RET__f:
          MOV R4, SP
          MOV -(SP), R4
          RET
        __main:
          MOV R4, (SP)+
          MOV SP, R4
         MOV #i_a, (SP)+
          JSR __f
          SUB #1, SP
          JMP RET__main
        RET__main:
          MOV R4, SP
          MOV -(SP), R4
          RET
        __START:
          MOV #0x1000, SP
          JSR __main
          JMP __end
        __end:
          HLT
          .end
        """;
    helper.checkCodeGen(testData, expected);
  }
}
