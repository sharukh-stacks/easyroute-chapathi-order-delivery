package com.easyroute.chapathidelivery.catalog.controller;
import com.easyroute.chapathidelivery.catalog.service.ProductService;import com.easyroute.chapathidelivery.common.dto.ApiModels.*;import jakarta.validation.Valid;import org.springframework.security.access.prepost.PreAuthorize;import org.springframework.web.bind.annotation.*;import java.util.List;
@RestController @RequestMapping("/api/v1/products") public class ProductController{
 private final ProductService products;public ProductController(ProductService products){this.products=products;}
 @GetMapping public List<ProductView> list(){return products.list(true);}
 @GetMapping("/admin") @PreAuthorize("hasRole('ADMIN')") public List<ProductView> all(){return products.list(false);}
 @PostMapping @PreAuthorize("hasRole('ADMIN')") public ProductView create(@Valid @RequestBody ProductRequest r){return products.create(r);}
 @PutMapping("/{id}") @PreAuthorize("hasRole('ADMIN')") public ProductView update(@PathVariable long id,@Valid @RequestBody ProductRequest r){return products.update(id,r);}
 @DeleteMapping("/{id}") @PreAuthorize("hasRole('ADMIN')") public void deactivate(@PathVariable long id){products.deactivate(id);}
}
