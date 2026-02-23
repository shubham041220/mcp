package com.shubham.mcp.service;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ShoppingCart {
    public record ShoppingItem(String name,int quantity){

    }
    private final Map<String,ShoppingItem> shoppinglist=new ConcurrentHashMap<>();

    @Tool(name="addItem",
    description = "Add an item to shopping list or update its quantity .specify item name and quanitiy.")
    public String addItem(String name,int quantity){
        if(name==null || name.trim().isEmpty() || quantity<=0){
            return "Error : invalid item name or quantity";
        }
        shoppinglist.compute(name.toLowerCase(),(key,existingItem) ->{
            if(existingItem == null){
                return new ShoppingItem(name,quantity);

            }
            else {
                return  new ShoppingItem(existingItem.name(),existingItem.quantity()+quantity);
            }
        });
        return "Added " + quantity +" of "+name + " to shopping List.";

    }

    @Tool(name = "getItems",
            description = "Get all items currently in the shopping list. Returns a list of items with their names and quantities.")
    public List<ShoppingItem> getItems() {
        return new ArrayList<>(shoppinglist.values());
    }

    @Tool(name = "removeItem",
            description = "Remove a specified quantity of an item from the shopping list. Specify item name and quantity to remove. If quantity is not specified or is greater than item quantity, the item is removed.")
    public String removeItem(String name, int quantity) {
        if (name == null || name.trim().isEmpty()) {
            return "Error: Invalid item name.";
        }
        String lowerCaseName = name.toLowerCase();
        ShoppingItem item = shoppinglist.get(lowerCaseName);

        if (item == null) {
            return "Error: Item '" + name + "' not found in the shopping list.";
        }

        if (quantity <= 0 || quantity >= item.quantity()) {
            shoppinglist.remove(lowerCaseName);
            return "Removed '" + name + "' from the shopping list.";
        } else {
            shoppinglist.put(lowerCaseName, new ShoppingItem(item.name(), item.quantity() - quantity));
            return "Removed " + quantity + " of '" + name + "'. Remaining quantity: "
                    + shoppinglist.get(lowerCaseName).quantity() + ".";
        }
    }

}
