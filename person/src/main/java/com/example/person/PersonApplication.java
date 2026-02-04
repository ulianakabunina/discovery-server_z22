package com.example.person;

import com.example.person.model.Person;
import com.example.person.repository.PersonRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.time.LocalDate;

@SpringBootApplication
public class PersonApplication {
    public static void main(String[] args) {
        SpringApplication.run(PersonApplication.class, args);
    }

    @Bean
    CommandLineRunner initPersons(PersonRepository repository) {
        return args -> {
            // очищаем, чтобы при каждом старте не дублировались данные
            repository.deleteAll();

            repository.save(new Person(
                    "Alice",
                    "M",
                    "Johnson",
                    LocalDate.of(1990, 5, 15),
                    "Berlin"
            ));

            repository.save(new Person(
                    "Bob",
                    "K",
                    "Smith",
                    LocalDate.of(1985, 8, 22),
                    "Paris"
            ));

            repository.save(new Person(
                    "Charlie",
                    "J",
                    "Brown",
                    LocalDate.of(1995, 3, 10),
                    "Moscow"
            ));

            // Добавляем дополнительные тестовые данные
            repository.save(new Person(
                    "Иван",
                    "Иванович",
                    "Иванов",
                    LocalDate.of(1990, 7, 15),
                    "Moscow"
            ));

            repository.save(new Person(
                    "Мария",
                    "Петровна",
                    "Сидорова",
                    LocalDate.of(1995, 3, 20),
                    "Saint Petersburg"
            ));
        };
    }
}