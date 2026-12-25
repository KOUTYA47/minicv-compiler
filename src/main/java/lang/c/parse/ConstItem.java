package lang.c.parse;

import lang.*;
import lang.c.*;

public class ConstItem extends CParseRule {
	// factorAMP ::= AMP (number|primary)
	CParseRule ident;
	CParseRule number;
	CToken mult;
	CToken amp;

	public ConstItem(CParseContext pcx) {
		super("ConstItem");
		setBNF("ConstItem ::= [ * ] Ident = [ & ] Number");
	}

	public static boolean isFirst(CToken tk) {
		return tk.getType() == CToken.TK_MULT || Ident.isFirst(tk);
	}

	public void parse(CParseContext pcx) throws FatalErrorException {
		CTokenizer ct = pcx.getTokenizer();
		CToken tk = ct.getCurrentToken(pcx);
		if (tk.getType() == CToken.TK_MULT) {
			mult = ct.getCurrentToken(pcx);
			tk = ct.getNextToken(pcx);
		}
		if (!Ident.isFirst(tk)) {
			if (mult != null) {
				pcx.recoverableError(tk + ":'*' の後ろは Ident が必要です");
			} else {
				pcx.recoverableError(tk + ":ConstItem には Ident が必要です");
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
		tk = ct.getCurrentToken(pcx);
		if (tk.getType() != CToken.TK_ASSIGN) {
			pcx.recoverableError(tk + ": Ident の後ろは '=' が必要です");
		}
		tk = ct.getNextToken(pcx);
		if (tk.getType() == CToken.TK_AMP) {
			amp = ct.getCurrentToken(pcx);
			tk = ct.getNextToken(pcx);
		}
		if (!Number.isFirst(tk)) {
			if (amp != null) {
				pcx.recoverableError(tk + ": '&' の後ろは Number が必要です");
			} else {
				pcx.recoverableError(tk + ": '=' の後ろは Number が必要です");
			}
		}
		number = new Number(pcx);
		number.parse(pcx);
		boolean isPointer = mult != null;
		boolean hasAmp = amp != null;
		if (isPointer && !hasAmp) {
			pcx.recoverableError("ポインタ定数の初期値には '&' が必要です");
		}
		if (!isPointer && hasAmp) {
			pcx.recoverableError("int 定数の初期値に '&' は使えません");
		}
		String name = null;
		if (ident instanceof Ident) {
			name = ((Ident) ident).getText();
		}
		if (name == null) {
			return;
		}
		// isPointer は上で判定済み
		CType type = isPointer ? CType.getCType(CType.T_pint) : CType.getCType(CType.T_int);
		CSymbolTable table = pcx.getSymbolTable();
		if (table != null) {
			boolean localActive = table.isLocalActive();
			if (localActive) {
				if (table.searchLocal(name) != null) {
					pcx.recoverableError("識別子 '" + name + "' は既に宣言されています");
				}
				int offset = table.getLocalSize();
				CSymbolTableEntry entry = new CSymbolTableEntry(type, 1, true, false, offset);
				table.registerLocal(name, entry);
				if (ident instanceof Ident) {
					((Ident) ident).setEntry(entry);
				}
			} else {
				if (table.searchGlobal(name) != null) {
					pcx.recoverableError("識別子 '" + name + "' は既に宣言されています");
				}
				CSymbolTableEntry entry = new CSymbolTableEntry(type, 1, true, true, 0);
				table.registerGlobal(name, entry);
				if (ident instanceof Ident) {
					((Ident) ident).setEntry(entry);
				}
			}
		}
	}

	public void semanticCheck(CParseContext pcx) throws FatalErrorException {
	}

	public void codeGen(CParseContext pcx) throws FatalErrorException {
		if (!(ident instanceof Ident) || !(number instanceof Number)) {
			return;
		}
		String name = ((Ident) ident).getText();
		if (name == null) {
			return;
		}
		int value = ((Number) number).getValue();
		CodeGenCommon cgc = pcx.getCodeGenCommon();
		cgc.printLabel(name + ": .word " + value, "ConstItem: 定数領域確保");
	}

	public void codeGenLocalInit(CParseContext pcx) throws FatalErrorException {
		if (!(ident instanceof Ident) || !(number instanceof Number)) {
			return;
		}
		Ident id = (Ident) ident;
		CSymbolTableEntry entry = id.getEntry();
		if (entry == null || entry.isGlobal()) {
			return;
		}
		int offset = entry.getAddress();
		int value = ((Number) number).getValue();
		CodeGenCommon cgc = pcx.getCodeGenCommon();
		cgc.printInstCodeGen("", "MOV #" + value + ", R0", "ConstItem(local): 初期値");
		cgc.printInstCodeGen("", "MOV R4, R1", "ConstItem(local): ベース");
		if (offset != 0) {
			cgc.printInstCodeGen("", "ADD #" + offset + ", R1", "ConstItem(local): オフセット");
		}
		cgc.printInstCodeGen("", "MOV R0, (R1)", "ConstItem(local): 代入");
	}
}
