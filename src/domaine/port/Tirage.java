package domaine.port;

import java.util.List;

public interface Tirage {
    <T> List<T> melanger(List<T> elements);
}
