\# E-Commerce Microservices Ecosystem



Bu proje, modern Java 21 ve Spring Boot 3 ekosistemi kullanılarak geliştirilmiş; ölçeklenebilir, olay güdümlü (Event-Driven) ve dağıtık bir E-Ticaret Backend mimarisidir.



Proje; Mikroservis tasarım desenlerini, Asenkron İletişimi (RabbitMQ), Dağıtık Güvenliği (OAuth2/JWT) ve Veritabanı Versiyonlamayı (Flyway) pratik etmek ve profesyonel, canlı ortama hazır (Production-Ready) bir altyapı sunmak amacıyla geliştirilmiştir.



---



\## Mimari Özellikler ve Tasarım Kararları



\* \*\*Mikroservis Mimarisi:\*\* Her servis kendi sorumluluğuna (Single Responsibility) ve izole veritabanına (Database per Service) sahiptir.

\* \*\*Olay Güdümlü Mimari (EDA):\*\* Servisler arası kritik olmayan işlemler (Fatura oluşturma, Loglama, Hata Denetimi) RabbitMQ üzerinden asenkron olaylarla yönetilir.

\* \*\*Merkezi Güvenlik:\*\* `auth-service` ile RSA imzalı JWT (RS256) üretimi sağlanır. Diğer servisler `common-security` modülü sayesinde bu token'ları doğrular.

\* \*\*Veritabanı Versiyonlama:\*\* Kritik servislerde (Auth, Customer, Product, Order) Flyway ile şema versiyon takibi ve veri bütünlüğü sağlanır.

\* \*\*Hata Toleransı:\*\* Servisler arası iletişimde hata durumlarına karşı "Token Relay" ve asenkron mesajlaşma ile dayanıklılık artırılmıştır.



---



\## Teknoloji Yığını



| Kategori | Teknolojiler |

| :--- | :--- |

| \*\*Dil \& Framework\*\* | Java 21, Spring Boot 3.2.4, Spring Cloud |

| \*\*Veritabanı\*\* | PostgreSQL (Her servis için ayrı şema) |

| \*\*Mesajlaşma\*\* | RabbitMQ (Topic Exchange \& Durable Queues) |

| \*\*Güvenlik\*\* | Spring Security, OAuth2 Resource Server, Nimbus JOSE-JWT |

| \*\*ORM \& Veri\*\* | Spring Data JPA, Hibernate |

| \*\*Araçlar\*\* | Docker, Docker Compose, Flyway, Lombok, OpenPDF, Maven |



---



\## Servisler ve Sorumlulukları



\*\*Auth Service (Port: 8090)\*\*

Kullanıcı kaydı, kimlik doğrulama ve JWT Token (Access \& Refresh) yönetimi.



\*\*Product Service (Port: 8083)\*\*

Ürün kataloğu, fiyatlandırma ve stok yönetimi.



\*\*Order Service (Port: 8082)\*\*

Sipariş süreçleri, senkron stok kontrolü ve fatura olaylarının tetiklenmesi.



\*\*Customer Service (Port: 8081)\*\*

Müşteri profili ve adres bilgileri yönetimi.



\*\*Invoice Service (Port: 8085)\*\*

Sipariş olaylarını dinler ve asenkron olarak PDF Fatura oluşturur.



\*\*Log Service\*\*

Sistem genelindeki önemli olayları RabbitMQ üzerinden dinler ve merkezi veritabanına kaydeder.



\*\*Error Audit Service\*\*

İş mantığı hatalarını (Business Exceptions) yakalar ve denetim için saklar.



---

# E-Commerce Microservices Ecosystem



This project is a scalable, \*\*Event-Driven\*\*, and distributed \*\*E-Commerce Backend\*\* architecture developed using the modern \*\*Java 21\*\* and \*\*Spring Boot 3\*\* ecosystem.



The project aims to demonstrate \*\*Microservices\*\* design patterns, \*\*Asynchronous Communication (RabbitMQ)\*\*, \*\*Distributed Security (OAuth2/JWT)\*\*, and \*\*Database Versioning (Flyway)\*\* within a professional, \*\*Production-Ready\*\* infrastructure.



\## 🏗️ Architectural Features \& Design Decisions



\* \*\*Microservices Architecture:\*\* Each service has its own responsibility (Single Responsibility) and an isolated database (\*\*Database per Service\*\* pattern).

\* \*\*Event-Driven Architecture (EDA):\*\* Non-critical inter-service operations (Invoice creation, Logging, Error Auditing) are managed asynchronously via \*\*RabbitMQ\*\*. This minimizes latency and reduces coupling.

\* \*\*Centralized Security:\*\* The `auth-service` generates RSA-signed \*\*JWTs (RS256)\*\*. Other services verify these tokens using the `common-security` module (OAuth2 Resource Server).

\* \*\*Database Versioning:\*\* Critical services (Auth, Customer, Product, Order) utilize \*\*Flyway\*\* for schema version tracking and data integrity.

\* \*\*Fault Tolerance:\*\* Resilience in inter-service communication is enhanced via \*\*Token Relay\*\* and asynchronous messaging strategies.

\* \*\*Service Discovery:\*\* Docker DNS Service Discovery is used for a simplified development environment (KISS principle).



\## 🛠️ Technology Stack



| Category | Technologies |

| :--- | :--- |

| \*\*Language \& Framework\*\* | Java 21, Spring Boot 3.2.4, Spring Cloud |

| \*\*Database\*\* | PostgreSQL (Separate schema for each service) |

| \*\*Messaging\*\* | RabbitMQ (Topic Exchange \& Durable Queues) |

| \*\*Security\*\* | Spring Security, OAuth2 Resource Server, Nimbus JOSE-JWT |

| \*\*ORM \& Data\*\* | Spring Data JPA, Hibernate |

| \*\*Tools\*\* | Docker, Docker Compose, Flyway, Lombok, OpenPDF, Maven |



\## 📦 Services and Responsibilities



| Service | Port | Description |

| :--- | :--- | :--- |

| \*\*Auth Service\*\* | `8090` | User registration, authentication, and JWT Token (Access \& Refresh) management. |

| \*\*Product Service\*\* | `8083` | Product catalog, pricing, and stock management. |

| \*\*Order Service\*\* | `8082` | Order processing, synchronous stock control, and triggering invoice events. |

| \*\*Customer Service\*\* | `8081` | Customer profile and address information management. |

| \*\*Invoice Service\*\* | `8085` | Listens to order events (`invoice.order.created.q`) and asynchronously generates \*\*PDF Invoices\*\*. |

| \*\*Log Service\*\* | `-` | Listens to critical system-wide events via RabbitMQ and saves them to a centralized database. |

| \*\*Error Audit Service\*\*| `-` | Captures business logic errors (Business Exceptions) and stores them for auditing purposes. |





