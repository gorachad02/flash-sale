package com.ecommerce.sale.inventory;


import static com.ecommerce.sale.common.Validator.nullCheck;

import com.ecommerce.sale.common.vo.Quantity;
import com.ecommerce.sale.inventory.domain.InsufficientStockException;
import com.ecommerce.sale.inventory.domain.InventoryId;
import java.util.Arrays;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.RedisOperations;
import org.springframework.data.redis.core.SessionCallback;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;


@Component
class InventoryCounter {


    private static final RedisScript<Long> SCRIPT = new DefaultRedisScript<Long>(
            """
            local total         = tonumber(redis.call('GET', KEYS[1]))
            local sold          = tonumber(redis.call('GET', KEYS[2]))
            local requested_qty = tonumber(ARGV[1])
            
            if total == nil or sold == nil then
                return redis.error_reply("ERR total or sold key does not exist")
            end
            
            local current_available = total - sold
            
            if current_available >= requested_qty then
                redis.call('INCRBY', KEYS[2], requested_qty)
                return current_available - requested_qty
            end
            
            return -1
            """, Long.class);

    private static final Logger log = LoggerFactory.getLogger(InventoryCounter.class);
    private final StringRedisTemplate redisInventory;


    InventoryCounter(StringRedisTemplate redisInventory) {
        this.redisInventory = redisInventory;
    }

    private static String genSoldKey(InventoryId inventoryId) {
        return "product:" + inventoryId.value() + ":sold";
    }

    private static String genTotalKey(InventoryId inventoryId) {
        return "product:" + inventoryId.value() + ":total";
    }

    void initialize(InventoryId inventoryId, Quantity total) {
        redisInventory.execute(new SessionCallback<>() {
            @Override
            public <K, V> Object execute(RedisOperations<K, V> operations) throws DataAccessException {
                operations.multi();
                redisInventory.opsForValue().set(genTotalKey(inventoryId), String.valueOf(total.value()));
                redisInventory.opsForValue().set(genSoldKey(inventoryId), "0");
                return operations.exec();
            }
        });

        log.info("Initialized inventory counter for flash sale");
    }

    long confirmedPurchase(InventoryId inventoryId, Quantity quantity) {
        List<String> keys = List.of(
                genTotalKey(inventoryId),
                genSoldKey(inventoryId)
        );

        Long result = redisInventory.execute(SCRIPT, keys, quantity.toString());

        if (result == null || result == -1L) {
            throw new InsufficientStockException("");
        }

        return result;
    }

    public Quantity getSoldCount(InventoryId inventoryId){
        String sold = redisInventory.opsForValue().get(genSoldKey(inventoryId));
        nullCheck("Flash sale sold count", sold);
        return new Quantity(Integer.parseInt(sold));
    }

    public Quantity getTotalCount(InventoryId inventoryId){
        String total = redisInventory.opsForValue().get(genTotalKey(inventoryId));
        nullCheck("Flash sale total count", total);
        return new Quantity(Integer.parseInt(total));
    }

    void closeCounter(InventoryId inventoryId){
        List<String> keys = Arrays.asList(
                genTotalKey(inventoryId),
                genSoldKey(inventoryId)
        );
        redisInventory.delete(keys);
    }

}
