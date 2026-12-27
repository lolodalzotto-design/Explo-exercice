# Respire 365 — Android natif

Application de respiration 100 % locale, libre (MIT), sans publicité, compte, son, ni accès Internet.
Android 8 et versions suivantes.

- Intervalle de 5 s et durée de 5 min par défaut, personnalisables.
- Intensité réellement progressive lorsque le matériel offre le contrôle d’amplitude ; motifs de secours sinon.
- Notification de séance silencieuse et service de premier plan pour conserver le timer lorsque l’écran est verrouillé.
- Le niveau du vibreur, le mode silencieux, Ne pas déranger et les restrictions de batterie peuvent encore limiter la vibration : aucun contournement des règles système.
- Seules les préférences d’intervalle et de durée sont conservées sur le téléphone. Aucune donnée n’est envoyée.

## Compilation

SDK Android 35, build-tools 35.0.0, JDK 17+ ; exécuter `bash build.sh`.
L'APK de test est signé avec une clé temporaire. Une autre compilation signée par une clé différente nécessite une désinstallation de l’ancienne version avant installation.
La permission de notification est facultative ; elle permet d’arrêter une séance en cours sans rouvrir l’application.
