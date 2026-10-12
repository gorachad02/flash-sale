package com.ecommerce.sale.flashSale;


import static com.ecommerce.sale.flashSale.FlashSaleMapper.toFlashSaleResponse;
import static com.ecommerce.sale.flashSale.domain.exceptions.FlashSaleNotFoundException.flashSaleNotFound;

import com.ecommerce.sale.flashSale.api.SaleApi;
import com.ecommerce.sale.flashSale.api.FlashSaleSnap;
import com.ecommerce.sale.flashSale.domain.FlashSale;
import com.ecommerce.sale.flashSale.domain.FlashSaleId;
import com.ecommerce.sale.flashSale.domain.FlashSaleStatus;
import com.ecommerce.sale.flashSale.domain.TimeWindow;
import com.ecommerce.sale.flashSale.domain.exceptions.MatchingProductException;
import com.ecommerce.sale.flashSale.dto.FlashSaleRequest;
import com.ecommerce.sale.flashSale.dto.FlashSaleResponse;
import com.ecommerce.sale.flashSale.dto.FlashSaleUpdateRequest;
import com.ecommerce.sale.common.vo.Money;
import com.ecommerce.sale.common.vo.ProductSku;
import com.ecommerce.sale.common.vo.Quantity;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
class FlashSaleService implements SaleApi {

    private static final Logger log = LoggerFactory.getLogger(FlashSaleService.class);
    private final FlashSaleRepository flashSaleRepoSitory;
    private final FlashSaleCacheManager cacheService;

    FlashSaleService(FlashSaleRepository flashSaleRepoSitory, FlashSaleCacheManager cacheService) {
        this.flashSaleRepoSitory = flashSaleRepoSitory;
        this.cacheService = cacheService;
    }

    FlashSaleResponse saveItem(FlashSaleRequest request) {
        flashSaleRepoSitory.findByProductSkuAndTimeWindowSaleDate(new ProductSku(request.productSku()), request.date())
                           .ifPresent(_ -> {
                               throw new MatchingProductException("A similar product already exists on that day.");
                           });

        var flashSale = FlashSale.createItem(
                new ProductSku(request.productSku()),
                TimeWindow.create(request.date(), request.startTime(), request.endTime()),
                new Quantity(request.quantity()),
                new Quantity(request.orderLimit()),
                new Money(request.amount())
        );

        return toFlashSaleResponse(flashSaleRepoSitory.save(flashSale));
    }

    FlashSaleResponse updateFlashSaleData(Long flashSaleId,FlashSaleUpdateRequest request){
        var savedFLashSale = flashSaleRepoSitory.findById(new FlashSaleId(flashSaleId))
                .orElseThrow(() -> flashSaleNotFound("flash sale id", flashSaleId));

        TimeWindow newTime = TimeWindow.create(
                request.date() != null ? request.date() : savedFLashSale.getTimeWindow().saleDate(),
                request.startTime() != null ? request.startTime() : savedFLashSale.getTimeWindow().startTime(),
                request.endTime() != null ? request.endTime() : savedFLashSale.getTimeWindow().endTime()
        );

        savedFLashSale.update(newTime,
                request.quantity() != null ? new Quantity(request.quantity()) : savedFLashSale.getTotalQuantity(),
                request.orderLimit() != null ? new Quantity(request.orderLimit()) : savedFLashSale.getOrderLimit(),
                request.pricePerUnit() != null ? new Money(request.pricePerUnit()) : savedFLashSale.getSalePricePerUnit()
        );

        return toFlashSaleResponse(flashSaleRepoSitory.save(savedFLashSale));
    }

    FlashSaleResponse viewFlashSale(Long flashSaleId) {
        return cacheService.findFlashSale(flashSaleId).orElseThrow(() -> flashSaleNotFound("flash sale id", flashSaleId));
    }

    void deleteSale(Long flashSaleId) {
        flashSaleRepoSitory.deleteById(new FlashSaleId(flashSaleId));
    }

    FlashSaleResponse publishFlashSale(Long flashSaleId) {
        var savedFlashSale = flashSaleRepoSitory.findById(new FlashSaleId(flashSaleId))
                                                .orElseThrow(() -> flashSaleNotFound("flash sale id", flashSaleId));

        savedFlashSale.publish();

        return toFlashSaleResponse(flashSaleRepoSitory.save(savedFlashSale));
    }

    List<FlashSaleResponse> findActiveFlashSales() {
        return flashSaleRepoSitory.findByStatus(FlashSaleStatus.ACTIVE)
                                  .stream()
                                  .map(FlashSaleMapper::toFlashSaleResponse)
                                  .toList();
    }

    @Scheduled(fixedRate = 20_000L)
    void checkTimeAndLaunchFlashSale() {
        LocalDate currentDate = LocalDate.now();
        LocalTime currentTime = LocalTime.now().truncatedTo(ChronoUnit.MINUTES);

        var flashSales = flashSaleRepoSitory.findByTimeWindowSaleDateAndTimeWindowStartTimeAndStatus(currentDate,
                                                                                                            currentTime,
                                                                                                            FlashSaleStatus.SCHEDULED);

        if (flashSales.isEmpty()) {
            log.info("No products found to go for live");
            return;
        }

        flashSales.forEach(item -> {
            if (item.isPublished()) {
                item.goLive();
                flashSaleRepoSitory.save(item);
            } else
                log.info("Skipped publishing flash sale of id {}. Reason not to public view yet", item.getId().value());
        });
    }

    @Override
    public Quantity orderPerUserLimit(Long flashSaleId) {
        return cacheService.findFlashSaleSnap(flashSaleId).map(FlashSaleSnap::orderLimit).orElseThrow(() -> flashSaleNotFound("flash sale id", flashSaleId));
    }

    @Override
    public Money getProductPrice(Long flashSaleId) {
        return cacheService.findFlashSaleSnap(flashSaleId).map(FlashSaleSnap::discountedPrice).orElseThrow(() -> flashSaleNotFound("flash sale id", flashSaleId));
    }

    @Override
    public FlashSaleSnap getSaleItemDetail(Long flashSaleId) {
        return cacheService.findFlashSaleSnap(flashSaleId).orElseThrow(() -> flashSaleNotFound("flash sale id", flashSaleId));
    }

    @Override
    public Boolean isLive(Long flashSaleId) {
        return cacheService.findFlashSaleSnap(flashSaleId).map(FlashSaleSnap::isLive).orElseThrow(() -> flashSaleNotFound("flash sale id", flashSaleId));
    }

    @Override
    public List<FlashSaleSnap> getActiveFlashSales() {
        return flashSaleRepoSitory.findByStatus(FlashSaleStatus.ACTIVE)
                                  .stream()
                                  .map(FlashSaleMapper::toFlashSaleSnap)
                                  .toList();
    }

}
