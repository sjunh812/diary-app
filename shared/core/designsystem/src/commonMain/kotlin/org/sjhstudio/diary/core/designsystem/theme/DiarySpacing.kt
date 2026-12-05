package org.sjhstudio.diary.core.designsystem.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 간격 단계(`docs/design.md` 간격, SEED dimension 이름)
 * 화면 배치에는 이 단계만 씀
 * 10·14·28 같은 컴포넌트 안 값은 그 컴포넌트 코드 안에만 둠
 */
object DiarySpacing {
    /** 2. 아이콘과 글자 사이 같은 좁은 틈에만 */
    val x0_5: Dp = 2.dp
    val x1: Dp = 4.dp

    /** 6. 아이콘과 글자 사이 같은 좁은 틈에만 */
    val x1_5: Dp = 6.dp
    val x2: Dp = 8.dp

    /** 10. 고름 표시·체크 원과 글자 사이 */
    val x2_5: Dp = 10.dp
    val x3: Dp = 12.dp

    /** 14. 카드 안 한 줄 목록의 위아래(설정 줄과 같은 높이) */
    val x3_5: Dp = 14.dp
    val x4: Dp = 16.dp
    val x5: Dp = 20.dp
    val x6: Dp = 24.dp
    val x8: Dp = 32.dp
    val x10: Dp = 40.dp
    val x14: Dp = 56.dp

    /**
     * 폰의 화면 좌우(TDS ListRow 20, HIG 예시 20)
     * 화면 코드는 이 값 대신 [LocalScreenGutter]를 씀
     */
    val screenCompact: Dp = x5

    /** 600dp부터의 화면 좌우(M3 medium·expanded 24) */
    val screenWide: Dp = x6

    /**
     * 터치 영역 최소 크기(M3 48, HIG 44)
     * 보이는 크기가 작으면 누르는 영역을 이만큼 넓힘
     */
    val minTouchTarget: Dp = 48.dp

    /**
     * 탭 화면 큰 제목 위 여백
     * 홈의 위 줄 높이와 같아 탭을 바꿔도 제목이 뛰지 않음
     */
    val tabTitleTop: Dp = 52.dp

    /** 구분선 두께 */
    val hairline: Dp = 1.dp
}

/**
 * 공통 부품이 쓰는 화면 좌우 여백(`docs/design.md` 간격, 폰 20, 600dp부터 24)
 * 앱 틀이 창 크기에 맞춰 값을 주고, 주지 않으면 폰 여백
 */
val LocalScreenGutter = staticCompositionLocalOf { DiarySpacing.screenCompact }

/**
 * 그림자(`docs/design.md` 간격, 모서리)
 * 앱에서 쓰기 버튼에만 씀. 색은 `DiaryColors.shadow`
 */
object DiaryShadow {
    val y: Dp = 4.dp
    val blur: Dp = 12.dp
}

/** 아이콘 크기 네 단계(`docs/design.md` 아이콘과 그림) */
object DiaryIconSize {
    /** 원 안의 작은 X 전용(사진 지우기 표시, 검색칸 지우기) */
    val i12: Dp = 12.dp

    /** 칩, 메타 덧붙임, 안내 상자, 상태 상자 머리, 한 줄 안내, 검색 지우기, 작은 버튼 */
    val i16: Dp = 16.dp

    /** 줄 끝 화살표, 돋보기, 큰 제목 옆 펼침, 중간 이상 버튼 */
    val i20: Dp = 20.dp

    /** 상단 바, 탭, 줄 앞, 체크, 숫자판 지우기, 날씨 칸 */
    val i24: Dp = 24.dp

    /** 결과 배지, 빈 상태, 생체 인증 */
    val i32: Dp = 32.dp
}

/** 홈 목록 보기 크기 */
object DiaryHomeSize {
    /** 카드의 기분 얼굴과 날씨 아이콘 */
    val cardFace: Dp = 28.dp
    val cardIcon: Dp = 16.dp

    /** 사진 격자 칸의 최소 폭. 폰에서 세 칸이 됨 */
    val gridCell: Dp = 112.dp
}

/** 돌아보기 크기(Figma "돌아보기 (S5)") */
object DiaryInsightSize {
    /** 기분 막대 줄. 여러 줄이 이어져 화면이 길어지지 않게 HIG 최소 터치 높이 44에 맞춤 */
    val barRow: Dp = 48.dp
    val barHeight: Dp = 8.dp
    val barFace: Dp = 24.dp

    /** 기분 흐름 얼굴 */
    val flowFace: Dp = 32.dp

    /** 연간 지도 */
    val mapGap: Dp = 2.dp
    val mapRadius: Dp = 2.dp
    val mapLabel: Dp = 20.dp
}

