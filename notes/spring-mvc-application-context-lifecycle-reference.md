# Spring MVC — Application Context Lifecycle

## 1. Overview

A traditional Spring MVC application can use two Spring application contexts:

- **Root `WebApplicationContext`** — typically contains application-level beans, such as services and repositories.
- **DispatcherServlet child `WebApplicationContext`** — typically contains web-layer beans, such as controllers, along with the Spring MVC infrastructure used to process HTTP requests.

These are separate Spring contexts with a parent-child relationship.

## 2. Root and child contexts

The project configures the two contexts through `WebAppInitializer`.

```java
// src/main/java/com/learning/config/WebAppInitializer.java
package com.learning.config;

import org.springframework.web.servlet.support.AbstractAnnotationConfigDispatcherServletInitializer;

public class WebAppInitializer
        extends AbstractAnnotationConfigDispatcherServletInitializer {
    @Override
    protected Class<?>[] getRootConfigClasses() {
        return new Class<?>[] { RootConfig.class };
    }

    @Override
    protected Class<?>[] getServletConfigClasses() {
        return new Class<?>[] { WebConfig.class };
    }

    @Override
    protected String[] getServletMappings() {
        return new String[] { "/" };
    }
}
```

- `getRootConfigClasses()` supplies configuration for the root context.
- `getServletConfigClasses()` supplies configuration for the DispatcherServlet child context.
- `getServletMappings()` maps the DispatcherServlet to `/`.

### 2.1 Root context: application / business layer

Our `RootConfig` scans the service package:

```java
// src/main/java/com/learning/config/RootConfig.java
@Configuration
@ComponentScan(basePackages = "com.learning.services")
public class RootConfig {
}
```

For example, `OrderService` is registered in this context. Services and repositories generally contain application or business responsibilities. They are not tied to handling a particular HTTP request.

### 2.2 Child context: web layer and Spring MVC infrastructure

Our `WebConfig` scans the controller package and enables Spring MVC:

```java
// src/main/java/com/learning/config/WebConfig.java
@Configuration
@EnableWebMvc
@ComponentScan(basePackages = "com.learning.controllers")
public class WebConfig {
}
```

This context contains two related kinds of components:

1. **Our web-layer beans**, such as `HomeController`. A controller receives and handles web requests, then coordinates with application services.
2. **Spring MVC infrastructure**, which is framework-provided machinery that helps the `DispatcherServlet` process requests.

Examples of Spring MVC infrastructure:

| Component | Responsibility |
|---|---|
| `HandlerMapping` | Finds the handler (for example, a controller method) that matches an incoming request. |
| `HandlerAdapter` | Invokes the selected handler. |
| `HttpMessageConverter` | Reads or writes HTTP message bodies, such as converting a Java object to JSON. |
| `ViewResolver` | Resolves a logical view name to a view when the application renders a view. |

These infrastructure components are not business services. They support the web request-processing workflow managed by Spring MVC.

`@EnableWebMvc` enables Spring MVC configuration and its infrastructure components in this context.

### 2.3 Relationship at a glance

```text
Root WebApplicationContext
    Application / business layer
    ├── OrderService
    └── Repository beans
              ▲
              │ Child can access parent beans
              │
DispatcherServlet child WebApplicationContext
    Web / presentation layer
    ├── HomeController
    ├── Other controllers
    └── Spring MVC infrastructure
        ├── HandlerMapping
        ├── HandlerAdapter
        ├── HttpMessageConverter
        └── ViewResolver
```

The child context is associated with the `DispatcherServlet`, so it holds the controllers and MVC infrastructure needed for web request handling. It can also use application beans from the root context.



## 2.4 What does “context” mean in Spring MVC?

A **context is a Spring-managed container that holds and manages the beans required by a particular part of the web application.**

In traditional Spring MVC, the common two-context arrangement has:

- A **Root `WebApplicationContext`** for application-wide components.
- A **DispatcherServlet `WebApplicationContext`** for the web components and MVC infrastructure associated with that servlet.

Both are `WebApplicationContext` instances. They are not two unrelated kinds of containers; they have different roles in a parent-child arrangement.

### Root `WebApplicationContext`

The Root `WebApplicationContext` is the parent Spring container. It commonly manages application-level beans such as:

- `OrderService`
- `PaymentService`
- `OrderRepository`
- `UserRepository`

These services and repositories represent business and data-access functionality that is generally not specific to one DispatcherServlet.

**Interview-ready definition:**

“The Root WebApplicationContext is the parent Spring container that manages application-wide beans, such as services and repositories. It is not associated with a particular DispatcherServlet.”

### DispatcherServlet `WebApplicationContext`

The DispatcherServlet's `WebApplicationContext` is a child Spring container associated with a particular DispatcherServlet. It commonly manages:

- Controllers, such as `OrderController` and `UserController`.
- Spring MVC infrastructure, such as `HandlerMapping`, `HandlerAdapter`, and `ViewResolver`.

