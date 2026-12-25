package lang.c.parse;

import java.util.ArrayList;
import java.util.List;

import lang.*;
import lang.c.*;

public class DeclBlock extends CParseRule {
	// declblock ::= LCUR { Declaration } { Statement } RCUR
	List<CParseRule> declarations;
	List<CParseRule> statements;
	int localSize;
	ArgList argList;  // 関数の仮引数リスト

	public DeclBlock(CParseContext pcx) {
		super("DeclBlock");
		setBNF("DeclBlock ::= LCUR { Declaration } { Statement } RCUR");
		declarations = new ArrayList<>();
		statements = new ArrayList<>();
		localSize = 0;
	}

	public static boolean isFirst(CToken tk) {
		return tk.getType() == CToken.TK_LCUR;
	}

	/**
	 * 関数の仮引数リストを設定する
	 */
	public void setArgList(ArgList argList) {
		this.argList = argList;
	}

	public void parse(CParseContext pcx) throws FatalErrorException {
		CTokenizer ct = pcx.getTokenizer();
		CToken tk = ct.getCurrentToken(pcx);
		if (tk.getType() != CToken.TK_LCUR) {
			pcx.recoverableError(tk + ": DeclBlock の先頭は '{' が必要です");
		}
		tk = ct.getNextToken(pcx);
		CSymbolTable table = pcx.getSymbolTable();
		if (table != null) {
			table.setupLocalSymbolTable();
		}
		// 仮引数を記号表に登録
		if (argList != null && table != null) {
			// 仮引数のオフセット: R4 - (2 + argCount) + i
			// 最初の引数が最も負のオフセット
			int baseOffset = -(2 + argList.getCount());
			argList.registerAllParameters(pcx, baseOffset);
		}
		try {
			while (Declaration.isFirst(tk)) {
				CParseRule decl = new Declaration(pcx);
				try {
					decl.parse(pcx);
					declarations.add(decl);
				} catch (RecoverableErrorException ree) {
					pcx.skipToSync(CToken.TK_SEMI, CToken.TK_RCUR, CToken.TK_EOF, CToken.TK_INT, CToken.TK_CONST,
							CToken.TK_VOID, CToken.TK_IF, CToken.TK_WHILE, CToken.TK_INPUT, CToken.TK_OUTPUT,
							CToken.TK_IDENT, CToken.TK_LCUR, CToken.TK_MULT, CToken.TK_CALL, CToken.TK_RETURN);
					CToken cur = ct.getCurrentToken(pcx);
					if (cur != null && cur.getType() == CToken.TK_SEMI) {
						ct.getNextToken(pcx);
					}
				}
				tk = ct.getCurrentToken(pcx);
			}

			while (Statement.isFirst(tk)) {
				CParseRule stmt = new Statement(pcx);
				try {
					stmt.parse(pcx);
					statements.add(stmt);
				} catch (RecoverableErrorException ree) {
					pcx.skipToSync(CToken.TK_SEMI, CToken.TK_RCUR, CToken.TK_EOF, CToken.TK_IF, CToken.TK_WHILE,
							CToken.TK_INPUT, CToken.TK_OUTPUT, CToken.TK_IDENT, CToken.TK_LCUR, CToken.TK_MULT,
							CToken.TK_CALL, CToken.TK_RETURN);
					CToken cur = ct.getCurrentToken(pcx);
					if (cur != null && cur.getType() == CToken.TK_SEMI) {
						ct.getNextToken(pcx);
					}
				}
				tk = ct.getCurrentToken(pcx);
			}

			if (tk.getType() != CToken.TK_RCUR) {
				pcx.recoverableError(tk + ": DeclBlock の終端は '}' が必要です");
			} else {
				ct.getNextToken(pcx);
			}
			if (table != null) {
				localSize = table.getLocalSize();
			}
		} finally {
			if (table != null) {
				table.deleteLocalSymbolTable();
			}
		}
	}

	public void semanticCheck(CParseContext pcx) throws FatalErrorException {
		for (int i = 0; i < statements.size(); i++) {
			CParseRule s = statements.get(i);
			if (s == null)
				continue;
			try {
				s.semanticCheck(pcx);
			} catch (RecoverableErrorException ree) {
				statements.set(i, null);
			}
		}
	}

	public void codeGen(CParseContext pcx) throws FatalErrorException {
		CodeGenCommon cgc = pcx.getCodeGenCommon();
		cgc.printStartComment(getBNF(getId()));
		cgc.printPushCodeGen("", "R4", "DeclBlock: 旧フレームポインタ退避");
		cgc.printInstCodeGen("", "MOV SP, R4", "DeclBlock: フレームポインタ設定");
		if (localSize > 0) {
			cgc.printInstCodeGen("", "ADD #" + localSize + ", SP", "DeclBlock: ローカル領域確保");
		}
		pcx.enterFrame(false);

		for (CParseRule d : declarations) {
			if (d instanceof Declaration) {
				((Declaration) d).codeGenLocalInit(pcx);
			}
		}

		for (CParseRule s : statements) {
			if (s != null) {
				s.codeGen(pcx);
			}
		}
		cgc.printInstCodeGen("", "MOV R4, SP", "DeclBlock: ローカル領域破棄");
		cgc.printPopCodeGen("", "R4", "DeclBlock: 旧フレームポインタ復帰");
		pcx.exitFrame();
		cgc.printCompleteComment(getBNF(getId()));
	}

	public void codeGenForFunction(CParseContext pcx) throws FatalErrorException {
		CodeGenCommon cgc = pcx.getCodeGenCommon();
		cgc.printStartComment(getBNF(getId()));
		cgc.printPushCodeGen("", "R4", "DeclBlock: 旧フレームポインタ退避");
		cgc.printInstCodeGen("", "MOV SP, R4", "DeclBlock: フレームポインタ設定");
		if (localSize > 0) {
			cgc.printInstCodeGen("", "ADD #" + localSize + ", SP", "DeclBlock: ローカル領域確保");
		}
		pcx.enterFrame(true);

		for (CParseRule d : declarations) {
			if (d instanceof Declaration) {
				((Declaration) d).codeGenLocalInit(pcx);
			}
		}

		for (CParseRule s : statements) {
			if (s != null) {
				s.codeGen(pcx);
			}
		}
		cgc.printCompleteComment(getBNF(getId()));
	}
}
