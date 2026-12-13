# MES LOCATIONS : application Android pour propriétaire

Gestion locative hors connexion : les données restent sur le téléphone.

## Fonctions
- **Biens et logements** : immeubles/maisons, avec leurs types (entrée couchée, chambre salon, 2 chambres salon, sanitaire ou ordinaire, studio, boutique…), loyer et charges.
- **Interface animée** : ouverture animée, courbe des encaissements, anneau du taux d’encaissement, barres sur six mois, donut des dépenses, apparition au défilement, fenêtres que l’on ferme en les glissant vers le bas, vibrations légères, lignes qui apparaissent en cascade, mois qui glissent, barre de navigation qui se range en faisant défiler.
- **Locataires** : fiche complète, jour d'échéance, avance de loyer (caution d'entrée), caution d'électricité, pièce d'identité, personne à prévenir, départ avec restitution de caution, changement de loyer.
- **Loyers** : suivi mois par mois, retards et impayés calculés automatiquement, avances, paiements partiels, modes de paiement (espèces, Mobile Money…).
- **Factures reçues** (eau, électricité, impôts…) et **factures aux locataires** (eau, charges, réparations), avec échéances.
- **Dépenses** par catégorie et par bien.
- **Préavis et fin de bail** : date de départ prévue, rappels 7 jours avant et le jour J, logement « bientôt libre ».
- **Reçu WhatsApp** proposé juste après chaque paiement.
- **Carnet d'artisans** (plombier, électricien, maçon…) avec appel direct, WhatsApp et total payé.
- **Comparaison d'une année sur l'autre** : recettes, dépenses, net, impayés, taux d'encaissement.
- **Rapport annuel** en PDF pour l'administration (revenus, dépenses, taxes, résultat, détail par locataire et par bien).
- **Gestionnaire / gardien** : accès limité par code PIN (enregistrer les loyers et relancer), sans accès aux dépenses, au bilan, aux réglages ni aux sauvegardes.
- **Message groupé** : un message à tous les locataires (coupure d'eau, réunion, nouvelle règle, travaux, rappel de loyer), envoyé sur WhatsApp un par un, avec historique.
- **Recherche globale** : par nom, montant ou date, dans les locataires, paiements, dépenses, factures, artisans et logements.
- **PDF** : quittance, reçu, relevé de compte locataire, facture, liste des impayés, bilan mensuel/annuel. Partage direct (WhatsApp).
- **Relances WhatsApp** : liste des locataires en retard, date limite de paiement, ton cordial ou ferme, historique des relances, rappel le jour de l’échéance.
- **Rappels** (24 h, 12 h, 3 h avant) pour les loyers attendus et les factures, même application fermée.
- Mot de passe, code de récupération, empreinte digitale, verrouillage automatique, mode discret, thèmes.
- Sauvegarde chiffrée (AES-256) : Réglages > Exporter une sauvegarde.

## Fabriquer l'APK
Sur GitHub : envoyer le zip dans le dépôt, l'onglet Actions compile et publie l'APK dans Releases.
Sur ordinateur : ouvrir le dossier dans Android Studio, puis Build > Build APK(s).

## À savoir
- Identifiant d'application : org.gestion.locations (s'installe à côté de l'ancienne application Chorale, sans l'écraser).
- Indicatif WhatsApp par défaut : 229 (Bénin), modifiable dans Réglages.
- Le code de l'application est dans app/src/main/assets/index.html.
