package application.port.out;

import domain.model.Account;
import domain.model.Transaction;

public interface AccountMovementTransactionPort {

    Transaction saveMovement(
            Account account,
            Transaction transaction
    );

}
