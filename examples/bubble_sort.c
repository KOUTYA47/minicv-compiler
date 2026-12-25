// 大域配列のバブルソート（配列・二重ループ・論理演算）
const int N = 5;
int data[5];

void sort();

func void sort() {
  int i, j, t;
  i = 0;
  while (i < N - 1) {
    j = 0;
    while (j < N - 1 - i) {
      if (data[j] > data[j + 1]) {
        t = data[j];
        data[j] = data[j + 1];
        data[j + 1] = t;
      }
      j = j + 1;
    }
    i = i + 1;
  }
  return;
}

func void main() {
  int i;
  i = 0;
  while (i < N) { input data[i]; i = i + 1; }
  call sort();
  i = 0;
  while (i < N) { output data[i]; i = i + 1; }
  return;
}
