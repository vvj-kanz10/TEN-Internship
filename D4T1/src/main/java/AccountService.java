import java.math.BigDecimal;

public class AccountService {

    private final AccountRepository repository;

    public AccountService(AccountRepository repository) {
        this.repository = repository;
    }

    public Account open(String id, String owner) {
        requireText(id, "id");
        requireText(owner, "owner");
        if (repository.findById(id).isPresent()) {
            throw new IllegalStateException("Account already exists: " + id);
        }
        Account account = new Account(id, owner.trim(), BigDecimal.ZERO);
        repository.save(account);
        return account;
    }

    public Account deposit(String id, BigDecimal amount) {
        requirePositive(amount);
        Account account = find(id);
        Account updated = account.withBalance(account.balance().add(amount));
        repository.save(updated);
        return updated;
    }

    public Account withdraw(String id, BigDecimal amount) {
        requirePositive(amount);
        Account account = find(id);
        requireFunds(account, amount);
        Account updated = account.withBalance(account.balance().subtract(amount));
        repository.save(updated);
        return updated;
    }

    public void transfer(String fromId, String toId, BigDecimal amount) {
        requirePositive(amount);
        requireText(fromId, "fromId");
        requireText(toId, "toId");
        if (fromId.equals(toId)) {
            throw new IllegalArgumentException("Cannot transfer to the same account");
        }
        // Load and check both accounts before saving either one
        Account from = find(fromId);
        Account to = find(toId);
        requireFunds(from, amount);
        repository.save(from.withBalance(from.balance().subtract(amount)));
        repository.save(to.withBalance(to.balance().add(amount)));
    }

    private Account find(String id) {
        requireText(id, "id");
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + id));
    }

    private static void requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " is required");
        }
    }

    private static void requirePositive(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
    }

    private static void requireFunds(Account account, BigDecimal amount) {
        if (account.balance().compareTo(amount) < 0) {
            throw new IllegalStateException("Insufficient balance");
        }
    }
}
