# 캡스톤 매니저 데모 배포 안내

이 폴더는 팀 원본 저장소 `mk8048/Sanhak_CapstoneDesign` (`dev` 브랜치)의 사본에 **외부 PaaS에 바로 띄울 수 있는 데모 배포 설정**만 얹은 것입니다. 원본 저장소는 수정하지 않았습니다.

- DB: **H2 인메모리(MySQL 호환 모드)** → 외부 MySQL 없이 컨테이너 1개로 동작
- 실행: `Dockerfile` (Java 21 / Spring Boot 3.4.10 멀티스테이지 빌드, `PORT` 환경변수 바인딩)
- 데모 데이터: `@Profile("demo")` 시더(`DemoDataSeeder`)가 기동 시 자동 생성
- 기본 프로필: Docker 이미지에 `SPRING_PROFILES_ACTIVE=demo` 를 넣어 두어, 따로 설정하지 않아도 데모 모드로 뜹니다.

---

## 1. 데모 계정

| 아이디 | 비밀번호 | 이름 | 역할 |
|---|---|---|---|
| `demo` | `demo1234` | 김민준 | 팀 리더(프로젝트 소유자) — **면접관에게 안내할 계정** |
| `demo2` | `demo1234` | 이서연 | 팀원 |
| `demo3` | `demo1234` | 박지훈 | 팀원 |

로그인 화면: `/user/login` (첫 화면 `/`도 로그인 화면)

### 추천 시연 순서 (로그인 후)

1. `/projects` — 시드 프로젝트 2개("캡스톤 매니저 – 팀 프로젝트 관리 서비스", "AI 헬스케어 대시보드")
2. 프로젝트 클릭 → `/projects/1/main` — 프로젝트 메인(실시간 채팅 임베드)
3. 왼쪽 사이드바 →
   - `/tasks` 업무 목록·진행률(6건 중 3건 완료 → 50%)
   - `/memo` 메모 캔버스(드래그, 색상) + 리스트
   - `/deliverable/test` 산출물·간트·회의록·메모 통합 뷰(탭)
   - `/template/test` 문서 양식(README/ISSUE/TIL 3건, `data.sql`)
   - `/meeting/test` 회의록, `/gantt/test` 간트 차트
   - `/github/commits`, `/github/commits/chart`, `/github/commits/recommend` — GitHub API 연동(기본 대상 `mk8048/Sanhak_CapstoneDesign` `dev`)
   - `/chat/room` — STOMP WebSocket + SockJS 실시간 채팅
   - `/search` — 통합 검색, `/notifications` 알림
   - `/projects/1/members` 멤버 관리, `/projects/1/settings` 프로젝트 설정, `/user/mypage` 마이페이지

---

## 2. 원본(`dev`) 대비 변경·추가한 파일

| 파일 | 내용 |
|---|---|
| `build.gradle.kts` | `runtimeOnly("com.h2database:h2")` 1줄 추가. Render 빌드 서버에서 Maven Central 429가 나서 Google Maven Central 미러(`maven-central.storage-download.googleapis.com`)를 `mavenCentral()` 앞에 추가 |
| `settings.gradle.kts` | **신규 설정 블록**. 플러그인 저장소에도 같은 Google 미러를 먼저 두고 `gradlePluginPortal()`로 폴백 |
| `src/main/resources/application-demo.yml` | **신규**. 데모 프로필 전체 설정(H2 MySQL 모드, `ddl-auto: create`, `defer-datasource-initialization`, `server.port: ${PORT:8080}`, GitHub API 기본값) |
| `src/main/java/com/example/capstone25_2/demo/DemoDataSeeder.java` | **신규**. `@Profile("demo")` 시드 데이터(계정 3, 프로젝트 2, 업무 8, 간트 4, 메모 4, 산출물 3, 회의록 2, 채팅 4, 알림 4). 기존 서비스·리포지토리만 호출 |
| `Dockerfile`, `.dockerignore` | **신규**. 멀티스테이지 빌드 + 실행 이미지 |
| `src/main/java/com/example/capstone25_2/user/UserController.java` | 1줄 수정: `return "/user/find_credentials"` → `"user/find_credentials"` (아이디/비밀번호 찾기 화면이 500으로 깨지던 원본 버그) |
| `src/main/resources/templates/search/search.html` | 1줄 수정: fragment 이름 `sidebar` → `sidebarFragment` (통합 검색 화면이 500으로 깨지던 원본 버그) |
| `gradlew` | 실행 권한 비트(100644 → 100755) |

> 원본 저장소의 `application.yml`은 `.gitignore`에 들어 있어 저장소에 없습니다. 그래서 `application-demo.yml`이 DB·포트·GitHub 설정을 모두 담고 있습니다. 이 파일은 `.gitignore` 패턴(`application.yml`, `application.properties`)에 걸리지 않아 그대로 커밋됩니다.

