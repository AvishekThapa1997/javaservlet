# Module 4 — RequestDispatcher

## Learning objective

Understand how a Servlet can dispatch a request to another server-side resource, and distinguish `forward()`, `include()`, and HTTP redirects.

The focus is on the fundamentals needed to understand Spring MVC—not on extensive traditional Servlet API practice.

---

## 1. What is RequestDispatcher?

`RequestDispatcher` is an interface in the Servlet API that allows a Servlet to dispatch a request to another server-side resource within the same web application.

It supports two main operations:

- `forward()` — transfers request processing to another resource.
- `include()` — includes another resource's output in the current response.

A destination can be a JSP, another Servlet, an HTML resource, or another server-side web resource. It is not limited to JSP files.

---

## 2. `forward()`

`forward()` transfers request processing from the current resource to another resource on the server.

Example:

**File:** `src/main/java/com/learning/UserServlet.java`

```java
request.getRequestDispatcher("/users.jsp")
       .forward(request, response);
```

Conceptual flow:

```text
Browser
   |
   | GET /users
   v
UserServlet
   |
   | RequestDispatcher.forward()
   v
users.jsp
   |
   v
Response to Browser
```

The browser does not make another HTTP request. The server internally transfers processing to the destination resource.

### Important characteristics

- The browser URL does not change.
- No new HTTP request is made.
- The same request and response objects are passed to the destination.
- Request attributes set before forwarding remain available to the destination.
- The destination resource takes over request processing.
- The original Servlet does not continue executing statements after the `forward()` call during normal successful forwarding.

### Sharing data through request attributes

**UserServlet.java**

```java
request.setAttribute("user", user);

request.getRequestDispatcher("/users.jsp")
       .forward(request, response);
```

**users.jsp**

```jsp
<%
    User user = (User) request.getAttribute("user");
%>

<h2>Welcome, <%= user.getName() %></h2>
```

The JSP can access the same `user` object because the request is forwarded using the same request object.

### What happens to response content written before forwarding?

Request and response are separate objects:

- The request carries information such as attributes and parameters.
- The response carries content being sent back to the browser.

The Servlet API specifies that forwarding clears the uncommitted response buffer before dispatching to the destination.

For example:

```java
response.getWriter().println("Hello from UserServlet");

request.getRequestDispatcher("/users.jsp")
       .forward(request, response);
```

The earlier uncommitted response content is cleared. The destination resource generates the response.

If the response has already been committed, `forward()` throws an `IllegalStateException`.

**Important:** Forwarding preserves request attributes; it does not preserve previously written, uncommitted response-body content.

---

## 3. `forward()` can target resources other than JSP

For example, `UserServlet` can forward to another Servlet:

**File:** `src/main/java/com/learning/UserServlet.java`

```java
request.setAttribute("userId", 101);

RequestDispatcher dispatcher =
        request.getRequestDispatcher("/profile");

dispatcher.forward(request, response);
```

The request is internally forwarded to the resource mapped to `/profile`, which could be another Servlet.

The same mechanism can dispatch to a JSP or another supported server-side resource.

Even when forwarding from one Servlet to another:

- No new browser request is made.
- The browser URL remains unchanged.
- The same request object is passed along.
- Request attributes remain available.

---

## 4. `include()`

Unlike `forward()`, which transfers request processing, `include()` includes another resource's output in the current response.

A common conceptual example is a page composed of:

- A header
- The main page content
- A footer

A Servlet can include another resource's output rather than generating all the content itself.

Example:

**File:** `src/main/java/com/learning/HomeServlet.java`

```java
@Override
protected void doGet(
        HttpServletRequest request,
        HttpServletResponse response
) throws IOException, ServletException {

    PrintWriter writer = response.getWriter();

    writer.println("<h1>Home Page</h1>");

    request.getRequestDispatcher("/footer.jsp")
           .include(request, response);
}
```

**File:** `src/main/webapp/footer.jsp`

```jsp
<footer>
    Copyright 2026
</footer>
```

The included resource's output becomes part of the current response.

### Execution order

Suppose `HomeServlet` writes:

```java
writer.println("A");

request.getRequestDispatcher("/footer.jsp")
       .include(request, response);

writer.println("C");
```

And `footer.jsp` writes:

```jsp
B
```

The final response contains:

```text
A
B
C
```

Execution happens in this order:

1. `HomeServlet` writes `A`.
2. `include()` invokes `footer.jsp`, which writes `B`.
3. Control returns to `HomeServlet`.
4. `HomeServlet` writes `C`.

