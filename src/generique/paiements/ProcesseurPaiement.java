package generique.paiements;

/** Service externe qui autorise un paiement par carte. */
public interface ProcesseurPaiement {
    ResultatAutorisation autoriser(double montant, String carte);
}
