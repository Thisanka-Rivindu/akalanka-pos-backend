package lk.acpt.akalanka_hotel_pos_backend.mapper;

import lk.acpt.akalanka_hotel_pos_backend.dto.request.CustomerRequest;
import lk.acpt.akalanka_hotel_pos_backend.dto.response.CustomerResponse;
import lk.acpt.akalanka_hotel_pos_backend.entity.Customer;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper
public interface CustomerMapper {

    CustomerResponse toResponse(Customer customer);

    Customer toEntity(CustomerRequest request);

    @Mapping(target = "id", ignore = true)
    void update(CustomerRequest request, @MappingTarget Customer customer);
}
