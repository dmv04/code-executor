# 🧠 CodeExecutor — Онлайн-платформа выполнения кода 

Онлайн-платформа, которая позволяет пользователям: 

    Писать и выполнять код на разных языках (Python, C++, Java и др.)
    Получать результаты выполнения асинхронно через очередь (RabbitMQ)
     
 
## 🛠️ Технологии 

* Spring Boot
	
* PostgreSQL
	
* Redis
	
* RabbitMQ
	
* Docker
	
* Thymeleaf

* Prometheus

* Grafana
	
* Swagger UI / SpringDoc

## Архитектура проекта
![alt text](umlScheme.png)
	
 
## 🚀 Как запустить проект 

    make build
    make run


Все необходимые команды присутствуют в Makefile

Убедитесь, что установлено: 

    Java 17+ 
    PostgreSQL 
    Redis 
    RabbitMQ 
    Docker 

## 📊 Метрики и документация:

[Prometheus](http://localhost:9090)

[Grafana](http://localhost:3000)  

[Swagger](http://localhost:8080/swagger-ui/index.html#/)