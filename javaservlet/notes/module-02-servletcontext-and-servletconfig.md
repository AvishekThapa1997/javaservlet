# Module 2 --- ServletContext and ServletConfig

## 1. What is ServletContext?

`ServletContext` represents the environment of one deployed web
application. The Servlet container creates and manages it.

All Servlets belonging to the same deployed web application can access
the same `ServletContext` instance.

For example, `UserServlet` and `OrderServlet` can both access
application-wide information through their `ServletContext` reference.

### Scope comparison

  ---------------------------------------------------------------------
  Object                             Scope
  ---------------------------------- ----------------------------------
  Servlet instance                   Typically shared across requests
                                     handled by that Servlet

  `HttpServletRequest`               One HTTP request

  `HttpServletResponse`              One HTTP response

  `ServletContext`                   One deployed web application

  `ServletConfig`                    One Servlet declaration
  ---------------------------------------------------------------------

If two independent web applications are deployed in the same Tomcat
instance, each application has its own `ServletContext`.

## 2. Accessing ServletContext

A Servlet can access its application's context using:

``` java
ServletContext context = getServletContext();
```

For example, one Servlet can set an application attribute:

``` java
ServletContext context = getServletContext();
context.setAttribute("appName", "Learning Application");
```

Another Servlet in the same web application can retrieve it:

``` java
ServletContext context = getServletContext();

String appName = (String) context.getAttribute("appName");
System.out.println(appName);
```

Both Servlets access the same context, so they can access the same
context attribute.

**Important:** Application-wide sharing does not automatically make
mutable objects thread-safe. Multiple request threads may access or
modify shared objects concurrently.

## 3. How Tomcat provides ServletContext

During deployment, Tomcat creates a `ServletContext` for the web
application.

For each Servlet declaration, the container also provides a
`ServletConfig`. During Servlet initialization, it passes that
configuration object to the Servlet's `init(ServletConfig)` method.

The Servlet can obtain the shared application context from its
configuration:

``` java
@Override
public void init(ServletConfig config) throws ServletException {
    ServletContext context = config.getServletContext();
}
```

When extending `GenericServlet` or `HttpServlet`, the Servlet can also
use the inherited convenience method:

``` java
ServletContext context = getServletContext();
```

## 4. ServletContext versus ServletConfig

  -----------------------------------------------------------------------
  Feature                 `ServletContext`        `ServletConfig`
  ----------------------- ----------------------- -----------------------
  Scope                   Application-level       Servlet-level

  Instances               One per deployed web    One per Servlet
                          application             declaration

  Managed by              Servlet container       Servlet container

  Purpose                 Application-wide        Configuration for an
                          information and         individual Servlet
                          configuration           

  Access                  `getServletContext()`   `getServletConfig()`
  -----------------------------------------------------------------------

A useful way to remember the distinction:

-   `ServletContext`: What belongs to the entire web application?
-   `ServletConfig`: What configuration belongs to this particular
    Servlet?

## 5. Servlet initialization parameters using web.xml

A Servlet-specific initialization parameter is declared inside that
Servlet's `<servlet>` element using `<init-param>`.

Example:

``` xml
<servlet>
    <servlet-name>users</servlet-name>
    <servlet-class>com.learning.UserServlet</servlet-class>

    <init-param>
        <param-name>pageSize</param-name>
        <param-value>20</param-value>
    </init-param>
</servlet>
```

Read it from the Servlet:

``` java
String pageSize = getServletConfig()
        .getInitParameter("pageSize");
```

The parameter belongs to that Servlet's configuration. Another Servlet
cannot retrieve it through its own `ServletConfig`.

## 6. Servlet initialization parameters using annotations

`@WebInitParam` can be used inside `@WebServlet` to declare
Servlet-specific initialization parameters without `web.xml`.

Example with multiple parameters:

``` java
@WebServlet(
    urlPatterns = "/users",
    initParams = {
        @WebInitParam(name = "pageSize", value = "20"),
        @WebInitParam(name = "maxPageSize", value = "100"),
        @WebInitParam(name = "defaultSort", value = "createdAt")
    }
)
public class UserServlet extends HttpServlet {

    @Override
    public void init() throws ServletException {
        ServletConfig config = getServletConfig();

        String pageSize = config.getInitParameter("pageSize");
        String maxPageSize = config.getInitParameter("maxPageSize");
        String defaultSort = config.getInitParameter("defaultSort");
    }
}
```

Useful methods:

``` java
// Read one parameter
config.getInitParameter("pageSize");

// Read all parameter names
Enumeration<String> names = config.getInitParameterNames();
```

Initialization parameter values are returned as `String` values.

## 7. Application-level initialization parameters using web.xml

An application-wide initialization parameter is declared directly inside
`<web-app>` using `<context-param>`:

``` xml
<context-param>
    <param-name>applicationName</param-name>
    <param-value>Learning Application</param-value>
</context-param>
```

Read it through `ServletContext`:

``` java
ServletContext context = getServletContext();

String appName = context.getInitParameter("applicationName");
```

This parameter is application-level, so Servlets in the same web
application can read it through their shared `ServletContext`.

## 8. Initialization parameter lookup: which object?

  -----------------------------------------------------------------------------
  Parameter type      Configuration       Read using
                      location            
  ------------------- ------------------- -------------------------------------
  Servlet-specific    `<init-param>` in a `ServletConfig.getInitParameter()`
                      `<servlet>`         
                      declaration         

  Servlet-specific    `@WebInitParam`     `ServletConfig.getInitParameter()`
                      inside              
                      `@WebServlet`       

  Application-wide    `<context-param>`   `ServletContext.getInitParameter()`
                      inside `<web-app>`  
  -----------------------------------------------------------------------------

The distinction is based on scope: Servlet-specific configuration
belongs to `ServletConfig`; application-wide configuration belongs to
`ServletContext`.

## 9. Initialization parameters versus attributes

These are different concepts:

-   `getInitParameter()` reads configuration values declared for a
    Servlet or web application.
-   `getAttribute()` reads an object stored at runtime in a Servlet or
    application context.

For example:

``` java
// Read configured application parameter
String appName = context.getInitParameter("applicationName");

// Read an object stored at runtime
Object sharedValue = context.getAttribute("sharedValue");
```

We have introduced this distinction; runtime context attributes will be
explored separately.

## 10. Configuration approach discussed

For simple Servlet-specific configuration in this learning project,
annotation-based configuration using `@WebServlet` and `@WebInitParam`
is a convenient choice.

It is still important to recognize and understand `web.xml`, because
existing Java web applications may use deployment-descriptor
configuration.
