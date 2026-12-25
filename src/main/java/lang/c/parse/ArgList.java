package lang.c.parse;

import java.util.ArrayList;
import java.util.List;

import lang.*;
import lang.c.*;

/**
 * ArgList: 関数定義での引数リストを表す
 *
 * BNF: argList ::= argItem { COMMA argItem }
 *
 * 例:
 *   int i_a, int i_b           → 2つのint型引数
 *   int i_x, int *ip_y         → intとint*の引数
 *   int i_n, int ia_arr[]      → intと配列の引数
 */
public class ArgList extends CParseRule {
	// argList ::= argItem { COMMA argItem }
	private List<ArgItem> argItems;

	public ArgList(CParseContext pcx) {
		super("ArgList");
		setBNF("ArgList ::= ArgItem { , ArgItem }");
		argItems = new ArrayList<>();
	}

	public static boolean isFirst(CToken tk) {
		return ArgItem.isFirst(tk);
	}

	public void parse(CParseContext pcx) throws FatalErrorException {
		argItems.clear();
		CTokenizer ct = pcx.getTokenizer();
		CToken tk = ct.getCurrentToken(pcx);

		// 最初の argItem
		if (!ArgItem.isFirst(tk)) {
			pcx.recoverableError(tk + ": ArgList の先頭は ArgItem が必要です");
		}
		ArgItem item = new ArgItem(pcx);
		item.parse(pcx);
		argItems.add(item);

		// { COMMA argItem }
		tk = ct.getCurrentToken(pcx);
		while (tk.getType() == CToken.TK_COMMA) {
			tk = ct.getNextToken(pcx);
			if (!ArgItem.isFirst(tk)) {
				pcx.recoverableError(tk + ": ',' の後ろは ArgItem が必要です");
			}
			item = new ArgItem(pcx);
			item.parse(pcx);
			argItems.add(item);
			tk = ct.getCurrentToken(pcx);
		}
	}

	/**
	 * 引数リストを取得
	 */
	public List<ArgItem> getArgItems() {
		return argItems;
	}

	/**
	 * 引数の数を取得
	 */
	public int getCount() {
		return argItems.size();
	}

	/**
	 * 指定位置の型を取得
	 */
	public CType getType(int index) {
		if (index < 0 || index >= argItems.size()) {
			return null;
		}
		return argItems.get(index).getType();
	}

	/**
	 * 指定位置の引数名を取得
	 */
	public String getName(int index) {
		if (index < 0 || index >= argItems.size()) {
			return null;
		}
		return argItems.get(index).getName();
	}

	/**
	 * 全仮引数を記号表に登録する
	 * @param pcx パースコンテキスト
	 * @param baseOffset 基準オフセット（通常は -(2 + 引数の数)）
	 */
	public void registerAllParameters(CParseContext pcx, int baseOffset) throws FatalErrorException {
		for (int i = 0; i < argItems.size(); i++) {
			// 仮引数のオフセット: baseOffset + i
			argItems.get(i).registerParameter(pcx, baseOffset + i);
		}
	}

	public void semanticCheck(CParseContext pcx) throws FatalErrorException {
		// 各引数の意味解析
		for (ArgItem item : argItems) {
			item.semanticCheck(pcx);
		}
	}

	public void codeGen(CParseContext pcx) throws FatalErrorException {
		// 引数リスト自体はコード生成しない（関数側で処理）
	}
}