---

## 3. 로컬 실행

Java 21이 필요합니다(프로젝트 toolchain 21).

```bash
# 방법 A: Gradle
SPRING_PROFILES_ACTIVE=demo ./gradlew bootRun

# 방법 B: jar
./gradlew bootJar -x test
SPRING_PROFILES_ACTIVE=demo PORT=8080 java -jar build/libs/capstone25-2-0.0.1-SNAPSHOT.jar

# 방법 C: Docker
docker build -t capstone-manager-demo .
docker run --rm -e PORT=8080 -p 8080:8080 capstone-manager-demo
```

접속: http://localhost:8080 → `demo` / `demo1234`

### 환경 변수

| 변수 | 기본값 | 설명 |
|---|---|---|
| `PORT` | `8080` | PaaS가 자동 주입. `server.port`에 바인딩됨 |
| `SPRING_PROFILES_ACTIVE` | `demo` (Dockerfile에 설정) | 로컬 jar/Gradle 실행 시 직접 지정 |
| `GITHUB_TOKEN` | 비어 있음 | 선택. GitHub 커밋 화면 레이트 리밋 완화(익명 60회/시간 → 토큰 시 5,000회/시간). 읽기 전용 공개 저장소 토큰이면 충분. 하드코딩된 시크릿은 원본 코드에 없음 |
| `GITHUB_DEFAULT_OWNER` / `GITHUB_DEFAULT_REPO` / `GITHUB_DEFAULT_BRANCH` | `mk8048` / `Sanhak_CapstoneDesign` / `dev` | 커밋·차트 화면의 기본 대상 저장소 |
| `GITHUB_API_BASE_URL` | `https://api.github.com` | 보통 변경 불필요 |

---

## 4. 외부 호스팅 비교 (2026-12 기준 공개 요금·문서)

| 항목 | **Render Free (웹 서비스/Docker)** | Railway Free | Koyeb Free |
|---|---|---|---|
| 비용 | $0 (신용카드 불필요) | $0 — 매월 $5 사용 크레딧(신용카드 불필요, 신규 계정은 30일 트라이얼 $5 별도) | $0 — 무료 인스턴스 1개 |
| 사양 | 512MB RAM / 0.1 CPU | 최대 0.5GB RAM / 1 vCPU, 프로젝트 1개·서비스 3개 | 512MB RAM / 0.1 vCPU / 2GB SSD |
| 슬립 | **15분 유휴 후 슬립**, 다음 요청 시 기동(문서상 약 1분) | **5~10분 유휴 후 슬립**, 다음 요청 시 기동 | **1시간 유휴 후 0으로 축소**, 다음 요청 시 기동 |
| 월 한도 | 750 인스턴스 시간(1개 서비스면 한 달 내내 가능) | 매월 $5 크레딧 소진 시 다음 주기까지 중지 | — |
| 리전 | Singapore 등 선택 | 자동 선택(Free는 리전·커스텀 도메인 제한) | Frankfurt / Washington D.C. **2곳만** |
| Dockerfile | 그대로 지원, `PORT` 자동 주입 | 그대로 지원 | 그대로 지원 |
| WebSocket | 지원 | 지원 | 지원 |
| 데이터 | **임시 파일시스템** — 슬립/재배포 시 초기화 | 볼륨 0.5GB (Free는 슬립 시에도 데이터 유지)지만 H2 인메모리 사용 시 초기화 | 0으로 축소 시 초기화 |

### 권장: **Render Free Docker Web Service**

- 신용카드 없이, 이 폴더의 `Dockerfile`만으로 바로 배포 가능하고, 한국에서 가장 가까운 **Singapore** 리전을 고를 수 있습니다.
- 무료 티어 한도(512MB) 안에서 이 앱은 정상 기동(기동 약 4초, 힙 상한 `MaxRAMPercentage=75`)합니다.
- **슬립 주의**: 15분 동안 요청이 없으면 슬립 상태가 되고, 첫 접속 시 로딩 페이지가 잠깐 뜬 뒤 수십 초(문서상 약 1분) 뒤 깨어납니다. 면접관에게 링크를 드릴 때 "첫 접속은 30초~1분 걸릴 수 있음" 한 줄을 붙이거나, 면접 전날·당일에 미리 한 번 접속해 깨워 두는 것이 좋습니다.
- H2 인메모리라서 **슬립/재배포 후에는 데모 데이터가 시드 상태로 돌아갑니다.** 면접관이 만든 변경 사항은 남지 않지만, 데모로서는 오히려 매번 깨끗한 상태로 시작하는 장점이 있습니다.
- 750 인스턴스 시간/월 한도는 1개 서비스가 하루 24시간 깨어 있어도 720~744시간이라 거의 문제되지 않습니다(2개 서비스부터 초과 위험).
- Railway Free는 월 $5 크레딧 소진 시 서비스가 멈추고 리전 선택·커스텀 도메인이 제한되며, Koyeb 무료는 리전이 Frankfurt/DC뿐이라 한국에서 지연이 있습니다. Render로 시작하고, 슬립이 아쉬우면 Render 유료 $7/월 또는 Railway Hobby $5/월로 올리는 선택이 있습니다.

