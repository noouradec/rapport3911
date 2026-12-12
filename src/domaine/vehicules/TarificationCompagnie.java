package domaine.vehicules;

/** Prix d'une section = plein tarif de l'exploitant x pourcentage de la section. */
public class TarificationCompagnie implements PolitiqueTarif {
    @Override
    public double calculerPrix(double pleinTarif, double pourcentage) {
        return Math.round(pleinTarif * pourcentage * 100) / 100.0;
    }
}
