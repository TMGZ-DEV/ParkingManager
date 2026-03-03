# 🚗 Park'IUT – Application de Gestion des stationnements dans Toulouse

---

## 📌 Aperçu du projet
**Park'IUT** est une application conçue pour simplifier la gestion du stationnement à Toulouse.
Le projet s'adresse aussi bien aux utilisateurs (qui ont besoin d'informations claires sur les zones de stationnement, les tarifs, la disponibilité et les paiements) qu'aux administrateurs (qui ont besoin d'outils de gestion et de suivi performants). 

Le projet suit une méthodologie Agile Scrum avec des sprints itératifs pour livrer progressivement :
- Affichage des zones de stationnement (jaune, orange, rouge, verte, bleue)
- Liste et détails des parkings publics et relais
- Informations sur la disponibilité et les tarifs en temps réel
- Système de paiement intégré
- Tableau de bord de gestion pour les administrateurs

---

## 📖 Table des Matières
- [Aperçu du projet](#-aperçu-du-projet)
- [Membres de l'équipe](#-membres-de-lequipe)
- [Tableau Agile](#-tableau-agile)
- [Fichier de l'équipe](#-fichier-de-lequipe)

---

## 👥 Membres de l'équipe
| Rôle            | Nom & Prénom     | Mail IUT                            | Identifiant IUT |
|-----------------|------------------|------------------------------------ |-----------------|
| Product Owner   | Fernendez Pascal | pascal.fernendez@iut-tlse3.fr       | Unknown         |
| Scrum Master    | Minguez Tom      | tom.minguez@etu.iut-tlse3.fr        | MNT5267A        |
| Developper      | Innocenti Julien | julien.innocenti@etu.iut-tlse3.fr   | NNJ5499A        |
| Developer       | Mankowski Julien | julien.mankowski@etu.iut-tlse3.fr   | MNJ5124A        |
| Developer       | Roszak Roman     | roman.roszak-croels@etu.iut-tlse3.fr| RSR5187A        |

---

## 📊 Tableau Agile
👉 [Accéder au tableau Agile de GitLab](https://gitlab.info.iut-tlse3.fr/tmin_jinn_jman_rros/sae-s3s4-2025-2026-tmin_jinn_jman_rros/-/boards)

---

## 📂 Fichier de l'équipe
👉 [Accéder au dossier de l'équipe](https://gitlab.info.iut-tlse3.fr/tmin_jinn_jman_rros/sae-s3s4-2025-2026-tmin_jinn_jman_rros.git)

---


```mermaid
erDiagram
        CONTACT }|--|| METHODECARTEPAIEMENT : "Utiliser"
        METHODECARTEPAIEMENT ||--o{ TRANSACTION : "Sauvegarder"
        CONTACT o{--|| ABONNEMENT : "Abonner"
        TYPEABONNEMENT ||--o{ ABONNEMENT : "Comprendre"
        CONTACT }|--|| VEHICULE : "Posséder"
        VEHICULE ||--o{ STATIONNEMENT : "Stationner"
        VOIRIE ||--o{ STATIONNEMENT : "StationnerVoirie"
        PARKING ||--o{ STATIONNEMENT : "StationnerParking"
        PARKING ||--o{ PARKINGAREA : "Trouver"

```





