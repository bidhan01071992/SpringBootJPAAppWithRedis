package com.bidhan.SpringBootIntializer.controller;

import com.bidhan.SpringBootIntializer.dto.PersonDTO;
import com.bidhan.SpringBootIntializer.model.Person;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.bidhan.SpringBootIntializer.service.PersonService;

@RestController
@RequestMapping("/api/newPerson")
public class AddPersonController {

    @Autowired
    PersonService personService;


    @PostMapping
    Person addNewPerson(@RequestBody PersonDTO personDTO) {
        return personService.addNewPerson(personDTO);
    }
}
