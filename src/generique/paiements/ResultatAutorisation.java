package generique.paiements;

/** Réponse de la banque à une demande d'autorisation. */
public record ResultatAutorisation(boolean accepte, String numeroConfirmation) { }
