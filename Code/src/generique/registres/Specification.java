package generique.registres;

/** Critère qu'un élément satisfait ou non (utilisé par les filtres de recherche). */
public interface Specification<T> {
    boolean estSatisfaitePar(T element);
}
