package com.ecommerce.sale.flashSale;

import com.ecommerce.sale.flashSale.domain.FlashSale;
import com.ecommerce.sale.flashSale.domain.FlashSaleId;
import com.ecommerce.sale.flashSale.domain.FlashSaleStatus;
import com.ecommerce.sale.common.vo.ProductSku;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.data.repository.query.Param;

interface FlashSaleRepository extends ListCrudRepository<FlashSale, FlashSaleId> {

    Optional<FlashSale> findByProductSkuAndTimeWindowSaleDate(ProductSku productSku, LocalDate date);

    List<FlashSale> findByProductSku(ProductSku productSku);
    List<FlashSale> findByTimeWindowSaleDateAndTimeWindowStartTimeAndStatus(LocalDate date, LocalTime startTime, FlashSaleStatus saleStatus);
    List<FlashSale> findByStatus(FlashSaleStatus status);

    @Query("SELECT published FROM FlashSale WHERE flashSaleId = :flashSaleId")
    boolean findFlashSalePublishStatus(@Param("flashSaleId") FlashSaleId flashSaleId);

}
