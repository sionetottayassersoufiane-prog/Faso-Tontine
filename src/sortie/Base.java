package sortie;

import domaine.port.Transaction;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import javax.sql.DataSource;

public class Base implements Transaction {
    @FunctionalInterface
    interface Lecteur<T> {
        T lire(ResultSet ligne) throws SQLException;
    }

    private final DataSource source;
    private final ThreadLocal<Connection> courante = new ThreadLocal<>();

    public Base(DataSource source) {
        this.source = source;
    }

    public void initialiserSchema() {
        try (InputStream flux = Base.class.getResourceAsStream("/schema.sql");
             Connection c = source.getConnection();
             Statement s = c.createStatement()) {
            s.execute(new String(flux.readAllBytes(), StandardCharsets.UTF_8));
        } catch (SQLException | IOException e) {
            throw new IllegalStateException("Impossible de créer le schéma", e);
        }
    }

    @Override
    public <T> T executer(Supplier<T> action) {
        if (courante.get() != null) {
            return action.get();
        }
        try (Connection c = source.getConnection()) {
            c.setAutoCommit(false);
            courante.set(c);
            try {
                T resultat = action.get();
                c.commit();
                return resultat;
            } catch (RuntimeException | Error e) {
                c.rollback();
                throw e;
            } finally {
                courante.remove();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erreur de base de données", e);
        }
    }

    <T> List<T> lister(String sql, Lecteur<T> lecteur, Object... parametres) {
        return executer(() -> {
            try (PreparedStatement p = preparer(sql, parametres); ResultSet r = p.executeQuery()) {
                List<T> resultat = new ArrayList<>();
                while (r.next()) {
                    resultat.add(lecteur.lire(r));
                }
                return resultat;
            } catch (SQLException e) {
                throw new IllegalStateException("Erreur de lecture", e);
            }
        });
    }

    <T> Optional<T> un(String sql, Lecteur<T> lecteur, Object... parametres) {
        return lister(sql, lecteur, parametres).stream().findFirst();
    }

    int modifier(String sql, Object... parametres) {
        return executer(() -> {
            try (PreparedStatement p = preparer(sql, parametres)) {
                return p.executeUpdate();
            } catch (SQLException e) {
                throw new IllegalStateException("Erreur d'écriture", e);
            }
        });
    }

    long inserer(String sql, Object... parametres) {
        return un(sql + " RETURNING id", r -> r.getLong(1), parametres).orElseThrow();
    }

    private PreparedStatement preparer(String sql, Object... parametres) throws SQLException {
        PreparedStatement p = courante.get().prepareStatement(sql);
        for (int i = 0; i < parametres.length; i++) {
            p.setObject(i + 1, parametres[i]);
        }
        return p;
    }
}
