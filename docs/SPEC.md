# CV 言語の仕様

## 関数の引数

### 概要
関数に引数を渡せるようにする。以下の機能を追加する：
- 関数定義時の仮引数（parameter）
- 関数呼び出し時の実引数（argument）
- プロトタイプ宣言での型リスト

### 用語説明
```
func int add(int i_a, int i_b) { ... }  // i_a, i_b は「仮引数」
i_result = add(1, 2);                    // 1, 2 は「実引数」
```

### 新規BNF

#### ArgList（引数リスト）
```
argList ::= argItem { COMMA argItem }
```
- 関数定義の `()` 内に現れる
- 1つ以上の argItem をカンマ区切りで並べる

#### ArgItem（引数項目）
```
argItem ::= INT [ MULT ] IDENT [ LBRA RBRA ]
```
- `int i_a` → 整数型
- `int *ip_a` → ポインタ型
- `int ia_a[]` → 配列型（先頭アドレスを受け取る）
- `int *ipa_a[]` → ポインタ配列型

#### TypeList（型リスト）
```
typeList ::= typeItem { COMMA typeItem }
```
- プロトタイプ宣言の `()` 内に現れる
- 変数名は含まない（型情報のみ）

#### TypeItem（型項目）
```
typeItem ::= INT [ MULT ] [ LBRA RBRA ]
```
- `int` → 整数型
- `int*` → ポインタ型
- `int[]` → 配列型
- `int*[]` → ポインタ配列型

### 変更BNF

#### Function
```
// 引数なし
function ::= FUNC ( INT [ MULT ] | VOID ) IDENT LPAR RPAR declblock

// 引数あり
function ::= FUNC ( INT [ MULT ] | VOID ) IDENT LPAR [ argList ] RPAR declblock
```

#### Call
```
// 引数なし
call ::= LPAR RPAR

// 引数あり
call ::= LPAR [ expression { COMMA expression } ] RPAR
```

#### StatementCall
```
// 引数なし
statementCall ::= CALL ident LPAR RPAR SEMI

// 引数あり
statementCall ::= CALL ident LPAR [ expression { COMMA expression } ] RPAR SEMI
```

#### VoidDecl
```
// 引数なし
voidDecl ::= VOID IDENT LPAR RPAR { COMMA IDENT LPAR RPAR } SEMI

// 引数あり
voidDecl ::= VOID IDENT LPAR [ typeList ] RPAR { COMMA IDENT LPAR [ typeList ] RPAR } SEMI
```

#### DeclItem
```
// 引数なし
declItem ::= [ MULT ] IDENT [ LBRA NUM RBRA | LPAR RPAR ]

// 引数あり
declItem ::= [ MULT ] IDENT [ LBRA NUM RBRA | LPAR [ typeList ] RPAR ]
```

---

## 関数の引数のエラー定義

### ArgList
| 状況 | エラー種別 | 説明 |
|------|------------|------|
| argItem が読めない | recoverableError | 引数リストの開始が不正 |

### ArgItem
| 状況 | エラー種別 | 説明 |
|------|------------|------|
| `INT` 欠落 | recoverableError | 引数の型が必要 |
| `IDENT` 欠落 | recoverableError | 引数名が必要 |
| `[` の後に `]` がない | warning | `]` を補って継続 |

### TypeList
| 状況 | エラー種別 | 説明 |
|------|------------|------|
| typeItem が読めない | recoverableError | 型リストの開始が不正 |

### TypeItem
| 状況 | エラー種別 | 説明 |
|------|------------|------|
| `INT` 欠落 | recoverableError | 型が必要 |
| `[` の後に `]` がない | warning | `]` を補って継続 |

### Function（変更）
| 状況 | エラー種別 | 説明 |
|------|------------|------|
| argList 内でエラー | recoverableError | 引数リストの解析失敗 |

### Call（変更）
| 状況 | エラー種別 | 説明 |
|------|------------|------|
| expression 後に `,` があるのに次の expression がない | recoverableError | 引数が不完全 |

### StatementCall（変更）
| 状況 | エラー種別 | 説明 |
|------|------------|------|
| expression 後に `,` があるのに次の expression がない | recoverableError | 引数が不完全 |

