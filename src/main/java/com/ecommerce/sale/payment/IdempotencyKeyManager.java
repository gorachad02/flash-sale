package com.ecommerce.sale.payment;

import com.ecommerce.sale.payment.exceptions.DuplicateIdempotencyKeyException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.UUID;
import org.jspecify.annotations.Nullable;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

@Component
class IdempotencyKeyManager {
    private final StringRedisTemplate keyStore;

    IdempotencyKeyManager(StringRedisTemplate keyStore) {
        this.keyStore = keyStore;
    }

    private static String genHashKey(UUID userId, long flashSaleId, long orderId) {
        String rawKey = userId + ":" + flashSaleId + ":" + orderId;
        try {
            return HexFormat.of().formatHex(
                    MessageDigest.getInstance("SHA-256").digest(rawKey.getBytes(StandardCharsets.UTF_8))
            );
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    String genAndSaveIdempotencyKey(UUID userId, long flashSaleId, long orderId) {
        String hashKey = genHashKey(userId, flashSaleId, orderId);
        String existingIdempotencyKey = getIdempotencyKey(hashKey);
        if (existingIdempotencyKey != null && !existingIdempotencyKey.isBlank())
            throw new DuplicateIdempotencyKeyException("Idempotency key already exists");

        String idempotencyKey = UUID.randomUUID().toString();
        keyStore.opsForValue().set(hashKey, idempotencyKey);
        return idempotencyKey;
    }

    private @Nullable String getIdempotencyKey(String key){
        return keyStore.opsForValue().get(key);
    }

    @Nullable String getIdempotencyKey(UUID userId, long flashSaleId, long orderId){
        return keyStore.opsForValue().get(genHashKey(userId, flashSaleId, orderId));
    }
}
