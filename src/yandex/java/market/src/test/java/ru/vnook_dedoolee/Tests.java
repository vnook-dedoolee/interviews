package ru.vnook_dedoolee;

import ru.vnook_dedoolee.model.Bucket;
import ru.vnook_dedoolee.model.Buy;
import ru.vnook_dedoolee.model.Client;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class Tests {

    private Client client;
    private Bucket bucket;
    private List<Buy> buys;

    @BeforeEach
    void init() {
        buys = new ArrayList<>();
        buys.add(new Buy(1, new BigDecimal(10), null));
        buys.add(new Buy(2, new BigDecimal(22), null));
        buys.add(new Buy(3, new BigDecimal(33), null));
        buys.add(new Buy(4, new BigDecimal(44), null));
        buys.add(new Buy(5, new BigDecimal(55), null));
        buys.add(new Buy(6, new BigDecimal(2), null));
        bucket = new Bucket(buys);
        client = new Client(1, "Test", bucket, 8);
    }

    @Test
    void testDiscountApplied() {
        Bucket result = Main.task(client);
        assertNotNull(result);
        assertEquals(6, result.getItems().size());
        // 10 - 10*(8/100) = 10 - 0.80 = 9.20
        assertEquals(new BigDecimal("9.20"), result.getItems().get(0).getPriceWithDiscount());
        // 22 - 22*(8/100) = 22 - 1.76 = 20.24
        assertEquals(new BigDecimal("20.24"), result.getItems().get(1).getPriceWithDiscount());
    }

    @Test
    void testNoDiscount() {
        client.setDiscount(0);
        Bucket result = Main.task(client);
        assertNotNull(result);
        for (Buy buy : result.getItems()) {
            assertNull(buy.getPriceWithDiscount());
        }
    }

    @Test
    void testNullBucket() {
        client.setBucket(null);
        Bucket result = Main.task(client);
        assertNull(result);
    }
}
