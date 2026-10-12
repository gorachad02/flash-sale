package com.ecommerce.sale.cart;

import io.hypersistence.tsid.TSID;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.redis.core.TimeToLive;
import org.springframework.data.redis.core.index.Indexed;

@RedisHash("carts")
record Cart(

        @Id Long id,
        @Indexed Long flashSaleId,
        @Indexed Long productSku,
        @Indexed UUID userId,
        Integer quantity,
        Instant timestamp,

        @TimeToLive(unit = TimeUnit.MINUTES)
        Long expiry

) {

    public static Cart create(Long flashSaleId, Long productSku, UUID userId, Integer quantity,
            Instant timestamp, Long expiry) {
        return new Cart(TSID.Factory.getTsid().toLong(),
                        flashSaleId,
                        productSku,
                        userId,
                        quantity,
                        timestamp,
                        expiry);
    }

    public Cart updateQuanity (Integer newQuantity){
        return new Cart(this.id, this.flashSaleId, this.productSku, this.userId, this.quantity + newQuantity, this.timestamp, this.expiry);
    }

}
