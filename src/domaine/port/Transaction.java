package domaine.port;

import java.util.function.Supplier;

public interface Transaction {
    <T> T executer(Supplier<T> action);

    default void lancer(Runnable action) {
        executer(() -> {
            action.run();
            return null;
        });
    }
}
