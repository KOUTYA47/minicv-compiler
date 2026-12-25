package lang.c.parse;

import lang.*;
import lang.c.*;

public class ConditionGE extends CParseRule {
	// MinusFactor ::= Plus unsignedFactor
	private CParseRule left, right;
	private CToken op;

	public ConditionGE(CParseContext pcx, CParseRule left) {
		super("ConditionGE");
		setBNF("ConditionGE ::= GE expression");
		this.left = left;
	}

	public static boolean isFirst(CToken tk) {
		return tk.getType() == CToken.TK_GE;
	}

	public void parse(CParseContext pcx) throws FatalErrorException {
		// ここにやってくるときは、必ずisFirst()が満たされている
		CTokenizer ct = pcx.getTokenizer();
		op = ct.getCurrentToken(pcx);
		CToken tk = ct.getNextToken(pcx);
		if (Expression.isFirst(tk)) {
			right = new Expression(pcx);
			right.parse(pcx);
		} else {
			pcx.recoverableError(tk + ": '>=' の後ろは Expression が必要です");
		}
	}

	public void semanticCheck(CParseContext pcx) throws FatalErrorException {
		if (left != null && right != null) {
			left.semanticCheck(pcx);
			right.semanticCheck(pcx);
			int lt = left.getCType().getType(); // <の左辺の型
			int rt = right.getCType().getType(); // <の右辺の型
			String lts = left.getCType().toString();
			String rts = right.getCType().toString();
			if (lt != rt) {
				pcx.warning(op + ": 左辺の型 [" + lts + "] と右辺の型 [" + rts + "] が一致しないので比較できません");
			}
			this.setCType(CType.getCType(CType.T_bool));
			this.setConstant(true);
		}
	}

	public void codeGen(CParseContext pcx) throws FatalErrorException {
		CodeGenCommon cgc = pcx.getCodeGenCommon();
		if (left != null && right != null) {
			cgc.printStartComment(getBNF(getId()));
			left.codeGen(pcx); // 左部分木のコード生成を頼む
			right.codeGen(pcx); // 右部分木のコード生成を頼む
			int seq = pcx.getSeqId("ConditionGE");
			String seqLabel = "GE" + seq;
			String lt = left.getCType().toString();
			String rt = right.getCType().toString();
			String t = getCType().toString();
			cgc.printPopCodeGen("", "R0", "ConditionGE: 右辺の値を取り出す:[" + rt + "]");
			cgc.printPopCodeGen("", "R1", "ConditionGE: 左辺の値を取り出す:[" + lt + "]");
			cgc.printInstCodeGen("", "MOV #" + CToken.TRUE_NUM + ",R2",
					"ConditionGE: R2 に true " + CToken.TRUE_NUM + "をセット");
			cgc.printInstCodeGen("", "CMP R1, R0", "ConditionGE: R1>R0 ==>> " + " R0-R1 < 0 (negative flag)?");
			cgc.printInstCodeGen("", "BRN " + seqLabel, "ConditionGE: negative だったら" + seqLabel + "にジャンプ");
			cgc.printInstCodeGen("", "BRZ " + seqLabel, "ConditionGE: 0 だったら" + seqLabel + "にジャンプ");
			cgc.printInstCodeGen("", "CLR R2",
					"ConditionGE: negative じゃなかったら false " + CToken.FALSE_NUM + " を R2 にセット");
			// もし，CToken.FALSE_NUM を "0xFFFF" で設定している場合は上の行は↓で書き換えること
			// "0x0000" の場合も以下のコードでもいいが，CLR R2 のほうが 1WORD で実現できる（下記コードは2WORD 使う)
			// cgc.printInstCodeGen("", "MOV #"+CToken.FALSE_NUM+",R2","ConditionGE:
			// negative じゃなかったら"+CToken.FALSE_NUM+"を R2 にセット");
			cgc.printLabel(seqLabel + ":", "ConditionGE: negative だったときのジャンプ先");
			cgc.printPushCodeGen("", "R2", "ConditionGE: 条件式評価結果 R2[" + t + "] をスタックに積む");
			cgc.printCompleteComment(getBNF(getId()));
		}
	}
}
