package com.ecommerce.sale.inventory;

import com.ecommerce.sale.inventory.domain.InventoryId;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;
import org.springframework.stereotype.Component;

@Component
@ReadingConverter
class InventoryIdReader implements Converter<Long, InventoryId> {

    @Override
    public InventoryId convert(Long source) {
        return new InventoryId(source);
    }
}