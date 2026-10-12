package com.ecommerce.sale.orders;

import com.ecommerce.sale.orders.domain.OrderId;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;
import org.springframework.stereotype.Component;

@Component
@ReadingConverter
class OrderIdReader implements Converter<Long, OrderId> {

    @Override
    public OrderId convert(Long source) {
        return new OrderId(source);
    }
}
