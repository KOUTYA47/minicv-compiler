package lang.c.parse;

import lang.*;
import lang.c.*;

/**
 * TypeItem: プロトタイプ宣言での型1つを表す
 *
 * BNF: typeItem ::= INT [ MULT ] [ LBRA RBRA ]
 *
 * 例:
 *   int      → 整数型
 *   int*     → ポインタ型
 *   int[]    → 配列型
 *   int*[]   → ポインタ配列型
 */
public class TypeItem extends CParseRule {
	// typeItem ::= INT [ MULT ] [ LBRA RBRA ]
	private boolean isPointer;  // * があるか
	private boolean isArray;    // [] があるか
	private CType type;         // 解析結果の型

	public TypeItem(CParseContext pcx) {
		super("TypeItem");
		setBNF("TypeItem ::= INT [ * ] [ [ ] ]");
	}

	public static boolean isFirst(CToken tk) {
		return tk.getType() == CToken.TK_INT;
	}

	public void parse(CParseContext pcx) throws FatalErrorException {
		CTokenizer ct = pcx.getTokenizer();
		CToken tk = ct.getCurrentToken(pcx);

		// INT が必須
		if (tk.getType() != CToken.TK_INT) {
			pcx.recoverableError(tk + ": TypeItem の先頭は 'int' が必要です");
		}
		tk = ct.getNextToken(pcx);

		// [ MULT ] オプション
		if (tk.getType() == CToken.TK_MULT) {
			isPointer = true;
			tk = ct.getNextToken(pcx);
		}

		// [ LBRA RBRA ] オプション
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
		// プロトタイプの型リストでは配列型はポインタとして扱う（ArgItemと同じ）
		if (isPointer && isArray) {
			type = CType.getCType(CType.T_pint_array);
		} else if (isPointer) {
			type = CType.getCType(CType.T_pint);
		} else if (isArray) {
			// 配列型はポインタとして扱う（関数引数では配列はポインタに decay する）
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

	public void semanticCheck(CParseContext pcx) throws FatalErrorException {
		// 型情報のみなので特にチェックなし
	}

	public void codeGen(CParseContext pcx) throws FatalErrorException {
		// 型情報のみなのでコード生成なし
	}
}
