package generique.execution;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Invocateur (patron Commande). Seules les commandes annulables sont gardees
 * dans l'historique : le choix se fait par surcharge, sans test de type.
 * Attention : la surcharge est resolue a la compilation, d'apres le type de
 * la variable. Declarer les commandes annulables avec le type CommandeAnnulable
 * (ou leur classe concrete), jamais avec le type Commande.
 */
public class InvokerCommandes {

    private final Deque<CommandeAnnulable> historique = new ArrayDeque<>();

    public void execute(Commande c) {
        c.execute();
    }

    public void execute(CommandeAnnulable c) {
        c.execute();          // si execute() echoue, la commande n'entre pas dans l'historique
        historique.push(c);
    }

    public void undo() {
        if (!historique.isEmpty()) {
            historique.pop().unexecute();
        }
    }

    public boolean peutAnnuler() {
        return !historique.isEmpty();
    }
}
