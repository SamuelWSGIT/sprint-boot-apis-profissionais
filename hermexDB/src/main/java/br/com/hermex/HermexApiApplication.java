package br.com.hermex;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Inicializa a API REST da locadora Hermex. */
@SpringBootApplication
public class HermexApiApplication {
    public static void main(String[] args) {
        SpringApplication.run(HermexApiApplication.class, args);
    }
}
