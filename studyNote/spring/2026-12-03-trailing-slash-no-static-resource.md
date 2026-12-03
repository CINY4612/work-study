<!-- meta (read by scripts, hidden on GitHub)
category: spring
tags: [spring-mvc, trailing-slash, NoResourceFoundException, exception-handler]
date: 2026-12-03
example: example/spring-boot/trailing-slash-no-static-resource
status: auto
-->

# Spring 6의 trailing slash 불일치와 No static resource

> [!NOTE]
> Spring 6부터 /health와 /health/는 다른 경로다. 맞는 매핑이 없으면 정적 리소스 탐색으로 넘어가고, 거기서도 없으면 NoResourceFoundException(404)이 난다.

> [!WARNING]
> **헷갈린 점** · @ExceptionHandler(Exception.class)가 이 예외까지 잡아 200으로 응답하면, 로그에는 200이 찍혀도 실제로는 매핑 실패다.

## 📖 자세히

### 왜 이렇게 동작할까
1. 요청이 오면 DispatcherServlet이 컨트롤러 매핑(@RequestMapping)부터 찾는다.
2. Spring 5까지는 `trailing slash match`가 기본으로 켜져 있었다. 그래서 `/health/` 요청도 `/health` 매핑에 연결됐다. Spring 6(Boot 3)부터는 이 기능이 꺼졌다.
3. 맞는 컨트롤러가 없으면 마지막 순서의 정적 리소스 핸들러(`/**`)가 요청을 받는다. 파일도 없으면 `NoResourceFoundException`(Spring 6.1+)을 던진다. 메시지는 `No static resource health`다.
4. 이 예외는 checked 예외(`ServletException` 계열)다. 그래서 `RuntimeException` 핸들러는 잡지 못하고 `Exception.class` 핸들러가 잡는다.

```java
@RestController
@RequestMapping("/health")
class HealthController {
    @GetMapping("")   // GET /health  -> 매칭
    String ok() { return "OK"; }
    // @GetMapping("/") 이었다면 GET /health/ 만 매칭되고 /health 는 404
}
```

### 주의할 점
- 소스를 고쳐도 다시 빌드하고 배포하기 전까지는 실행 중인 jar가 옛 매핑을 쓴다. 로그 시각과 빌드 시각을 비교해 보면 확인할 수 있다.
- 전역 `Exception` 핸들러가 상태 코드 없이 본문만 반환하면 응답이 200이 된다. 매핑 실패가 모니터링에서 정상으로 보이므로, 이 예외는 404로 내보내도록 따로 두는 편이 안전하다.

## 🔎 더 공부할 것

- PathPatternParser - Spring 6의 기본 경로 매칭 방식
- ResponseEntityExceptionHandler - 스프링 표준 예외를 알맞은 상태 코드로 바꿔 주는 기본 클래스
- https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-requestmapping.html - @RequestMapping 공식 문서

| 분류 | 태그 | 날짜 | 예제 |
|:---:|:---|:---:|:---:|
| `spring` | `#spring-mvc` `#trailing-slash` `#NoResourceFoundException` `#exception-handler` | 2026-12-03 | [예제 보기](../../example/spring-boot/trailing-slash-no-static-resource) |
