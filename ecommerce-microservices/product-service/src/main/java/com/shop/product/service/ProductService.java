package com.shop.product.service;



import com.shop.product.dto.ProductRequest;
import com.shop.product.dto.ProductResponse;
import com.shop.product.entity.Product;
import com.shop.product.enums.Status;
import com.shop.product.mapper.ProductMapper;
import com.shop.product.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class ProductService {
  private final ProductRepository repository;

  private ResponseStatusException missing() {
    return new ResponseStatusException(HttpStatus.NOT_FOUND, "Resource not found");
  }

  private void require(boolean valid, String message) {
    if (!valid) throw new ResponseStatusException(HttpStatus.CONFLICT, message);
  }

  @Transactional(readOnly = true)
  public ProductResponse get(Long id) {
    var e = repository.findById(id).orElseThrow(this::missing);
    return ProductMapper.view(e);
  }

  public ProductResponse update(Long id, ProductRequest r) {
    var e = repository.findLockedById(id).orElseThrow(this::missing);
    e.setName(r.name().strip());
    e.setSku(r.sku().strip().toUpperCase(java.util.Locale.ROOT));
    e.setDescription(r.description());
    e.setCategory(r.category().strip());
    e.setPrice(r.price());
    repository.flush();
    return ProductMapper.view(e);
  }

  public ProductResponse deactivate(Long id) {
    var e = repository.findLockedById(id).orElseThrow(this::missing);
    e.setStatus(Status.INACTIVE);
    repository.flush();
    return ProductMapper.view(e);
  }

  public ProductResponse activate(Long id) {
    var e = repository.findLockedById(id).orElseThrow(this::missing);
    e.setStatus(Status.ACTIVE);
    repository.flush();
    return ProductMapper.view(e);
  }

  @Transactional(readOnly = true)
  public Page<ProductResponse> list(Pageable page) {
    return repository.findAll(page).map(ProductMapper::view);
  }

  public ProductResponse create(ProductRequest r) {
    var e = new Product();
    e.setName(r.name().strip());
    e.setSku(r.sku().strip().toUpperCase(java.util.Locale.ROOT));
    e.setDescription(r.description());
    e.setCategory(r.category().strip());
    e.setPrice(r.price());
    e.setStatus(Status.ACTIVE);
    repository.saveAndFlush(e);
    log.info("Created Product {}", e.getId());
    repository.flush();
    return ProductMapper.view(e);
  }
}