### VoidDecl（変更）
| 状況 | エラー種別 | 説明 |
|------|------------|------|
| typeList 内でエラー | recoverableError | 型リストの解析失敗 |

### DeclItem（変更）
| 状況 | エラー種別 | 説明 |
|------|------------|------|
| typeList 内でエラー | recoverableError | 型リストの解析失敗 |

---

## 関数の引数の意味解析チェック

### 引数の数チェック
| 状況 | エラー種別 | 説明 |
|------|------------|------|
| 呼び出し時の引数の数が宣言と不一致 | recoverableError | `add(1)` だが `add(int,int)` と宣言 |
| プロトタイプと定義で引数の数が不一致 | recoverableError | 宣言と定義の整合性違反 |

### 引数の型チェック
| 状況 | エラー種別 | 説明 |
|------|------------|------|
| 呼び出し時の引数の型が宣言と不一致 | warning | 暗黙の型変換を警告 |
| プロトタイプと定義で引数の型が不一致 | recoverableError | 宣言と定義の整合性違反 |

### 仮引数の扱い
| 状況 | エラー種別 | 説明 |
|------|------------|------|
| 仮引数の二重定義 | warning | 同じ名前の引数が複数 |
| 仮引数とローカル変数の名前重複 | warning | スコープ内で名前衝突 |

---

## 関数の引数のコード生成

### 関数呼び出しの流れ
```
1. 実引数をスタックに積む（左から右の順）
2. JSR 関数名
3. 関数から戻ったら SP を引数の数だけ減らす（スタッククリーンアップ）
```

### 関数定義側の流れ
```
1. 旧 R4 を退避
2. R4 = SP（フレームポインタ設定）
3. 仮引数は R4 より下（呼び出し元が積んだ位置）からアクセス
4. ローカル変数は R4 より上に確保
5. return 時に SP = R4, 旧 R4 復帰, RET
```

### スタックレイアウト（引数2つの場合）
```
アドレス低
+----------+
| 実引数1  | ← 呼び出し前に積む
+----------+
| 実引数2  | ← 呼び出し前に積む
+----------+
| 戻り番地 | ← JSR が積む
+----------+
| 旧 R4    | ← 関数先頭で退避
+----------+ ← R4 がここを指す
| ローカル1|
+----------+
| ローカル2|
+----------+ ← SP
アドレス高
```

### 仮引数のアドレス計算
- 仮引数は R4 から見て「戻り番地」と「旧R4」の分だけ下にある
- 第1引数: `R4 - (2 + 引数の数) + 0`
- 第2引数: `R4 - (2 + 引数の数) + 1`
- 一般化: `R4 - (2 + 引数の総数) + 引数のインデックス`

---

## エラー分類と同期トークン（全体仕様）

### エラーの3種類
- warning: 次に来るべきトークンがほぼ一意に決まる場合．解析は継続し，必要ならそのトークンがあったものとして扱う．
- recoverableError: どのトークンを補えばよいか一意に決まらない場合．同期トークンまで読み飛ばして再開する．
- fatalError: 同期不能・内部異常・字句解析不能など，解析続行が不可能な場合．

### 同期トークン（回復ポイント）
recoverableError 発生時は，次のいずれかが現れるまで読み飛ばして再開する．
- 文末: `;`
- ブロック終端: `}`
- EOF
- 次の declaration / statement / function の先頭（FIRST 集合）: `INT / CONST / VOID / FUNC / IF / WHILE / INPUT / OUTPUT / IDENT / LCUR / MULT / CALL / RETURN`
- `ELSE` は `StatementIf` 内の回復で必要に応じて同期点に含める

### 意味解析（semanticCheck）での recoverable の扱い
- semanticCheck で発生した recoverableError は，上位（Program / Function / StatementBlock など）のループで捕捉し，当該文を無視して解析を続行する．
- semanticCheck の recoverable は同期処理（読み飛ばし）を行わない（ループ側で文を捨てるだけ）．
- recoverable があっても全体の codeGen は実行するが，捨てられた文のコードは生成しない．

