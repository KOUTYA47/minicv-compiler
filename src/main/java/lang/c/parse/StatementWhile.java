package lang.c.parse;

import lang.*;
import lang.c.*;

public class StatementWhile extends CParseRule {
	// term ::= factor
	CParseRule conditionBlock;
	CParseRule statement;

	public StatementWhile(CParseContext pcx) {
		super("StatementWhile");
		setBNF("StatementWhile ::= WHILE ConditionBlock Statement");
	}

	public static boolean isFirst(CToken tk) {
		return tk.getType() == CToken.TK_WHILE;
	}

	public void parse(CParseContext pcx) throws FatalErrorException {
		CTokenizer ct = pcx.getTokenizer();
		try {
			CToken tk = ct.getNextToken(pcx);
			if (!ConditionBlock.isFirst(tk)) {
				pcx.warning(tk + ": 'while' の後ろは ConditionBlock が必要です");
			}
			conditionBlock = new ConditionBlock(pcx);
			conditionBlock.parse(pcx);
			tk = ct.getCurrentToken(pcx);
			if (!Statement.isFirst(tk)) {
				pcx.recoverableError(tk + ": ConditionBlock の後ろは Statement が必要です");
			}
			statement = new Statement(pcx);
			statement.parse(pcx);
		} catch (RecoverableErrorException ree) {
			pcx.skipToSync(CToken.TK_SEMI, CToken.TK_RCUR, CToken.TK_EOF, CToken.TK_IF, CToken.TK_WHILE,
					CToken.TK_INPUT, CToken.TK_OUTPUT, CToken.TK_IDENT, CToken.TK_LCUR, CToken.TK_MULT, CToken.TK_CALL,
					CToken.TK_RETURN);
			conditionBlock = null;
			statement = null;
		}
	}

	public void semanticCheck(CParseContext pcx) throws FatalErrorException {
		if (conditionBlock != null) {
			conditionBlock.semanticCheck(pcx);
		}
		if (statement != null) {
			statement.semanticCheck(pcx);
		}
	}

	public void codeGen(CParseContext pcx) throws FatalErrorException {
		if (conditionBlock == null || statement == null) {
			return;
		}
		CodeGenCommon cgc = pcx.getCodeGenCommon();
		cgc.printStartComment(getBNF(getId()));
		int seq = pcx.getSeqId("StatementWhile");
		String beginLabel = "WHILE_BEGIN" + seq;
		String endLabel = "WHILE_END" + seq;
		cgc.printLabel(beginLabel + ":", "StatementWhile: ループ開始");
		conditionBlock.codeGen(pcx);
		cgc.printPopCodeGen("", "R0", "StatementWhile: 条件値を取り出す");
		cgc.printInstCodeGen("", "CMP #0x0000, R0", "StatementWhile: false なら END へ");
		cgc.printInstCodeGen("", "BRZ " + endLabel, "StatementWhile: END にジャンプ");
		statement.codeGen(pcx);
		cgc.printInstCodeGen("", "JMP " + beginLabel, "StatementWhile: BEGIN にジャンプ");
		cgc.printLabel(endLabel + ":", "StatementWhile: ループ終了");
		cgc.printCompleteComment(getBNF(getId()));
	}
}
