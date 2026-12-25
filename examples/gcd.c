// ユークリッドの互除法（剰余は a - (a / b) * b で計算）
int mod(int, int), gcd(int, int);

func int mod(int a, int b) {
  return a - (a / b) * b;
}

func int gcd(int a, int b) {
  int t;
  while (b != 0) {
    t = mod(a, b);
    a = b;
    b = t;
  }
  return a;
}

func void main() {
  int x, y;
  input x;
  input y;
  output gcd(x, y);
  return;
}
