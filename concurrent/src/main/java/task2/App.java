package task2;

import java.math.BigDecimal;

/**
 * ConcurrentBank
 */
public class App {
    public static void main(String[] args) {
        ConcurrentBank concurrentBank = new ConcurrentBank();

        ConcurrentBank.BankAccount accountA = concurrentBank.createAccount(BigDecimal.ZERO);
        ConcurrentBank.BankAccount accountB = concurrentBank.createAccount(BigDecimal.ZERO);

        Thread threadDepositA = new Thread(() -> {
            for (int i = 0; i < 100; i++) {
                accountA.deposit(BigDecimal.valueOf(1000));
            }
        });

        Thread threadWithdrawA = new Thread(() -> {
            for (int i = 0; i < 50; i++) {
                accountA.withdraw(BigDecimal.valueOf(1000));
            }
        });

        Thread threadTransfer = new Thread(() -> {
            for (int i = 0; i < 50; i++) {
                concurrentBank.transfer(accountA, accountB, BigDecimal.valueOf(1000));
            }
        });
        threadDepositA.start();
        threadWithdrawA.start();
        threadTransfer.start();

        try {
            threadDepositA.join();
            threadWithdrawA.join();
            threadTransfer.join();
        } catch (InterruptedException e) {
            System.out.println("Ошибка: " + e.getMessage());
        }

        System.out.println("AccountA balance: " + accountA.getBalance());
        System.out.println("AccountB balance: " + accountB.getBalance());
        System.out.println("Total balance: " + concurrentBank.getTotalBalance());
    }
}
