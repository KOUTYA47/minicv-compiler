package lang.c.parse;

import lang.*;
import lang.c.*;

public class Variable extends CParseRule {
	// variable ::= ident [ array | call ]
	CParseRule ident;
	CParseRule array = null;
	CParseRule call = null;
	boolean functionCall = false;

	public Variable(CParseContext pcx) {
		super("Variable");
		setBNF("Variable ::= ident [ array | call ] ");
	}

	public static boolean isFirst(CToken tk) {
		return Ident.isFirst(tk);
	}

	public void parse(CParseContext pcx) throws FatalErrorException {
		// ここにやってくるときは、必ずisFirst()が満たされている

		ident = new Ident(pcx);
		ident.parse(pcx);
		CTokenizer ct = pcx.getTokenizer();
		CToken tk = ct.getCurrentToken(pcx);
		if (Call.isFirst(tk)) {
			call = new Call(pcx);
			call.parse(pcx);
			return;
		}
		if (Array.isFirst(tk)) {
			array = new Array(pcx);
			array.parse(pcx);
		}
	}

	public void semanticCheck(CParseContext pcx) throws FatalErrorException {
		if (ident == null)
			return; // 何もないとき
		ident.semanticCheck(pcx);
		CSymbolTableEntry entry = null;
		if (ident instanceof Ident) {
			entry = ((Ident) ident).getEntry();
		}
		if (call != null) {
			functionCall = true;
			// callの意味解析を行う（引数の意味解析）
			call.semanticCheck(pcx);
			String name = (ident instanceof Ident) ? ((Ident) ident).getText() : "";
			if (entry == null || !entry.isFunction()) {
				CSymbolTable table = pcx.getSymbolTable();
				if (table != null) {
					entry = table.searchGlobal(name);
				}
			}
			if (entry == null || !entry.isFunction()) {
				pcx.recoverableError("識別子 '" + name + "' は宣言されていません");
				return;
			}
			int order = pcx.getCurrentFunctionOrder();
			if (order > 0 && entry.getOrder() > order) {
				pcx.recoverableError("識別子 '" + name + "' は宣言されていません");
				return;
			}
			CType ret = entry.getType();
			if (ret != null && ret.getType() == CType.T_void) {
				pcx.recoverableError("void 関数を式に使えません");
				this.setCType(CType.getCType(CType.T_err));
				this.setConstant(false);
				return;
			}
			// 引数の数チェック
			if (call instanceof Call) {
				Call c = (Call) call;
				int expectedArgCount = entry.getArgCount();
				int actualArgCount = c.getArgCount();
				if (expectedArgCount != actualArgCount) {
					pcx.recoverableError("引数の数が一致しません");
					this.setCType(CType.getCType(CType.T_err));
					this.setConstant(false);
					return;
				}
				// 引数の型チェック
				for (int i = 0; i < actualArgCount; i++) {
					CType expectedType = entry.getArgType(i);
					CType actualType = c.getArgType(i);
					if (expectedType != null && actualType != null) {
						if (expectedType.getType() != actualType.getType()) {
							pcx.warning("引数の型が一致しません");
						}
					}
				}
			}
			this.setCType(ret);
			this.setConstant(false);
			return;
		}
		// Arrayなし
		if (array == null) {
			if (entry != null && entry.isFunction()) {
				pcx.recoverableError("関数は変数として使えません");
				this.setCType(CType.getCType(CType.T_err));
				this.setConstant(false);
				return;
			}
			this.setCType(ident.getCType());
			this.setConstant(ident.isConstant());
			return;
		}
		// Arrayあり
		array.semanticCheck(pcx);
		checkArrayBounds(pcx);
		int idt = ident.getCType().getType();
		CType type = null;
		boolean isConstant = false;
		switch (idt) {
			case CType.T_int_array:
				type = CType.getCType(CType.T_int);
				break;
			case CType.T_pint_array:
				type = CType.getCType(CType.T_pint);
				break;
			case CType.T_pint:
				// ポインタに対する配列アクセス（関数の配列引数など）
				type = CType.getCType(CType.T_int);
				break;
			default:
				pcx.warning("配列変数は T_int_array か T_pint_array です");
				break;
		}
		this.setCType(type);
		this.setConstant(isConstant);
	}

