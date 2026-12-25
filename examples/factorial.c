// 再帰による階乗（引数・戻り値・乗算ランタイム）
int fact(int);

func int fact(int n) {
  if (n <= 1) { return 1; }
  return n * fact(n - 1);
}

func void main() {
  int x;
  input x;
  output fact(x);
  return;
}
