package domaine.vehicules;

public interface PolitiqueTarif {
    double calculerPrix(double pleinTarif, double pourcentage);
}
