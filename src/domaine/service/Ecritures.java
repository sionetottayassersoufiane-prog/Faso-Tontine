package domaine.service;

import domaine.modele.Operation;
import domaine.modele.TypeOperation;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public final class Ecritures {
    private Ecritures() {
    }

    public static List<Operation> valides(List<Operation> toutes) {
        Set<Long> annulees = toutes.stream()
                .filter(o -> o.type() == TypeOperation.CORRECTION)
                .map(Operation::origineId)
                .collect(Collectors.toSet());
        return toutes.stream()
                .filter(o -> o.type() != TypeOperation.CORRECTION && !annulees.contains(o.id()))
                .toList();
    }

    static Optional<Operation> chercher(List<Operation> valides, long membreId, int periode, TypeOperation type) {
        return valides.stream()
                .filter(o -> o.membreId() == membreId && o.periode() == periode && o.type() == type)
                .findFirst();
    }
}
