package com.bidhan.SpringBootIntializer.controller;

import com.bidhan.SpringBootIntializer.model.Person;
import com.bidhan.SpringBootIntializer.service.PersonService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController

public class GetPersonsController {
    @Autowired
    PersonService personService;
    @GetMapping
    @RequestMapping("api/getAllPersons")
    List<Person> getAllPersons() {
        return personService.getAllPersons();
    }

    @GetMapping
    @RequestMapping("api/getPerson")
    Optional<Person> getPerson(@RequestParam Map<String, String> params) {
        if (params.containsKey("id")) {
            return personService.getPerson(Long.parseLong(params.get("id")));
        } else if (params.containsKey("email")) {
            return personService.getPersonByEmail(params.get("email"));
        }
        return Optional.empty();
    }

    @GetMapping
    @RequestMapping("api/getPersonByEmail")
    Optional<Person> getPersonByEmail(@RequestParam String email) {
        return personService.getPersonByEmail(email);
    }
}
