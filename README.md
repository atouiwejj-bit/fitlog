# FitLog

Application Android native de suivi de séances d'entraînement et d'exercices développée avec **Java**, **MVVM**, **Room**, **ViewBinding** et **ListAdapter / DiffUtil**.

## Fonctionnalités principales
- Gestion des séances et des exercices associés (relation 1-N avec suppression en cascade `CASCADE`).
- Calcul automatique du volume total et de la durée totale d'une séance.
- Persistance des préférences utilisateur via `SharedPreferences` (thème, tri, options).
- Intents explicites et implicites (partage de séance, ajout au calendrier, etc.).
- Support bilingue **Français / Anglais** et adaptation aux orientations **portrait / paysage**.

## Compilation et exécution
1. Ouvrir le projet dans **Android Studio**.
2. Synchroniser Gradle et vérifier la configuration JDK (JDK 21 / JBR recommandé).
3. Lancer l'application sur un émulateur ou un appareil Android, ou générer l'APK via `Build > Build Bundle(s) / APK(s) > Build APK(s)`.
