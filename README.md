# 📱 README — LAB 11 : GPS et Map

## 🎓 Cours

Programmation Mobile : Android avec Java

### 🎯 Objectif

Réaliser une application Android permettant :

d’afficher une carte,
de demander la permission de localisation,
de récupérer la position GPS de l’utilisateur,
d’afficher un marker sur la carte,
de centrer et zoomer sur la position actuelle.

###  🧰 Technologies utilisées

Dans ce projet, nous avons travaillé avec :

Android Studio
Java
OpenStreetMap
Bibliothèque osmdroid
LocationManager (Android SDK)

### 🗂️ Structure du projet

Les fichiers principaux sont :

MapsActivity.java → logique GPS et carte

activity_maps.xml → interface utilisateur

AndroidManifest.xml → gestion des permissions

build.gradle.kts → dépendances

### 🔐 Permissions utilisées

````
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_FINE_LOCATION" />
<uses-permission android:name="android.permission.ACCESS_COARSE_LOCATION" />
````
### 📦 Dépendance

````
implementation("org.osmdroid:osmdroid-android:6.1.20")
````
### ⚙️ Fonctionnement


L’application affiche une carte OpenStreetMap.
Elle demande la permission de localisation.
Une fois la permission accordée :
la position GPS est récupérée,
un marker est affiché sur la position.
La carte se centre automatiquement sur cette position.
Les coordonnées (latitude et longitude) sont affichées.
La position est mise à jour en temps réel.


### 🧪 Résultat

✔ Carte affichée

✔ Permission demandée

✔ Position détectée

✔ Marker affiché

✔ Zoom automatique

✔ Fonctionne sur téléphone


https://github.com/user-attachments/assets/b1e4458d-5765-4517-aa84-85338ff6bc1e

