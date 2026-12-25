package lang.c.parse;

import java.util.ArrayList;
import java.util.List;

import lang.*;
import lang.c.*;

public class Call extends CParseRule {
	
	private List<CParseRule> args;  

	public Call(CParseContext pcx) {
		super("Call");
		setBNF("Call ::= ( [ Expression { , Expression } ] )");
		args = new ArrayList<>();
	}

	public static boolean isFirst(CToken tk) {
		return tk.getType() == CToken.TK_LPAR;
	}

	public void parse(CParseContext pcx) throws FatalErrorException {
		args.clear();
		CTokenizer ct = pcx.getTokenizer();
		CToken tk = ct.getCurrentToken(pcx);

		if (tk.getType() != CToken.TK_LPAR) {
			pcx.warning(tk + ": Call の先頭は '(' が必要です");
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
			ct.getNextToken(pcx);
		}
	}

	public int getArgCount() {
		return args.size();
	}
	public List<CParseRule> getArgs() {
		return args;
	}
	public CType getArgType(int index) {
		if (index < 0 || index >= args.size()) {
			return null;
		}
		CParseRule arg = args.get(index);
		return arg.getCType();
	}

	public void semanticCheck(CParseContext pcx) throws FatalErrorException {
		for (CParseRule arg : args) {
			arg.semanticCheck(pcx);
		}
	}

	public void codeGen(CParseContext pcx) throws FatalErrorException {
		// 引数を左から右の順でスタックに積む
		for (int i = 0; i < args.size(); i++) {
			args.get(i).codeGen(pcx);
		}
	}
}
