package org.example.service;

import org.example.entity.Order;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class OrderServiceTest {

    private final OrderService orderService = new OrderService();

    @Test
    public void shouldApplyInitialDiscount() {

        Order order = new Order(
                LocalDateTime.of(2026, 11, 24, 10, 0),
                "Company D",
                100
        );
        BigDecimal expected = new BigDecimal("500");

        List<Order> orderList = List.of(order);

        Map<String, BigDecimal> actual = orderService.processOrders(orderList);

        Assertions.assertEquals(1, actual.size());
        Assertions.assertTrue(actual.containsKey("Company D"));
        Assertions.assertEquals(0, expected.compareTo(actual.get("Company D"))
        );


    }

    @Test
    public void shouldReturnEmptyMap() {

        List<Order> orderList = List.of();
        Map<String, BigDecimal> actual = orderService.processOrders(orderList);
        Assertions.assertEquals(0, actual.size());


    }

    @Test
    void shouldDecreaseDiscountForEachNextOrder() {

        List<Order> orderList = List.of(
                new Order(
                        LocalDateTime.of(2026, 11, 24, 10, 0),
                        "Company B",
                        100
                ),
                new Order(
                        LocalDateTime.of(2026, 11, 24, 11, 0),
                        "Company C",
                        100
                ),
                new Order(
                        LocalDateTime.of(2026, 11, 24, 9, 0),
                        "Company A",
                        100
                )
        );

        Map<String, BigDecimal> actual = orderService.processOrders(orderList);

        BigDecimal expectedForA = new BigDecimal("500");
        BigDecimal expectedForB = new BigDecimal("550");
        BigDecimal expectedForC = new BigDecimal("600");

        Assertions.assertEquals(3, actual.size());
        Assertions.assertEquals(0, expectedForA.compareTo(actual.get("Company A")));
        Assertions.assertEquals(0, expectedForB.compareTo(actual.get("Company B")));
        Assertions.assertEquals(0, expectedForC.compareTo(actual.get("Company C")));

    }

    @Test
    void shouldAggregateOrdersByCompany() {
        List<Order> orderList = List.of(
                new Order(
                        LocalDateTime.of(2026, 11, 24, 10, 0),
                        "Company B",
                        100
                ),
                new Order(
                        LocalDateTime.of(2026, 11, 24, 11, 0),
                        "Company A",
                        100
                ),
                new Order(
                        LocalDateTime.of(2026, 11, 24, 9, 0),
                        "Company A",
                        100
                )
        );

        Map<String, BigDecimal> actual = orderService.processOrders(orderList);
        BigDecimal expectedForA = new BigDecimal("1100");
        BigDecimal expectedForB = new BigDecimal("550");

        Assertions.assertEquals(2, actual.size());
        Assertions.assertEquals(0, expectedForA.compareTo(actual.get("Company A")));
        Assertions.assertEquals(0, expectedForB.compareTo(actual.get("Company B")));
    }

    @Test
    void shouldNotAllowNegativeDiscount() {

        List<Order> orderList = new ArrayList<>();

        LocalDateTime startDate = LocalDateTime.of(2026, 11, 24, 10, 0);

        for (int i = 1; i <= 13; i++) {
            orderList.add(new Order(
                    startDate.plusMinutes(i),
                    "Company " + i,
                    100
            ));
        }

        Map<String, BigDecimal> actual = orderService.processOrders(orderList);

        BigDecimal expectedFor10 = new BigDecimal("950");
        BigDecimal expectedFor11 = new BigDecimal("1000");
        BigDecimal expectedFor12 = new BigDecimal("1000");
        BigDecimal expectedFor13 = new BigDecimal("1000");

        Assertions.assertEquals(13, actual.size());
        Assertions.assertEquals(0, expectedFor10.compareTo(actual.get("Company 10")));
        Assertions.assertEquals(0, expectedFor11.compareTo(actual.get("Company 11")));
        Assertions.assertEquals(0, expectedFor12.compareTo(actual.get("Company 12")));
        Assertions.assertEquals(0, expectedFor13.compareTo(actual.get("Company 13")));
    }

}
