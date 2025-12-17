# TodoApp2 MVP Plan

## 목표
- Windows 11 로컬 데스크톱 ToDo 앱
- 캘린더(월) 기반으로 날짜별 ToDo 조회/편집
- 로컬 파일 DB 영속 저장 + 업그레이드(덮어설치) 시 데이터 보존 우선

## 기술 스택
- Java 21
- Maven (+ Wrapper)
- Spring Boot (non-web)
- Spring Data JPA / Hibernate
- H2 (file DB)
- JavaFX (코드 기반 UI, FXML 미사용)
- 배포: jlink + jpackage (MSI/EXE는 WiX 필요)

## UX 요구사항(확정)
- 레이아웃: 좌(월 캘린더) / 우상(선택 날짜 ToDo 제목 리스트) / 우하(상세+Save)
- 캘린더 마커: ToDo 있으면 동그라미
  - 미완료 존재: 주황 / 전부 완료: 녹색
- 목록: 제목만 표시, 클릭 시 상세 표시/수정
- 완료 항목 표시: 취소선 X, 밝은 회색 텍스트
- 저장 정책: 편집은 Save 눌러야 저장, 삭제는 즉시 반영

## 데이터/경로 정책
- 개발 실행: ./data/
- 설치본 실행: %LOCALAPPDATA%\\TodoApp2\\data\\
- 언인스톨: 기본은 데이터 보존(완전 삭제는 사용자 수동)

## 개발 워크플로우
1) 스캐폴딩: Spring Boot+JPA+H2+JavaFX 골격
2) 최소 기능 E2E: 날짜선택→목록→상세→Save 저장/삭제 즉시 반영
3) 마커/표현 완성
4) 자동화: run.ps1, test.ps1
5) 패키징: package.ps1로 jlink/jpackage 자동화, --win-upgrade-uuid 고정

## DoD(완료 기준)
- 기능: 마커 규칙/날짜선택→목록/목록→상세/Save 저장/삭제 즉시 반영
- 테스트: 단위 테스트 통과
- 배포: MSI 생성 및 타 PC 설치/실행
- 업그레이드: 덮어설치 후 데이터 유지 확인
