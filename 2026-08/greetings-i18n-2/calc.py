from pwn import *

FLAG = bytearray(b'?' * 50)
print(FLAG)

enc1 = b"Aa{5MgRJnYIHKk4GA"
enc2 = b'}Eq4CBLZgRlZqs7cl'[::-1]
enc3 = b'\xbcrQ5\xc1\xfc\x07#\xfa\xac\xfc\xcd\x98_>\x02'
print(len(enc1), len(enc2), len(enc3))

log.info("Alpaca{}")
ans = b"Alpaca{}"
for i in range(len(ans)):
    print(chr(ans[i]), ans[i])

log.info("enc1: Aa{5MgRJnYIHKk4GA")
for i in range(len(enc1)):
    print(chr(enc1[i]), enc1[i])
    FLAG[3 * i] = enc1[i]

log.info("enc2: }Eq4CBLZgRlZqs7cl[::-1]")
for i in range(len(enc2)):
    print(chr(enc2[i]), enc2[i])
    FLAG[3 * i + 1] = enc2[i]

print(FLAG)

log.info("enc3:")

for i in range(len(enc3)):
    print(i, enc3[i])


log.info("Solving enc3 for 3*i + 2 positions...")
for i in range(len(enc3)):
    idx0 = 3 * i
    idx1 = 3 * i + 1
    idx2 = 3 * i + 2

    c0 = FLAG[idx0]
    c1 = FLAG[idx1]

    # バイトコードから抽出した v0, v1
    v0 = (7 * c0) % 256
    v1 = (5 * c1) % 256

    # target (enc3[i]) から必要な v2 を計算
    target_v2 = v0 ^ v1 ^ enc3[i]

    # 3*i + 2 の文字 (c2) を全探索で決定
    found = False
    for c2_candidate in range(32, 127):
        if ((3 * c2_candidate + 23) % 256) == target_v2:
            FLAG[idx2] = c2_candidate
            found = True
            break

    if not found:
        log.warning(f"No valid character found for index {idx2}")

log.success("FLAG solved!")
print("FLAG:", FLAG.decode())

# bytearray(b'Al?ac?{7?5s?Mq?gZ?Rl?JR?ng?YZ?IL?HB?KC?k4?4q?GE?A}')
# [*] enc3:
# 0 188
# 1 114
# 2 81
# 3 53
# 4 193
# 5 252
# 6 7
# 7 35
# 8 250
# 9 172
# 10 252
# 11 205
# 12 152
# 13 95
# 14 62
# 15 2
