# Cap ODD – Schéma de données des mesures

Contrat d'export/import JSON des propositions notées ODD, et correspondance avec les entités Room de l'application.

## Grille

Chargée depuis `app/src/main/assets/odd_grid_fr.json` : les 17 ODD, chacun avec ses cibles retenues pour la France (code ONU, libellé, couleur officielle ONU).

## Proposition notée (contrat JSON)

    {
      "id": "ruffin-climat-2026-001",
      "candidateId": 3,
      "date": "2026-11-20",
      "theme": "écologie",
      "titre": "Titre court de la proposition",
      "extrait": "Citation ou paraphrase fidèle de la proposition",
      "source": {
        "type": "programme | declaration | interview | proposition-loi | vote",
        "label": "Média, édition ou institution",
        "url": "https://…",
        "date": "2026-11-20"
      },
      "odd": [
        {
          "cible": "13.2",
          "contribution": "favorable | neutre | opposee",
          "justification": "Une phrase factuelle justifiant la notation."
        }
      ],
      "statut": "annonce | programme | revendique",
      "updatedAt": "2026-11-28"
    }

## Correspondance Room

- `Proposition` (existante) : ajouter un champ `oddCible` (code ONU, ex. "13.2", nullable), `oddContribution` (enum FAVORABLE / NEUTRE / OPPOSEE, nullable), `oddJustification` (texte, nullable), `oddUpdatedAt` (date).
- Une proposition peut concerner plusieurs cibles : soit une relation `PropositionOddLink` (propositionId, cible, contribution, justification), soit plusieurs entrées dans une table dédiée. Recommandé : table dédiée `OddLink` pour autoriser le multi-rattachement.
- `candidateId` = clé du candidat dans la base Room.

## Règles de saisie

1. Aucune notation sans source datée et accessible (URL obligatoire).
2. Les codes de cibles (champ `cible`) doivent exister dans `odd_grid_fr.json`.
3. `contribution` prend l'une des trois valeurs : favorable, neutre, opposee.
4. Toute notation comporte une justification factuelle ; pas de jugement de valeur.
5. Une proposition peut être rattachée à plusieurs cibles, voire plusieurs ODD.
6. Le rattachement automatique (mots-clés, comme le classifieur de thèmes) est une suggestion : toute notation compte seulement après validation manuelle.
7. Toute modification d'une notation existante met à jour `updatedAt`.

## Convention d'identifiant

Format : `<candidat>-<theme>-<annee>-<numero>` (ex. `ruffin-climat-2026-001`).
