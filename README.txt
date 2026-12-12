INTERFACE GRAPHIQUE (BONUS)
===========================

Lancer
------
Depuis le dossier qui contient src (Java 17 ou plus) :
    javac -d out $(find src -name "*.java")
    java -cp out ui.VuePrincipale
Sous Windows, le plus simple est d'ouvrir le dossier dans l'IDE et de lancer
ui.VuePrincipale.

Organisation (paquets = paquets du design)
ui/                     VuePrincipale (main), VueClient, VueAdministrateur, Ui 
commandes/              les 16 commandes concretes
generique/execution/    Commande, CommandeAnnulable, InvokerCommandes      -> bon normalement
generique/observation/  Observer, DatabaseSystem                            -> bon normalement
controleurs/            Infos*, Details*, RecuPaiement (DTO)               -> a remplacer par les vrais controllers
                        Controleur*                                         -> TEMPORAIRES (signatures du design)
domaine/...             TypeLieu, TypeExploitant, TypeVoyage, Priorite      -> a fusionner avec les tiens
temporaire/             BaseTemporaire (donnees inventees + sujet)         -> A SUPPRIMER


- Plusieurs fenetres client et administrateur en meme temps, synchronisees
  par le patron Observateur (un client reserve -> l'admin voit la place prise ;
  l'admin cree un vol -> il apparait dans la recherche du client).
- Toutes les actions de l'administrateur passent par une commande et par
  InvokerCommandes. Les consultations et la recherche ne vont pas dans l'historique, donc
  « Annuler » defait toujours la derniere modification.
- Chaque fenetre administrateur a son propre historique d'annulation.


