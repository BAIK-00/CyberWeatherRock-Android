# Cyber Weather Rock Android

버전: 0.2.1

SHINee Cyber Weather Rock iOS 자동화 경험을 Android에서도 사용할 수 있도록 만든 팬메이드 MVP입니다.

## v0.2.0 변경 사항

- iOS Shortcuts 감성에 가까운 하단 탭 구조 추가
  - Library
  - Automation
  - SHINee
- 앱 아이콘 / 배너 / 탭용 이미지 에셋 반영
- Library 화면에 `Get Shortcut / Enable Automation` 버튼 추가
- Automation 화면에 설정/권한/테스트 기능 정리
- SHINee/About 화면 추가
- 조건명 노출 없이 문구만 표시 유지
- 자동화 끄기 기능 유지

## 이미지 교체 위치

아래 파일명을 그대로 유지해서 교체하면 됩니다.

```text
app/src/main/res/drawable-nodpi/app_icon_launcher.png
app/src/main/res/drawable-nodpi/banner_header_16x9.png
app/src/main/res/drawable-nodpi/tab_automation_icon.png
app/src/main/res/drawable-nodpi/tab_library_icon.png
app/src/main/res/drawable-nodpi/tab_shinee_about_icon.png
```

## APK 빌드 방법

1. Android Studio에서 이 폴더를 엽니다.
2. Gradle Sync가 끝날 때까지 기다립니다.
3. 상단 메뉴에서 `Build > Generate App Bundles or APKs > Generate APKs`를 누릅니다.
4. 생성 위치:

```text
app/build/outputs/apk/debug/app-debug.apk
```

## 사용 방법

1. APK를 휴대폰에 설치합니다.
2. 앱을 실행하고 알림 권한을 허용합니다.
3. 필요하면 정확한 알람 권한을 허용합니다.
4. Library 탭에서 `Get Shortcut / Enable Automation`을 누르거나, Automation 탭에서 시간을 설정하고 저장합니다.

## 기본 설정

- 기본 위치: 서울
- 기본 실행 시각: 오전 8:00
- 기본 시간대: Asia/Seoul

## 참고

- 이 앱은 공식 앱이나 공식 아트가 아닌 팬메이드 Android 자동화 도우미입니다.
- iOS Shortcuts 기능을 Android에서 비슷한 경험으로 사용할 수 있게 포팅하는 목적입니다.


## v0.2.1 변경사항

- 하단 탭 `Library`를 `Home`으로 변경했습니다.
- Android 하단 시스템 네비게이션 바에 탭이 가려지지 않도록 안전 영역 padding을 추가했습니다.
- 작은 화면/제스처 네비게이션 환경에서도 하단 탭을 더 안정적으로 누를 수 있도록 최소 높이를 조정했습니다.
