// 1 から n までの和を求める（while 文）
func void main() {
  int n, s;
  input n;
  s = 0;
  while (n > 0) {
    s = s + n;
    n = n - 1;
  }
  output s;
  return;
}
