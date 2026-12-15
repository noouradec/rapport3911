package domaine.voyages;

/** Visiteur des voyages (patron Visiteur) : une opération par genre de voyage. */
public interface Visiteur {
    void visiterVol(Vol v);
    void visiterTrajet(Trajet t);
    void visiterItineraire(Itineraire i);
}
