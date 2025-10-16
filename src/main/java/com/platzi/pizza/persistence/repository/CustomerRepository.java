package com.platzi.pizza.persistence.repository;

import com.platzi.pizza.persistence.entity.CustomerEntity;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.data.repository.query.Param;

public interface CustomerRepository extends ListCrudRepository<CustomerEntity, String> {
    //usando @query -> JPQL y no query methods
    //El resultado se llama C
    //Se usa Entity en lugar de tabla
    @Query(value = "SELECT C FROM CustomerEntity C WHERE C.phoneNumber = :phone")
    CustomerEntity findByPhone(@Param("phone") String phone);
}
