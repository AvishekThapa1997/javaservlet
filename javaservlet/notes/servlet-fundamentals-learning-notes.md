# Servlet Fundamentals --- Module 1 Notes

## Learning objective

Understand the Servlet infrastructure that Spring MVC is built on. The
focus is on how the Servlet container works, not on becoming a
traditional Servlet API developer.

## 1. What is a Servlet?

A Servlet is a Java component managed by a Servlet container. It handles
matching requests and participates in producing responses.

Tomcat acts as both a web server and a Servlet container. As the Servlet
container, it manages Servlet instances, their lifecycle, URL mappings,
and request dispatching.

## 2. How Tomcat receives a request and invokes a Servlet

This is an important part of the request lifecycle.

A Servlet is **not created for every incoming request**. The Servlet is
the Java component (an instance of a Servlet class) that Tomcat manages
to handle requests matching its URL mapping.

For example, suppose the application has:

``` java
@WebServlet("/users")
public class UserServlet extends HttpServlet {
    // ...
}
```

When a request arrives at:

``` text
http://localhost:3030/javaservlet/users
```

Tomcat follows this simplified flow:

1.  **Tomcat receives the HTTP request.**
2.  **Tomcat identifies the web application** using the context path
    (`/javaservlet`).
3.  **Tomcat resolves the Servlet mapping** for the path within that
    application (`/users`), identifying `UserServlet`.
4.  **Tomcat ensures that the target Servlet is initialized.** With the
    default lazy initialization, if this Servlet has not yet been
    initialized, Tomcat creates its instance and calls `init()`. A
    Servlet configured for eager initialization can be initialized
    during application startup instead.
5.  **Tomcat creates request-specific objects:** `HttpServletRequest`
    and `HttpServletResponse`.
6.  **Tomcat invokes the Servlet's `service()` method**, passing those
    two objects.
7.  For an `HttpServlet`, its `service()` implementation dispatches the
    request to the appropriate method, such as `doGet()` or `doPost()`.

For subsequent requests matching the same mapping, Tomcat normally
reuses the already-initialized Servlet instance. It creates new request
and response objects for each request; it does not create and initialize
a new Servlet for every request.

### Keep these three things distinct

-   **Servlet instance:** the Java component that handles requests
    mapped to it. It is typically reused across requests.
-   **`HttpServletRequest`:** the Java representation of one incoming
    HTTP request.
-   **`HttpServletResponse`:** the Java representation of the response
    for that request.

In short: **Tomcat receives a request, identifies the application,
resolves the URL mapping, ensures the mapped Servlet is initialized,
creates request/response objects, and invokes the Servlet.**

## 3. Servlet lifecycle

The container manages the lifecycle of each Servlet instance.

1.  **Instantiation:** the container creates the Servlet object.
2.  **Initialization:** the container invokes `init()`.
3.  **Request handling:** the container invokes `service()` for incoming
    requests.
4.  **Destruction:** the container invokes `destroy()` when taking the
    initialized instance out of service.

### `init()`

-   Called after the Servlet instance is created.
-   Called once per Servlet instance after successful initialization.
-   Not called for every incoming request.
-   By default, initialization is generally lazy: the Servlet is
    initialized when it is first needed. Eager initialization can be
    configured.

### `service()`

-   The container invokes `service()` to process a request.
-   `HttpServlet` provides HTTP-method dispatching: its `service()`
    implementation routes requests to methods such as `doGet()` and
    `doPost()`.
-   Application Servlets normally override the relevant `doX()` method
    rather than overriding `service()`.

### `destroy()`

-   Called when the container takes an initialized Servlet instance out
    of service, for example during application undeployment or container
    shutdown.
-   It is not called after every request.
-   It gives the Servlet an opportunity to release resources it owns.
-   Each initialized Servlet instance being taken out of service
    receives its own `destroy()` invocation.

### Lifecycle diagram

``` text
Tomcat creates Servlet instance
              |
              v
           init()             once per instance
              |
              v
      service()                for incoming requests
              |
              v
          destroy()            when taken out of service
```

The same Servlet instance is typically reused for multiple requests.
Multiple request threads may invoke methods on that same instance
concurrently, so mutable instance fields need careful handling.

## 4. Servlet types

We examined three ways to define a Servlet.

### Implementing `Servlet` directly

``` java
public class ServletExample implements Servlet {
    // Implement the Servlet interface methods.
}
```

This requires implementing the lifecycle and request-handling methods
declared by the `Servlet` interface.

### Extending `GenericServlet`

