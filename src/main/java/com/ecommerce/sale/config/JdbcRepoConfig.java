package com.ecommerce.sale.config;

import com.ecommerce.sale.common.vo.CommonConverters;
import java.util.Collections;
import java.util.List;
import org.jspecify.annotations.NonNull;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.jdbc.repository.config.AbstractJdbcConfiguration;
import org.springframework.data.jdbc.repository.config.EnableJdbcRepositories;

@Configuration
@EnableJdbcRepositories(basePackages = {
        "com.ecommerce.sale.flashSale",
        "com.ecommerce.sale.inventory",
        "com.ecommerce.sale.orders"})
public class JdbcRepoConfig extends AbstractJdbcConfiguration {

    private final List<Converter<?, ?>> convertersList;

    JdbcRepoConfig(List<Converter<?, ?>> convertersList) {
        this.convertersList = convertersList;
    }

    @Override
    protected @NonNull List<?> userConverters() {
        convertersList.addAll(CommonConverters.getSharedConverters());
        return Collections.unmodifiableList(convertersList);
    }
}
