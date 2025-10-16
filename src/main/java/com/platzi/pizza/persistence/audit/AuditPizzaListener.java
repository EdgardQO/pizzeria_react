package com.platzi.pizza.persistence.audit;

import com.platzi.pizza.persistence.entity.PizzaEntity;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PostPersist;
import jakarta.persistence.PostUpdate;
import jakarta.persistence.PreRemove;
import org.springframework.util.SerializationUtils;

//Para esta auditoria solo funciona con los Repositorios de JPA, no con querys nativos
public class AuditPizzaListener {
    /*Cuando se crea o elimina una pizza es AuditPizzaListener*/
    //Puede ser pre o post -> pre es antes y post después (obvio xd)

    private PizzaEntity currentValue;

    @PostLoad
    //va a ejecutar después de un select
    public void PostLoad(PizzaEntity entity){
        System.out.println("POST LOAD");
        this.currentValue = SerializationUtils.clone(entity);
    }

    @PostPersist //persistencia de una nueva pizza
    @PostUpdate //actualizacion a una pizza existente
    public void onPostPersist(PizzaEntity entity){
        //System.out.println(entity.toString());
        System.out.println("POST PERSIST OR UPDATE");
        System.out.println("OLD VALUE: "+this.currentValue);
        System.out.println("NEW VALUE: "+entity.toString());
    }

    @PreRemove //este método se ejecuta antes de eliminar en la BD
    public void onPreDelete(PizzaEntity entity){
        System.out.println(entity.toString());
    }
}
