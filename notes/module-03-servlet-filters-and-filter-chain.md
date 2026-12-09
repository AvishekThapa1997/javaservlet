# Module 3 — Servlet Filters and Filter Chain

## Learning objective

Understand how Servlet Filters intercept HTTP requests, how Tomcat builds and executes a Filter chain, and how this infrastructure relates to Express.js middleware and, at a high level, Spring Security.

The focus is on the fundamentals needed to understand Spring MVC and Spring Security—not on becoming a traditional Servlet API specialist.

---

## 1. What is a Servlet Filter?

A Servlet Filter is a component managed by the Servlet container that can intercept a request before it reaches its target Servlet.

Filters are useful for cross-cutting concerns that apply to multiple requests, such as:

- Request logging
- Authentication
- Authorization
- Request/response processing
- Measuring request-processing time

A Filter can perform work before the target Servlet executes and after downstream processing returns.

Conceptual flow:

```text
Client
  |
  v
LoggingFilter
  |
  v
AuthenticationFilter
  |
  v
AuthorizationFilter
  |
  v
Target Servlet
  |
  v
Response travels back through the invoked Filters
```

Filters are managed by the Servlet container, just like Servlets.

A Filter implements `jakarta.servlet.Filter`. Its central method is:

```java
void doFilter(
    ServletRequest request,
    ServletResponse response,
    FilterChain chain
)
```

---

## 2. Express.js middleware comparison

A Servlet Filter is conceptually similar to Express.js middleware.

### Express middleware

```javascript
app.use((req, res, next) => {
    console.log("Request received");

    next();
});
```

### Servlet Filter

```java
public class LoggingFilter implements Filter {

    @Override
    public void doFilter(
            ServletRequest request,
            ServletResponse response,
            FilterChain chain
    ) throws IOException, ServletException {

        System.out.println("Request received");

        chain.doFilter(request, response);
    }
}
```

### Mapping between Express and Servlet concepts

| Express.js | Servlet API |
|---|---|
| Middleware | Filter |
| `req` | `ServletRequest` |
| `res` | `ServletResponse` |
| `next()` | `chain.doFilter()` |
| Middleware chain | Filter chain |
| Route handler | Target Servlet |

The analogy is useful, but the execution behavior is not identical.

### Important difference: downstream execution

`chain.doFilter()` is synchronous in the normal Servlet Filter execution model. When downstream processing returns, execution resumes at the statement after `chain.doFilter()`.

Express's `next()` passes control to the next middleware; it does not wait for downstream asynchronous processing to finish before returning.

For example, a Filter can do work both before and after downstream processing:

```java
System.out.println("Before");

chain.doFilter(request, response);

System.out.println("After");
```

If the downstream processing completes normally, the output after `chain.doFilter()` executes when control returns.

---

## 3. Understanding FilterChain

The Servlet container constructs and manages the applicable Filter chain for a request.

For example:

```text
LoggingFilter
    |
    v
AuthenticationFilter
    |
    v
AuthorizationFilter
    |
    v
UserServlet
```

Each Filter receives a `FilterChain` reference. Calling:

```java
chain.doFilter(request, response);
```

passes control to the next element in the chain. The next element may be another Filter or, when no more Filters remain, the target Servlet.

Filters do not need to know the name or implementation of the next Filter. They simply call `chain.doFilter()` when they want processing to continue.

### Who decides which Filter runs next?

The Servlet container manages the chain and invokes the next element when `chain.doFilter()` is called.

There are two separate responsibilities:

- **Filter mapping:** Determines which Filters apply to a request.
- **FilterChain:** Controls sequential execution of those applicable Filters.

### Conceptual illustration of the chain

The following is simplified pseudocode to explain the idea. It is not Tomcat's actual implementation:

```java
void doFilter() {
    if (currentPosition < filters.size()) {
        Filter next = filters.get(currentPosition++);
        next.doFilter(request, response, this);
    } else {
        targetServlet.service(request, response);
    }
}
```

The chain maintains its execution position so that each call advances to the next element.

---

## 4. Stopping the Filter chain

A Filter does not have to call `chain.doFilter()`.

For example, an authentication Filter can stop processing when the request is unauthenticated:

```java
if (!isAuthenticated(request)) {
    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
    return;
}

chain.doFilter(request, response);
```