/** 달력 크기(Figma "달력 (S4)") */
object DiaryCalendarSize {
    /** 날짜 칸 높이 */
    val cell: Dp = 58.dp
    val cellWide: Dp = 74.dp

    /** 기분 얼굴. 칸 안 위아래 여백이 4로 같아지는 크기 */
    val face: Dp = 26.dp
    val faceWide: Dp = 34.dp

    /** 오늘 표시 */
    val todayWidth: Dp = 24.dp
    val todayHeight: Dp = 20.dp

    /** 하루 여러 편일 때 뒤 얼굴이 옆으로 나오는 만큼과 앞 얼굴 둘레 */
    val stackOffset: Dp = 5.dp
    val stackOffsetWide: Dp = 6.dp
    val stackRing: Dp = 2.dp

    /** 넓은 화면의 달력 칸 폭 */
    val pane: Dp = 560.dp
}

/** 온보딩 그림 크기(Figma "시작 (W1~W5)") */
object DiaryArtSize {
    /** 그림 칸. 그림 파일과 비율이 같고, 장을 넘겨도 제목이 움직이지 않게 고정 */
    val width: Dp = 288.dp
    val height: Dp = 208.dp

    /** 편지 봉투의 가장 큰 폭 */
    val envelope: Dp = 320.dp

    /** 넓은 화면 결제 칸 폭. 글이 길게 늘어나지 않게 폰보다 조금만 넓음 */
    val paywallMax: Dp = 600.dp

    /** 결제 화면에서 결제 칸을 아래에 고정할 최소 높이(기본 글자 크기). 글자 배율만큼 늘려 쓰고, 더 짧으면 결제 칸까지 함께 스크롤 */
    val paywallFixedMin: Dp = 560.dp

    /** 결제·관리 화면 Plus 배지와 뒤 파동 두 겹(Figma "Plus 배지 묶음") */
    val plusBadge: Dp = 72.dp
    val plusBadgeIcon: Dp = 36.dp
    val plusHalo: Dp = 140.dp
    val plusHaloInner: Dp = 104.dp

    /** 배지 중심에서 떠 있는 기능 아이콘 중심까지. 아이콘마다 0.96~1.04배로 엇갈림 */
    val plusOrbit: Dp = 100.dp

    /** 떠 있는 기능 아이콘 흰 원(대각선끼리 같은 크기)과 작은 원의 아이콘 */
    val plusOrbitLarge: Dp = 44.dp
    val plusOrbitSmall: Dp = 40.dp
    val plusOrbitIconSmall: Dp = 18.dp

    /** 떠 있는 아이콘이 위아래로 오가는 폭 */
    val plusFloat: Dp = 6.dp

    /** 요금제 칸의 고름 표시와 혜택 체크 원, 그 안 체크 */
    val planMark: Dp = 22.dp
    val planCheck: Dp = 14.dp

    /** 절약 꼬리표가 요금제 칸 위 가장자리에 걸치는 높이 */
    val planTagLift: Dp = 10.dp

    /** 요금제 칸·관리 카드 테두리. 고른 칸과 고르지 않은 고름 표시는 굵게 */
    val planBorder: Dp = 1.dp
    val planBorderSelected: Dp = 2.dp

    /** 새 기능 안내 시트 그림 칸 높이(Figma "새 기능 안내 (W6)"). 얼굴 52 위아래 32 */
    val introHeight: Dp = 116.dp

    /** 새 기능 안내 그림의 얼굴 크기. 얼굴 그림이 칸보다 크게 그려져 Figma 얼굴 52와 같아 보이는 값 */
    val introFace: Dp = 46.dp

    /** 새 기능 안내 점 줄의 점 */
    val introDot: Dp = 6.dp
}

/** 네이티브 광고 크기(Figma "네이티브 광고") */
object DiaryAdSize {
    /** 카드의 그림 자리. 가로세로 120 이상이어야 영상 광고가 들어옴(AdMob 네이티브 정책) */
    val media: Dp = 120.dp

    /** 얇은 줄의 광고 아이콘 */
    val icon: Dp = 40.dp

    /** 얇은 줄 오른쪽 끝의 AdChoices 자리(아이콘 15 + 여백). 행동 버튼이 그 밑에 깔리지 않음 */
    val adChoices: Dp = 20.dp
}

/** 쓰기 화면 크기(Figma "쓰기 (S2)") */
object DiaryWriteSize {
    /** 위 줄 사진 칸과 더하기 칸 */
    val photo: Dp = 72.dp

    val moodCellHeight: Dp = 84.dp

    /**
     * 기분 테마 줄의 대표 얼굴 원(Figma "기분 테마 (G5)" 그림 칸 28)
     * 테마 그림은 얼굴 원의 28/23로 그려져 칸 28을 채움
     */
    val moodThemeFace: Dp = 23.dp

