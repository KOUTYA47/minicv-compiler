package lang.c.parse;

import static org.hamcrest.Matchers.instanceOf;

import lang.*;
import lang.c.*;

public class StatementInput extends CParseRule {
	// factorAMP ::= AMP (number|primary)
	CParseRule primary;

	public StatementInput(CParseContext pcx) {
		super("StatementInput");
		setBNF("StatementInput ::= TK_INPUT Primary TK_SEMI");
	}

	public static boolean isFirst(CToken tk) {
		return tk.getType() == CToken.TK_INPUT;
	}

	public void parse(CParseContext pcx) throws FatalErrorException {
		CTokenizer ct = pcx.getTokenizer();
		try {
			CToken tk = ct.getNextToken(pcx);
			if (!Primary.isFirst(tk)) {
				pcx.recoverableError(tk + ": 'input' の後ろは Primary が必要です");
			}
			primary = new Primary(pcx);
			primary.parse(pcx);
			tk = ct.getCurrentToken(pcx);
			if (tk.getType() != CToken.TK_SEMI) {
				pcx.warning(tk + ": 'input' の末尾は ';' が必要です");
			} else {
				ct.getNextToken(pcx);
			}
		} catch (RecoverableErrorException ree) {
			pcx.skipToSync(CToken.TK_SEMI, CToken.TK_RCUR, CToken.TK_EOF, CToken.TK_IF, CToken.TK_WHILE,
					CToken.TK_INPUT, CToken.TK_OUTPUT, CToken.TK_IDENT, CToken.TK_LCUR, CToken.TK_MULT);
			CToken tk = ct.getCurrentToken(pcx);
			if (tk != null && tk.getType() == CToken.TK_SEMI) {
				ct.getNextToken(pcx);
			}
			primary = null;
		}
	}

	public void semanticCheck(CParseContext pcx) throws FatalErrorException {
		if (primary != null) {
			primary.semanticCheck(pcx);
			int type = primary.getCType().getType();
			if (type == CType.T_int_array || type == CType.T_pint_array) {
				pcx.recoverableError("配列全体には入力できません");
			}
			if (primary.isConstant()) {
				pcx.recoverableError("定数には代入できません");
			}
		}
	}

	public void codeGen(CParseContext pcx) throws FatalErrorException {
		if (primary == null) return;
		CodeGenCommon cgc = pcx.getCodeGenCommon();
		cgc.printStartComment(getBNF(getId()));
		if (primary != null) {
			primary.codeGen(pcx);
		}
		cgc.printPopCodeGen("", "R0", "StatementInput: 代入先番地の取り出し");
		cgc.printInstCodeGen("", "MOV #0xFFE0, R1", "StatementInput: 入力MemoryI/O番号");
		cgc.printInstCodeGen("", "MOV (R1), (R0)", "StatementInput: 代入実行");
		cgc.printCompleteComment(getBNF(getId()));
	}
}
