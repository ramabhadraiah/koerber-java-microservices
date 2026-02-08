package com.koerber.inventory.factory;

import org.springframework.stereotype.Component;

@Component
public class InventoryHandlerFactory {

    public static final String FIFO = "FIFO";

    public InventoryHandler getHandler() {
        return getHandler(FIFO);
    }

    public InventoryHandler getHandler(String strategy) {
        return switch (strategy != null ? strategy.toUpperCase() : FIFO) {
            case FIFO -> new FifoInventoryHandler();
            default -> new FifoInventoryHandler();
        };
    }
}
