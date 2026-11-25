package com.easyroute.chapathidelivery.catalog.service.impl;
import com.easyroute.chapathidelivery.catalog.domain.Product;
import com.easyroute.chapathidelivery.catalog.repository.ProductRepository;
import com.easyroute.chapathidelivery.catalog.service.ProductService;
import com.easyroute.chapathidelivery.common.dto.ApiModels.*;
import com.easyroute.chapathidelivery.common.exception.ApiException;
import org.springframework.http.HttpStatus;import org.springframework.stereotype.Service;import org.springframework.transaction.annotation.Transactional;import java.util.*;
@Service public class ProductServiceImpl implements ProductService{
 private final ProductRepository products; public ProductServiceImpl(ProductRepository products){this.products=products;}
 @Transactional(readOnly=true) public List<ProductView> list(boolean activeOnly){return (activeOnly?products.findByActiveTrueOrderByNameAsc():products.findAll()).stream().map(this::view).toList();}
 @Transactional public ProductView create(ProductRequest r){if(products.existsByProductCodeIgnoreCase(r.productCode()))throw new ApiException(HttpStatus.CONFLICT,"Product code already exists");return view(products.save(new Product(r.productCode(),r.name(),r.description(),r.packetDescription(),r.pricePerPacket())));}
 @Transactional public ProductView update(long id,ProductRequest r){Product p=products.findById(id).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Product not found"));if(!p.getProductCode().equalsIgnoreCase(r.productCode())&&products.existsByProductCodeIgnoreCase(r.productCode()))throw new ApiException(HttpStatus.CONFLICT,"Product code already exists");p.update(r.productCode(),r.name(),r.description(),r.packetDescription(),r.pricePerPacket(),r.active());return view(p);}
 @Transactional public void deactivate(long id){Product p=products.findById(id).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Product not found"));p.setActive(false);}
 private ProductView view(Product p){return new ProductView(p.getId(),p.getProductCode(),p.getName(),p.getDescription(),p.getPacketDescription(),p.getPricePerPacket(),p.getCurrency(),p.isActive());}
}
