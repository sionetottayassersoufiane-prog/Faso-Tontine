package domaine.service;

import domaine.port.*;

public record Depots(DepotTontines tontines, DepotMembres membres, DepotComptes comptes,
                     DepotOperations operations, DepotTours tours, DepotMessages messages,
                     Transaction transaction, Horloge horloge,
                     JournalOrdre journalOrdre, DepotRecus recus) {
}
