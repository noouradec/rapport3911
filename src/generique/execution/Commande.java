package generique.execution;

/** Commande (patron Commande). Toute action de l'administrateur en est une. */
public interface Commande {
    void execute();
}
