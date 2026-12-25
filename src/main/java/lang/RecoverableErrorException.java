package lang;

/**
 * 回復可能エラー用の例外。
 * fatalError と同じ扱いでスローするが、呼び出し側で同期して解析継続することを想定する。
 */
public class RecoverableErrorException extends FatalErrorException {
    public RecoverableErrorException(String message) {
        super(message);
    }
}
