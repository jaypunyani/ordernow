package com.shop.customer.service;



import com.shop.customer.dto.CustomerRequest;
import com.shop.customer.dto.CustomerResponse;
import com.shop.customer.entity.Customer;
import com.shop.customer.enums.Status;
import com.shop.customer.mapper.CustomerMapper;
import com.shop.customer.repository.CustomerRepository;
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
public class CustomerService {
  private final CustomerRepository repository;

  private ResponseStatusException missing() {
    return new ResponseStatusException(HttpStatus.NOT_FOUND, "Resource not found");
  }

  private void require(boolean valid, String message) {
    if (!valid) throw new ResponseStatusException(HttpStatus.CONFLICT, message);
  }

  @Transactional(readOnly = true)
  public CustomerResponse get(Long id) {
    var e = repository.findById(id).orElseThrow(this::missing);
    return CustomerMapper.view(e);
  }

  public CustomerResponse update(Long id, CustomerRequest r) {
    var e = repository.findLockedById(id).orElseThrow(this::missing);
    e.setFirstName(r.firstName().strip());
    e.setLastName(r.lastName().strip());
    e.setEmail(r.email().strip().toLowerCase(java.util.Locale.ROOT));
    e.setPhoneNumber(r.phoneNumber().strip());
    e.setAddress(r.address().strip());
    repository.flush();
    return CustomerMapper.view(e);
  }

  public CustomerResponse deactivate(Long id) {
    var e = repository.findLockedById(id).orElseThrow(this::missing);
    e.setStatus(Status.INACTIVE);
    repository.flush();
    return CustomerMapper.view(e);
  }

  @Transactional(readOnly = true)
  public Page<CustomerResponse> list(Pageable page) {
    return repository.findAll(page).map(CustomerMapper::view);
  }

  public CustomerResponse create(CustomerRequest r) {
    var e = new Customer();
    e.setFirstName(r.firstName().strip());
    e.setLastName(r.lastName().strip());
    e.setEmail(r.email().strip().toLowerCase(java.util.Locale.ROOT));
    e.setPhoneNumber(r.phoneNumber().strip());
    e.setAddress(r.address().strip());
    e.setStatus(Status.ACTIVE);
    repository.saveAndFlush(e);
    log.info("Created Customer {}", e.getId());
    repository.flush();
    return CustomerMapper.view(e);
  }

    public String fetchAddressForCustomer(Long id) {
      Customer customer = repository.findLockedById(id).orElseThrow(this::missing);
      return customer.getAddress();
    }
}
