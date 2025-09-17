## 개발 여건
  - Android Studio Meerkat Feature Drop | 2024.3.2 Patch 1
  - gradle-8.9
  - PDFViewer 구성에 있어 필요한 라이브러리 설정 소스레벨로 탑재 설치 테스트 까지 완료
  - AndroidPDFViewer , AndroidPDFBox 
  - 기존 구성 AndroidPDFViewer 가 모듈로 배치 되어 소스레벨로 배치되어져 있던 사항
    실제 본 상위 프로젝트 내부로 직접 추가 모듈로 배치시에는 상위 프로젝트 위에서 
    레퍼런스 지향하는 부분이나 직접성이 떨어질수 있어서 직접 소스내부의 요소로 배치시킴.   
  - PDFBox 로 현재까지 파악된 실제적으로 가능한 기능
    

## 업무 여건 확보
  - 태블릿 단말 , 스마트 폰 S23 (각단말 한수원에서 제공하는 USIM 발급받아 장착 예정) 
## 웹 PDFViewer 기반과 안드로이드 PDFViewer 스펙 매핑 정리
```
  dependencies {
  // PDF 뷰어 (웹의 PDF.js 대체)
  implementation 'com.rajat.pdfviewer:pdfviewer:1.0.0'
  
      // PDF 편집 (웹의 PDF-lib 대체)  
      implementation 'com.tom_roush.pdfbox:pdfbox-android:2.0.27.0'
      
      // JSON 처리
      implementation 'com.google.code.gson:gson:2.10.1'
      
      // UI 컴포넌트
      implementation 'androidx.recyclerview:recyclerview:1.3.2'
      implementation 'androidx.viewpager2:viewpager2:1.0.0'
  }

```

## 구현 우선 순위
   
  - 1단계: PDF 뷰어 기본 기능 (com.rajat.pdfviewer)
  - 2단계: 오버레이 시스템 구현 (Custom Views)
  - 3단계: PDF 편집 기능 (com.tom_roush.pdfbox)
  - 4단계: JSON 데이터 관리 및 파일 I/O
  - 5단계: UI/UX 개선 및 최적화

## 추가 고려 사항
  - 성능: 대용량 PDF 처리 시 메모리 관리 중요
  - 호환성 (대응 단말): Android 태블릿 S7 , S8 / Android 스마트폰 S23 S24 (S24 가 더 많은 것으로 알려짐) 
  - 사용자 경험: 터치 인터페이스 최적화
  - 데이터 동기화: 웹 버전과의 JSON 형식 호환성 유지

## 자체 구현 으로 커버 가능한 편집 기능
   - 현재의 부분은 상황에 따라 유동적 변경 발생 가능성 있음
   - 완전히 자체 구현 가능 부분
     1. 오버레이 시스템
     2. 드래그 앤 드롭
     3. 위치 조정
     4. 시각적 피드백
     5. UI 편집 도구
     6. 텍스트박스 편집
     7. 체크박스/라디오 버튼
     8. 버튼 추가
     9. 색상/폰트 변경
     10. 데이터 관리
     11. JSON 직렬화/역직렬화
     12. 오버레이 상태 관리
     13. 메타데이터 관리

## 필수적 공통 기능 구성 요구 사항
   - 작성 예정 

## 유의 사항
   - 작성 예정

## PDF Analyzer 생성된 파일 adb 명령어 이용 하여 바로 빼도 된다.    
```
# 앱 내부 -> 외부(Downloads)로 복사
adb shell run-as your.package.name cp files/pdf-scan/scan_sample.json /sdcard/Download/scan_sample.json

# PC로 끌어오기
adb pull /sdcard/Download/scan_sample.json .

```

## PDF Form 관련 형태

```
basic

author/creator/producer/title: 문서 메타데이터. 뷰어나 OS 렌더러 이름으로 보임.

pdfVersion: PDF 스펙 버전(1.3).

pageCount: 총 페이지 수(37).

security

isEncrypted: 암호화 여부. false → 비암호화.

can*: 각 권한 허용 여부(인쇄/콘텐츠 추출/양식기입/주석수정 등). 전부 true.

hasStructureTree: 태그 구조 존재 여부(false). 스크린 리더/재흔합에 불리.

outline: 북마크 배열. 빈 배열이면 없음.

attachments: 파일 첨부 배열. 빈 배열이면 없음.

signatures: 서명 배열. 빈 배열이면 없음.

annotations (top-level): 페이지별 주석 요약. 각 원소 { pageIndex, annotations: [] }. 모두 빈 배열 → 주석/위젯 없음.

pages[n]

index: 0기준 페이지 인덱스.

mediaBox/trimBox/cropBox/bleedBox/artBox: 페이지 영역 박스들(단위 pt). 전부 동일 → 별도 자르기/재단 없음.

rotation: 회전(0).

resourceFonts: 페이지에서 사용된 폰트 목록(서브셋 TrueType).

resourceXObjects: 이미지·폼XObject 등 외부 객체(여기서는 전부 이미지). name은 페이지 내 리소스 키, width/height는 픽셀급, bitsPerComponent는 컬러 뎁스.


유의사항 : 필드/위젯이 실제로 들어있는 PDF 를 생성하려면 

도구로 제작 (비개발)

Acrobat / LibreOffice / 한글 등에서 AcroForm(인터랙티브 양식) 기능으로 체크박스·텍스트필드·라디오버튼 삽입 → “AcroForm 기반”으로 내보내기.

주의: 일부 툴은 XFA 폼으로 만들기도 하는데, 이건 PDFBox가 제대로 못 다룸. 반드시 AcroForm을 택해야 함.

즉 이미지로 뜬것은 의미가 없음  

```
