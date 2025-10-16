package com.platzi.pizza.persistence.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.io.Serializable;
import java.util.Objects;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
/*En JPA, cuando una entidad usa una clave primaria compuesta,
se debe crear una clase de identificación que represente esa clave.
JPA requiere que dicha clase implemente Serializable.*/
public class OrderItemId implements Serializable {
    private Integer idOrder;
    private Integer idItem;
    //usamos el wizard para devolver un objeto como el que necesitamos porque es Serializable
    //colocamos eq y seleccionamos la opció de wizard

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        OrderItemId that = (OrderItemId) o;
        return Objects.equals(idOrder, that.idOrder) && Objects.equals(idItem, that.idItem);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idOrder, idItem);
    }
}