## 各BNFごとの仕様
### Program
- `{ declaration } { function }` を順に解析する（宣言は先頭に限る）
- declaration 解析中に recoverableError が出た場合は同期トークンまで読み飛ばし，次の declaration から再開する
- function 解析中に recoverableError が出た場合は同期トークンまで読み飛ばし，次の function から再開する
- 宣言パート終了後に `INT/CONST/VOID` が現れたら warning を出し，その宣言を読み飛ばして続行する（宣言は先頭限定）
- 文/宣言/関数の FIRST に合致しないトークンが現れたら warning を出し，そのトークンを読み飛ばして次の declaration/function/EOF まで解析を続行する
- FIRST 不一致（declaration/function/EOF 以外）は Program に入る前に fatalError
- semanticCheck 中に下位で recoverableError が発生した declaration/function は捨て，後続へ進む（codeGen もしない）

### Function
- `FUNC` 欠落 → recoverableError
- 返却型（`INT` / `VOID`）欠落 → recoverableError
- 関数名 `IDENT` 欠落 → recoverableError
- `(` 欠落 → warning
- `)` 欠落 → warning
- `declblock` が読めない → recoverableError

### Declaration
- `intDecl` / `constDecl` / `voidDecl` のいずれかへ分配する
- FIRST 不一致の場合は recoverableError とし，同期後に次の declaration/function へ復帰する

### VoidDecl
- `IDENT` 欠落 → recoverableError
- `(` 欠落 → warning
- `)` 欠落 → warning
- `,` 欠落（次トークンが `IDENT` の場合）→ warning（`,` を補ったものとして継続）
- `;` 欠落 → warning

### IntDecl
- `declItem` 欠落 → recoverableError
- `,` 欠落（次トークンが declItem の FIRST の場合）→ warning（`,` を補ったものとして継続）
- `;` 欠落 → warning
- `=` が出現 → recoverableError（intDecl に初期化子は許可しない）

### ConstDecl
- `CONST` の直後に `INT` がない → recoverableError
- `constItem` 欠落 → recoverableError
- `,` 欠落（次トークンが constItem の FIRST の場合）→ warning（`,` を補ったものとして継続）
- `;` 欠落 → warning

### DeclItem
- `IDENT` 欠落 → recoverableError
- `[` の後に `NUM` がない → recoverableError
- `]` 欠落 → warning
- `(` の後に `)` がない → recoverableError

### ConstItem
- `IDENT` 欠落 → recoverableError
- `=` 欠落 → recoverableError
- `NUM` 欠落 → recoverableError
- `&` の後に `NUM` がない → recoverableError

### DeclBlock
- `{` 欠落 → recoverableError
- `}` 欠落 → recoverableError（終端位置が不明）
- declaration 解析中に recoverableError が出た場合は同期トークンまで読み飛ばし，次の declaration から再開する
- statement 解析中に recoverableError が出た場合は同期トークンまで読み飛ばし，次の statement から再開する

### Statement
- FIRST 不一致の場合は recoverableError とし，同期後に次の statement へ復帰する
- 以下のいずれかへ分配する
- semanticCheck で下位が recoverableError を投げた場合は，この statement を無視して後続へ進む（codeGen もしない）

### StatementAssign
- `=` 欠落 → recoverableError
- 右辺 expression 欠落（`a = ;` など） → recoverableError
- `;` 欠落 → warning
- 左辺が定数 → recoverableError（semantic）
- 型不一致 → warning（semantic）
- 左右いずれかの型が決定できない（CType 未設定） → recoverableError（semantic）
- 型が不正（T_err を含む） → warning（semantic）

### StatementInput
- Primary 欠落 → recoverableError
- `;` 欠落 → warning
- 配列全体への入力 → recoverableError（semantic）
- 定数への入力 → recoverableError（semantic）

### StatementOutput
- Expression 欠落 → recoverableError
- `;` 欠落 → warning

### StatementIf
- `'if'` 直後の `(` 欠落 → warning
- `)` 欠落 → warning
- ConditionBlock が読めない → recoverableError
- then/else の Statement 欠落 → recoverableError

