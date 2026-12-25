package lang.c.parse;

import lang.*;
import lang.c.*;

public class AddressToValue extends CParseRule {

	// AddressToValue ::= Primary
	CParseRule primary;
	private boolean isArrayAsPointer = false;  // 配列を先頭アドレスとして扱うフラグ

	public AddressToValue(CParseContext pcx) {
		super("AddressToValue");
		setBNF("AddressToValue ::= Primary");
	}

	public static boolean isFirst(CToken tk) {
		return Primary.isFirst(tk);
	}

	public void parse(CParseContext pcx) throws FatalErrorException {
		primary = new Primary(pcx);
		primary.parse(pcx);
	}

	// intとint*のみ許可（ただし配列型は先頭アドレスとして扱う）
	public void semanticCheck(CParseContext pcx) throws FatalErrorException {
		if (primary == null) {
			// 直前の recoverableError などで構文木が欠落した場合に備える
			this.setCType(CType.getCType(CType.T_err));
			this.setConstant(true);
			return;
		}
		primary.semanticCheck(pcx);
		if (primary instanceof Primary) {
			if (!((Primary) primary).isAddressable()) {
				// 関数呼び出しはすでに値なので、そのまま扱う
				this.setCType(primary.getCType());
				this.setConstant(false);
				return;
			}
		}
		if (primary.getCType() == null) {
			// 型未設定でも落ちないようエラー型を与える
			this.setCType(CType.getCType(CType.T_err));
			this.setConstant(true);
			return;
		}
		int p_i = primary.getCType().getType();
		// 配列型の場合、先頭アドレス（ポインタ）として扱う（C言語のdecay）
		if (p_i == CType.T_int_array) {
			this.setCType(CType.getCType(CType.T_pint));
			this.setConstant(false);
			this.isArrayAsPointer = true;
			return;
		}
		if (p_i == CType.T_pint_array) {
			this.setCType(CType.getCType(CType.T_pint_array));
			this.setConstant(false);
			this.isArrayAsPointer = true;
			return;
		}
		this.setCType(primary.getCType());
		this.setConstant(primary.isConstant());
	}

	public void codeGen(CParseContext pcx) throws FatalErrorException {
		CodeGenCommon cgc = pcx.getCodeGenCommon();
		cgc.printStartComment(getBNF(getId()));
		if (primary != null && primary.getCType() != null && this.getCType() != null) {
			primary.codeGen(pcx);
			String it = primary.getCType().toString();
			String t = getCType().toString();
			if (primary instanceof Primary && !((Primary) primary).isAddressable()) {
				cgc.printCompleteComment(getBNF(getId()));
				return;
			}
			// 配列を先頭アドレスとして渡す場合、間接参照せずアドレスをそのまま使う
			if (isArrayAsPointer) {
				// primary.codeGen()で配列の先頭アドレスがスタックに積まれている
				// そのまま残す（間接参照しない）
				cgc.printCompleteComment(getBNF(getId()));
				return;
			}
			cgc.printPopCodeGen("", "R0", "AddressToValue: primaryを取り出す:[" + it + "]");
			cgc.printPushCodeGen("", "(R0)", "AddressToValue: 演算結果R0[" + t + "]を関節参照してスタックに積む");
		}
		cgc.printCompleteComment(getBNF(getId()));
	}
}
