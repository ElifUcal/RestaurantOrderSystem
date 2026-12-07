package restaurant.payment;

import java.math.BigDecimal;
import java.time.LocalDate;

import restaurant.model.Payment;

public interface PaymentStrategy {

    Payment pay(
            BigDecimal amount,
            LocalDate paymentDate
    );
}
