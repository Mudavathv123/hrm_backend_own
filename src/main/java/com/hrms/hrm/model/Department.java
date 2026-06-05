package com.hrms.hrm.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Department {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    private String name;

<<<<<<< HEAD
    @OneToMany(mappedBy = "department", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
=======
    @OneToMany(mappedBy = "department", cascade = CascadeType.ALL)
>>>>>>> 83beca042724ecfa7cdcd39ad918f9e08c5d9817
    @JsonManagedReference
    private List<Employee> employees;

}
