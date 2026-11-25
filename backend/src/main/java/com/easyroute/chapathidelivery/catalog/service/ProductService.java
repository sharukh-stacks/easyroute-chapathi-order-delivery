package com.easyroute.chapathidelivery.catalog.service;
import com.easyroute.chapathidelivery.common.dto.ApiModels.*;
import java.util.List;
public interface ProductService { List<ProductView> list(boolean activeOnly); ProductView create(ProductRequest r); ProductView update(long id,ProductRequest r); void deactivate(long id); }
