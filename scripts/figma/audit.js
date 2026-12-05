// Figma "화면" 페이지 규격 검사.
// figma_execute에 그대로 넣어 실행(읽기 전용)
// 화면을 고친 뒤 실행해 나온 곳 수정
// 눈으로 하는 점검을 대신하지 않음
// 잡는 것: 칩 좌우 안쪽, 손으로 찍은 부품, 규격에 없는 글자·모서리·안쪽 여백, 변수를 안 쓴 색, 라이트·다크가 뒤바뀐 부품.
if (figma.root.name !== '1일 1일기') throw new Error('wrong file');
await figma.loadAllPagesAsync();
figma.skipInvisibleInstanceChildren = true;
const page = figma.root.children.find((p) => p.name === '화면');
const spacing = new Set([0, 1, 2, 3, 4, 6, 8, 10, 12, 14, 16, 20, 24, 28, 32, 34, 36, 40, 56, 70]);
const radii = new Set([0, 8, 10, 12, 14, 16, 20, 28, 999]);
const types = new Set(['28/38/Bold', '22/30/Bold', '20/28/Bold', '22/28/Medium', '28/34/Regular', '17/24/SemiBold', '17/28/Regular',
  '15/22/Regular', '15/22/SemiBold', '14/20/Medium', '13/18/Regular', '13/18/Medium', '12/16/Medium',
  // 합계 칸 숫자(`docs/design.md` 합계 칸)
  '22/28/SemiBold']);
// 값을 일부러 다르게 둔 자리: 기분 묶음 이름은 첫 얼굴 선에 맞춘 계산값, 글꼴·글자 크기 견본은 그 크기를 그대로 보임,
// 체크 상자 모서리는 변의 25%(ChecklistMarks), 알림 그림의 앱 아이콘은 시스템 모양
// 연속 기록 불 이모지는 글자가 아닌 그림 글자라 글자 스타일·색 변수 없음
const intended = /^(묶음 이름|font-preview|reading|check-box|app-icon|불 이모지)$/;
const skip = (n) => {
  for (let p = n; p && p.type !== 'PAGE'; p = p.parent) {
    if (/설명|로띠|보관|진행 현황|화면 흐름 지도|^mark\/|^status|^시스템/.test(p.name)) return true;
  }
  return false;
};
const path = (n) => {
  const names = [];
  for (let p = n; p && p.type !== 'PAGE' && names.length < 3; p = p.parent) names.push(p.name.replace(/⁠/g, '').slice(0, 14));
  return names.join(' < ');
};
const dark = (n) => {
  for (let p = n; p && p.type !== 'PAGE'; p = p.parent) if (p.name.includes('다크')) return true;
  return false;
};
const found = {};
const report = (kind, n, value) => {
  found[kind] = found[kind] || { count: 0, examples: [] };
  found[kind].count += 1;
  if (found[kind].examples.length < 5) found[kind].examples.push(`${n.id} ${path(n)} ${value}`);
};
// 그림(SVG를 들여온 그룹 안 벡터, 기분 얼굴, 테마 화면의 작은 홈 그림)과 사진 견본 안은 색 변수를 쓰지 않음
// 기념일 카드 그림은 자료 그림이라 칸 모서리 4(데이터 표시 규격)
const art = (n) => {
  if ((n.type === 'VECTOR' || n.type === 'BOOLEAN_OPERATION') && n.parent && n.parent.type === 'GROUP') return true;
  for (let p = n.parent; p && p.type !== 'PAGE'; p = p.parent) if (/^(photo|photo-grid|gallery|얼굴|모드 그림)$/.test(p.name) || (p.name === '그림' && p.parent?.name === '기념일 카드')) return true;
  return false;
};
for (const n of page.findAll((x) => x.visible !== false && !skip(x) && !intended.test(x.name) && !art(x))) {
  if (n.type === 'INSTANCE') {
    const main = await n.getMainComponentAsync();
    const set = main && main.parent && main.parent.type === 'COMPONENT_SET' ? main.parent.name : '';
    if (set === '칩') {
      const shown = n.children.filter((c) => c.visible);
      const left = shown[0] && shown[0].type === 'TEXT' ? 12 : 10;
      // 아이콘만 있는 칩(초기화)은 양옆 10
      const right = shown.some((c) => c.type === 'TEXT') ? 12 : 10;
      if (n.paddingLeft !== left || n.paddingRight !== right || Math.round(n.height) !== 32) report('칩 규격', n, `${n.paddingLeft}/${n.paddingRight}`);
    }
    // 뒤로·닫기·아이콘 버튼·상자는 라이트 변형뿐이라 다크 화면에서는 색 변수를 덮어씀
    const oneTheme = /종류=(nav·back|icon-button|닫기|상자)/.test(main ? main.name : '');
    if (main && !oneTheme && main.name.includes('테마=') && main.name.includes('다크') !== dark(n)) report('테마가 다른 부품', n, main.name);
  }
  if (n.type === 'FRAME' && !n.id.startsWith('I') && /^(chip|button\/|btn|toggle|toast)/i.test(n.name)) report('손으로 찍은 부품', n, n.name);
  if (n.type === 'TEXT' && n.fontName !== figma.mixed && n.fontSize !== figma.mixed) {
    const key = `${n.fontSize}/${n.lineHeight.value || 'auto'}/${n.fontName.style}`;
    if (!types.has(key)) report('글자 규격', n, key);
    if (!n.textStyleId) report('글자 스타일 없음', n, key);
  }
  if ('layoutMode' in n && n.layoutMode !== 'NONE') {
    for (const v of [n.paddingLeft, n.paddingRight, n.paddingTop, n.paddingBottom]) if (!spacing.has(v)) report('안쪽 여백', n, v);
  }
  if (n.type === 'FRAME' && n.cornerRadius !== figma.mixed && !radii.has(n.cornerRadius) && n.cornerRadius < Math.min(n.width, n.height) / 2) {
    report('모서리', n, n.cornerRadius);
  }
  if ('fills' in n && Array.isArray(n.fills) && !n.id.startsWith('I')) {
    for (const f of n.fills) if (f.type === 'SOLID' && f.visible !== false && !f.boundVariables?.color) report('변수 없는 색', n, n.type);
  }
}
return found;
