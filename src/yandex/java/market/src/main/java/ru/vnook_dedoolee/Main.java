package ru.vnook_dedoolee;

import ru.vnook_dedoolee.model.Bucket;
import ru.vnook_dedoolee.model.Buy;
import ru.vnook_dedoolee.model.Client;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        List<Buy> buys = new ArrayList<>();
        buys.add(new Buy(1, new BigDecimal(10), null));
        buys.add(new Buy(2, new BigDecimal(22), null));
        buys.add(new Buy(3, new BigDecimal(33), null));
        buys.add(new Buy(4, new BigDecimal(44), null));
        buys.add(new Buy(5, new BigDecimal(55), null));
        buys.add(new Buy(6, new BigDecimal(2), null));

        Bucket bucket = new Bucket(buys);
        Client client = new Client(1, "Test", bucket, 8);

        System.out.println(task(client).getItems());
    }

    public static Bucket task(Client client) {
        if (client == null || client.getBucket() == null) {
            return null;
        }
        Bucket clientBucket = client.getBucket();
        int discount = client.getDiscount();
        List<Buy> buys = clientBucket.getItems();
        if (buys != null && discount > 0) {
            for (Buy buy : buys) {
                BigDecimal price = buy.getPrice();
                if (price != null) {
                    buy.setPriceWithDiscount(calculateDiscount(price, discount));
                }
            }
        }
        return clientBucket;
    }

    private static BigDecimal calculateDiscount(BigDecimal price, int discount) {
        return price.subtract(price.divide(new BigDecimal(100), 4, RoundingMode.HALF_UP)
                .multiply(new BigDecimal(discount)))
                .setScale(2, RoundingMode.HALF_UP);
    }
}