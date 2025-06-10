# AI-Zy-Back

AI + Easy, 쉽고 똑똑한 비서 AI


![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.3.7-brightgreen)
![Java](https://img.shields.io/badge/Java-17-blue)
![MySQL](https://img.shields.io/badge/MySQL-8.0.27-blue)


> AI + Easy, 쉽고 똑똑한 비서 AI


## 📖 Description

업무 도구가 분산되어 있어 프로젝트 관리, 회의록 정리, 일정 관리 등의 정보가 여러 곳에 흩어졌고, 도구 간 연동 부족으로 인해 협업이 원활하지 않았습니다. 또한, 반복적인 업무와 복잡한 인터페이스로 인해 생산성이 저하되는 문제가 있었습니다. 이를 해결하기 위해 AI 비서 기능을 제공하는 웹 서비스를 개발하게 되었습니다.

## ⭐ Main Feature
###

## 🔧 Stack
###  **Language & Toolchain**

- **Java 17**
- **Gradle** (Spring Boot Plugin, Dependency Management)

---

###  **Framework & Core Library**

- **Spring Boot 3.3.7**
    - Spring Web (REST API)
    - Spring Data JPA (DB 연동)
    - Spring Security (인증/인가)
    - Spring Validation (입력값 검증)
    - Spring Mail (이메일 전송)
    - Spring Cache (캐싱 처리)

---

###  **Database**

- **MySQL**
    - 드라이버: `mysql-connector-j`

---

###  **인증 / 인가**

- **JWT (JSON Web Token)**
    - `jjwt-api`, `jjwt-impl`, `jjwt-jackson`
- **OAuth 2.0 / OpenID Connect**
    - `Auth0`
    - `Okta Spring Boot Starter`

---

###  **AI / OpenAI Integration**

- **Spring AI**
    - OpenAI API 연동: `spring-ai-openai`

---

###  **라이브러리 및 유틸**

- **Lombok**: 보일러플레이트 코드 제거
- **Caffeine**: 고성능 캐시 제공
- **Spring DevTools**: 개발 중 실시간 반영 (Live Reload)
- **Spring WebFlux (Test용)**

---

###  **API 문서화**

- **Swagger (Springdoc OpenAPI)**

---

###  **Testing**

- **Spring Boot Test**
- **Spring Security Test**
- **JUnit Platform**
### **Deploy**:
- **Containerization**: Docker
- **CI/CD**: GitLab Runner
- **Hosting**: GCP VM (엘리스 트랙 제공)


## :open_file_folder: Project Structure

```markdown
src
├─main
│  ├─java
│  │  └─com
│  │      └─elice
│  │          └─ai_zy
│  │              ├─ai
│  │              │  ├─command
│  │              │  ├─controller
│  │              │  ├─dto
│  │              │  ├─entity
│  │              │  ├─repository
│  │              │  └─service
│  │              │      └─impl
│  │              ├─global
│  │              │  ├─config
│  │              │  ├─dto
│  │              │  ├─entity
│  │              │  ├─exception
│  │              │  ├─handler
│  │              │  ├─service
│  │              │  └─tag
│  │              ├─invite
│  │              │  ├─controller
│  │              │  ├─dto
│  │              │  └─service
│  │              │      └─impl
│  │              ├─proceedings
│  │              │  ├─controller
│  │              │  ├─dto
│  │              │  ├─entity
│  │              │  ├─repository
│  │              │  └─service
│  │              │      └─impl
│  │              ├─projects
│  │              │  ├─controller
│  │              │  ├─converter
│  │              │  ├─dto
│  │              │  ├─entity
│  │              │  ├─repository
│  │              │  └─service
│  │              │      └─impl
│  │              ├─todo
│  │              │  ├─controller
│  │              │  ├─dto
│  │              │  ├─entity
│  │              │  ├─repository
│  │              │  └─service
│  │              │      └─impl
│  │              └─user
│  │                  ├─entity
│  │                  ├─repository
│  │                  └─service
│  │                      └─impl
│  └─resources
│      ├─static
│      └─templates
└─test
└─java
└─com
└─elice
└─ai_zy
├─ai
│  └─service
├─invite
├─proceedings
├─project
├─todo
└─user


```

## 🔨 Server Architecture
![Architecture_structure](architecture_structure.png)
## ⚒ CI/CD
- GitLab Runner를 활용하여 지속적 통합 및 배포를 자동화함.
- `dev`에서 `master`로 Merge Request를 보내면 CI가 동작하며, Merge가 완료되면 운영 리소스(GCP VM)에 자동 배포됨.

### 🔄 **CI/CD 프로세스**
1. **Prebuild 단계** (`prebuild` 스테이지)
    - `.env` 환경 변수 파일 설정
    - `gradlew` 권한 설정 및 클린 빌드 수행
    - 테스트를 제외한 애플리케이션 빌드 진행
    - 결과물(`.jar` 파일 및 `.env` 파일) 아티팩트 저장

2. **Build 단계** (`build` 스테이지)
    - Docker Hub 로그인
    - Docker 이미지 빌드 및 푸시

3. **Deploy 단계** (`deploy` 스테이지)
    - 기존 컨테이너 종료 및 최신 이미지 Pull
    - 새로운 컨테이너를 실행하여 배포 완료

## 🤝 Collaboration
- **온라인 스크럼 회의**를 통해 주기적으로 진행 상황 공유
- **GitLab 브랜치 전략**을 활용하여 효율적인 협업
- **Figma**를 사용한 UI/UX 기획 및 프로토타이핑

### 💬 **의사소통 및 협업 도구**
- **Peer 리뷰**를 통한 기술적 조언 공유 및 코드 품질 향상
- **기획 아이디어 브레인스토밍**을 통해 기능 확정
- **Discord**: 웹 훅을 활용하여 기능 구현 상태 확인 및 이슈 공유
- **Notion**: 문서화 및 일정 관리

## 👨‍💻 Role & Contribution
### **DevOps**
- CI/CD 구축 (Docker, GitLab Runner)
- 서버 모니터링

### **Etc**
- 개발 일정은 스크럼 회의를 통해 조율하며 각 업무는 `GitLab Issue`를 통해 추적 및 관리하였음.
- 일정은 유동적으로 조정하였음.

## 👨‍👩‍👧‍👦 Developer
*  **김연지**
*  **백승일**
*  **안승우**
*  **이태정**

