package com.ecommerce.sale.flashSale;

import com.ecommerce.sale.flashSale.dto.FlashSaleRequest;
import com.ecommerce.sale.flashSale.dto.FlashSaleResponse;
import com.ecommerce.sale.flashSale.dto.FlashSaleUpdateRequest;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/flashsale")
class FlashSaleController {

    private final FlashSaleService saleService;

    FlashSaleController(FlashSaleService saleService) {
        this.saleService = saleService;
    }

    @PostMapping
    @ResponseStatus(value = HttpStatus.CREATED)
    public FlashSaleResponse saveSaleItemDetails(@RequestBody @Valid FlashSaleRequest request) {
        return saleService.saveItem(request);
    }

    @GetMapping("/{id}")
    @ResponseStatus(value = HttpStatus.OK)
    public FlashSaleResponse getFlashSale(@PathVariable long id) {
        return saleService.viewFlashSale(id);
    }

    @GetMapping
    @ResponseStatus(value = HttpStatus.OK)
    public List<FlashSaleResponse> getLiveFlashSales() {
        return saleService.findActiveFlashSales();
    }

    @PutMapping("/{flashSaleId}")
    @ResponseStatus( value = HttpStatus.OK)
    public FlashSaleResponse updateFlashSale(@PathVariable long flashSaleId, @RequestBody @Valid FlashSaleUpdateRequest request){
        return saleService.updateFlashSaleData(flashSaleId,request);
    }

    @PatchMapping("/private/{id}")
    @ResponseStatus(value = HttpStatus.OK)
    public FlashSaleResponse publishSale(@PathVariable long id) {
        return saleService.publishFlashSale(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(value = HttpStatus.NO_CONTENT)
    public void deleteFlashSale(@PathVariable long id) {
        saleService.deleteSale(id);
    }
}
