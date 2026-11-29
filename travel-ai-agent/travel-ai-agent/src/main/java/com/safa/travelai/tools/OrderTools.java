package com.safa.travelai.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class OrderTools {

    private final Map<String, String> orders = Map.of("1042","Shipped - arriving tomorrow",
            "1043","Processing - Not yet shipped",
            "1044","Cancelled - out of stock",
            "1045","Shipped - arriving next week");

    @Tool(description = "Get the status of a customer order by its order ID")
    public String orderStatus(String orderId){

        System.out.println("calling  orderStatus Tool for Order " + orderId);
        return orders.getOrDefault(orderId, "order not found");
    }
    @Tool(description = "Cancel a customer order by its order ID")
    public String cancelOrder(String orderId){

        System.out.println("calling cancel tool for Order " + orderId);
        if(orders.containsKey(orderId)){

            return "Order " + orderId + " has been cancelled";
        }else{

            return "order not found";
        }

    }

    @Tool(description = "Get the total count of customer orders ")
    public Integer getOrderCount(){

        System.out.println("calling getOrderCount Tool");
        return orders.size();
    }
}