The included resource's output is inserted at the point where `include()` is called, and the original resource continues execution afterward.

### Important characteristics

- The original resource continues executing after `include()` returns.
- The included resource contributes output to the current response.
- Existing response content is not cleared by `include()`.
- The same request and response objects are used.
- No new browser HTTP request is made.

---

## 5. `forward()` vs `include()`

| `forward()` | `include()` |
|---|---|
| Transfers request processing to another resource | Includes another resource's output |
| Destination takes over processing | Original resource continues after inclusion |
| Clears the uncommitted response buffer before forwarding | Does not clear existing response content |
| Original Servlet does not continue after a successful forward | Original Servlet continues after `include()` returns |
| Same request is passed to the destination | Same request is passed to the included resource |

Both operations happen server-side. Neither requires the browser to make another HTTP request.

---

## 6. `forward()` vs HTTP redirect

`forward()` and HTTP redirect can appear similar from the user's perspective, but their mechanisms are different.

### Server-side forward

```java
RequestDispatcher dispatcher =
        request.getRequestDispatcher("/users.jsp");

dispatcher.forward(request, response);
```

Flow:

1. Browser sends a request to `UserServlet`.
2. `UserServlet` forwards internally to `users.jsp`.
3. `users.jsp` generates the response.
4. Browser receives the response.

The browser does not make another request, and its URL remains unchanged.

### HTTP redirect

```java
response.sendRedirect("/javaservlet/users.jsp");
```

Flow:

1. Browser sends a request to `UserServlet`.
2. Server responds with a redirect status, typically HTTP 302.
3. Browser receives the redirect response.
4. Browser makes a new HTTP request to the destination.
5. Server processes the new request and returns a response.

The browser URL changes to the redirected URL.

### Comparison

| Feature | Forward | Redirect |
|---|---|---|
| Mechanism | Server-side | Client-side |
| New HTTP request | No | Yes |
| Browser URL changes | No | Yes |
| Request attributes | Preserved | Not automatically preserved |
| Request processing | Same request | New request |
| External destination | No; dispatches within the same web application | Can redirect to an external URL |

### Remember

- `forward()` — internal server-side transfer; browser URL unchanged.
- `redirect()` — browser makes a new request; browser URL changes.

---

## 7. Practical relevance in modern Spring Boot applications

The concepts remain useful, but their direct usage varies.

| Concept | Practical usage discussed |
|---|---|
| `RequestDispatcher.forward()` | Occasional direct use; useful for understanding Servlet internals and legacy MVC applications |
| `RequestDispatcher.include()` | Rare direct use; associated with older JSP-based page composition |
| `sendRedirect()` | Common browser behavior, such as redirecting after login, logout, or other operations |
| Request attributes | Useful for sharing data within the same request |
| Spring MVC view resolution | Commonly used instead of manually forwarding to JSP resources |

For example, in Spring MVC, a controller can return a view name:

```java
@GetMapping("/users")
public String users() {
    return "users";
}
```

Spring MVC handles view resolution and rendering. In ordinary Spring Boot controller development, you generally do not manually use `RequestDispatcher` for this.

Modern applications may use template layouts (for example, with Thymeleaf) or frontend component composition instead of manually including JSP resources.

### Learning priority

For our current objective, understand these fundamentals:

1. `forward()` — server-side transfer.
2. `include()` — include another resource's output.
3. `redirect()` — browser initiates a new request.
4. Request attributes — share data within the same request.

There is no need to spend extensive time practising the traditional `RequestDispatcher` API.

---

## 8. Key takeaways

1. `RequestDispatcher` dispatches requests to server-side resources within the same web application.
2. It is not limited to JSP files; it can dispatch to another Servlet or another supported resource.
3. `forward()` transfers request processing internally.
4. `include()` inserts another resource's output into the current response.
5. Neither `forward()` nor `include()` makes the browser issue a new HTTP request.
6. The browser URL remains unchanged during forwarding and inclusion.
7. Forwarding preserves request attributes because the same request object is passed.
8. Forwarding clears uncommitted response-buffer content; forwarding after the response is committed causes `IllegalStateException`.
9. Inclusion does not clear existing response content, and the original resource continues after the included resource returns.
10. A redirect is different: the browser receives a redirect response and makes a new request.

---

## Scope note

This module covers the `RequestDispatcher` fundamentals discussed for understanding Servlet behavior and Spring MVC. Advanced dispatching details and extensive JSP/Servlet implementation practice are intentionally out of scope.
