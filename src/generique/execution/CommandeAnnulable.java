package generique.execution;

/** Commande qui modifie le systeme et sait donc se defaire. */
public interface CommandeAnnulable extends Commande {
    void unexecute();
}
