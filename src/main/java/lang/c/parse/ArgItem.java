package lang.c.parse;

import lang.*;
import lang.c.*;

/**
 * ArgItem: 関数定義での引数1つを表す
 *
 * BNF: argItem ::= INT [ MULT ] IDENT [ LBRA RBRA ]
 *
 * 例:
 *   int i_a       → 整数型の引数
 *   int *ip_a     → ポインタ型の引数
 *   int ia_a[]    → 配列型の引数（先頭アドレスを受け取る）
 *   int *ipa_a[]  → ポインタ配列型の引数
 */
public class ArgItem extends CParseRule {
	// argItem ::= INT [ MULT ] IDENT [ LBRA RBRA ]
	private boolean isPointer;  // * があるか
	private boolean isArray;    // [] があるか
	private CParseRule ident;   // 引数名
	private CType type;         // 解析結果の型

	public ArgItem(CParseContext pcx) {
		super("ArgItem");
		setBNF("ArgItem ::= INT [ * ] Ident [ [ ] ]");
	}

	public static boolean isFirst(CToken tk) {
		return tk.getType() == CToken.TK_INT;
	}

	public void parse(CParseContext pcx) throws FatalErrorException {
		CTokenizer ct = pcx.getTokenizer();
		CToken tk = ct.getCurrentToken(pcx);

		// INT が必須
		if (tk.getType() != CToken.TK_INT) {
			pcx.recoverableError(tk + ": ArgItem の先頭は 'int' が必要です");
		}
		tk = ct.getNextToken(pcx);

		// [ MULT ] オプション
		if (tk.getType() == CToken.TK_MULT) {
			isPointer = true;
			tk = ct.getNextToken(pcx);
		}

		// IDENT が必須
		if (!Ident.isFirst(tk)) {
			if (isPointer) {
				pcx.recoverableError(tk + ": '*' の後ろは Ident が必要です");
			} else {
				pcx.recoverableError(tk + ": 'int' の後ろは Ident が必要です");
			}
		}
		ident = new Ident(pcx);
		boolean prevDecl = pcx.isInDeclaration();
		pcx.setInDeclaration(true);
		try {
			ident.parse(pcx);
		} finally {
			pcx.setInDeclaration(prevDecl);
		}

		// [ LBRA RBRA ] オプション
		tk = ct.getCurrentToken(pcx);
		if (tk.getType() == CToken.TK_LBRA) {
			tk = ct.getNextToken(pcx);
			if (tk.getType() != CToken.TK_RBRA) {
				pcx.warning(tk + ": '[' の後ろは ']' が必要です");
			} else {
				tk = ct.getNextToken(pcx);
			}
			isArray = true;
		}

		// 型を決定
		if (isPointer && isArray) {
			type = CType.getCType(CType.T_pint_array);
		} else if (isPointer) {
			type = CType.getCType(CType.T_pint);
		} else if (isArray) {
			// 配列引数は実際にはポインタとして渡される
			type = CType.getCType(CType.T_pint);
		} else {
			type = CType.getCType(CType.T_int);
		}
	}

	public CType getType() {
		return type;
	}

	public boolean isPointer() {
		return isPointer;
	}

	public boolean isArray() {
		return isArray;
	}

	/**
	 * 引数名を取得
	 */
	public String getName() {
		if (ident instanceof Ident) {
			return ((Ident) ident).getText();
		}
		return null;
	}

	/**
	 * Identを取得
	 */
	public CParseRule getIdent() {
		return ident;
	}

	/**
	 * 仮引数を記号表に登録する
	 * @param pcx パースコンテキスト
	 * @param offset 仮引数のオフセット（R4からの相対位置）
	 */
	public void registerParameter(CParseContext pcx, int offset) throws FatalErrorException {
		String name = getName();
		if (name == null) {
			return;
		}
		CSymbolTable table = pcx.getSymbolTable();
		if (table == null || !table.isLocalActive()) {
			return;
		}
		// 同じ名前の仮引数がないかチェック
		if (table.searchLocal(name) != null) {
			pcx.warning("仮引数 '" + name + "' は既に定義されています");
			return;
		}
		// 仮引数はローカル変数として登録（オフセットは負の値になる）
		// 配列引数はサイズ不明として 0 を入れる（境界チェックを抑制）
		int size = isArray ? 0 : 1;
		CSymbolTableEntry entry = new CSymbolTableEntry(type, size, false, false, offset);
		entry.setParameter(true);
		table.registerLocal(name, entry);
		if (ident instanceof Ident) {
			((Ident) ident).setEntry(entry);
		}
	}

	public void semanticCheck(CParseContext pcx) throws FatalErrorException {
		// 仮引数の型チェックは関数側で行う
	}

	public void codeGen(CParseContext pcx) throws FatalErrorException {
		// 仮引数のコード生成は関数側で行う
	}
}
