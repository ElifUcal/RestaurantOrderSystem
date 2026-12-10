package restaurant.observer;

public interface OrderObserver {

    void update(OrderEvent event);
}