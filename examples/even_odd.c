// プロトタイプ宣言による相互再帰
int isEven(int), isOdd(int);

func int isEven(int n) {
  if (n == 0) { return 1; }
  return isOdd(n - 1);
}

func int isOdd(int n) {
  if (n == 0) { return 0; }
  return isEven(n - 1);
}

func void main() {
  int n;
  input n;
  output isEven(n);
  output isOdd(n);
  return;
}
