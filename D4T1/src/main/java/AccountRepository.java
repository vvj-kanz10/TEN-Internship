import java.util.Optional;

/** The database boundary. Tests replace this with a Mockito mock. */
public interface AccountRepository {
    Optional<Account> findById(String id);

    void save(Account account);
}
