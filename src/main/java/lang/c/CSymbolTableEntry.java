package lang.c;

import java.util.ArrayList;
import java.util.List;

import lang.SymbolTableEntry;

public class CSymbolTableEntry extends SymbolTableEntry {
    private CType type; // この識別子に対して宣言された型
    private int size; // メモリ上に確保すべきワード数
    private boolean constp; // 定数宣言か？
    private boolean isGlobal; // 大域変数か？
    private int address; // 割り当て番地
    private boolean builtin; // 事前登録の識別子か？
    private boolean function; // 関数宣言か？
    private boolean defined; // 関数定義済みか？
    private int order; // 関数宣言・定義の出現順
    private boolean parameter; // 仮引数か？
    private List<CType> argTypes; // 関数の引数の型リスト

    public CSymbolTableEntry(CType type, int size, boolean constp, boolean isGlobal, int addr) {
        this(type, size, constp, isGlobal, addr, false, false, false, 0);
    }

    public CSymbolTableEntry(CType type, int size, boolean constp, boolean isGlobal, int addr, boolean builtin) {
        this(type, size, constp, isGlobal, addr, builtin, false, false, 0);
    }

    public CSymbolTableEntry(CType type, int size, boolean constp, boolean isGlobal, int addr, boolean builtin, boolean function,
            boolean defined, int order) {
        this.type = type;
        this.size = size;
        this.constp = constp;
        this.isGlobal = isGlobal;
        this.address = addr;
        this.builtin = builtin;
        this.function = function;
        this.defined = defined;
        this.order = order;
        this.argTypes = new ArrayList<>();
    }

    public String toExplainString() { // このエントリに関する情報を作り出す．記号表全体を出力するときに使う．
        return type.toString() + ", " + size + (constp ? "定数" : "変数");
    }

    public CType getType() {
        return type;
    }

    public int getSize() {
        return size;
    }

    public boolean isConstant() {
        return constp;
    }

    public boolean isGlobal() {
        return isGlobal;
    }

    public int getAddress() {
        return address;
    }

    public boolean isBuiltin() {
        return builtin;
    }

    public boolean isFunction() {
        return function;
    }

    public boolean isDefined() {
        return defined;
    }

    public void setDefined(boolean defined) {
        this.defined = defined;
    }

    public int getOrder() {
        return order;
    }

    public void setOrder(int order) {
        this.order = order;
    }

    // 仮引数かどうか
    public boolean isParameter() {
        return parameter;
    }

    public void setParameter(boolean parameter) {
        this.parameter = parameter;
    }

    // 関数の引数の型管理
    public void addArgType(CType argType) {
        if (argTypes == null) {
            argTypes = new ArrayList<>();
        }
        argTypes.add(argType);
    }

    public int getArgCount() {
        return argTypes != null ? argTypes.size() : 0;
    }

    public CType getArgType(int index) {
        if (argTypes == null || index < 0 || index >= argTypes.size()) {
            return null;
        }
        return argTypes.get(index);
    }

    public List<CType> getArgTypes() {
        return argTypes;
    }

    public void setArgTypes(List<CType> argTypes) {
        this.argTypes = argTypes != null ? new ArrayList<>(argTypes) : new ArrayList<>();
    }
}
