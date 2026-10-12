package com.ecommerce.sale.flashSale;

import static com.ecommerce.sale.flashSale.domain.exceptions.FlashSaleNotFoundException.flashSaleNotFound;

import com.ecommerce.sale.flashSale.api.FlashSaleSnap;
import com.ecommerce.sale.flashSale.domain.FlashSaleId;
import com.ecommerce.sale.flashSale.domain.events.FlashSaleUpdatedEvent;
import com.ecommerce.sale.flashSale.dto.FlashSaleResponse;
import java.util.Optional;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

@Component
class FlashSaleCacheManager {

    private final FlashSaleRepository flashSaleRepoSitory;
    private final CacheManager cacheManager;

    FlashSaleCacheManager(FlashSaleRepository flashSaleRepoSitory, CacheManager cacheManager) {
        this.flashSaleRepoSitory = flashSaleRepoSitory;
        this.cacheManager = cacheManager;
    }

    @Cacheable(value = "flash_sale_response", key = "#flashSaleId", unless = "#result == null || !#result.published()" )
    public Optional<FlashSaleResponse> findFlashSale(Long flashSaleId) {
        return flashSaleRepoSitory.findById(new FlashSaleId(flashSaleId)).map(FlashSaleMapper::toFlashSaleResponse);
    }

    @Cacheable(value = "flash_sale_snap", key = "#flashSaleId", unless = "#result == null" )
    public Optional<FlashSaleSnap> findFlashSaleSnap(Long flashSaleId){
        return flashSaleRepoSitory.findById(new FlashSaleId(flashSaleId)).map(FlashSaleMapper::toFlashSaleSnap);
    }

    @ApplicationModuleListener
    public void flashSaleUpdate(FlashSaleUpdatedEvent event){
        var flashSaleResponseCache = cacheManager.getCache("flash_sale_response");
        var flashSaleSnapCache = cacheManager.getCache("flash_sale_snap");

        if (flashSaleResponseCache != null) flashSaleResponseCache.evictIfPresent(event.flashSaleId());
        if (flashSaleSnapCache != null) flashSaleSnapCache.evictIfPresent(event.flashSaleId());

    }

}
