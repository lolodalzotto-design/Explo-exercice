# Respire 365

Application web statique et installable (PWA) de cohérence cardiaque, gratuite, sans publicité, sans compte, sans collecte de données et sans son.

- Une vibration au lancement, puis à chaque changement inspiration/expiration.
- Intervalle réglable, 5 s par défaut. Séance de 5 min par défaut.
- Deux petites vibrations signalent la fin de la séance.
- Tentative de maintien de l’écran allumé via Screen Wake Lock API. Si l’application passe en arrière-plan, elle met la séance en pause.
- Utilisation hors connexion après le premier chargement complet.

La vibration dépend du navigateur et des réglages Android. Privilégier Chrome sur Android. Les vibrations écran verrouillé ne sont pas garanties.

## Publication GitHub Pages

Créer un dépôt public nommé `respire-365`, ajouter le contenu de ce dossier à la racine de la branche `main`, puis dans **Settings → Pages**, sélectionner **Deploy from a branch → main / (root)** et enregistrer. L'adresse HTTPS est indiquée par GitHub Pages une fois le déploiement terminé.

## Licence

MIT. Voir LICENSE.
