package lang.c.parse;

import java.util.ArrayList;
import java.util.List;

import lang.*;
import lang.c.*;

/**
 * TypeList: プロトタイプ宣言での型リストを表す
 *
 * BNF: typeList ::= typeItem { COMMA typeItem }
 *
 * 例:
 *   int, int       → 2つのint型引数
 *   int, int*      → intとint*の引数
 *   int, int[]     → intと配列の引数
 */
public class TypeList extends CParseRule {
	// typeList ::= typeItem { COMMA typeItem }
	private List<TypeItem> typeItems;

	public TypeList(CParseContext pcx) {
		super("TypeList");
		setBNF("TypeList ::= TypeItem { , TypeItem }");
		typeItems = new ArrayList<>();
	}

	public static boolean isFirst(CToken tk) {
		return TypeItem.isFirst(tk);
	}

	public void parse(CParseContext pcx) throws FatalErrorException {
		typeItems.clear();
		CTokenizer ct = pcx.getTokenizer();
		CToken tk = ct.getCurrentToken(pcx);

		// 最初の typeItem
		if (!TypeItem.isFirst(tk)) {
			pcx.recoverableError(tk + ": TypeList の先頭は TypeItem が必要です");
		}
		TypeItem item = new TypeItem(pcx);
		item.parse(pcx);
		typeItems.add(item);

		// { COMMA typeItem }
		tk = ct.getCurrentToken(pcx);
		while (tk.getType() == CToken.TK_COMMA) {
			tk = ct.getNextToken(pcx);
			if (!TypeItem.isFirst(tk)) {
				pcx.recoverableError(tk + ": ',' の後ろは TypeItem が必要です");
			}
			item = new TypeItem(pcx);
			item.parse(pcx);
			typeItems.add(item);
			tk = ct.getCurrentToken(pcx);
		}
	}

	/**
	 * 型リストを取得
	 */
	public List<TypeItem> getTypeItems() {
		return typeItems;
	}

	/**
	 * 引数の数を取得
	 */
	public int getCount() {
		return typeItems.size();
	}

	/**
	 * 指定位置の型を取得
	 */
	public CType getType(int index) {
		if (index < 0 || index >= typeItems.size()) {
			return null;
		}
		return typeItems.get(index).getType();
	}

	public void semanticCheck(CParseContext pcx) throws FatalErrorException {
		// 型情報のみなので特にチェックなし
	}

	public void codeGen(CParseContext pcx) throws FatalErrorException {
		// 型情報のみなのでコード生成なし
	}
}
