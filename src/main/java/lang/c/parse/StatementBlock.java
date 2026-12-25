package lang.c.parse;

import java.util.*;

import lang.*;
import lang.c.*;

public class StatementBlock extends CParseRule {
	// term ::= factor
	List<CParseRule> statements = new ArrayList<>();

	public StatementBlock(CParseContext pcx) {
		super("StatementBlock");
		setBNF("StatementBlock ::= LCUR { Statement } RCUR");
	}

	public static boolean isFirst(CToken tk) {
		return tk.getType() == CToken.TK_LCUR;
	}

	public void parse(CParseContext pcx) throws FatalErrorException {
		CTokenizer ct = pcx.getTokenizer();
		CToken tk = ct.getNextToken(pcx);
		while (Statement.isFirst(tk)) {
			CParseRule statement = new Statement(pcx);
			try {
				statement.parse(pcx);
				statements.add(statement);
			} catch (RecoverableErrorException ree) {
				pcx.skipToSync(CToken.TK_RCUR, CToken.TK_EOF, CToken.TK_SEMI, CToken.TK_IF, CToken.TK_WHILE,
						CToken.TK_INPUT, CToken.TK_OUTPUT, CToken.TK_IDENT, CToken.TK_LCUR, CToken.TK_MULT);
				CToken cur = ct.getCurrentToken(pcx);
				if (cur != null && cur.getType() == CToken.TK_SEMI) {
					ct.getNextToken(pcx);
				}
			}
			tk = ct.getCurrentToken(pcx);
		}
		if (tk.getType() != CToken.TK_RCUR) {
			pcx.recoverableError(tk + ": Statement の後ろは '}' が必要です");
		} else {
			ct.getNextToken(pcx);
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
				// 壊れた文は後工程で無視する
				statements.set(i, null);
			}
		}
	}

	public void codeGen(CParseContext pcx) throws FatalErrorException {
		CodeGenCommon cgc = pcx.getCodeGenCommon();
		cgc.printStartComment(getBNF(getId()));
		for (CParseRule s : statements) {
			if (s != null) {
				s.codeGen(pcx);
			}
		}
		cgc.printCompleteComment(getBNF(getId()));
	}
}
