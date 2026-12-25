package lang.c.parse;

import lang.*;
import lang.c.*;

public class MinusFactor extends CParseRule {
	// MinusFactor ::= Plus unsignedFactor
	CParseRule unsignedFactor;
	CToken op;

	public MinusFactor(CParseContext pcx) {
		super("MinusFactor");
		setBNF("MinusFactor ::= MINUS UnsignedFactor");
	}

	public static boolean isFirst(CToken tk) {
		return tk.getType() == CToken.TK_MINUS;
	}

	public void parse(CParseContext pcx) throws FatalErrorException {
		// ここにやってくるときは、必ずisFirst()が満たされている
		CTokenizer ct = pcx.getTokenizer();
		op = ct.getCurrentToken(pcx);
		// -の次の字句を読む
		CToken tk = ct.getNextToken(pcx);
		if (UnsignedFactor.isFirst(tk)) {
			unsignedFactor = new UnsignedFactor(pcx);
			unsignedFactor.parse(pcx);
		} else {
			pcx.recoverableError(tk + ": '-' の後ろには UnsignedFactor が必要です");
		}
	}

	public void semanticCheck(CParseContext pcx) throws FatalErrorException {
		final int s[] = {
				// T_err T_int T_pint T_int_array T_pint_array T_bool
				CType.T_err, CType.T_int, CType.T_err, CType.T_err, CType.T_err, CType.T_err
		};
		if (unsignedFactor != null) {
			unsignedFactor.semanticCheck(pcx);
			int type = unsignedFactor.getCType().getType();
			int nt = s[type];
			String ts = unsignedFactor.getCType().toString();
			if (nt == CType.T_err) {
				pcx.warning("'-' の後ろは T_int です[" + ts + "]");
			}
			this.setCType(CType.getCType(type)); // unsignedFactor の型をそのままコピー
			this.setConstant(unsignedFactor.isConstant()); // unsignedFactor は常に定数
		}
	}

	public void codeGen(CParseContext pcx) throws FatalErrorException {
		CodeGenCommon cgc = pcx.getCodeGenCommon();
		if (unsignedFactor != null) {
			cgc.printStartComment(getBNF(getId()));
			unsignedFactor.codeGen(pcx);
			String ts = unsignedFactor.getCType().toString();
			String t = getCType().toString();
			cgc.printPopCodeGen("", "R0", "MinusFactor: 数字を取り出す:[" + ts + "]");
			cgc.printInstCodeGen("", "XOR #0xFFFF, R0", "MinusFactor: R0[" + ts + "]を1の補数にする:");
			cgc.printInstCodeGen("", "ADD #1, R0", "MinusFactor: 1 をR0[" + ts + "] に足す:");
			cgc.printPushCodeGen("", "R0", "MinusFactor: 演算結果R0[" + t + "]をスタックに積む");
			cgc.printCompleteComment(getBNF(getId()));
		}
	}
}
