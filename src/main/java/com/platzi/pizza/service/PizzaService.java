package com.platzi.pizza.service;
import com.platzi.pizza.persistence.entity.PizzaEntity;
import com.platzi.pizza.persistence.repository.PizzaPagSortRepository;
import com.platzi.pizza.persistence.repository.PizzaRepository;
import com.platzi.pizza.service.dto.UpdatePizzaPriceDto;
import com.platzi.pizza.service.exception.EmailApiException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Service
public class PizzaService {
    //private final JdbcTemplate jdbcTemplate;
    //CONSTRUCTOR DE PARAMETRO
//    @Autowired
    //Para + claridad -> inyección de dependencias de los componentes
//    public PizzaService(JdbcTemplate jdbcTemplate) {
//        this.jdbcTemplate = jdbcTemplate;
//    }
//    //consultar todas las pizzas de la pizzeria
//    public List<PizzaEntity> getAll(){
//        return this.jdbcTemplate.query("SELECT * FROM pizza", new BeanPropertyRowMapper<>(PizzaEntity.class));
//    }
    //Usando PizzaRepository
    private final PizzaRepository pizzaRepository;
    //nos pedirá que lo añadamos al constructor
    private final PizzaPagSortRepository pizzaPagSortRepository; //para paginación de consultas

    @Autowired
    public PizzaService(PizzaRepository pizzaRepository, PizzaPagSortRepository pizzaPagSortRepository) {
        this.pizzaRepository = pizzaRepository;
        this.pizzaPagSortRepository = pizzaPagSortRepository;
    }
    //no vemos una consulta sql, pero en consola vemos:
    //elect pe1_0.id_pizza,pe1_0.available,pe1_0.description,pe1_0.name,pe1_0.price,pe1_0.vegan,pe1_0.vegetarian from pizza pe1_0
//    public List<PizzaEntity> getAll(){
//        return this.pizzaRepository.findAll();
//    }
    //getAll con respuesta paginada
    public Page<PizzaEntity> getAll(int page, int elements){
        //findAll tendrá 2 opciones
        //sort -> ordenar
        //pageable -> paginar resultados
        Pageable pageRequest = PageRequest.of(page, elements);
        return this.pizzaPagSortRepository.findAll(pageRequest);
    }


    //Query method
    public List<PizzaEntity> getAvailable(){
        System.out.println(this.pizzaRepository.countByVeganTrue());
        return this.pizzaRepository.findAllByAvailableTrueOrderByPrice();
    }
    //Query method desde PageSortRepository
//    public Page<PizzaEntity> getAvailable(int page, int elements, String sortBy, String sortDirection){
//        //para cambiar el ordenamiento a descendente
//        Sort sort = Sort.by(Sort.Direction.fromString(sortDirection), sortBy);
//        //Pageable pageRequest = PageRequest.of(page, elements, Sort.by(sortBy));
//        Pageable pageRequest = PageRequest.of(page, elements, sort);
//        return this.pizzaPagSortRepository.findByAvailableTrue(pageRequest);
//    }
    public PizzaEntity getByName(String name){
        //return this.pizzaRepository.findFirstByAvailableTrueAndNameIgnoreCase(name);
        //si lo cambiamos a optional necesitamos un orElse o una exception con orElseThrow
        //return this.pizzaRepository.findFirstByAvailableTrueAndNameIgnoreCase(name).orElse(null);
        return this.pizzaRepository.findFirstByAvailableTrueAndNameIgnoreCase(name).orElseThrow(() -> new RuntimeException("No se encuentra pizza con el nombre: " + name));
    }
    public List<PizzaEntity> getWith(String ingredient){
        return this.pizzaRepository.findAllByAvailableTrueAndDescriptionContainingIgnoreCase(ingredient);
    }
    public List<PizzaEntity> getWithout(String ingredient){
        return this.pizzaRepository.findAllByAvailableTrueAndDescriptionNotContainingIgnoreCase(ingredient);
    }
    public List<PizzaEntity> getCheapest(double price){
        return this.pizzaRepository.findTop3ByAvailableTrueAndPriceLessThanEqualOrderByPriceAsc(price);
    }
    public PizzaEntity get(int idPizza){
        //Nos devuelve un optional
        //buscamos por el id y si no encuentra nada nos devuelve un null
        return this.pizzaRepository.findById(idPizza).orElse(null);
    }
    public PizzaEntity save(PizzaEntity pizza){
        return this.pizzaRepository.save(pizza);
    }
    public boolean exists(int idPizza){
        return this.pizzaRepository.existsById(idPizza);
    }
    //no retorno nada -> el tipo será un void
    public void delete(int idPizza){
        this.pizzaRepository.deleteById(idPizza);
    }

    //Para actualizar el precio de una pizza en la bd según el id
    //no retorno nada -> el tipo será un void
    //Transactional de Spring Framework
    //-> garantizamos el ACID -> si hay más de 2 métodos y falla uno entonces se hace rollback
    //Podemos poner noRollBackFor -> Esto significa que cuando ocurra esta exception no habrá rollback -> los cambios si se guardan a pesar del error
    /*propagation -> required (por defecto) -> debe existir una transacción para ejecutar ese método si no la crea
    propagation -> mandatory -> debe existir transacción para ejectuar si no hay lanza exception*/
    @Transactional(noRollbackFor = EmailApiException.class, propagation = Propagation.REQUIRED)
    //es decir, no se altera nada y vuelve a su estado antes del intento del cambio
    public void updatePrice(UpdatePizzaPriceDto dto){
        this.pizzaRepository.updatePrice(dto);
        //no deja actualizar porque el senEmail lo pusimos como que arroja una exception
        this.sendEmail();
    }
    private void sendEmail(){
        throw new EmailApiException();
    }
}
