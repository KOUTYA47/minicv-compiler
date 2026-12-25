package lang.c.parse;

import lang.*;
import lang.c.*;

public class Ident extends CParseRule {
	// ident ::= IDENT
	CToken ident;
	CSymbolTableEntry entry;

	public Ident(CParseContext pcx) {
		super("Ident");
		setBNF("Ident ::= TK_IDENT");
	}

	public static boolean isFirst(CToken tk) {
		return tk.getType() == CToken.TK_IDENT;
	}

	public void parse(CParseContext pcx) throws FatalErrorException {
		// ここにやってくるときは、必ずisFirst()が満たされている
		CTokenizer ct = pcx.getTokenizer();
		CToken tk = ct.getCurrentToken(pcx);
		ident = tk;
		tk = ct.getNextToken(pcx);
		if (ident != null && !pcx.isInDeclaration()) {
			if (tk.getType() != CToken.TK_LPAR) {
				CSymbolTable table = pcx.getSymbolTable();
				if (table != null) {
					entry = table.search(ident.getText());
				}
				if (entry == null) {
					pcx.recoverableError("識別子 '" + ident.getText() + "' は宣言されていません");
				}
			}
		}
	}

	public String getText() {
		return ident == null ? null : ident.getText();
	}

	public void setEntry(CSymbolTableEntry entry) {
		this.entry = entry;
	}

	public CSymbolTableEntry getEntry() {
		return entry;
	}

	public void semanticCheck(CParseContext pcx) throws FatalErrorException {
		if (entry != null) {
			this.setCType(entry.getType());
			this.setConstant(entry.isConstant());
			return;
		}
		if (ident == null) {
			return;
		}
		String text = ident.getText();
		if (text == null) {
			return;
		}
		// 登録済みでなければ，これまでの命名規則で型を決める
		CType ctype = null;
		boolean isConstant = false;
		if (text.startsWith("ipa_")) {
			ctype = CType.getCType(CType.T_pint_array);
		} else if (text.startsWith("ip_")) {
			ctype = CType.getCType(CType.T_pint);
		} else if (text.startsWith("ia_")) {
			ctype = CType.getCType(CType.T_int_array);
		} else if (text.startsWith("c_")) {
			ctype = CType.getCType(CType.T_int);
			isConstant = true;
		} else if (text.startsWith("i_")) {
			ctype = CType.getCType(CType.T_int);
		} else {
			// 関数名などはここに来るため，警告は出さない
			this.setCType(CType.getCType(CType.T_int));
			this.setConstant(false);
			return;
		}
		this.setCType(ctype);
		this.setConstant(isConstant);
	}

	public void codeGen(CParseContext pcx) throws FatalErrorException {
		CodeGenCommon cgc = pcx.getCodeGenCommon();
		cgc.printStartComment(getBNF(getId()));
		if (ident != null) {
			if (entry != null && !entry.isGlobal()) {
				int offset = entry.getAddress();
				cgc.printInstCodeGen("", "MOV R4, R0", "Ident: ローカル変数の基準");
				if (offset != 0) {
					if (offset < 0) {
						cgc.printInstCodeGen("", "SUB #" + (-offset) + ", R0", "Ident: ローカル変数オフセット");
					} else {
						cgc.printInstCodeGen("", "ADD #" + offset + ", R0", "Ident: ローカル変数オフセット");
					}
				}
				cgc.printPushCodeGen("", "R0", "Ident: ローカル変数アドレスを積む");
			} else if (entry != null && entry.isFunction()) {
				cgc.printPushCodeGen("", "#__" + ident.getText(), "Ident: 関数ラベルアドレスを積む");
			} else {
				cgc.printPushCodeGen("", "#" + ident.getText(), "Ident: 数を積む");
			}
		}
		cgc.printCompleteComment(getBNF(getId()));
	}
}
