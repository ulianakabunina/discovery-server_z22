package com.example.person.controller;

import com.example.person.model.Person;
import com.example.person.model.Weather;
import com.example.person.repository.PersonRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@RestController
@RequestMapping("/person")
@RequiredArgsConstructor
public class PersonController {

    private final PersonRepository repository;
    private final RestTemplate restTemplate;

    @GetMapping
    public ResponseEntity<List<Person>> getAllPersons() {
        Iterable<Person> persons = repository.findAll();
        List<Person> personList = StreamSupport.stream(persons.spliterator(), false)
                .collect(Collectors.toList());
        return ResponseEntity.ok(personList);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Person> getPersonById(@PathVariable Integer id) {
        Optional<Person> person = repository.findById(id);
        return person.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Поиск по имени (firstname)
    @GetMapping("/search/firstname")
    public ResponseEntity<List<Person>> getPersonsByFirstname(@RequestParam String firstname) {
        Iterable<Person> allPersons = repository.findAll();
        List<Person> filteredPersons = StreamSupport.stream(allPersons.spliterator(), false)
                .filter(person -> person.getFirstname().equalsIgnoreCase(firstname))
                .collect(Collectors.toList());

        if (filteredPersons.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(filteredPersons);
    }

    // Поиск по фамилии (lastname)
    @GetMapping("/search/lastname")
    public ResponseEntity<List<Person>> getPersonsByLastname(@RequestParam String lastname) {
        Iterable<Person> allPersons = repository.findAll();
        List<Person> filteredPersons = StreamSupport.stream(allPersons.spliterator(), false)
                .filter(person -> person.getLastname().equalsIgnoreCase(lastname))
                .collect(Collectors.toList());

        if (filteredPersons.isEmpty()) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(filteredPersons);
    }

    @PostMapping
    public ResponseEntity<Person> createPerson(@RequestBody Person person) {
        try {
            Person savedPerson = repository.save(person);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedPerson);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<Person> updatePerson(
            @PathVariable Integer id,
            @RequestBody Person updatedPerson) {

        Optional<Person> existingPersonOpt = repository.findById(id);
        if (existingPersonOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Person existingPerson = existingPersonOpt.get();
        existingPerson.setFirstname(updatedPerson.getFirstname());
        existingPerson.setSurname(updatedPerson.getSurname());
        existingPerson.setLastname(updatedPerson.getLastname());
        existingPerson.setBirthday(updatedPerson.getBirthday());
        existingPerson.setLocation(updatedPerson.getLocation());

        Person savedPerson = repository.save(existingPerson);
        return ResponseEntity.ok(savedPerson);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePersonById(@PathVariable Integer id) {
        if (!repository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        repository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/weather")
    public ResponseEntity<Weather> getWeatherForPerson(@PathVariable Integer id) {
        Optional<Person> personOpt = repository.findById(id);
        if (personOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Person person = personOpt.get();
        String locationName = person.getLocation();

        try {
            String url = String.format("http://location/location/weather?name=%s", locationName);
            Weather weather = restTemplate.getForObject(url, Weather.class);

            if (weather == null) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok(weather);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
        }
    }

    // Поиск погоды по имени человека
    @GetMapping("/weather/search")
    public ResponseEntity<Weather> getWeatherForPersonByFirstname(@RequestParam String firstname) {
        Iterable<Person> allPersons = repository.findAll();
        Optional<Person> personOpt = StreamSupport.stream(allPersons.spliterator(), false)
                .filter(person -> person.getFirstname().equalsIgnoreCase(firstname))
                .findFirst();

        if (personOpt.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Person person = personOpt.get();
        String locationName = person.getLocation();

        try {
            String url = String.format("http://location/location/weather?name=%s", locationName);
            Weather weather = restTemplate.getForObject(url, Weather.class);

            if (weather == null) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok(weather);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
        }
    }
}