	public void codeGen(CParseContext pcx) throws FatalErrorException {
		CodeGenCommon cgc = pcx.getCodeGenCommon();
		cgc.printStartComment(getBNF(getId()));
		if (call != null) {
			String name = (ident instanceof Ident) ? ((Ident) ident).getText() : null;
			if (name != null) {
				// 引数をスタックに積む（左から右の順で）
				if (call instanceof Call) {
					call.codeGen(pcx);
				}
				cgc.printInstCodeGen("", "JSR __" + name, "Variable: 関数呼び出し");
				// スタッククリーンアップ（引数の数だけSPを減らす）
				if (call instanceof Call) {
					int argCount = ((Call) call).getArgCount();
					if (argCount > 0) {
						cgc.printInstCodeGen("", "SUB #" + argCount + ", SP", "Variable: スタッククリーンアップ");
					}
				}
				cgc.printPushCodeGen("", "R0", "Variable: 戻り値を積む");
			}
			cgc.printCompleteComment(getBNF(getId()));
			return;
		}
		if (array == null) {
			ident.codeGen(pcx);
		} else {
			ident.codeGen(pcx);
			array.codeGen(pcx);
			String it = ident.getCType().toString();
			String at = array.getCType().toString();
			String t = getCType().toString();
			cgc.printPopCodeGen("", "R0", "Variable: arrayを取り出す:[" + it + "]");
			cgc.printPopCodeGen("", "R1", "Variable: identを取り出す:[" + at + "]");
			// 配列引数はスタック上に「配列先頭アドレス」が格納されているため、1回間接参照する
			if (ident instanceof Ident) {
				CSymbolTableEntry entry = ((Ident) ident).getEntry();
				if (entry != null && entry.isParameter() && entry.getType() != null) {
					int et = entry.getType().getType();
					if (et == CType.T_pint || et == CType.T_pint_array) {
						cgc.printInstCodeGen("", "MOV (R1), R1", "Variable: 配列引数の実アドレスを取得");
					}
				}
			}
			cgc.printInstCodeGen("", "ADD R1, R0", "Variable: R1[" + at + "]をR0[" + it + "] に足す:");
			cgc.printPushCodeGen("", "R0", "ExpressionAdd: 演算結果R0[" + t + "]をスタックに積む");
		}
		cgc.printCompleteComment(getBNF(getId()));
	}

	public boolean isAddressable() {
		return !functionCall;
	}

	private void checkArrayBounds(CParseContext pcx) {
		if (!(ident instanceof Ident) || !(array instanceof Array)) {
			return;
		}
		Ident id = (Ident) ident;
		CSymbolTableEntry entry = id.getEntry();
		if (entry == null || entry.isBuiltin() || entry.getType() == null) {
			return;
		}
		// 仮引数の配列はサイズ不明なので境界チェックしない
		if (entry.isParameter()) {
			return;
		}
		int t = entry.getType().getType();
		if (t != CType.T_int_array && t != CType.T_pint_array) {
			return;
		}
		int size = entry.getSize();
		if (size <= 0) {
			return;
		}
		Integer idx = evalConstInt(((Array) array).getIndexExpression());
		if (idx == null) {
			return;
		}
		if (idx < 0 || idx >= size) {
			String name = id.getText();
			if (name == null) {
				name = "<array>";
			}
			pcx.warning("配列 '" + name + "' の添字 " + idx + " は範囲外です (0.." + (size - 1) + ")");
		}
	}

	private Integer evalConstInt(CParseRule node) {
		if (node == null) {
			return null;
		}
		if (node instanceof Number) {
			return ((Number) node).getValue();
		}
		if (node instanceof Expression) {
			return evalConstInt(((Expression) node).expression);
		}
		if (node instanceof Term) {
			return evalConstInt(((Term) node).term);
		}
		if (node instanceof Factor) {
			return evalConstInt(((Factor) node).factor);
		}
		if (node instanceof PlusFactor) {
			return evalConstInt(((PlusFactor) node).unsignedFactor);
		}
		if (node instanceof MinusFactor) {
			Integer v = evalConstInt(((MinusFactor) node).unsignedFactor);
			return v == null ? null : -v;
		}
		if (node instanceof UnsignedFactor) {
			return evalConstInt(((UnsignedFactor) node).unsignedFactor);
		}
		if (node instanceof ExpressionAdd) {
			Integer l = evalConstInt(((ExpressionAdd) node).left);
			Integer r = evalConstInt(((ExpressionAdd) node).right);
			return (l == null || r == null) ? null : l + r;
		}
		if (node instanceof ExpressionSub) {
			Integer l = evalConstInt(((ExpressionSub) node).left);
			Integer r = evalConstInt(((ExpressionSub) node).right);
			return (l == null || r == null) ? null : l - r;
		}
		if (node instanceof TermMult) {
			Integer l = evalConstInt(((TermMult) node).left);
			Integer r = evalConstInt(((TermMult) node).right);
			return (l == null || r == null) ? null : l * r;
		}
		if (node instanceof TermDiv) {
			Integer l = evalConstInt(((TermDiv) node).left);
			Integer r = evalConstInt(((TermDiv) node).right);
			if (l == null || r == null || r == 0) {
				return null;
			}
			return l / r;
		}
		return null;
	}
}
