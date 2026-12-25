# minicv

C 言語に似た小さな言語 CV を，教育用 CPU SEP3 のアセンブリに変換するコンパイラである．
Java で字句解析，構文解析（再帰下降），意味解析（型検査），コード生成を実装している．

## 使い方

Java 21 と Maven が必要である．

```bash
mvn package
java -jar target/minicv.jar examples/factorial.c factorial.s
```

出力ファイルを省略すると標準出力に出す．エラーがあった場合は終了コード 1 を返し，ファイルは作らない．
`--test-vars` を付けると，単体テスト用の固定の変数（`i_a` など）を付け，`MUL`, `DIV` を付けない形式で出力する．

## 例

```c
int fact(int);

func int fact(int n) {
  if (n <= 1) { return 1; }
  return n * fact(n - 1);
}

func void main() {
  int x;
  input x;
  output fact(x);
  return;
}
```

SEP3 シミュレータで実行した結果:

```
PASS  factorial.c      in=[5] out=[120]
PASS  factorial.c      in=[7] out=[5040]
PASS  gcd.c            in=[1071 1029] out=[21]
PASS  bubble_sort.c    in=[5 -2 9 0 3] out=[-2 0 3 5 9]
---- 14 passed, 0 failed
```

ほかのサンプルは `examples/` にある（再帰，ポインタ引数，配列，相互再帰など）．

## BNF

```
program        ::= { declaration } { function } EOF

function    ::= FUNC ( INT [ MULT ] | VOID ) IDENT LPAR [ argList ] RPAR declblock
argList     ::= argItem { COMMA argItem }
argItem     ::= INT [ MULT ] IDENT [ LBRA RBRA ]

declblock      ::= LCUR { declaration } { statement } RCUR

declaration    ::= intDecl | constDecl | voidDecl
intDecl        ::= INT declItem { COMMA declItem } SEMI
constDecl      ::= CONST INT constItem { COMMA constItem } SEMI
voidDecl    ::= VOID IDENT LPAR [ typeList ] RPAR { COMMA IDENT LPAR [ typeList ] RPAR } SEMI
constItem      ::= [ MULT ] IDENT ASSIGN [ AMP ] NUM
declItem    ::= [ MULT ] IDENT [ LBRA NUM RBRA | LPAR [ typeList ] RPAR ]
typeList    ::= typeItem { COMMA typeItem }
typeItem    ::= INT [ MULT ] [ LBRA RBRA ]

statement      ::= statementAssign | statementInput | statementOutput
                  | statementIf | statementWhile | statementBlock
                  | statementCall | statementReturn

statementAssign  ::= primary ASSIGN expression SEMI
statementInput   ::= INPUT primary SEMI
statementOutput  ::= OUTPUT expression SEMI
statementIf      ::= IF conditionBlock statement [ ELSE statement ]
statementWhile   ::= WHILE conditionBlock statement
statementBlock   ::= LCUR { statement } RCUR
statementCall ::= CALL ident LPAR [ expression { COMMA expression } ] RPAR SEMI
statementReturn  ::= RETURN [ expression ] SEMI

expression       ::= term { expressionAdd | expressionSub }
expressionAdd    ::= PLUS term
expressionSub    ::= MINUS term
term             ::= factor { termMult | termDiv }
termMult         ::= MULT factor
termDiv          ::= DIV factor
factor           ::= plusFactor | minusFactor | unsignedFactor
plusFactor       ::= PLUS unsignedFactor
minusFactor      ::= MINUS unsignedFactor
unsignedFactor   ::= factorAmp | number | LPAR expression RPAR | addressToValue
factorAmp        ::= AMP ( number | primary )
addressToValue   ::= primary
primary          ::= primaryMult | variable
primaryMult      ::= MULT variable
variable         ::= ident [ array | call ]
call         ::= LPAR [ expression { COMMA expression } ] RPAR
array            ::= LBRA expression RBRA
ident            ::= IDENT
number           ::= NUM

condition        ::= conditionTerm { conditionOr }
conditionOr      ::= OR conditionTerm
conditionTerm    ::= conditionNot { conditionAnd }
conditionAnd     ::= AND conditionNot
conditionNot     ::= NOT conditionNot | conditionFactor
conditionFactor  ::= conditionBlock | conditionPrimary | TRUE | FALSE
conditionPrimary ::= expression ( conditionLT | conditionLE | conditionGT | conditionGE | conditionEQ | conditionNE )
conditionBlock   ::= LPAR condition RPAR
conditionLT      ::= LT expression
conditionLE      ::= LE expression
conditionGT      ::= GT expression
conditionGE      ::= GE expression
conditionEQ      ::= EQ expression
conditionNE      ::= NE expression
```

## 構成

```
src/main/java/lang/          字句解析・構文解析の基盤
src/main/java/lang/c/        CV 用の字句解析，記号表，型，コード出力
src/main/java/lang/c/parse/  構文規則ごとのクラス（parse, semanticCheck, codeGen）
src/main/resources/lang/c/runtime/  掛け算・割り算のサブルーチン
src/test/java/               単体テスト（段階ごと）
docs/SPEC.md                 関数の引数の仕様，エラーの分類と回復，スタックフレーム
docs/T13_testcases.md        関数の引数のテストケース一覧
```

## 作った順番

足し算だけの言語から始めて，少しずつ文法を広げた．
各段階で FIRST 集合，構文解析，意味解析，コード生成のテストを作りながら実装した．

| 段階 | 追加した内容 |
|---|---|
| 1〜3 | 減算，コメント，`&`，単項の `+` `-`，掛け算・割り算 |
| 4 | 変数，ポインタ，配列 |
| 5 | 代入，`input`，`output` |
| 6〜8 | 比較，`if`，`while`，`&&` `\|\|` `!` |
| 9 | エラーの分類（警告 / 回復可能 / 致命的）と回復 |
| 10〜11 | 変数・定数の宣言，局所変数 |
| 12〜13 | 関数，`return`，プロトタイプ宣言，引数 |

テストは 589 件ある．このうち 74 件は初期の文法向けのもので，文法を広げたときに `@Ignore` にした．

## SEP3 での実行

SEP3 には乗算・除算命令がないので，掛け算・割り算のサブルーチン（`MUL`, `DIV`）を SEP3 のアセンブリで書き，使ったときだけ出力に付けている．

SEP3 シミュレータを画面なしで動かし，サンプルの実行結果を確かめるスクリプトがある．SEP3 のアセンブラとシミュレータはこのリポジトリには入れていない．

```bash
SEP3_ASM_JAR=sep3asm.jar SEP3_SIM_JAR=sep3simurator.jar scripts/run-examples.sh
```

## 担当範囲

`src/main/java/lang/` 直下の基盤，最初の段階の構文規則，テストヘルパーは既存のものを使っている．
それ以外（構文規則・意味解析・コード生成の実装，テスト，`MUL`, `DIV`，実行スクリプト）は自分で作成した．
