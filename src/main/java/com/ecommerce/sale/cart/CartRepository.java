package com.ecommerce.sale.cart;


import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.repository.ListCrudRepository;

interface CartRepository extends ListCrudRepository<Cart, Long> {

    boolean existsByProductSkuAndUserId(Long productSku, UUID userId);
    Optional<Cart> findByFlashSaleIdAndUserId(Long flashSaleId, UUID userId);
    List<Cart> findByProductSku(Long productSku);
    List<Cart> findByUserId(UUID userId);
    Integer countByFlashSaleId(Long flashSaleId);
    Integer countByProductSku(Long productSku);
}
