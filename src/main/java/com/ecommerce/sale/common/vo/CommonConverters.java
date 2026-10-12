package com.ecommerce.sale.common.vo;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.jspecify.annotations.NonNull;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;
import org.springframework.data.convert.WritingConverter;


public class CommonConverters {

    public static List<Converter<?, ?>> getSharedConverters() {
        return List.of(DomainIdWriter.INSTANCE,
                       MoneyReader.INSTANCE,
                       MoneyWriter.INSTANCE,
                       QtyReader.INSTANCE,
                       QtyWriter.INSTANCE,
                       ProductSkuWriter.INSTANCE,
                       ProductSkuReader.INSTANCE,
                       UserRefToWriter.INSTANCE,
                       UserRefReader.INSTANCE);
    }

    @WritingConverter
    public enum DomainIdWriter implements Converter<DomainId, Long> {

        INSTANCE;

        @Override
        public Long convert(DomainId source) {
            return source.value();
        }
    }

    @ReadingConverter
    public enum MoneyReader implements Converter<BigDecimal, Money> {

        INSTANCE;

        @Override
        public Money convert(@NonNull BigDecimal source) {
            return new Money(source);
        }
    }

    @WritingConverter
    public enum MoneyWriter implements Converter<Money, BigDecimal> {

        INSTANCE;

        @Override
        public BigDecimal convert(Money source) {
            return source.value();
        }
    }

    @ReadingConverter
    public enum QtyReader implements Converter<Integer, Quantity> {

        INSTANCE;

        @Override
        public Quantity convert(@NonNull Integer source) {
            return new Quantity(source);
        }
    }

    @WritingConverter
    public enum QtyWriter implements Converter<Quantity, Integer> {

        INSTANCE;

        @Override
        public Integer convert(Quantity source) {
            return source.value();
        }
    }

    @ReadingConverter
    public enum ProductSkuReader implements Converter<Long, ProductSku> {

        INSTANCE;

        @Override
        public ProductSku convert(@NonNull Long source) {
            return new ProductSku(source);
        }
    }

    @WritingConverter
    public enum ProductSkuWriter implements Converter<ProductSku, Long> {

        INSTANCE;

        @Override
        public Long convert(ProductSku source) {
            return source.value();
        }
    }

    @WritingConverter
    public enum UserRefToWriter implements Converter<UserId, UUID> {
        INSTANCE;

        @Override
        public UUID convert(UserId source) {
            return source.value();
        }
    }

    @ReadingConverter
    public enum UserRefReader implements Converter<UUID, UserId> {
        INSTANCE;

        @Override
        public UserId convert(@NonNull UUID source) {
            return new UserId(source);
        }
    }

}