### StatementWhile
- `'while'` 直後の `(` 欠落 → warning
- `)` 欠落 → warning
- ConditionBlock が読めない → recoverableError
- 本体 Statement 欠落 → recoverableError

### StatementBlock
- `{` 欠落 → warning（呼び出し側で検出）
- 空ブロック `{ }` は許容
- `}` 欠落，または `}` でも statement の先頭でもない場合 → recoverableError（終端位置が不明）
- semanticCheck 中に内部 statement が recoverableError を投げた場合はその statement を無視して続行し，codeGen もしない

### StatementCall
- `CALL` 欠落 → recoverableError
- 関数名 `IDENT` 欠落 → recoverableError
- `(` 欠落 → warning
- `)` 欠落 → warning
- `;` 欠落 → warning
- 宣言がない関数呼び出し → recoverableError（semantic）
- 返却値型が `void` 以外の場合でも，statementCall は値を捨てるので許可する

### StatementReturn
- `RETURN` 欠落 → recoverableError
- `;` 欠落 → warning
- 返却値が必要な関数で式がない → recoverableError（semantic）
- `void` 関数で式がある → recoverableError（semantic）
- 返却式の型が関数の型と不一致 → warning（semantic）

### Expression
- 先頭 term が読めない → recoverableError
- 演算子が連続（`a + * 3` など） → recoverableError
- 演算子後に項が欠落（続きが曖昧） → recoverableError

### ExpressionAdd
- `+` の後ろに Term がない → recoverableError
- 型不一致 → warning（semantic）

### ExpressionSub
- `-` の後ろに Term がない → recoverableError
- 型不一致 → warning（semantic）

### Term
- 先頭 factor が読めない → recoverableError
- 演算子が連続（`a * / b` など） → recoverableError
- 演算子後に因子が欠落 → recoverableError

### TermMult
- `*` の後ろに Factor がない → recoverableError
- 型不一致 → warning（semantic）

### TermDiv
- `/` の後ろに Factor がない → recoverableError
- 型不一致 → warning（semantic）

### Factor
- FIRST 不一致 → recoverableError

### PlusFactor
- `+` の後ろに UnsignedFactor がない → recoverableError

### MinusFactor
- `-` の後ろに UnsignedFactor がない → recoverableError
- 型不正（T_int 以外） → warning（semantic）

### UnsignedFactor
- `(` 後に Expression がない → warning
- `)` 欠落 → warning
- FIRST 不一致 → recoverableError

### FactorAmp
- `&` の後ろに `*` が来る → recoverableError
- `&` の後ろに Number/Primary がない → recoverableError
- 型不正 → warning（semantic）

### AddressToValue
- 配列値の使用 → warning（semantic）

### Primary
- FIRST 不一致 → recoverableError

### PrimaryMult
- `*` の後ろに Variable がない → recoverableError
- 型不正（T_pint 以外） → warning（semantic）

### Variable
- 配列添字付きなのに配列型でない → warning（semantic）
- 関数呼び出しの左辺使用（`f() = 3` など） → recoverableError（semantic）

### Call
- `(` 欠落 → warning
- `)` 欠落 → warning

### Array
- `[` の後ろに Expression がない → recoverableError
- `]` 欠落 → warning
- 添字型が int でない → warning（semantic）

### Ident
- 規則に不一致 → warning（semantic）

### Number
- 数値トークンの異常は字句解析で TK_ILL となり，字句側で fatalError 相当として扱う

### Condition
- 先頭 ConditionTerm が読めない → recoverableError

### ConditionOr
- `||` の後ろに ConditionTerm がない → recoverableError
- 型不一致 → warning（semantic）

### ConditionTerm
- 先頭 ConditionNot が読めない → recoverableError

### ConditionAnd
- `&&` の後ろに ConditionNot がない → recoverableError
- 型不一致 → warning（semantic）

### ConditionNot
- `!` の後ろに ConditionNot/ConditionFactor がない → recoverableError
- FIRST 不一致 → recoverableError
- オペランド型が bool でない → warning（semantic）

### ConditionFactor
- FIRST 不一致 → recoverableError

### ConditionPrimary
- 比較演算子がない → recoverableError

