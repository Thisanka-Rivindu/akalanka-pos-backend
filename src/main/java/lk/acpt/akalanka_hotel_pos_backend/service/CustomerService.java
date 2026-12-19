package lk.acpt.akalanka_hotel_pos_backend.service;

import lk.acpt.akalanka_hotel_pos_backend.dto.common.PageResponse;
import lk.acpt.akalanka_hotel_pos_backend.dto.request.CustomerRequest;
import lk.acpt.akalanka_hotel_pos_backend.dto.response.CustomerResponse;
import org.springframework.data.domain.Pageable;

public interface CustomerService {

    PageResponse<CustomerResponse> list(String search, Pageable pageable);

    CustomerResponse get(Long id);

    CustomerResponse getByPhone(String phone);

    CustomerResponse create(CustomerRequest request);

    CustomerResponse update(Long id, CustomerRequest request);

    void delete(Long id);
}
