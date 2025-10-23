# 🚗 Park'IUT – Application de Gestion des Parkings de Toulouse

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


erDiagram
    user {
        INT id PK
        CHAR(2) state
        BYTE[] profile_picture
    }

    user_article {
        INT user_id PK,FK
        INT article_id PK,FK "Some comment"
    }

    article {
        INT article_id PK
        VARCHAR(255) slug UK
    }

    user }|--o{ user_article : author
    user_article }|--|| article : written





