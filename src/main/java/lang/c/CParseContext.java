package lang.c;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

import lang.*;

public class CParseContext extends ParseContext {
	CodeGenCommon cgc;

	HashMap<String, Integer> seqHashMap = new HashMap<String, Integer>();
	CSymbolTable ctable = new CSymbolTable();
	private boolean inDeclaration = false;
	private String currentFunctionName;
	private CType currentFunctionType;
	private boolean currentFunctionHasReturn;
	private int currentFunctionOrder;
	private int functionOrderCounter;
	private int frameDepth;
	private int functionFrameDepth;
	private boolean inFunctionCodeGen;

	public CParseContext(IOContext ioCtx, CTokenizer tknz) {
		super(ioCtx, tknz);
		this.cgc = new CodeGenCommon(ioCtx.getOutStream());
		this.frameDepth = 0;
		this.functionFrameDepth = 0;
		this.inFunctionCodeGen = false;
	}

	@Override
	public CTokenizer getTokenizer() {
		return (CTokenizer) super.getTokenizer();
	}

	public int getSeqId(String name) {
		int seq = 1;
		if (seqHashMap.containsKey(name)) {
			seq = seqHashMap.get(name) + 1;
		}
		seqHashMap.put(name, seq);
		return seq;
	}

	public CodeGenCommon getCodeGenCommon() {
		return cgc;
	}

	public CSymbolTable getSymbolTable() {
		return ctable;
	}

	public boolean isInDeclaration() {
		return inDeclaration;
	}

	public void setInDeclaration(boolean inDeclaration) {
		this.inDeclaration = inDeclaration;
	}

	public void setCurrentFunction(String name, CType type) {
		this.currentFunctionName = name;
		this.currentFunctionType = type;
		this.currentFunctionHasReturn = false;
		this.currentFunctionOrder = 0;
	}

	public void clearCurrentFunction() {
		this.currentFunctionName = null;
		this.currentFunctionType = null;
		this.currentFunctionHasReturn = false;
		this.currentFunctionOrder = 0;
	}

	public String getCurrentFunctionName() {
		return currentFunctionName;
	}

	public CType getCurrentFunctionType() {
		return currentFunctionType;
	}

	public boolean hasCurrentFunctionReturn() {
		return currentFunctionHasReturn;
	}

	public void markCurrentFunctionReturn() {
		this.currentFunctionHasReturn = true;
	}

	public void setCurrentFunctionOrder(int order) {
		this.currentFunctionOrder = order;
	}

	public int getCurrentFunctionOrder() {
		return currentFunctionOrder;
	}

	public int nextFunctionOrder() {
		functionOrderCounter += 1;
		return functionOrderCounter;
	}

	public String getCurrentFunctionReturnLabel() {
		if (currentFunctionName == null) {
			return null;
		}
		return "RET__" + currentFunctionName;
	}

	public void beginFunctionCodeGen() {
		this.frameDepth = 0;
		this.functionFrameDepth = 0;
		this.inFunctionCodeGen = true;
	}

	public void endFunctionCodeGen() {
		this.inFunctionCodeGen = false;
		this.frameDepth = 0;
		this.functionFrameDepth = 0;
	}

	public boolean isInFunctionCodeGen() {
		return inFunctionCodeGen;
	}

	public void enterFrame(boolean functionFrame) {
		frameDepth += 1;
		if (functionFrame) {
			functionFrameDepth = frameDepth;
		}
	}

	public void exitFrame() {
		if (frameDepth > 0) {
			frameDepth -= 1;
		}
	}

	public int getFrameDepth() {
		return frameDepth;
	}

	public int getFunctionFrameDepth() {
		return functionFrameDepth;
	}

	/**
	 * 同期トークンまで読み飛ばすユーティリティ。
	 * 
	 * @param syncTypes 同期点とみなすトークン種別の集合（CToken.TK_*）
	 * @return 同期後に位置したトークン（EOF も含む）
	 */
	public CToken skipToSync(int... syncTypes) {
		Set<Integer> sync = new HashSet<Integer>();
		for (int s : syncTypes)
			sync.add(s);
		CTokenizer ct = getTokenizer();
		CToken tk = ct.getCurrentToken(this);
		if (tk == null)
			tk = ct.getNextToken(this);
		while (tk != null && tk.getType() != CToken.TK_EOF && !sync.contains(tk.getType())) {
			tk = ct.getNextToken(this);
		}
		return tk;
	}
}
