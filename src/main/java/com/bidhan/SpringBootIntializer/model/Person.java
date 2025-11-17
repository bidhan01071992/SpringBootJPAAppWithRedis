package com.bidhan.SpringBootIntializer.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "t_person")
public class Person {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    long personId;
    @Column(nullable = false)
    private String name;
    private Integer age;
    private String address;
    @Column(unique = true)
    private String email;
    @Version
    private long version;
}
