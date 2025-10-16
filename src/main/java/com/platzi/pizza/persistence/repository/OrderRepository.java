package com.platzi.pizza.persistence.repository;

import com.platzi.pizza.persistence.entity.OrderEntity;
import com.platzi.pizza.persistence.projection.OrderSummary;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.query.Procedure;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface OrderRepository extends ListCrudRepository<OrderEntity, Integer> {
    List<OrderEntity> findAllByDateAfter(LocalDateTime date);
    List<OrderEntity> findAllByMethodIn(List<String> methods);

    //SQL nativo
    @Query(value = "SELECT * FROM pizza_order WHERE id_customer = :id", nativeQuery = true)
    List<OrderEntity> findCustomerOrders(@Param("id") String idCustomer);
    //se pone el AS (mismo nombre que en OrderSummary pero sin el get)
    //el WHERE po.id_order = :orderId era WHERE po.id_order = 1 en el postgresql para hacer la prueba
    @Query(value = "SELECT po.id_order AS idOrder, cu.name AS customerName, po.date AS orderDate,  " +
            "po.total AS orderTotal, STRING_AGG(PI.name, ', ') AS pizzaNames " +
            "FROM pizza_order po " +
            "INNER JOIN customer cu ON po.id_customer = cu.id_customer " +
            "INNER JOIN order_item oi ON po.id_order = oi.id_order " +
            "INNER JOIN pizza PI ON oi.id_pizza = PI.id_pizza " +
            "WHERE po.id_order = :orderId " +
            "GROUP BY po.id_order, cu.id_customer, po.date, po.total", nativeQuery = true)
    OrderSummary findSummary(@Param("orderId") int orderId);

    //Funcion en PostgreSQL
    @Query(value = "SELECT take_random_pizza_order_func(:idCustomer, :method)", nativeQuery = true)
    boolean saveRandomOrder(@Param("idCustomer") String idCustomer, @Param("method") String method);
    /*FUNCION EN POSTGREQL PORQUE CON PROCEDURE HABIA FALLO
    * CREATE OR REPLACE FUNCTION take_random_pizza_order_func(id_customer VARCHAR, method CHAR)
RETURNS BOOLEAN AS $$
DECLARE
    id_random_pizza INT;
    price_random_pizza DECIMAL(5,2);
    price_with_discount DECIMAL(5,2);
    with_errors BOOLEAN DEFAULT FALSE;
    last_order_id INT;
BEGIN
    -- Tu lógica de negocio aquí (es la misma, solo cambian las sentencias de retorno)
    -- ...
    BEGIN
        SELECT id_pizza, price
        INTO id_random_pizza, price_random_pizza
        FROM pizza
        WHERE available = true
        ORDER BY RANDOM()
        LIMIT 1;

        price_with_discount := price_random_pizza - (price_random_pizza * 0.20);

        BEGIN
            INSERT INTO pizza_order (id_customer, date, total, method, additional_notes)
            VALUES (id_customer, CURRENT_DATE, price_with_discount, method, '20% OFF PIZZA RANDOM PROMOTION')
            RETURNING id_order INTO last_order_id;

            INSERT INTO order_item (id_item, id_order, id_pizza, quantity, price)
            VALUES (1, last_order_id, id_random_pizza, 1, price_random_pizza);
        EXCEPTION WHEN OTHERS THEN
            with_errors := TRUE;
        END;

    EXCEPTION WHEN OTHERS THEN
        with_errors := TRUE;
    END;

    IF with_errors THEN
        RETURN FALSE;
    ELSE
        RETURN TRUE;
    END IF;

END;
$$ LANGUAGE plpgsql;
    * */
}
