package com.bidhan.SpringBootIntializer.service;

import com.bidhan.SpringBootIntializer.dto.PersonDTO;
import com.bidhan.SpringBootIntializer.model.Person;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import com.bidhan.SpringBootIntializer.repository.PersonRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.util.List;
import java.util.Optional;

@Service
public class PersonService {

    @Autowired
    PersonRepository personRepository;

    public Person addNewPerson(PersonDTO personDTO) {
        Person person = Person.builder()
                .name(personDTO.getName())
                .email(personDTO.getEmail())
                .address(personDTO.getAddress())
                .age(personDTO.getAge())
                .build();
        return personRepository.save(person);
    }

    public List<Person> getAllPersons() {
        return  personRepository.findAll().stream().toList();
    }


    @Cacheable(value = "Person", key = "#id")
    public Optional<Person> getPerson(long id) {
        return personRepository.findById(id);
    }

    @Cacheable(value = "Person", key = "#email")
    public Optional<Person> getPersonByEmail(String email) {
        return personRepository.findByEmail(email);
    }

    @CachePut(value = "Person", key = "#personDTO.email")
    public Person updatePerson(PersonDTO personDTO) {
        Person person = personRepository.findByNameAndEmail(
                personDTO.getName(), personDTO.getEmail()
        ).orElseThrow(
                () -> new EntityNotFoundException("Person not found with name " + personDTO.getName() + "and email" + personDTO.getEmail())
        );
        if(personDTO.getName() != null) {
            person.setName(personDTO.getName());
        }
        if(personDTO.getAge() != null) {
            person.setAge(personDTO.getAge());
        }
        if(personDTO.getEmail() != null) {
            person.setEmail(personDTO.getEmail());
        }
        if(personDTO.getAddress() != null) {
            person.setAddress(personDTO.getAddress());
        }
        return personRepository.save(person);
    }

    @Transactional
    @CacheEvict(value = "Person", key = "#email")
    public void deletePerson(String email) {
        int deleted = personRepository.deleteByEmail(email);
        personRepository.flush(); // forces DB interaction
        System.out.println("Deleted rows: " + deleted);
        System.out.println("Exists after? " + personRepository.findByEmail(email).isPresent());
        if (deleted == 0) {
            throw new RuntimeException("Person not found with email: " + email);
        }
    }
}
