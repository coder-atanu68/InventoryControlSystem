package com.ics.web;
import com.ics.model.Product;
import com.ics.service.ProductService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/products")
public class ProductController {
 private final ProductService service;public ProductController(ProductService service){this.service=service;}
 @GetMapping public List<Product> all(@RequestParam(required=false) String search){return service.search(search);}
 @GetMapping("/{id}") public Product get(@PathVariable int id){return service.get(id);}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public Product create(@RequestBody Product product){return service.create(product);}
 @PutMapping("/{id}") public Product update(@PathVariable int id,@RequestBody Product product){return service.update(id,product);}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable int id){service.delete(id);}
}
