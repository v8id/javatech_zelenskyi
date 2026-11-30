# Java Technologies — Наскрізний проєкт

- **Студент:** Зеленський Богдан
- **Група:** КІ-23-1
- **Варіант:** 28
- **Тема проєкту:** Система контролю доступності Web/API-сервісів
- **Середовище розробки:** Windows, Microsoft OpenJDK 25 LTS, IntelliJ IDEA, Maven, Git/GitHub

## Реалізовані можливості
- **ЛР1 (`lab01-complete`):** Базова доменна модель (`ServiceEndpoint`, `EndpointStatus`, `ProcessingResult`), приклади роботи з потоками (`Thread`/`Runnable`), дослідження стану гонитви та синхронізації (`UnsafeCounter`, `SynchronizedCounter`, `AtomicCounter`), робота з `ExecutorService`/`Future` та багатопотокова обробка 30 сервісів у режимах Sequential, Fixed Thread Pool та Virtual Threads.
- **ЛР2 (`lab02-complete`):** Веб-застосунок на базі Jakarta Servlet 6.1 та Eclipse Jetty 12.1 (`HelloServlet`, `ServiceEndpointServlet`), конфігурація дескриптора `web.xml`, обробка HTTP GET/POST запитів за схемою Post/Redirect/Get, фільтрація списку сервісів за query-параметром `status`, валідація вхідних даних з кодом відповіді `400 Bad Request`, потокобезпечне сховище у пам'яті (`CopyOnWriteArrayList`, `AtomicLong`), передача одноразових сповіщень через `HttpSession` та пакування у WAR-архів.
- **ЛР3 (`lab03-complete`):** REST API на базі Spring Boot 4.1.1 та Spring MVC із вбудованим сервером Tomcat (`JavaTechApplication`, `HelloController`, `ServiceEndpointController`), трирівнева архітектура Controller-Service-Repository із впровадженням залежностей через конструктор, DTO `ServiceEndpointRequest`, повний набір CRUD-операцій (GET, POST, PUT, DELETE) із поверненням JSON та HTTP-статусів 200, 201, 204, 400, 404, потокобезпечне сховище на базі `ConcurrentHashMap` і `AtomicLong` та збірка у виконуваний JAR-архів.
- **ЛР4 (`lab04-complete`):** Робота з реляційною базою даних H2 (файловий режим) за допомогою Jakarta Persistence 3.2, Hibernate ORM та Spring Data JPA (`ServiceEndpoint`, `HealthCheck`, `DataInitializer`), похідні методи запитів (derived query methods), зв’язок `@ManyToOne` із зовнішнім ключем `endpoint_id`, управління транзакціями через `@Transactional`, збереження даних між перезапусками застосунку та робота з H2 Web Console.