---

## 5. Render 배포 절차 (승인 후 실행할 단계)

1. **새 데모 저장소 만들기** — 휘수님 계정 `hwisu-jung`에 공개 저장소 `capstone-manager-demo` 생성. (팀 원본 `mk8048/Sanhak_CapstoneDesign`은 그대로 둠, 절대 push/PR 금지)
2. **이 폴더를 새 저장소로 push**
   ```bash
   cd capstone-demo-prep
   git checkout -b deploy-demo
   git add -A
   git commit -m "Add demo deployment setup (H2 demo profile, Dockerfile, seed data)"
   git remote add demo https://github.com/hwisu-jung/capstone-manager-demo.git
   git push -u demo deploy-demo:main
   ```
   (`origin`은 팀 저장소를 가리키므로 건드리지 않습니다.)
3. **Render** — https://render.com → GitHub로 가입/로그인 → New → **Web Service** → 새 저장소 연결 →
   - Language/Runtime: **Docker** (Dockerfile 자동 감지)
   - Region: **Singapore**
   - Instance Type: **Free**
   - Health Check Path: `/user/login`
   - 환경 변수: 없어도 동작(선택: `GITHUB_TOKEN`)
   - → Deploy Web Service
4. 첫 빌드(그래들 의존성 다운로드 포함 3~5분) 후 `https://<서비스명>.onrender.com` 발급. `demo` / `demo1234` 로그인 확인.
5. 라이브 URL이 확인되면 포트폴리오 저장소 `hwisu-jung/capstone-manager-portfolio` README와 이력서에 **라이브 URL + 테스트 계정 + 첫 접속 지연 안내**를 추가.

> 참고: Railway를 쓸 경우 New Project → Deploy from GitHub repo → Dockerfile 자동 감지 → Generate Domain. Koyeb을 쓸 경우 Create Service → GitHub → Builder: Dockerfile → Instance: Free → Region: Frankfurt 또는 Washington D.C.

---

## 6. 원본 코드에서 확인된 점 / 데모 한계

- **Spring Security 없음**: 로그인은 `HttpSession` + 평문 비밀번호 비교(`user.getPassword().equals(dto.getPs())`). 원본 `User.java`에도 "암호화 처리 필요" 주석이 있습니다. 데모 전용으로만 공개하고, 실제 계정 비밀번호를 쓰지 마세요. (데모 계정 `demo`/`demo2`/`demo3` 모두 `demo1234`)
- **MySQL 전용 문법 없음**: 네이티브 쿼리·`@Query`는 JPQL 1건(`DELETE FROM ProjectMember pm WHERE pm.userId = :userId`)뿐이고, MySQL 의존은 DDL의 `columnDefinition = "TEXT"` 정도라 **H2 `MODE=MySQL;DATABASE_TO_LOWER=TRUE`** 로 그대로 동작합니다. 별도 MySQL 클라우드(Render Postgres/MySQL 무료는 30일 만료, Railway 무료 MySQL은 슬립) 없이 단일 컨테이너로 충분합니다.
- **초기 데이터**: `data.sql`은 문서 양식(`template`) 3건만 넣습니다. 계정·프로젝트 등은 `DemoDataSeeder`가 기동 직후 생성합니다(재기동 시 H2가 새로 만들어지므로 매번 동일한 시드 상태).
- **파일 업로드 없음**: 산출물(`Deliverable`)은 이름·설명·링크만 저장하는 구조라 업로드 스토리지가 필요 없습니다(시드 산출물의 링크는 `example.com` 예시).
- **`/api/project` REST 컨트롤러는 `"API_USER"` 고정 ID**를 써서 빈 목록을 돌려줍니다(원본 코드 한계). 화면 시연은 `/projects`, `/tasks` 등 웹 경로를 쓰세요.
- **간트 테스트 페이지(`/gantt/test`)는 `projectId = 1` 고정**이며, 시드 프로젝트 1이 항상 ID 1이 되도록 시더가 먼저 생성합니다.
- **GitHub 커밋/추천 화면**은 `api.github.com` 을 익명 호출합니다(시간당 60회/IP). Render 공유 IP에서 레이트 리밋에 걸리면 빈 목록·429가 보일 수 있고, `GITHUB_TOKEN` 환경변수를 넣으면 5,000회/시간으로 올라갑니다.
- **외부 CDN 의존**: 화면 일부가 jsDelivr(cdn.jsdelivr.net), cdnjs(sockjs, stomp.js), Google Fonts, ui-avatars 를 불러옵니다. 브라우저 인터넷만 있으면 되고 서버 빌드에는 영향 없습니다.
- **WebSocket**: STOMP `/ws-chat` (SockJS), 브로커 `/topic`, 알림 `/sub/notifications/{userId}` — Render WebSocket 연결 지원.
- **보안 권고**: 데모 사이트가 공개 URL이 되므로, 원본 소스·시드에 실제 팀원 연락처/개인정보는 넣지 않았습니다(시드의 이름·이메일은 가상). `demo` 계정으로 누구나 자유롭게 데이터를 바꿀 수 있으니 링크는 이력서/포트폴리오 용도로만 두고, 민감한 화면으로 공개되지 않게 하세요.

