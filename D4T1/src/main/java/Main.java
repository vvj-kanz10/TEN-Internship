import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class Main {

    public static void main(String[] args) {
        // Simple in-memory "database" for the demo run
        Map<String, Account> table = new HashMap<>();
        AccountRepository repository = new AccountRepository() {
            public Optional<Account> findById(String id) {
                return Optional.ofNullable(table.get(id));
            }

            public void save(Account account) {
                table.put(account.id(), account);
            }
        };

        AccountService service = new AccountService(repository);
        service.open("A1", "Asha");
        service.open("B1", "Binu");
        service.deposit("A1", new BigDecimal("1000"));
        service.withdraw("A1", new BigDecimal("200"));
        service.transfer("A1", "B1", new BigDecimal("300"));

        table.values().forEach(System.out::println);

        try {
            service.withdraw("B1", new BigDecimal("5000"));
        } catch (IllegalStateException e) {
            System.out.println("Rejected: " + e.getMessage());
        }
    }
}
