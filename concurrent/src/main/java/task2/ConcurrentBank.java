package task2;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.locks.ReentrantLock;

public class ConcurrentBank {
    private final Map<UUID, BankAccount> accountMap = new HashMap<>();
    private final ReentrantLock lockDeposit = new ReentrantLock();
    private final ReentrantLock lockWithdraw = new ReentrantLock();
    private final ReentrantLock lockTransfer = new ReentrantLock();

    public class BankAccount {
        private final UUID id;
        private final AtomicReference<BigDecimal> balance;

        BankAccount(BigDecimal initialBalance) {
            id = UUID.randomUUID();
            balance = new AtomicReference<>(initialBalance);
        }

        BigDecimal deposit(BigDecimal amount) {
            lockDeposit.lock();
            BigDecimal newBalance;
            try {
                newBalance = balance.updateAndGet(balance -> balance.add(amount));
                System.out.println("Пополнение, новый баланс: " + newBalance);
            } finally {
                lockDeposit.unlock();
            }
            return newBalance;
        }

        BigDecimal withdraw(BigDecimal amount) {
            lockWithdraw.lock();
            BigDecimal newBalance;
            try {
                newBalance = balance.updateAndGet(balance -> balance.subtract(amount));
                System.out.println("Списание, новый баланс: " + newBalance);
            } finally {
                lockWithdraw.unlock();
            }
            return newBalance;
        }

        BigDecimal getBalance() {
            return balance.get();
        }
    }

    public BankAccount createAccount(BigDecimal initialBalance) {
        BankAccount newAccount = new BankAccount(initialBalance);
        accountMap.put(newAccount.id, newAccount);
        return newAccount;
    }

    public void transfer(BankAccount from, BankAccount to, BigDecimal amount) {
        lockDeposit.lock();
        lockWithdraw.lock();
        lockTransfer.lock();
        BigDecimal fromBalanceBefore = from.getBalance();
        BigDecimal toBalanceBefore = to.getBalance();
        try {
            BigDecimal newBalanceFrom = from.withdraw(amount);
            BigDecimal newBalanceTo = to.deposit(amount);
            System.out.println("Перевод, новый баланс ОТ КОГО: " + newBalanceFrom);
            System.out.println("Перевод, новый баланс КОМУ: " + newBalanceTo);
        } catch (Exception ex) {
            from.balance.set(fromBalanceBefore);
            to.balance.set(toBalanceBefore);
            System.out.println("Ошибка при переводе средств! Операция отменена.");
            System.out.println(ex.getMessage());
        } finally {
            lockDeposit.unlock();
            lockWithdraw.unlock();
            lockTransfer.unlock();
        }
    }

    public BigDecimal getTotalBalance() {
        Optional<BigDecimal> totalBalance =  accountMap.values().stream()
                .map(BankAccount::getBalance)
                .reduce(BigDecimal::add);
        return totalBalance.orElse(BigDecimal.ZERO);
    }
}
