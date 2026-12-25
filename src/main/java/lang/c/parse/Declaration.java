package lang.c.parse;

import lang.*;
import lang.c.*;

public class Declaration extends CParseRule {
	// ConditionFactor ::= ConditionBlock | ConditionPrimary | TRUE | FALSE
	private CParseRule declaration;

	public Declaration(CParseContext pcx) {
		super("Declaration");
		setBNF("Declaration ::= IntDecl | ConstDecl | VoidDecl");
	}

	public static boolean isFirst(CToken tk) {
		return IntDecl.isFirst(tk) || ConstDecl.isFirst(tk) || VoidDecl.isFirst(tk);
	}

	public void parse(CParseContext pcx) throws FatalErrorException {
		CTokenizer ct = pcx.getTokenizer();
		CToken tk = ct.getCurrentToken(pcx);
		if (IntDecl.isFirst(tk)) {
			declaration = new IntDecl(pcx);
			declaration.parse(pcx);
		} else if (ConstDecl.isFirst(tk)) {
			declaration = new ConstDecl(pcx);
			declaration.parse(pcx);
		} else if (VoidDecl.isFirst(tk)) {
			declaration = new VoidDecl(pcx);
			declaration.parse(pcx);
		} else {
			pcx.recoverableError(tk + ": Declaration には IntDecl か ConstDecl か VoidDecl が必要です");
		}
	}

	public void semanticCheck(CParseContext pcx) throws FatalErrorException {
		if (declaration != null) {
			declaration.semanticCheck(pcx);
			this.setCType(declaration.getCType());
			this.setConstant(declaration.isConstant());
		}
	}

	public void codeGen(CParseContext pcx) throws FatalErrorException {
		CodeGenCommon cgc = pcx.getCodeGenCommon();
		cgc.printStartComment(getBNF(getId()));
		if (declaration != null) {
			declaration.codeGen(pcx);
		}
		cgc.printCompleteComment(getBNF(getId()));
	}

	public void codeGenLocalInit(CParseContext pcx) throws FatalErrorException {
		if (declaration == null) {
			return;
		}
		if (declaration instanceof ConstDecl) {
			((ConstDecl) declaration).codeGenLocalInit(pcx);
		}
	}
}
