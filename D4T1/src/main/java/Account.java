import java.math.BigDecimal;

public record Account(String id, String owner, BigDecimal balance) {

    public Account withBalance(BigDecimal newBalance) {
        return new Account(id, owner, newBalance);
    }
}
