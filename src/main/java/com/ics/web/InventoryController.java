package com.ics.web;
import com.ics.model.Product;
import com.ics.service.ProductService;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
@RestController @RequestMapping("/api")
public class InventoryController {
 private final ProductService products;public InventoryController(ProductService products){this.products=products;}
 @GetMapping("/inventory") public List<Product> inventory(@RequestParam(required=false) String search){return products.search(search);}
 @GetMapping("/low-stock") public List<Product> lowStock(){return products.findLowStock();}
 @GetMapping("/dashboard") public Map<String,Object> dashboard(){List<Product> all=products.findAll();List<Product> low=products.findLowStock();return Map.of("productCount",all.size(),"availableUnits",all.stream().mapToInt(Product::getQuantity).sum(),"lowStockCount",low.size(),"lowStockProducts",low);}
}
