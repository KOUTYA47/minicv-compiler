package lang.c.parse;

import lang.*;
import lang.c.*;

public class StatementOutput extends CParseRule {
	// factorAMP ::= AMP (number|primary)
	CParseRule expression;

	public StatementOutput(CParseContext pcx) {
		super("StatementOutput");
		setBNF("StatementOutput ::= TK_OUTPUT Expression TK_SEMI");
	}

	public static boolean isFirst(CToken tk) {
		return tk.getType() == CToken.TK_OUTPUT;
	}

	public void parse(CParseContext pcx) throws FatalErrorException {
		CTokenizer ct = pcx.getTokenizer();
		try {
			CToken tk = ct.getNextToken(pcx);
			if (!Expression.isFirst(tk)) {
				pcx.recoverableError(tk + ": 'output' の後ろは Expression が必要です");
			}
			expression = new Expression(pcx);
			expression.parse(pcx);
			tk = ct.getCurrentToken(pcx);
			if (tk.getType() != CToken.TK_SEMI) {
				pcx.warning(tk + ": 'output' の末尾は ';' が必要です");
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
			expression =null;
		}
	}

	public void semanticCheck(CParseContext pcx) throws FatalErrorException {
		if (expression != null) {
			expression.semanticCheck(pcx);
		}
	}

	public void codeGen(CParseContext pcx) throws FatalErrorException {
		if (expression == null) return;
		CodeGenCommon cgc = pcx.getCodeGenCommon();
		cgc.printStartComment(getBNF(getId()));
		if (expression != null) {
			expression.codeGen(pcx);
		}
		cgc.printPopCodeGen("", "R1", "StatementOutput: 出力値の取り出し");
		cgc.printInstCodeGen("", "MOV #0xFFE0, R0", "StatementOutput: 入力MemoryI/O番号");
		cgc.printInstCodeGen("", "MOV R1, (R0)", "StatementOutput: 代入実行");
		cgc.printCompleteComment(getBNF(getId()));
	}
}
