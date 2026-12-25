; 割り算のサブルーチン（SEP3 に除算命令がないため）
; 呼び出し時のスタック: [SP-1]=戻り番地, [SP-2]=右, [SP-3]=左
; 符号を外してから，右を 2 倍していって引ける一番大きい倍数を引く，を繰り返す
; C と同じく 0 の方向に切り捨てる．0 で割ったときは 0 を返す
DIV:
	MOV R1, (SP)+	; DIV: R1～R4 を退避
	MOV R2, (SP)+
	MOV R3, (SP)+
	MOV R4, (SP)+
	MOV SP, R3	; DIV: 引数の位置を求める
	SUB #5, R3
	MOV -(R3), R2	; DIV: R2 = 右
	MOV -(R3), R1	; DIV: R1 = 左
	CLR R4	; DIV: R4 = 負の数の個数
	CMP #0, R1
	BRN RT_DIV_NEGL
	JMP RT_DIV_CHKR
RT_DIV_NEGL:
	CLR R0	; DIV: 左が負なら符号を反転
	SUB R1, R0
	MOV R0, R1
	ADD #1, R4
RT_DIV_CHKR:
	CMP #0, R2
	BRZ RT_DIV_ZERO	; DIV: 0 で割るときは 0 を返す
	BRN RT_DIV_NEGR
	JMP RT_DIV_START
RT_DIV_NEGR:
	CLR R0	; DIV: 右が負なら符号を反転
	SUB R2, R0
	MOV R0, R2
	ADD #1, R4
RT_DIV_START:
	MOV R4, (SP)+	; DIV: 負の数の個数をスタックに置く
	CLR R0
	MOV R0, (SP)+	; DIV: 商をスタックに置く
RT_DIV_OUTER:
	CMP R2, R1	; DIV: 左 < 右 なら終わり
	BRN RT_DIV_DONE
	MOV R2, R3	; DIV: R3 = 引く数
	MOV #1, R4	; DIV: R4 = 引く数が右の何倍か
RT_DIV_INNER:
	MOV R1, R0
	SUB R3, R0
	CMP R3, R0	; DIV: 左 - R3 < R3 なら 2 倍できない
	BRN RT_DIV_SUB
	ADD R3, R3	; DIV: 引く数を 2 倍
	ADD R4, R4
	JMP RT_DIV_INNER
RT_DIV_SUB:
	SUB R3, R1	; DIV: 左から引く
	MOV -(SP), R0	; DIV: 商に足す
	ADD R4, R0
	MOV R0, (SP)+
	JMP RT_DIV_OUTER
RT_DIV_DONE:
	MOV -(SP), R0	; DIV: R0 = 商
	MOV -(SP), R4
	CMP #1, R4	; DIV: 負の数が 1 個なら商を負にする
	BRZ RT_DIV_NEGQ
	JMP RT_DIV_RET
RT_DIV_NEGQ:
	MOV R0, R1
	CLR R0
	SUB R1, R0
	JMP RT_DIV_RET
RT_DIV_ZERO:
	CLR R0
RT_DIV_RET:
	MOV -(SP), R4	; DIV: R1～R4 を復帰
	MOV -(SP), R3
	MOV -(SP), R2
	MOV -(SP), R1
	RET
