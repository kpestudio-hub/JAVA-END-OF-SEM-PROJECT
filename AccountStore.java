import java.util.List;

/**
 * Persistence contract used by MoMoService.
 * Implementations can store accounts in MySQL, SQLite, or another store.
 */
public interface AccountStore {
    List<Account> loadAll();

    /**
     * Saves one or more accounts. Implementations should save the supplied
     * accounts together where possible (important for transfers).
     */
    void save(Account... accounts);
}
