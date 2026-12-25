package lang.c.parse;

import lang.*;
import lang.c.*;

public class Statement extends CParseRule {
	// term ::= factor
	CParseRule statement;

	public Statement(CParseContext pcx) {
		super("Statement");
		setBNF("Statement ::= StatementAssign | StatementInput | StatementOutput | StatementIf | StatementWhile | StatementBlock | StatementCall | StatementReturn");
	}

	public static boolean isFirst(CToken tk) {
		return (StatementAssign.isFirst(tk)
				|| StatementInput.isFirst(tk)
				|| StatementOutput.isFirst(tk)
				|| StatementIf.isFirst(tk)
				|| StatementWhile.isFirst(tk)
				|| StatementBlock.isFirst(tk)
				|| StatementCall.isFirst(tk)
				|| StatementReturn.isFirst(tk));
	}

	public void parse(CParseContext pcx) throws FatalErrorException {
		// ここにやってくるときは、必ずisFirst()が満たされている
		CTokenizer ct = pcx.getTokenizer();
		CToken tk = ct.getCurrentToken(pcx);
		try {
			if (StatementAssign.isFirst(tk)) {
				statement = new StatementAssign(pcx);
			} else if (StatementInput.isFirst(tk)) {
				statement = new StatementInput(pcx);
			} else if (StatementOutput.isFirst(tk)) {
				statement = new StatementOutput(pcx);
			} else if (StatementIf.isFirst(tk)) {
				statement = new StatementIf(pcx);
			} else if (StatementWhile.isFirst(tk)) {
				statement = new StatementWhile(pcx);
			} else if (StatementBlock.isFirst(tk)) {
				statement = new StatementBlock(pcx);
			} else if (StatementCall.isFirst(tk)) {
				statement = new StatementCall(pcx);
			} else if (StatementReturn.isFirst(tk)) {
				statement = new StatementReturn(pcx);
			} else {
				pcx.recoverableError(tk + ": Statement の先頭が不正です");
			}
			if (statement != null) {
				statement.parse(pcx);
			}
		} catch (RecoverableErrorException ree) {
			pcx.skipToSync(CToken.TK_SEMI, CToken.TK_RCUR, CToken.TK_EOF, CToken.TK_IF, CToken.TK_WHILE,
					CToken.TK_INPUT, CToken.TK_OUTPUT, CToken.TK_IDENT, CToken.TK_LCUR, CToken.TK_MULT, CToken.TK_CALL,
					CToken.TK_RETURN);
			CToken cur = ct.getCurrentToken(pcx);
			if (cur != null && cur.getType() == CToken.TK_SEMI) {
				ct.getNextToken(pcx);
			}
		}
	}

	public void semanticCheck(CParseContext pcx) throws FatalErrorException {
		if (statement == null)
			return;
		try {
			statement.semanticCheck(pcx);
		} catch (RecoverableErrorException ree) {
			// この文は意味的に壊れているので後段をスキップする
			statement = null;
		}
	}

	public void codeGen(CParseContext pcx) throws FatalErrorException {
		CodeGenCommon cgc = pcx.getCodeGenCommon();
		cgc.printStartComment(getBNF(getId()));
		if (statement != null) {
			statement.codeGen(pcx);
		}
		cgc.printCompleteComment(getBNF(getId()));
	}
}
