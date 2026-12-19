package lk.acpt.akalanka_hotel_pos_backend.service.impl;

import lk.acpt.akalanka_hotel_pos_backend.dto.common.PageResponse;
import lk.acpt.akalanka_hotel_pos_backend.dto.request.CustomerRequest;
import lk.acpt.akalanka_hotel_pos_backend.dto.response.CustomerResponse;
import lk.acpt.akalanka_hotel_pos_backend.entity.Customer;
import lk.acpt.akalanka_hotel_pos_backend.exception.DuplicateResourceException;
import lk.acpt.akalanka_hotel_pos_backend.exception.ResourceNotFoundException;
import lk.acpt.akalanka_hotel_pos_backend.mapper.CustomerMapper;
import lk.acpt.akalanka_hotel_pos_backend.repository.CustomerRepository;
import lk.acpt.akalanka_hotel_pos_backend.service.CustomerService;
import lk.acpt.akalanka_hotel_pos_backend.util.TextUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerMapper customerMapper;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<CustomerResponse> list(String search, Pageable pageable) {
        return PageResponse.of(customerRepository.search(TextUtil.blankToNull(search), pageable),
                customerMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerResponse get(Long id) {
        return customerMapper.toResponse(find(id));
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerResponse getByPhone(String phone) {
        return customerRepository.findByPhone(phone.trim())
                .map(customerMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("No customer with phone " + phone));
    }

    @Override
    @Transactional
    public CustomerResponse create(CustomerRequest request) {
        normalize(request);
        if (customerRepository.existsByPhone(request.getPhone())) {
            throw new DuplicateResourceException("phone", "A customer with this phone number already exists");
        }
        return customerMapper.toResponse(customerRepository.save(customerMapper.toEntity(request)));
    }

    @Override
    @Transactional
    public CustomerResponse update(Long id, CustomerRequest request) {
        Customer customer = find(id);
        normalize(request);
        if (customerRepository.existsByPhoneAndIdNot(request.getPhone(), id)) {
            throw new DuplicateResourceException("phone", "A customer with this phone number already exists");
        }
        customerMapper.update(request, customer);
        return customerMapper.toResponse(customer);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Customer customer = find(id);
        customerRepository.delete(customer);
        customerRepository.flush(); // surfaces the FK violation (customer has orders) as a 409 here
    }

    private Customer find(Long id) {
        return customerRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Customer", id));
    }

    private void normalize(CustomerRequest request) {
        request.setName(request.getName().trim());
        request.setPhone(request.getPhone().trim());
        request.setAddress(TextUtil.blankToNull(request.getAddress()));
        request.setEmail(TextUtil.blankToNull(request.getEmail()));
        request.setNotes(TextUtil.blankToNull(request.getNotes()));
    }
}
