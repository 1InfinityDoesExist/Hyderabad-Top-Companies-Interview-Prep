# spring-bean-lifecycle

Companion code for the "Spring Bean Lifecycle and Proxies" chapter. Two things you can only really
learn by watching them happen: the **exact order** Spring initialises a bean, and why calling your
own `@Transactional` method does nothing.

## Part 1 — the 7-step lifecycle, printed in real order

`LifecycleAwareBean` implements every hook, and `LifecycleBeanPostProcessor` watches that one bean
from outside. Every step appends to a static `LifecycleTracer` with a running sequence number, so
the order is observed, not asserted. Actual console output from a real run:

```
LIFECYCLE 1. constructor - dependencies injected, nothing Spring-aware yet
LIFECYCLE 2. BeanNameAware.setBeanName -> lifecycleAwareBean
LIFECYCLE 3. ApplicationContextAware.setApplicationContext -> context id spring-bean-lifecycle
LIFECYCLE 4. BeanPostProcessor.postProcessBeforeInitialization
LIFECYCLE 5. @PostConstruct - safe to use injected collaborators
LIFECYCLE 6. BeanPostProcessor.postProcessAfterInitialization - proxies are created here
LIFECYCLE 7. @PreDestroy - context closing, release resources here
```

Reading it:

1. **Constructor** — constructor injection has happened, so collaborators are non-null, but nothing
   Spring-specific has run. Do not call `@Transactional` or `@Async` methods from here; the proxy
   does not exist yet.
2. **`BeanNameAware.setBeanName`** — invoked directly by `AbstractAutowireCapableBeanFactory.invokeAwareMethods`,
   before any `BeanPostProcessor` sees the bean.
3. **`ApplicationContextAware.setApplicationContext`** — this one is *not* a direct call; it comes
   from `ApplicationContextAwareProcessor`, an internal `BeanPostProcessor` that sits at the head
   of the processor list.
4. **Custom `BeanPostProcessor.postProcessBeforeInitialization`** — `LifecycleBeanPostProcessor`
   implements `PriorityOrdered` with `HIGHEST_PRECEDENCE`, which is what puts it in front of the
   next step. Without that ordering the two would swap.
5. **`@PostConstruct`** — not a special phase. It is run by `CommonAnnotationBeanPostProcessor`,
   itself a before-initialization post-processor with a *low* precedence, which is why step 4
   precedes it.
6. **`postProcessAfterInitialization`** — where AOP proxies are created. The object other beans get
   injected with may be a **different object** from the one that ran steps 1–5.
7. **`@PreDestroy`** — on context close. Visible in the console when you stop the app.

`GET /api/lifecycle` returns steps 1–6 (7 has not happened yet while the app is serving traffic).

## Part 2 — self-invocation vs proxy (`OrderService`)

The book's example, made observable:

```java
public String brokenSelfInvocation() {
  return this.transactionalWork("brokenSelfInvocation");   // plain Java call
}

public String worksThroughProxy() {
  return context.getBean(OrderService.class).transactionalWork("worksThroughProxy");
}

@Transactional
public String transactionalWork(String callPath) {
  boolean active = TransactionSynchronizationManager.isActualTransactionActive();
  repository.save(new AuditEntry(callPath, active));
  return active ? "transaction ACTIVE" : "NO transaction";
}
```

`GET /api/proxy-demo` returns both, side by side:

```json
{
  "brokenSelfInvocation": "NO transaction",
  "worksThroughProxy": "transaction ACTIVE",
  "serviceIsProxied": true,
  "proxyClass": "com.codivora.education.beanlifecycle.service.OrderService$$SpringCGLIB$$0",
  "targetClass": "com.codivora.education.beanlifecycle.service.OrderService"
}
```

**Why.** `@Transactional` is implemented by a proxy that wraps the bean. Callers hold the proxy, so
`orderService.transactionalWork(...)` goes through the transaction interceptor. But `this.` inside
the bean is the **target**, not the proxy — the call never crosses the proxy boundary and no
interceptor runs. Nothing fails, nothing warns; the annotation is simply ignored. The response
prints both class names so the two identities are visible: the proxy is a CGLIB subclass, the
target is the plain class.

The same trap applies to `@Async`, `@Cacheable`, `@Retryable`, `@PreAuthorize` — anything
proxy-based.

**Fixes**, in order of preference: move the transactional method to a separate bean (best — the
boundary becomes explicit); inject `ApplicationContext`/self and call through it, as here;
or `@Autowired private OrderService self;`. `AopContext.currentProxy()` also works but requires
`@EnableAspectJAutoProxy(exposeProxy = true)`.

## Proof in the database

H2 + JPA are here so the transaction manager is real, not mocked. `GET /api/audit`:

```json
[{"id":1,"callPath":"brokenSelfInvocation","transactionActive":false,...},
 {"id":2,"callPath":"worksThroughProxy","transactionActive":true,...}]
```

Note the first row **was still written**. `SimpleJpaRepository.save` is itself `@Transactional`, so
it opened its own short transaction. That is exactly what makes the bug so quiet: the work
succeeds, so nothing looks broken — until a method that does *two* writes needs them to be atomic
and only the first survives a failure.

## Layering

`controller` (thin, no logic) → `service` (transaction boundary) → `repository`. Constructor
injection everywhere; DTOs are records; `ApiExceptionHandler` is a `@RestControllerAdvice` mapping
`NoSuchElementException` → 404, `DataIntegrityViolationException` → 409 and `IllegalStateException`
→ 500 with a clean `{code, message}` body.

## Edge cases demonstrated

- **BPP ordering is not automatic.** `PriorityOrdered` + `HIGHEST_PRECEDENCE` is what makes step 4
  land before step 5. Drop it and the trace reorders — try it.
- **`LifecycleTracer` is deliberately not a Spring bean.** A `BeanPostProcessor` that depends on a
  normal bean forces that bean to be created too early and Spring logs a "not eligible for getting
  processed by all BeanPostProcessors" warning. Static state sidesteps that entirely.
- **`@PreDestroy` only fires on a graceful shutdown** — Ctrl+C or `SIGTERM`. `kill -9` skips it,
  which is why cleanup that must happen belongs in the database, not in a callback.
- **The proxy is a different object.** `serviceIsProxied` compares `context.getBean(...)` with
  `this` by identity and reports `true`.

## Run

```bash
mvn -q -o compile
mvn -o spring-boot:run
./curl.sh
```

App runs on port 8721. Watch the console during startup for lines 1–6 and during shutdown for
line 7.
