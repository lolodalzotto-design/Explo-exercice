# Respire 365

Application web statique et installable (PWA) de cohérence cardiaque, gratuite, sans publicité, sans compte, sans collecte de données et sans son.

- Un motif montant au lancement et à chaque inspiration, puis un motif descendant à chaque expiration. Les durées et pauses changent, l’amplitude physique n’est pas réglable par le Web.
- Intervalle réglable, 5 s par défaut. Séance de 5 min par défaut.
- Deux petites vibrations signalent la fin de la séance.
- Tentative de maintien de l’écran allumé via Screen Wake Lock API. Si l’application passe en arrière-plan, elle met la séance en pause.
- Utilisation hors connexion après le premier chargement complet.

La vibration dépend du navigateur et des réglages Android. Le mode silencieux ou Ne pas déranger peut bloquer le vibreur ; le mode Vibreur est préférable si le test ne produit rien. Privilégier Chrome sur Android. Les vibrations écran verrouillé ne sont pas garanties.

## Publication GitHub Pages

Actuellement publié dans le dossier `respire-365` du dépôt `Explo-exercice` via GitHub Pages. L’application possède un identifiant unique `/Explo-exercice/respire-365/`. Si elle est déplacée vers un autre dépôt ou un autre chemin, adapter `id`, `scope`, `start_url` et les chemins des icônes dans le manifeste.

## Licence

MIT. Voir LICENSE.
