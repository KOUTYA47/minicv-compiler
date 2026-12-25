// ポインタ引数による値の交換
void swap(int *, int *);

func void swap(int *p, int *q) {
  int t;
  t = *p;
  *p = *q;
  *q = t;
  return;
}

func void main() {
  int a, b;
  input a;
  input b;
  call swap(&a, &b);
  output a;
  output b;
  return;
}
