package org.example.OrderSource;

import org.example.entity.Order;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PipeDelimitedOrderSource implements OrderSource {

    @Override
    public List<Order> getOrders(File file) {
        String line;
        List<Order> orders = new ArrayList<>();
        try (BufferedReader bufferedReader = new BufferedReader(new FileReader(file))) {

            while ((line = bufferedReader.readLine()) != null) {

                String[] lineArray = line.split("\\|", -1);
                LocalDateTime dateTime = LocalDateTime.parse(lineArray[0]);
                String companyName = lineArray[1];
                int amountKg = Integer.parseInt(lineArray[2]);

                Order order = new Order(dateTime, companyName, amountKg);
                orders.add(order);


            }
        } catch (IOException e) {
            System.out.println("Ошибка чтения файла ");
        }
        return orders;
    }
}
