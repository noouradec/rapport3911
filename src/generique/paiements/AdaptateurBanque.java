package generique.paiements;

/**
 * Processeur de paiement simulé (il n'y a pas de vraie banque dans le devoir) :
 * une carte de 12 à 19 chiffres est acceptée.
 */
public class AdaptateurBanque implements ProcesseurPaiement {

    private int prochainNumero = 1;

    @Override
    public ResultatAutorisation autoriser(double montant, String carte) {
        String chiffres = carte == null ? "" : carte.replace(" ", "");
        if (montant <= 0 || !chiffres.matches("\\d{12,19}")) {
            return new ResultatAutorisation(false, null);
        }
        return new ResultatAutorisation(true, String.format("C%06d", prochainNumero++));
    }
}