### ConditionBlock
- `(` 欠落 → warning
- `)` 欠落 → warning
- 内部 Condition が読めない → recoverableError
- recoverableError となった場合でも codeGen は続行し，スタックに `false` を積む

### ConditionLT
- `<` の後ろに Expression がない → recoverableError
- 型不一致 → warning（semantic）

### ConditionLE
- `<=` の後ろに Expression がない → recoverableError
- 型不一致 → warning（semantic）

### ConditionGT
- `>` の後ろに Expression がない → recoverableError
- 型不一致 → warning（semantic）

### ConditionGE
- `>=` の後ろに Expression がない → recoverableError
- 型不一致 → warning（semantic）

### ConditionEQ
- `==` の後ろに Expression がない → recoverableError
- 型不一致 → warning（semantic）

### ConditionNE
- `!=` の後ろに Expression がない → recoverableError
- 型不一致 → warning（semantic）

## 宣言・型の意味チェック
※ 可能であれば，ここの意味チェックは `pcx.warning()` で出す（まとめて確認できるようにするため）．

### 変数宣言まわり
- 二重宣言 → warning（semantic）
- const の初期値型違い（例: `const int g=&10;`）→ warning（semantic）

### 未宣言・使い方の不一致
- 未宣言変数の使用（例: `z = 0;`）→ warning（semantic）
- 非ポインタへの間接参照（例: `*a = 0;`）→ warning（semantic）
- 配列に対する間接参照（例: `a = *c;`）→ warning（semantic）
- 非配列への添字アクセス（例: `b = a[4];`）→ warning（semantic）
- 配列の丸ごと代入／値として使用（例: `c = c;`）→ warning（semantic）

### 許されない演算
- ポインタ/配列と数値の算術演算（例: `a = b * 2;`, `a = c * 2;`）→ warning（semantic）

### 定数への代入
- const への代入（例: `e = 3;`）→ recoverableError（semantic）

## 局所変数
※ 可能であれば，ここの意味チェックは `pcx.warning()` で出す（まとめて確認できるようにするため）．

### 記号表とスコープ
- `{` に入るときに局所記号表を生成し，`}` で破棄する．
- 識別子検索は，局所記号表を優先し，見つからなければ大域記号表を参照する．
- 識別子登録は，局所記号表が存在すれば局所へ，存在しなければ大域へ登録する．
- 大域変数と同名の局所変数は許可する．
- 局所スコープ内での二重宣言は warning（semantic）とする．

### コード生成
- フレームポインタとして R4 を使用する．
- `{` 開始時に旧 R4 をスタックへ退避し，`R4 = SP` としてローカル基準を設定する．
- 局所変数領域は `SP` を増分して確保し，終了時に `SP = R4` として破棄する．
- `}` 終了時に退避していた旧 R4 を復帰する．
- 局所変数のアドレスは `R4 + offset` を実行時に計算して参照する．

## 関数
※ 可能であれば，ここの意味チェックは `pcx.warning()` で出す（まとめて確認できるようにするため）．

### 関数宣言と定義
- 関数宣言（プロトタイプ）は `declItem` の `IDENT()` または `voidDecl` で行う．
- 宣言がない関数の呼び出しは recoverableError（semantic）とする．
- 宣言済み関数の定義は型整合性を検査し，不一致は recoverableError（semantic）とする．
- 同一関数の二重定義は recoverableError（semantic）とする．

### 返却値
- `return` の式の型は関数の返却型と一致させる．
- `void` 関数に式付き `return` は許可しない．
- `int` / `int*` 関数で `return` が一度もない場合は warning（semantic）とする．

### 関数呼び出しの値と左辺
- 関数呼び出しを variable として扱う場合，左辺に現れたときは recoverableError（semantic）とする．
- 返却値型が `void` の関数呼び出しを式として使う場合は recoverableError（semantic）とする．

### コード生成
- 関数先頭に関数名ラベルを生成する．
- 呼び出しは `JSR 関数名` を出力する．
- `return` は関数末尾の `RET_関数名` へジャンプし，局所領域を破棄してから `RET` する．
- 返却値は R0 に格納し，呼び出し側の評価に使用する．
