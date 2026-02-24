package ru.rksp.Kondrya;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.amqp.rabbit.annotation.EnableRabbit;

@SpringBootApplication
@EnableRabbit
public class KondryaApplication {

    public static void main(String[] args) {
        SpringApplication.run(KondryaApplication.class, args);
    }
}
