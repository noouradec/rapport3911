package domaine.reservations;

public class Passager {

    private String noms;
    private String courriel;
    private final String numeroPasseport;

    public Passager(String noms, String courriel, String numeroPasseport) {
        if (noms == null || noms.isBlank() || numeroPasseport == null || numeroPasseport.isBlank()) {
            throw new IllegalArgumentException("Le nom et le passeport sont obligatoires.");
        }
        this.noms = noms;
        this.courriel = courriel;
        this.numeroPasseport = numeroPasseport;
    }

    public String getNoms() { return noms; }
    public String getCourriel() { return courriel; }
    public String getNumeroPasseport() { return numeroPasseport; }

    public void mettreAJour(String noms, String courriel) {
        this.noms = noms;
        this.courriel = courriel;
    }
}
