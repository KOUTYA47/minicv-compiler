; 掛け算のサブルーチン（SEP3 に乗算命令がないため）
; 呼び出し時のスタック: [SP-1]=戻り番地, [SP-2]=右, [SP-3]=左
; 右のビットが 1 なら左を足し，左とビットを 2 倍していく（シフト命令は使わない）
MUL:
	MOV R1, (SP)+	; MUL: R1～R4 を退避
	MOV R2, (SP)+
	MOV R3, (SP)+
	MOV R4, (SP)+
	MOV SP, R3	; MUL: 引数の位置を求める
	SUB #5, R3
	MOV -(R3), R2	; MUL: R2 = 右
	MOV -(R3), R1	; MUL: R1 = 左
	CLR R0	; MUL: R0 = 答え
	MOV #1, R3	; MUL: R3 = 調べるビット
RT_MUL_LOOP:
	MOV R2, R4
	AND R3, R4	; MUL: 右のこのビットは 1 か
	BRZ RT_MUL_SKIP
	ADD R1, R0	; MUL: 1 なら左を足す
RT_MUL_SKIP:
	ADD R1, R1	; MUL: 左を 2 倍
	ADD R3, R3	; MUL: 次のビットへ
	CMP #0, R3	; MUL: 16 ビット調べたら終わり
	BRZ RT_MUL_END
	JMP RT_MUL_LOOP
RT_MUL_END:
	MOV -(SP), R4	; MUL: R1～R4 を復帰
	MOV -(SP), R3
	MOV -(SP), R2
	MOV -(SP), R1
	RET