If authentication fails:

- The current Filter does not call `chain.doFilter()`.
- Subsequent Filters are not invoked.
- The target Servlet is not invoked.
- The Filter should produce an appropriate response rather than leave the client without a meaningful result.

### What if the Filter returns without writing a response?

If a Filter neither calls `chain.doFilter()` nor writes a response, downstream processing does not happen. The container can complete the request with an empty response, which may appear as a blank page in the browser.

This differs from a typical Express middleware that neither calls `next()` nor sends/ends a response: the Express request generally remains pending, and the browser continues waiting.

**Important distinction:** `chain.doFilter()` controls whether request processing continues through the chain. It does not itself control whether the HTTP connection remains open.

---

## 5. Request flow and response flow

Consider this Filter:

```java
@Override
public void doFilter(
        ServletRequest request,
        ServletResponse response,
        FilterChain chain
) throws IOException, ServletException {

    System.out.println("Before request processing");

    chain.doFilter(request, response);

    System.out.println("After request processing");
}
```

The request moves forward through the chain. When downstream processing returns, execution unwinds through the Filters that were already invoked.

Example:

```text
LoggingFilter: Before
    AuthenticationFilter: Before
        AuthorizationFilter: Before
            UserServlet: Processing
        AuthorizationFilter: After
    AuthenticationFilter: After
LoggingFilter: After
```

If `AuthenticationFilter` blocks the request and does not call `chain.doFilter()`, then:

- `AuthorizationFilter` and `UserServlet` are not invoked.
- `LoggingFilter` still executes the code after its own `chain.doFilter()` call when the downstream call returns.

A Filter can stop the forward request flow, but it cannot prevent already-invoked Filters from executing their remaining code after `chain.doFilter()` returns.

---

## 6. Writing to the response in a Filter

The same response object is passed through the Filter chain.

A Filter can write to the response before and after downstream processing:

```java
@Override
public void doFilter(
        ServletRequest request,
        ServletResponse response,
        FilterChain chain
) throws IOException, ServletException {

    PrintWriter writer = response.getWriter();

    writer.println("Response from Filter - Before");

    chain.doFilter(request, response);

    writer.println("Response from Filter - After");
}
```

If the target Servlet writes:

```java
response.getWriter().println("Response from Servlet");
```

The conceptual output is:

```text
Response from Filter - Before
Response from Servlet
Response from Filter - After
```

Calling `chain.doFilter()` does not clear content already written to the response.

Be aware of response commitment: once the response is committed (for example, after its buffer is flushed), headers and status can no longer be freely changed. Multiple Filters and the target Servlet should coordinate response writing.

If a Filter does not call `chain.doFilter()`, only the response produced by that Filter is available; the target Servlet does not execute.

---

## 7. Registering a Filter

There are two common registration approaches covered here:

1. Annotation-based registration with `@WebFilter`.
2. Deployment descriptor registration in `WEB-INF/web.xml`.

### 7.1 Annotation-based registration

Example file:

`src/main/java/com/learning/LoggingFilter.java`

```java
package com.learning;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;

import java.io.IOException;

@WebFilter(urlPatterns = "/*")
public class LoggingFilter implements Filter {

    @Override
    public void doFilter(
            ServletRequest request,
            ServletResponse response,
            FilterChain chain
    ) throws IOException, ServletException {

        System.out.println("Request intercepted");

        chain.doFilter(request, response);
    }
}
```

`@WebFilter(urlPatterns = "/*")` registers the Filter for all matching requests in the web application, provided annotation discovery is enabled.

### 7.2 XML-based registration

Example file:

`src/main/webapp/WEB-INF/web.xml`

First, declare the Filter:

```xml
<filter>
    <filter-name>loggingFilter</filter-name>
    <filter-class>com.learning.LoggingFilter</filter-class>
</filter>
```

Then map it:

```xml
<filter-mapping>
    <filter-name>loggingFilter</filter-name>
    <url-pattern>/*</url-pattern>
</filter-mapping>
```

The two elements have different responsibilities:

- `<filter>` declares the Filter and its implementation class.
- `<filter-mapping>` associates the Filter with URL patterns or Servlet names.

### Fully qualified class name

In `<filter-class>`, provide the fully qualified class name (package plus class name).

