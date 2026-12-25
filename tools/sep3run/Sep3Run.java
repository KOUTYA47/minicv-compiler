import sep3.Model;
import sep3.misc.FileIO;
import java.io.File;
import java.util.ArrayDeque;

// SEP3 シミュレータを画面なしで動かす
// 使い方: java -cp sep3simurator.jar:. Sep3Run a.bin [入力1 入力2 ...]
// output で書かれた値を 1 行ずつ表示する
public class Sep3Run {
  public static void main(String[] args) throws Exception {
    ArrayDeque<Integer> input = new ArrayDeque<>();
    for (int i = 1; i < args.length; i++) {
      input.add(Integer.decode(args[i]) & 0xFFFF);
    }
    Model m = new Model();
    m.getPowerSW().on();
    m.powerOn();
    new FileIO(m.getMemory()).load(new File(args[0]));
    m.reset();
    m.setRunMode(0); // 連続実行
    // 0xFFE0 への書き込み（output）
    m.getMemory().getIOValue().addObserver(o -> System.out.println((short) m.getMemory().getIOValue().getValue()));

    int stop = 0;
    while (true) {
      m.run();
      if (m.getCPU().getHaltLamp().isOn()) {
        break;
      }
      if (m.getCPU().getIllLamp().isOn()) {
        System.err.println("不正な命令で止まりました");
        System.exit(2);
      }
      if (m.getMemory().getAckLamp().isOn()) { // input で入力待ち
        if (input.isEmpty()) {
          System.err.println("入力が足りません");
          System.exit(3);
        }
        // シミュレータの ACK ボタンと同じ処理
        m.getMemory().getAckLamp().off();
        m.getDataBus().setValue(input.poll());
        m.getDataBusSelector().selectTo(10);
        continue;
      }
      if (++stop > 1000) {
        System.err.println("止まったまま進みません");
        System.exit(4);
      }
    }
  }
}
