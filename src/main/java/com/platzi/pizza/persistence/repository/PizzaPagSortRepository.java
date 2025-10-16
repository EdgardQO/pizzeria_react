package com.platzi.pizza.persistence.repository;

import com.platzi.pizza.persistence.entity.PizzaEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.ListPagingAndSortingRepository;
//De la entidad Pizza y se pone el tipo de su PK
public interface PizzaPagSortRepository extends ListPagingAndSortingRepository<PizzaEntity, Integer> {
    //Ordenando la información paginada
    Page<PizzaEntity> findByAvailableTrue(Pageable pageable);
}
