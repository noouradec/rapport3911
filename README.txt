IFT3911 - Devoir 3 - Système de réservation de voyages
======================================================

Compiler et lancer (Java 17 ou plus), depuis ce dossier :
    javac -encoding UTF-8 -d out $(find src -name "*.java")
    java -cp out ui.VuePrincipale
Sous Windows, ouvrir le dossier dans l'IDE et lancer ui.VuePrincipale.

La fenêtre principale ouvre autant de fenêtres administrateur et client qu'on veut.
Des données de démonstration (3 vols, 3 trajets, 3 croisières) sont créées au
lancement par controleurs.DonneesDemo, en passant par les vrais contrôleurs.

Organisation (paquets = paquets du diagramme de paquets)
--------------------------------------------------------
ui                      VuePrincipale (main), VueAdministrateur, VueClient, Ui (outils Swing)
ui.affichage            VisiteurAffichage, VisiteurAdmin, VisiteurClient
commandes               les 16 commandes concrètes
controleurs             contrôleurs, objets Infos*/Details*/RecuPaiement, Memento, EtatRecherche,
                        CreateurFiltresVoyages, Systeme (registres partagés), DonneesDemo
controleurs.fabriques   AbstractFactory, AerienFactory, FerroviaireFactory, CroisiereFactory
domaine.exploitants     Exploitant, CompagnieAerienne, LigneTrain, CompagnieCroisiere
domaine.localisation    LieuTransport, Aeroport, Gare, Port
domaine.vehicules       Vehicule, Avion, Train, Paquebot, sections, places (Siege, Cabine), tarifs
domaine.voyages         Voyage, Vol, Trajet, Itineraire, catalogue, filtres, Visiteur, DatabaseSystemVoyage
domaine.reservations    Reservation, Passager, ServiceDisponibilite, stratégies d'attribution
generique.execution     Commande, CommandeAnnulable, InvokerCommandes
generique.observation   Observer, DatabaseSystem
generique.paiements     ServicePaiement, ProcesseurPaiement, AdaptateurBanque (banque simulée), Paiement
generique.registres     Registre<T>, Specification<T>

Où trouver chaque patron
------------------------
Fabrique     controleurs.fabriques : une fabrique par mode de transport. ControleurLieu,
             ControleurExploitant, ControleurVoyage et ControleurSection choisissent la
             fabrique avec AbstractFactory.pour(type) puis lui font créer l'objet.
Singleton    AerienFactory, FerroviaireFactory, CroisiereFactory (instance, constructeur
             privé, getInstance()).
Stratégie    ServiceDisponibilite (contexte) et StrategieAttributionSiege,
             AttributionAvecPriorite (fenêtre ou allée), AttributionSansPriorite.
             ControleurReservation choisit la stratégie selon la préférence du client.
Observateur  DatabaseSystem / DatabaseSystemVoyage (sujet, état = catalogue),
             VueAdministrateur et VueClient (observateurs, variante pull : update() puis
             getState()). Chaque contrôleur appelle Systeme.notifierChangement() après une
             modification, une réservation ou un paiement.
Commande     commandes.* et InvokerCommandes. Seules les CommandeAnnulable vont dans
             l'historique, donc « Annuler » défait toujours la dernière modification.
Visiteur     Voyage.accepter(v), CatalogueVoyages.accepter(v), VisiteurAdmin (liste des
             voyages et consultation de l'admin), VisiteurClient (bouton « Disponibilités
             de la section » du client).
Memento      InfosRecherche (origine : establish(), restore(m)), Memento, EtatRecherche,
             ControleurRecherche (gardien). Bouton « Précédente » dans la fenêtre client.

Remarques
---------
- En Java, Object.notify() est final : l'opération notify() du design s'appelle
  notifyObservers().
- Un voyage qui a déjà des réservations ne peut pas être modifié ni supprimé, et les
  sections d'un véhicule déjà réservé ne peuvent pas être changées (les places des
  clients en dépendent). Un lieu ou un exploitant utilisé par un voyage ne peut pas
  être supprimé.
- Une réservation non payée expire après 24 h et libère sa place.
- La banque est simulée : une carte de 12 à 19 chiffres est acceptée.