    /** Plus 미리보기 시트 얼굴 원(Figma 그림 칸 44) */
    val moodPreviewFace: Dp = 36.dp

    /** 클레이 꾸미기: 위 미리보기 얼굴 원(그림 칸 56), 머리 스타일 칸 얼굴 원(그림 칸 48), 피부톤 원과 누르는 칸 */
    val clayPreviewFace: Dp = 46.dp
    val clayHairFace: Dp = 40.dp
    val claySkinDot: Dp = 36.dp
    val claySkinTouch: Dp = 48.dp
    val moodFace: Dp = 44.dp

    /** 서식 도구 줄 */
    val toolbar: Dp = 52.dp

    /** 글자색 점과 형광펜 칸 */
    val swatch: Dp = 28.dp

    /** 사진 지우기 표시 */
    val removeBadge: Dp = 20.dp

    /** 넓은 화면 옆 칸 */
    val sidePanel: Dp = 360.dp

    /** 넓은 화면 본문 폭 */
    val bodyMax: Dp = 680.dp

    /** 설정 화면 폭(SEED 시트 최대 폭 480과 같음) */
    val settingsMax: Dp = 480.dp

    /** 달력 고르기 칸 */
    val dayCell: Dp = 40.dp

    /**
     * 본문 스크롤이 커서·선택 끝을 보일 때 위아래 가장자리에서 띄우는 거리
     * 한 줄 높이(28)와 선택 핸들(약 22)이 도구 줄에 걸리지 않는 값
     */
    val editorScrollMargin: Dp = 56.dp

    /** 두 칸의 왼쪽 목록 폭(M3 고정 판) */
    val listPane: Dp = 360.dp

    /** 두 칸으로 나누는 폭 */
    val twoPaneMin: Dp = 840.dp
}

/** 연속 기록 크기(Figma "연속 기록 · 칩과 기록 시트 (S1-d)") */
object DiaryStreakSize {
    /** 기록 시트 최근 7일 얼굴 */
    val face: Dp = 28.dp

    /** 오늘 아직 안 쓴 칸의 빈 원 테두리 */
    val todayRing: Dp = 1.5.dp

    /** 머리 숫자와 뒤 문구 사이 */
    val headGap: Dp = DiarySpacing.x1_5

    /** 기념일 카드 폭(Figma "연속 기록 · 기념일 카드 (S1-e)") */
    val card: Dp = 342.dp

    /** 그림 칸 안쪽. 얼굴 칸·점 그림 */
    val artPadding: Dp = 28.dp

    /** 7일까지 큰 얼굴 */
    val artFace: Dp = 32.dp
    val artFaceGap: Dp = DiarySpacing.x1

    /** 100일 전까지 작은 얼굴 7칸씩 */
    val artSmallFace: Dp = 24.dp

    /** 200일 전까지 얼굴 10칸씩 */
    val artGridFace: Dp = 18.dp
    val artSmallGap: Dp = DiarySpacing.x1_5

    /** 1년까지 기분 색 점 */
    val artDot: Dp = 8.dp
    val artDotGap: Dp = DiarySpacing.x1

    /** 1년 넘은 연속의 달 칸. 연도 이름 칸은 칸 앞 12까지 */
    val artMonth: Dp = 14.dp
    val artMonthGap: Dp = 5.dp
    val artYearRowGap: Dp = DiarySpacing.x1_5
    val artYearLabel: Dp = 40.dp

    /** 쓴 날 막대 */
    val artBar: Dp = 16.dp
    val artBarRowGap: Dp = DiarySpacing.x2_5

    /** 막대 옆 일수 칸. "1,000일"이 한 줄에 들어감 */
    val artCount: Dp = 48.dp

    /** 막대 안 기분 사이 */
    val artBarSegmentGap: Dp = DiarySpacing.hairline

    /** 달 칸·막대 모서리(자료 그림 막대 끝 4) */
    val artCellRadius: Dp = DiarySpacing.x1

    /** 공유 이미지를 그리는 기준 폭. 미리보기와 저장 그림이 같은 배치를 이만큼 줄이거나 늘림 */
    val shareFrame: Dp = 216.dp

    /** 공유 이미지 저장 폭(px). 인스타그램 스토리 1080×1920 */
    const val SHARE_PIXELS: Int = 1080

    /** 공유 이미지 앱 아이콘과 모서리 */
    val shareIcon: Dp = 18.dp
    val shareIconRadius: Dp = 4.5.dp

    /** 공유 이미지 그림 배율. 카드 그림보다 작게(얼굴 32 → 24) */
    const val SHARE_ART_SCALE: Float = 0.75f

    /** 공유 화면 배경 견본 */
    val shareSwatch: Dp = 32.dp

    /** 공유 화면 고른 견본 테두리 */
    val shareSwatchRing: Dp = 2.dp
}
