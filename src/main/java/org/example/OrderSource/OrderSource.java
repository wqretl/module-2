package org.example.OrderSource;

import org.example.entity.Order;

import java.io.File;
import java.io.IOException;
import java.util.List;

public interface OrderSource  {

    List<Order> getOrders(File file) throws IOException;
}
