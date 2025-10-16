package com.platzi.pizza.web.controller;
import com.platzi.pizza.persistence.entity.PizzaEntity;
import com.platzi.pizza.service.PizzaService;
import com.platzi.pizza.service.dto.UpdatePizzaPriceDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@RestController
@RequestMapping("/api/pizzas")
public class PizzaController {
    private final PizzaService pizzaService;
    @Autowired
    public PizzaController(PizzaService pizzaService) {
        this.pizzaService = pizzaService;
    }
    //Si es metodo get y tiene la ruta de arriba entonces devuelve todas las pizzas
//    @GetMapping
//    public ResponseEntity<List<PizzaEntity>> getAll(){
//        return ResponseEntity.ok(this.pizzaService.getAll());
//    }

    //Usando lo de Paginación de consultas
    //se puede poner Params en Postman
    //ej: key -> value
    //page -> 0
    //elements -> 15
    @GetMapping
    public ResponseEntity<Page<PizzaEntity>> getAll(@RequestParam(defaultValue = "0") int page,
                                                    @RequestParam(defaultValue = "8") int elements){
        return ResponseEntity.ok(this.pizzaService.getAll(page, elements));
    }

    @GetMapping("/{idPizza}")
    public ResponseEntity<PizzaEntity> get(@PathVariable int idPizza){
        return ResponseEntity.ok(this.pizzaService.get(idPizza));
    }
//    @GetMapping("/available")
//    public ResponseEntity<List<PizzaEntity>> getAvailable(){
//        return ResponseEntity.ok(this.pizzaService.getAvailable());
//    }
    //se usará lo de PageSortRepository para el available
    //con esto podemos poner un Param en Postman
    // key -> value
    // sortBy -> name
    // sortDirection -> DESC
    // el sort por defecto es ascendente
    @GetMapping("/available")
    @CrossOrigin(origins = "http://localhost:5173")
    public ResponseEntity<List<PizzaEntity>> getAvailable(){
        return ResponseEntity.ok(this.pizzaService.getAvailable());
    }

//    public ResponseEntity<Page<PizzaEntity>> getAvailable(@RequestParam(defaultValue = "0") int page,
//                                                          @RequestParam(defaultValue = "8") int elements,
//                                                          @RequestParam(defaultValue = "price") String sortBy,
//                                                          @RequestParam(defaultValue = "ASC") String sortDirection){
//        return ResponseEntity.ok(this.pizzaService.getAvailable(page, elements, sortBy, sortDirection));
//

    @GetMapping("/name/{name}")
    public ResponseEntity<PizzaEntity> getByName(@PathVariable String name){
        return ResponseEntity.ok(this.pizzaService.getByName(name));
    }
    @GetMapping("/with/{ingredient}")
    public ResponseEntity <List<PizzaEntity>> getWith(@PathVariable String ingredient){
        return ResponseEntity.ok(this.pizzaService.getWith(ingredient));
    }
    @GetMapping("/without/{ingredient}")
    public ResponseEntity <List<PizzaEntity>> getWithout(@PathVariable String ingredient){
        return ResponseEntity.ok(this.pizzaService.getWithout(ingredient));
    }
    @GetMapping("/cheapest/{price}")
    public ResponseEntity <List<PizzaEntity>> getCheapest(@PathVariable double price){
        return ResponseEntity.ok(this.pizzaService.getCheapest(price));
    }
    //se hace post y put poniendo un objeto en la ruta de /api/pizzas
    @PostMapping
    @CrossOrigin(origins = "http://localhost:5173")
    public ResponseEntity<PizzaEntity> add(@RequestBody PizzaEntity pizza){
        if(pizza.getIdPizza() == null || !this.pizzaService.exists(pizza.getIdPizza())){
            return ResponseEntity.ok(this.pizzaService.save(pizza));
        }
        //si la pizza ya existe
        return ResponseEntity.badRequest().build();
    }
    /*Post -> sin el id porque es autogenerado
    * {
    "name": "Nueva Pizza",
    "description": "Tomatoe, mozzarella",
    "price": 19.5,
    "vegetarian": true,
    "vegan": false,
    "available": true
}*/
    @PutMapping //para actualizar -> recibe todo el objeto de una pizza (su id, name, description, price, vegetarian, vegan, available)
    public ResponseEntity<PizzaEntity> update(@RequestBody PizzaEntity pizza){
        if(pizza.getIdPizza() != null && this.pizzaService.exists(pizza.getIdPizza())){
            return ResponseEntity.ok(this.pizzaService.save(pizza));
        }
        //si la pizza no existe
        return ResponseEntity.badRequest().build();
    }
    @DeleteMapping("/{idPizza}")
    public ResponseEntity<Void> delete(@PathVariable int idPizza){
        if(this.pizzaService.exists(idPizza)){
            this.pizzaService.delete(idPizza);
            return ResponseEntity.ok().build();
        }
        //si la pizza no existe
        return ResponseEntity.badRequest().build();
    }

    //actualizar el precio según el id
    //recibe un objeto igual, pero solo de pizzaId y newPrice
    /*
    * {
    "pizzaId": 7,
    "newPrice":19.99
     }*/
    @PutMapping("/price")
    public ResponseEntity<Void> updatePrice(@RequestBody UpdatePizzaPriceDto dto){
        if(this.pizzaService.exists(dto.getPizzaId())){
            this.pizzaService.updatePrice(dto);
            return ResponseEntity.ok().build();
        }
        //si la pizza no existe
        return ResponseEntity.badRequest().build();
    }
}
