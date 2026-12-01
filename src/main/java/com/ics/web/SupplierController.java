package com.ics.web;
import com.ics.model.Supplier;
import com.ics.service.SupplierService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/suppliers")
public class SupplierController {
 private final SupplierService service;public SupplierController(SupplierService service){this.service=service;}
 @GetMapping public List<Supplier> all(){return service.findAll();}
 @GetMapping("/{id}") public Supplier get(@PathVariable int id){return service.get(id);}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public Supplier create(@RequestBody Supplier supplier){return service.create(supplier);}
 @PutMapping("/{id}") public Supplier update(@PathVariable int id,@RequestBody Supplier supplier){return service.update(id,supplier);}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable int id){service.delete(id);}
}
