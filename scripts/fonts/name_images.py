# 받기 전 글꼴 이름 그림을 에뮬레이터 화면에서 오려 만든다.
# 실제 글꼴을 받은 뒤 설정 > 글꼴을 xxhdpi(3배) 라이트로 찍은 화면에서, 줄 가운데 28dp(84px)를 오려 글자색을 알파로 바꾼다.
# 기기가 그린 글자 그대로라 받은 뒤와 두께·자리가 같다.
# 사용: python3 -I name_images.py <화면.png> <출력 폴더> <접미사 ko|latin> <id:줄위:줄아래> ...
import sys
from PIL import Image

LINE = 84  # 본문 기본 줄 높이 28dp × 3
LEFT = 60  # 화면 여백 20dp × 3
GAP = 30   # 이름과 꼬리표 사이로 보는 빈 칸(px)
INK = 28   # 라이트 textPrimary #1A1C20의 회색값

shot = Image.open(sys.argv[1]).convert('L')
out_dir, suffix = sys.argv[2], sys.argv[3]
for spec in sys.argv[4:]:
    font_id, y0, y1 = spec.split(':')
    top = (int(y0) + int(y1)) // 2 - LINE // 2
    band = shot.crop((LEFT, top, shot.width - LEFT, top + LINE))
    px = band.load()
    column = lambda x, limit: any(px[x, y] < limit for y in range(LINE))
    inked = [x for x in range(band.width) if column(x, 200)]
    # 이름 끝: 처음 나온 큰 빈 칸 앞(새 글꼴 꼬리표·받기 글자 빼기)
    right = inked[0]
    for x in inked[1:]:
        if x - right > GAP:
            break
        right = x
    # 옅은 가장자리 픽셀까지
    while right + 1 < band.width and column(right + 1, 250):
        right += 1
    band = band.crop((0, 0, right + 1, LINE))
    alpha = band.point(lambda v: max(0, min(255, round((255 - v) * 255 / (255 - INK)))))
    image = Image.new('RGBA', band.size, (0, 0, 0, 0))
    image.putalpha(alpha)
    image.save(f'{out_dir}/font_name_{font_id}_{suffix}.png', optimize=True)
    print(font_id, image.size)
