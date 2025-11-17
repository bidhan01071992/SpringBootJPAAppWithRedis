package com.bidhan.SpringBootIntializer.controller;

import com.bidhan.SpringBootIntializer.dto.PersonDTO;
import com.bidhan.SpringBootIntializer.model.Person;
import com.bidhan.SpringBootIntializer.service.PersonService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Optional;

@RestController
@RequestMapping("/api/updatePerson")
public class UpdatePersonController {

    @Autowired
    PersonService personService;

    @PostMapping
    Person updatePerson(@RequestBody PersonDTO personDTO) {
        return personService.updatePerson(personDTO);
    }
}
