package com.shop.customer.controller;


import com.shop.customer.dto.CustomerRequest;
import com.shop.customer.dto.CustomerResponse;
import com.shop.customer.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {
  private final CustomerService service;

  @GetMapping("/{id}")
  public CustomerResponse get(@PathVariable Long id) {
    return service.get(id);
  }

  @PutMapping("/{id}")
  public CustomerResponse update(@PathVariable Long id, @Valid @RequestBody CustomerRequest r) {
    return service.update(id, r);
  }

  @PostMapping("/{id}/deactivate")
  public CustomerResponse deactivate(@PathVariable Long id) {
    return service.deactivate(id);
  }

  @GetMapping("")
  public Page<CustomerResponse> list(@PageableDefault(sort = "id") Pageable page) {
    return service.list(page);
  }

  @PostMapping("")
  @ResponseStatus(HttpStatus.CREATED)
  public CustomerResponse create(@Valid @RequestBody CustomerRequest r) {
    return service.create(r);
  }

  @GetMapping("/{id}/address")
  @ResponseStatus(HttpStatus.FOUND)
  public String getAddress(@PathVariable Long id){
    return service.fetchAddressForCustomer(id);
  }
}
