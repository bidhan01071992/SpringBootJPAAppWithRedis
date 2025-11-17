package com.bidhan.SpringBootIntializer.controller;

import com.bidhan.SpringBootIntializer.dto.PersonDTO;
import com.bidhan.SpringBootIntializer.service.PersonService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/deletePerson")
public class DeletePersonController {

    @Autowired
    PersonService personService;

    @DeleteMapping
    ResponseEntity<?> deletePerson(@RequestParam String email) {
        personService.deletePerson(email);
        return ResponseEntity.noContent().build();
    }
}
