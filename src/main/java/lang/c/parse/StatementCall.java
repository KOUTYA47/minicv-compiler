package lang.c.parse;

import java.util.ArrayList;
import java.util.List;

import lang.*;
import lang.c.*;

public class StatementCall extends CParseRule {
	CParseRule ident;
	private List<CParseRule> args;  

	public StatementCall(CParseContext pcx) {
		super("StatementCall");
		setBNF("StatementCall ::= CALL Ident ( [ Expression { , Expression } ] ) ;");
		args = new ArrayList<>();
	}

	public static boolean isFirst(CToken tk) {
		return tk.getType() == CToken.TK_CALL;
	}

	public void parse(CParseContext pcx) throws FatalErrorException {
		args.clear();
		CTokenizer ct = pcx.getTokenizer();
		try {
			CToken tk = ct.getCurrentToken(pcx);
			tk = ct.getNextToken(pcx);
			if (!Ident.isFirst(tk)) {
				pcx.recoverableError(tk + ": 'call' の後ろは Ident が必要です");
			}
			ident = new Ident(pcx);
			ident.parse(pcx);
			tk = ct.getCurrentToken(pcx);
			if (tk.getType() != CToken.TK_LPAR) {
				pcx.warning(tk + ": Ident の後ろは '(' が必要です");
			} else {
				tk = ct.getNextToken(pcx);
			}

			if (Expression.isFirst(tk)) {
				CParseRule expr = new Expression(pcx);
				expr.parse(pcx);
				args.add(expr);
				tk = ct.getCurrentToken(pcx);
				while (tk.getType() == CToken.TK_COMMA) {
					tk = ct.getNextToken(pcx);
					if (!Expression.isFirst(tk)) {
						pcx.recoverableError(tk + ": ',' の後ろは Expression が必要です");
					}
					expr = new Expression(pcx);
					expr.parse(pcx);
					args.add(expr);
					tk = ct.getCurrentToken(pcx);
				}
			}

			tk = ct.getCurrentToken(pcx);
			if (tk.getType() != CToken.TK_RPAR) {
				pcx.warning(tk + ": '(' の後ろは ')' が必要です");
			} else {
				tk = ct.getNextToken(pcx);
			}
			if (tk.getType() != CToken.TK_SEMI) {
				pcx.warning(tk + ": ';' が見つかりませんでした");
			} else {
				ct.getNextToken(pcx);
			}
		} catch (RecoverableErrorException ree) {
			pcx.skipToSync(CToken.TK_SEMI, CToken.TK_RCUR, CToken.TK_EOF, CToken.TK_IF, CToken.TK_WHILE,
					CToken.TK_INPUT, CToken.TK_OUTPUT, CToken.TK_IDENT, CToken.TK_LCUR, CToken.TK_MULT,
					CToken.TK_CALL, CToken.TK_RETURN);
			CToken cur = ct.getCurrentToken(pcx);
			if (cur != null && cur.getType() == CToken.TK_SEMI) {
				ct.getNextToken(pcx);
			}
		}
	}

	public void semanticCheck(CParseContext pcx) throws FatalErrorException {
		if (ident == null) {
			return;
		}
		ident.semanticCheck(pcx);

		// 各引数の意味解析
		for (CParseRule arg : args) {
			arg.semanticCheck(pcx);
		}

		if (ident instanceof Ident) {
			CSymbolTableEntry entry = ((Ident) ident).getEntry();
			String name = ((Ident) ident).getText();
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
			if (entry != null && order > 0 && entry.getOrder() > order) {
				pcx.recoverableError("識別子 '" + name + "' は宣言されていません");
				return;
			}

			// 引数の数チェック
			int expectedArgCount = entry.getArgCount();
			int actualArgCount = args.size();
			if (expectedArgCount != actualArgCount) {
				pcx.recoverableError("引数の数が一致しません");
				return;
			}

			// 引数の型チェック
			for (int i = 0; i < actualArgCount; i++) {
				CType expectedType = entry.getArgType(i);
				CType actualType = args.get(i).getCType();
				if (expectedType != null && actualType != null) {
					if (expectedType.getType() != actualType.getType()) {
						pcx.warning("引数の型が一致しません");
					}
				}
			}
		}
	}

	public void codeGen(CParseContext pcx) throws FatalErrorException {
		CodeGenCommon cgc = pcx.getCodeGenCommon();
		cgc.printStartComment(getBNF(getId()));

		// 引数を左から右の順でスタックに積む
		for (int i = 0; i < args.size(); i++) {
			args.get(i).codeGen(pcx);
		}

		if (ident instanceof Ident) {
			String name = ((Ident) ident).getText();
			if (name != null) {
				cgc.printInstCodeGen("", "JSR __" + name, "StatementCall: 関数呼び出し");
				// スタッククリーンアップ（引数の数だけSPを減らす）
				if (args.size() > 0) {
					cgc.printInstCodeGen("", "SUB #" + args.size() + ", SP", "StatementCall: スタッククリーンアップ");
				}
			}
		}
		cgc.printCompleteComment(getBNF(getId()));
	}
}