``` java
public class GenericServletExample extends GenericServlet {
    @Override
    public void service(ServletRequest request, ServletResponse response) {
        // Handle the request.
    }
}
```

`GenericServlet` is a protocol-independent implementation of the Servlet
interface. It provides common lifecycle behaviour and leaves `service()`
for the subclass to implement.

### Extending `HttpServlet`

``` java
public class HttpServletExample extends HttpServlet {
    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response) {
        // Handle an HTTP GET request.
    }
}
```

`HttpServlet` specializes Servlet handling for HTTP and dispatches
requests to methods such as `doGet()` and `doPost()`.

A no-argument `init()` override in `GenericServlet` or `HttpServlet` is
called through the inherited `init(ServletConfig)` implementation.

## 5. Servlet URL mapping and registration

Tomcat needs to know which Servlet should handle a request path. The
mapping can be declared using annotations or `web.xml`.

### Annotation-based mapping

``` java
@WebServlet("/users")
public class UserServlet extends HttpServlet {
}
```

During application deployment, Tomcat discovers Servlet annotations in
the deployed application and registers the mappings, unless annotation
discovery has been disabled by deployment configuration.

### `web.xml` mapping

``` xml
<servlet>
    <servlet-name>userServlet</servlet-name>
    <servlet-class>com.learning.UserServlet</servlet-class>
</servlet>

<servlet-mapping>
    <servlet-name>userServlet</servlet-name>
    <url-pattern>/users</url-pattern>
</servlet-mapping>
```

The deployment descriptor explicitly associates a Servlet declaration
with a URL pattern.

### Exact mapping and path mapping

  Mapping      Meaning
  ------------ ------------------------------------------
  `/users`     Exact path mapping
  `/users/*`   Matches `/users` and paths underneath it

Query parameters are not part of the path used for Servlet mapping.
Therefore, `/users?a=10&b=10` still matches `/users`.

For a mapping such as `/users/*`, a request to `/users/123/orders/` is
handled by the Servlet mapped to `/users/*`. Tomcat does not split the
path and route the trailing `/orders/` to a separate `/orders` Servlet.

## 6. Context path and request path

Consider this URL:

``` text
http://localhost:3030/javaservlet/users/123/orders/
```

  Part                          Value
  ----------------------------- ----------------------------------
  Context path                  `/javaservlet`
  Request URI                   `/javaservlet/users/123/orders/`
  Path within the application   `/users/123/orders/`

The context path identifies the web application. Servlet URL mappings
are evaluated relative to that application.

For a Servlet mapped to `/users/*`, the request methods commonly expose:

``` java
request.getContextPath();  // /javaservlet
request.getRequestURI();   // /javaservlet/users/123/orders/
request.getServletPath();  // /users
request.getPathInfo();     // /123/orders/
```

These values correspond to the example URL and mapping above.

## 7. Request and response --- conceptual understanding

-   `HttpServletRequest` represents the incoming HTTP request and
    exposes information sent by the client.
-   `HttpServletResponse` represents the outgoing HTTP response.
-   Tomcat creates request-specific request and response objects and
    passes them to the Servlet's request-processing method.

For this learning goal, understanding their roles is sufficient. We are
not studying the full request/response API or practising manual API
response construction.

## 8. Hands-on observations from the project

The learning project is a Maven WAR application deployed to Tomcat.

The project contains these Servlet examples:

  ---------------------------------------------------------------------------------
  Class                     Servlet type            Registration
  ------------------------- ----------------------- -------------------------------
  `ServletExample`          Implements `Servlet`    `@WebServlet("/servlet")`
                            directly                

  `HttpServletExample`      Extends `HttpServlet`   `@WebServlet("/httpservlet")`

  `GenericServletExample`   Extends                 `web.xml`
                            `GenericServlet`        
  ---------------------------------------------------------------------------------

Other observations:

-   A Servlet can be registered using `@WebServlet` or `web.xml`.
-   `GenericServlet` and `HttpServlet` provide lifecycle implementations
    that subclasses can extend.
-   All three Servlet examples had their `init()` methods invoked, and
    their `destroy()` methods were implemented.
-   The initial test showing only one `destroy()` message was caused by
    testing an older deployed WAR. After identifying that the latest WAR
    had not been deployed, the issue was understood as a
    deployment-version mismatch, not an error in the `destroy()`
    implementations.
-   A source-code change is not automatically reflected in the running
    Tomcat application. The updated code must be compiled,
    packaged/deployed as appropriate, and the running application must
    use the updated artifact.
