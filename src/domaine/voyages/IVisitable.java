package domaine.voyages;

/** Élément visitable du patron Visiteur. */
public interface IVisitable {
    void accepter(Visiteur v);
}
