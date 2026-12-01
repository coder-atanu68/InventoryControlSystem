package com.ics.web;
import com.ics.model.Category;
import com.ics.service.CategoryService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/api/categories")
public class CategoryController {
 private final CategoryService service; public CategoryController(CategoryService service){this.service=service;}
 @GetMapping public List<Category> all(){return service.findAll();}
 @GetMapping("/{id}") public Category get(@PathVariable int id){return service.get(id);}
 @PostMapping @ResponseStatus(HttpStatus.CREATED) public Category create(@RequestBody Category category){return service.create(category);}
 @PutMapping("/{id}") public Category update(@PathVariable int id,@RequestBody Category category){return service.update(id,category);}
 @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable int id){service.delete(id);}
}
