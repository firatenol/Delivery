package com.example.orderservice.domain.db;

import org.mapstruct.AfterMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import com.example.common.http.order.CreateOrderRequestDto;
import com.example.common.http.order.OrderDto;

@Mapper(unmappedTargetPolicy = ReportingPolicy.IGNORE, componentModel = MappingConstants.ComponentModel.SPRING)
public interface OrderEntityMapper {
    OrderEntity toEntity(CreateOrderRequestDto requestDto);
    OrderDto tOrderDto(OrderEntity orderEntity);
    @AfterMapping
    default void linkOrderItemEntities(@MappingTarget OrderEntity orderEntity){
        orderEntity.getItems().forEach(orderItemEntity -> orderItemEntity.setOrder(orderEntity));
    }
    
}
 