---

## 7. 이 작업에서 실제로 실행한 검증

| 검증 | 결과 |
|---|---|
| `./gradlew --no-daemon bootJar -x test` (Temurin JDK 21.0.13.1, Gradle 8.14.3) | **BUILD SUCCESSFUL** — jar 65MB 생성 (`build/libs/capstone25-2-0.0.1-SNAPSHOT.jar`) |
| `SPRING_PROFILES_ACTIVE=demo PORT=18080 java -jar …` 기동 | **정상** — 4.3초 만에 기동, H2 2.3.232(MySQL 모드), 시드 완료 로그 `[demo] 시드 데이터 생성 완료: demo / demo1234 (프로젝트 1, 2개, 업무 8건)` |
| `data.sql` 문서 양식 3건 | `/api/templates` 200, README/ISSUE/TIL 3건 반환 |
| 로그인 `demo` / `demo1234` | 302 → `/projects`, 세션 유지 확인. 잘못된 비밀번호는 로그인 화면으로 리다이렉트 |
| 화면 23개 (로그인 후) | 모두 **200** — `/projects`, `/project/new`, `/projects/1/main`, `/projects/1/members`, `/projects/1/settings`, `/tasks?projectId=1`, `/memo`, `/deliverable/test`(tab=all·project·outputs·gantt·meeting·memo 6종), `/template/test`, `/meeting/test`, `/gantt/test`, `/search`, `/notifications`, `/user/mypage`, `/chat/room`, `/github/commits`, `/github/commits/chart`, `/github/commits/recommend` |
| 비로그인 화면 4개 | `/` `/user/login` `/user/signup` `/user/find-credentials` 모두 200 |
| REST/JSON API | `/api/templates`, `/api/deliverables`, `/api/meetings`, `/api/chat`, `/api/search?keyword=메모`, `/api/memo/canvas`, `/api/memo/list`, `/api/gantt/project/1` 200 + 시드 데이터 반환 |
| WebSocket SockJS | `GET /ws-chat/info` → 200 `{"origins":["*:*"],"cookie_needed":true,"websocket":true}` |
| 신규 가입자 동선 | 가입 → 로그인 → 프로젝트 생성(→ 목록에 노출) → 업무 추가(→ 목록에 노출) → 채팅 전송(→ `/api/chat`에 노출) → 알림/마이페이지/검색 등 200. 프로젝트 미소유 상태에서 `/tasks`, `/memo`는 `/projects`로 리다이렉트 |
| 메모 생성 + 알림 이벤트 | UI와 같은 payload로 `POST /api/memo` 201 → 비동기 이벤트로 팀원(`demo2`) 알림 생성 확인(작성자 본인 제외) |
| 서버 로그 ERROR | 0건 (권한 없는 사용자가 남의 프로젝트에 쓰기 시도 시 `SecurityException` 500은 원본 코드의 기존 동작) |
| Docker 이미지 빌드/실행 | **미실행** — 이 작업 환경에 Docker CLI가 없습니다. Dockerfile이 하는 일(JDK 21로 `bootJar -x test`, JRE 21에서 `java -jar`, `PORT` 바인딩)을 같은 명령으로 직접 실행해 동등 검증했습니다 |
| 실제 Render/Railway 배포 | **미실행** — 사용자 승인 후 단계(5장) |

---

## 8. 승인 후 바로 할 일 (요약)

1. `hwisu-jung/capstone-manager-demo` 새 공개 저장소 생성 → 이 폴더를 `deploy-demo` 브랜치로 커밋·push (팀 저장소 `origin` 은 그대로)
2. Render → New Web Service → 저장소 연결 → Docker / Free / Singapore / Health Check `/user/login` → Deploy
3. 라이브 URL에서 `demo` / `demo1234` 동작 확인
4. 포트폴리오 README·이력서에 URL + 데모 계정 + "첫 접속 시 30초~1분 소요될 수 있음" 문구 반영
5. (선택) Render 환경변수에 `GITHUB_TOKEN` 등록
