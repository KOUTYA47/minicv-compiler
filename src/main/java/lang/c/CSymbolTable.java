package lang.c;

import lang.SymbolTable;

public class CSymbolTable {
    private class OneSymbolTable extends SymbolTable<CSymbolTableEntry> {
        @Override
        public CSymbolTableEntry register(String name, CSymbolTableEntry e) {
            return put(name, e);
        }

        @Override
        public CSymbolTableEntry search(String name) {
            return get(name);
        }
    }

    private OneSymbolTable global; // 大域変数用
    private OneSymbolTable local; // 局所変数用
    private boolean builtinsLoaded = false;
    private int localSize = 0;

    public CSymbolTable() {
        global = new OneSymbolTable();
        local = null;
        registerBuiltins();
    }

    public CSymbolTableEntry searchGlobal(String name) {
        return global.search(name);
    }

    public CSymbolTableEntry searchLocal(String name) {
        if (local == null) {
            return null;
        }
        return local.search(name);
    }

    public CSymbolTableEntry search(String name) {
        if (local != null) {
            CSymbolTableEntry e = local.search(name);
            if (e != null) {
                return e;
            }
        }
        return global.search(name);
    }

    public boolean isLocalActive() {
        return local != null;
    }

    public int getLocalSize() {
        return localSize;
    }

    public void setupLocalSymbolTable() {
        local = new OneSymbolTable();
        localSize = 0;
    }

    public void deleteLocalSymbolTable() {
        local = null;
        localSize = 0;
    }

    public boolean registerGlobal(String name, CSymbolTableEntry e) {
        if (global.search(name) != null) {
            return false;
        }
        global.register(name, e);
        return true;
    }

    public boolean registerLocal(String name, CSymbolTableEntry e) {
        if (local == null) {
            return false;
        }
        if (local.search(name) != null) {
            return false;
        }
        local.register(name, e);
        // 仮引数はスタック上に既に存在するので、localSizeには加算しない
        if (e != null && e.isParameter()) {
            return true;
        }
        int size = e != null ? e.getSize() : 0;
        if (size <= 0) {
            size = 1;
        }
        localSize += size;
        return true;
    }

    public boolean register(String name, CSymbolTableEntry e) {
        if (local != null) {
            return registerLocal(name, e);
        }
        return registerGlobal(name, e);
    }

    public boolean hasGlobalEntries() {
        return global != null && !global.isEmpty();
    }

    public void registerBuiltins() {
        if (builtinsLoaded) {
            return;
        }
        builtinsLoaded = true;
        registerGlobal("i_a", new CSymbolTableEntry(CType.getCType(CType.T_int), 1, false, true, 0, true));
        registerGlobal("i_b", new CSymbolTableEntry(CType.getCType(CType.T_int), 1, false, true, 0, true));
        registerGlobal("i_c", new CSymbolTableEntry(CType.getCType(CType.T_int), 1, false, true, 0, true));
        registerGlobal("ip_d", new CSymbolTableEntry(CType.getCType(CType.T_pint), 1, false, true, 0, true));
        registerGlobal("ip_e", new CSymbolTableEntry(CType.getCType(CType.T_pint), 1, false, true, 0, true));
        registerGlobal("ia_f", new CSymbolTableEntry(CType.getCType(CType.T_int_array), 4, false, true, 0, true));
        registerGlobal("ipa_g", new CSymbolTableEntry(CType.getCType(CType.T_pint_array), 4, false, true, 0, true));
        registerGlobal("c_h", new CSymbolTableEntry(CType.getCType(CType.T_int), 1, true, true, 0, true));
    }
}