These components support the handling of HTTP requests by that DispatcherServlet.

**Interview-ready definition:**

“The DispatcherServlet WebApplicationContext is a child Spring container associated with a particular DispatcherServlet. It manages web-layer beans, such as controllers, and the Spring MVC infrastructure required to process requests.”

### Example: an e-commerce application

```text
Root WebApplicationContext
    Application-wide components
    ├── OrderService
    ├── PaymentService
    ├── OrderRepository
    └── UserRepository
              ▲
              │ Child can access parent beans
              │
DispatcherServlet WebApplicationContext
    Web components for this servlet
    ├── OrderController
    ├── UserController
    └── Spring MVC infrastructure
        ├── HandlerMapping
        ├── HandlerAdapter
        └── ViewResolver
```

For example, `OrderController` can use `OrderService` because the child context can access beans in its parent.

### Important terminology

- `WebApplicationContext` is the Spring interface for an application context designed for a web application.
- “Root WebApplicationContext” is the conventional name for the parent context in this architecture. It is not a separate Java context type.
- The DispatcherServlet's context is also a `WebApplicationContext`; its role is that of a child context.

An application can also have multiple DispatcherServlets. Each can have its own child `WebApplicationContext`, while sharing the same root context.

**Memory aid:** Root means application-wide; DispatcherServlet child means servlet-specific web functionality.

## 3. Parent-child bean visibility

The child context can resolve beans from its own context and from its parent. The parent cannot resolve beans that exist only in the child.

In our experiment:

- `OrderService` was registered in the root context.
- `HomeController` was registered in the DispatcherServlet child context.
- Injecting `OrderService` into `HomeController` worked.
- Attempting to inject a child-context controller-side bean into a root-context service failed during startup.

This is why services and repositories are commonly placed in the root context, while controllers and web-specific components are placed in the DispatcherServlet context.

A two-context arrangement is common, but it is not mandatory for every Spring MVC application.

## 4. Spring context lifecycle events

Spring publishes lifecycle events that listeners can observe.

| Spring event | Meaning |
|---|---|
| `ContextRefreshedEvent` | The associated `ApplicationContext` has been initialized or refreshed. |
| `ContextClosedEvent` | The associated `ApplicationContext` is being closed. |

These are Spring events. They are not Servlet lifecycle callbacks.

### 4.1 Listening for context shutdown

The following bean listens for the shutdown event of the context in which it is registered.

```java
@Bean
public ApplicationListener<ContextClosedEvent> onContextClose() {
    return event -> {
        System.out.println(
            "Context Closing: "
                + event.getApplicationContext().getDisplayName()
        );
    };
}
```

Required imports:

```java
import org.springframework.context.ApplicationListener;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.context.annotation.Bean;
```

Registering this bean in `WebConfig` observes the child context. Registering an equivalent listener in `RootConfig` observes the root context.

### 4.2 Observed output

In our Tomcat experiment, stopping the application produced these messages:

```text
Context Closing: WebApplicationContext for namespace 'dispatcher-servlet'
Context Closing: Root WebApplicationContext
```

This confirmed that both contexts published their own `ContextClosedEvent`.

The observed output order is specific to this run and configuration. Do not assume that the same order is guaranteed in every deployment.

## 5. Spring events vs Servlet lifecycle callbacks

These mechanisms belong to different frameworks and describe different lifecycle boundaries.

| Spring lifecycle | Servlet lifecycle |
|---|---|
| `ContextRefreshedEvent` | `ServletContextListener.contextInitialized()` |
| `ContextClosedEvent` | `ServletContextListener.contextDestroyed()` |

A Spring context event reports a lifecycle transition of a Spring `ApplicationContext`. A Servlet listener callback reports a lifecycle transition of the web application's `ServletContext`.

They are related because Spring runs inside the Servlet application, but they are not interchangeable.

## 6. Lifecycle ownership

- **Tomcat / Servlet container** manages the web application and Servlet lifecycle.
- **Spring** manages its `ApplicationContext` instances and publishes Spring context events.
- The DispatcherServlet is a Servlet registered with the container.
- Its child `WebApplicationContext` is a Spring context associated with that DispatcherServlet.

In this project, `AbstractAnnotationConfigDispatcherServletInitializer` provides the integration that sets up the root context and DispatcherServlet child context.

## 7. What we verified hands-on

- The application has a root context and a DispatcherServlet child context.
- A child-context controller can inject a service from the root context.
- The reverse dependency—from a root bean to a child-only bean—failed.
- A listener registered in `WebConfig` received the child context's `ContextClosedEvent`.
- A listener registered in `RootConfig` received the root context's `ContextClosedEvent`.
- Stopping Tomcat caused both context shutdown events to be observed.

## 8. Next topic

**HandlerAdapter**

Next, we will investigate the problem `HandlerAdapter` solves, inspect the adapters registered in the application, and trace how `DispatcherServlet` uses an adapter to invoke a controller handler.
