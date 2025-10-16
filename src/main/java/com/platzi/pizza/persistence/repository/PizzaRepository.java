package com.platzi.pizza.persistence.repository;

import com.platzi.pizza.persistence.entity.PizzaEntity;
import com.platzi.pizza.service.dto.UpdatePizzaPriceDto;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

//ListCrudRepository -> devuelve listas y no iterables
public interface PizzaRepository extends ListCrudRepository<PizzaEntity, Integer> {
    //Query method -> consultas especificas
    List<PizzaEntity> findAllByAvailableTrueOrderByPrice();
    //And o Or
    //ignore case para que no importe si es mayuscula o minuscula
    /*para asegurarnos que solo devuelva un elemento con esa consulta se cambia de
    * findAllByAvailableTrueAndNameIgnoreCase a findTopByAvailableTrueAndNameIgnoreCase o findFirstByAvailableTrueAndNameIgnoreCase
    * Tambien le ponemos poder optional por si no estamos seguros de que haya registro*/
    //PizzaEntity findAllByAvailableTrueAndNameIgnoreCase(String name);
    Optional<PizzaEntity> findFirstByAvailableTrueAndNameIgnoreCase(String name);
    //buscar pizzas que contengan los siguientes ingredientes
    List<PizzaEntity> findAllByAvailableTrueAndDescriptionContainingIgnoreCase(String description);
    //buscar pizzas que no contengan los siguientes ingredientes
    List<PizzaEntity> findAllByAvailableTrueAndDescriptionNotContainingIgnoreCase(String description);
    int countByVeganTrue();
    //Pizzas más baratas -> las 3 primeras disponibles y que el precio sea menor o igual a price
    //De igual manera se puede usar Greater -> mayor o igual al precio
    List<PizzaEntity> findTop3ByAvailableTrueAndPriceLessThanEqualOrderByPriceAsc(double price);

    //Para actualzizar el precio según el id

//    @Query(value = "UPDATE pizza " +
//            "SET price = :newPrice " +
//            "WHERE id_pizza = :idPizza", nativeQuery = true)
//    void updatePrice(@Param("idPizza") int idPizza, @Param("newPrice") double newPrice);

    //Usando Sring Expresion Language -> usamos un objeto completo como parámetro
    @Query(value = "UPDATE pizza " +
            "SET price = :#{#newPizzaPrice.newPrice} " +
            "WHERE id_pizza = :#{#newPizzaPrice.pizzaId}", nativeQuery = true)
    @Modifying //insert, delete, update -> si no solo será select
    void updatePrice(@Param("newPizzaPrice")UpdatePizzaPriceDto newPizzaPrice);
}
