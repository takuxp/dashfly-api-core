# DashFly API Server (Core)

웹·앱 서비스를 새로 시작할 때마다 반복되는 **인증·회원·공통 예외 처리** 같은 기반 기능을 미리 만들어 둔 Spring Boot 백엔드 코어입니다.
새 프로젝트는 이 코어 위에 도메인 기능만 얹어서 빠르게 시작하는 것을 목표로 합니다.

## 기술 스택

| 구분      | 사용 기술                                         |
| --------- | ------------------------------------------------- |
| Language  | Java 17                                           |
| Framework | Spring Boot 3.5, Spring Security, Spring Data JPA |
| 인증      | JWT (jjwt 0.11), OAuth2 Client (Google)           |
| Database  | MariaDB                                           |
| Build     | Gradle                                            |
| 기타      | Lombok, Spring Boot DevTools                      |

## 주요 기능

### 1. JWT 기반 인증 (Stateless)

- 이메일/비밀번호 회원가입·로그인 (비밀번호는 BCrypt로 해시)
- **Access Token(1시간) + Refresh Token(7일)** 이중 토큰 구조
- Refresh Token을 DB에 저장하고, 재발급 요청 시 저장된 값과 비교해 검증
- 커스텀 `JwtAuthenticationFilter`
  - `Authorization: Bearer <token>` 헤더로 인증
  - Access Token 만료 10분 전이면 `X-Refresh-Token` 헤더를 확인해 새 Access Token을 응답 헤더로 자동 재발급

### 2. 소셜 로그인 (Google OAuth2)

- Spring Security OAuth2 Client로 Google 로그인 연동
- 로그인 성공 시 커스텀 Success Handler에서 JWT를 발급해 JSON으로 반환
- 일반 로그인과 소셜 로그인이 같은 토큰 체계를 사용

### 3. 권한(Role) 관리

- `ADMIN` / `MANAGER` / `USER` 3단계 역할
- 역할은 Access Token claim에 포함

### 4. 공통 예외 처리

- `@RestControllerAdvice` 기반 `GlobalExceptionHandler`
- `ApiException` + `ErrorCode` enum으로 `{ message, errorCode }` 형태의 일관된 에러 응답

### 5. 외부 API 연동 – 주소 검색

- 행정안전부 도로명주소 API(juso.go.kr) 연동
- 연결 실패, 응답 오류, 파싱 오류를 구분해 `ApiException`으로 변환

### 6. 게시판 공통 구조 (설계 단계)

- `BaseBoard` / `BaseContentBlock` 추상 클래스(`@MappedSuperclass`)로 게시판 공통 필드 정의
- 게시글 본문을 텍스트·이미지 **블록 단위**로 저장하고 순서(`sortOrder`)를 관리하는 구조
- `NoticeBoard`(공지사항)를 첫 구현 예시로 작성 중

## 프로젝트 구조

```
src/main/java/com/dashfly
├── DashflyApplication.java
└── core
    ├── config        # Spring Security, CORS 설정
    ├── controller    # Auth, User, AddressSearch API
    ├── domain        # User, Role, 게시판 공통 엔티티
    ├── dto           # 요청/응답 DTO
    ├── exception     # ApiException, ErrorCode, GlobalExceptionHandler
    ├── repository    # Spring Data JPA Repository
    ├── security      # JWT 유틸/필터, OAuth2 핸들러, UserDetails
    └── service       # 비즈니스 로직
```

## API 요약

| Method | Endpoint                                   | 설명                               | 인증 |
| ------ | ------------------------------------------ | ---------------------------------- | ---- |
| POST   | `/api/auth/signup`                         | 회원가입                           | -    |
| POST   | `/api/auth/login`                          | 로그인, Access/Refresh Token 발급  | -    |
| POST   | `/api/auth/refresh`                        | Refresh Token으로 토큰 재발급      | -    |
| POST   | `/api/auth/userinfo`                       | Refresh Token으로 사용자 정보 조회 | -    |
| GET    | `/oauth2/authorization/google`             | Google 로그인 시작                 | -    |
| GET    | `/api/user/list`                           | 사용자 목록 조회                   | -    |
| GET    | `/api/address/search?keyword=&page=&size=` | 도로명주소 검색                    | -    |

그 외 모든 요청은 유효한 Access Token이 있어야 합니다.

## 실행 방법

### 요구 사항

- JDK 17
- MariaDB

### 1. 설정 파일 준비

민감한 정보가 들어가는 `application.properties`는 저장소에 포함하지 않습니다. 예제 파일을 복사한 뒤 값을 채워 주세요.

```bash
cp src/main/resources/application.properties.example src/main/resources/application.properties
```

| 항목                                                                            | 설명                                                  |
| ------------------------------------------------------------------------------- | ----------------------------------------------------- |
| `spring.datasource.url` / `username` / `password`                               | MariaDB 접속 정보                                     |
| `spring.security.oauth2.client.registration.google.client-id` / `client-secret` | Google Cloud Console에서 발급한 OAuth 클라이언트 정보 |

### 2. 실행

```bash
./gradlew bootRun
```

기본 포트는 `8080`입니다. CORS는 개발 환경 기준으로 `localhost`, `127.0.0.1`의 모든 포트를 허용합니다.

## 앞으로 할 일

- [ ] JWT 서명 키, 외부 API 키를 환경 변수로 분리
- [ ] 게시판(공지사항) CRUD API 완성
- [ ] 역할별 API 접근 제어 (`/api/user/**` 등 관리자 전용 API 보호)
- [ ] 응답 DTO 정리 (엔티티 직접 반환 제거)
- [ ] 테스트 코드 및 API 문서(Swagger/OpenAPI) 추가