For example, if the class is in package `com.learning`, use:

```xml
<filter-class>com.learning.LoggingFilter</filter-class>
```

Each Filter declaration needs its own fully qualified class name.

`<filter-name>` is a name chosen for the Filter in the deployment descriptor. `<filter-class>` identifies the actual Java implementation.

The optional XML `id` attribute is not needed for ordinary Filter registration or execution ordering. The important reference used by `<filter-mapping>` is `<filter-name>`.

---

## 8. URL patterns

The URL pattern determines which requests a Filter can intercept.

| URL pattern | Meaning |
|---|---|
| `/*` | All requests in the web application |
| `/users/*` | Requests under the `/users` path |
| `/admin/*` | Requests under the `/admin` path |
| `/users` | Exact `/users` path |

For example, a Filter mapped to `/users/*` can match requests such as:

```text
/users
/users/123
/users/123/orders
```

The context path is not included in the Filter URL pattern. For an application deployed at `/javaservlet`, a browser request such as:

```text
/javaservlet/users/123
```

has the application-relative path `/users/123` for this mapping.

---

## 9. Multiple Filters matching the same path

Multiple Filters can be mapped to the same URL pattern.

For example:

```java
@WebFilter(urlPatterns = "/users/*")
public class LoggingFilter implements Filter {
    // ...
}
```

```java
@WebFilter(urlPatterns = "/users/*")
public class AuthenticationFilter implements Filter {
    // ...
}
```

Both Filters can participate in a request such as `/users/123`.

The Servlet container builds the chain from the applicable mappings.

### Ordering

When using `web.xml`, the order of the applicable `<filter-mapping>` declarations determines the order in which those Filters are invoked.

For example:

```xml
<filter-mapping>
    <filter-name>authenticationFilter</filter-name>
    <url-pattern>/users/*</url-pattern>
</filter-mapping>

<filter-mapping>
    <filter-name>loggingFilter</filter-name>
    <url-pattern>/users/*</url-pattern>
</filter-mapping>
```

For a request matching `/users/*`, the configured order is:

```text
AuthenticationFilter
        |
        v
LoggingFilter
        |
        v
Target Servlet
```

The order of `<filter>` declarations does not determine execution order. The mappings determine where Filters apply and their configured order.

Do not rely on annotation discovery order when deterministic ordering is required. For this learning project, `web.xml` is useful when we want to see Filter mappings and ordering together.

---

## 10. How Spring Security relates to Servlet Filters

At a high level, Spring Security uses the Servlet Filter infrastructure.

The important foundational points are:

- Spring Security integrates with the Servlet Filter mechanism.
- Its security processing occurs before the request reaches Spring MVC's `DispatcherServlet`.
- Security processing can stop a request before a controller executes.
- Spring Security provides its own filter-chain configuration and behavior.

Conceptual request flow:

```text
Client HTTP Request
        |
        v
Tomcat Servlet Container
        |
        v
Spring Security Filter infrastructure
        |
        v
DispatcherServlet
        |
        v
Spring MVC Controller
```

The detailed Spring Security architecture—including its security filter chain, authentication, authorization, and related components—is intentionally left for the Spring Security learning section.

---

## 11. Key takeaways

1. A Servlet Filter intercepts requests before they reach the target Servlet.
2. A Filter is conceptually similar to Express.js middleware.
3. `chain.doFilter()` passes control to the next element in the container-managed Filter chain.
4. The Servlet container determines which Filters apply and manages their execution.
5. A Filter can stop forward processing by not calling `chain.doFilter()`.
6. Previously invoked Filters can execute code after `chain.doFilter()` returns.
7. The same request and response objects are passed through the chain.
8. Filters can write to the response, but response commitment matters.
9. Filters can be registered with `@WebFilter` or `web.xml`.
10. `<filter-mapping>` declarations determine mapping order in `web.xml`; `<filter>` declarations define the Filter implementations.
11. Spring Security builds on the Servlet Filter infrastructure; its detailed internals will be studied separately.

---

## Scope note

This module covers the Servlet Filter fundamentals needed for understanding Spring MVC and Spring Security. A deeper study of the traditional Filter lifecycle and advanced Servlet Filter API behavior is intentionally out of scope for now.
