package br.com.horadefocar.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Inicializa a API REST de missões do HoraDeFocar. */
@SpringBootApplication
public class HoraDeFocarApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(HoraDeFocarApiApplication.class, args);
    }
}
