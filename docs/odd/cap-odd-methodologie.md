# Cap ODD – Méthodologie d'analyse des programmes

Cadrage validé le 28 novembre 2026 – version 1

## 1. Objet

Comparer les propositions des candidats à l'élection présidentielle de 2027 au regard des 17 Objectifs de développement durable (ODD) de l'ONU, avec deux angles de lecture : par candidat et par ODD.

## 2. Référentiels

- **Référentiel mondial** : les 17 ODD et leurs 169 cibles adoptés par l'ONU en 2015 (horizon 2030).
- **Référentiel national** : le tableau de bord français de 98 indicateurs de suivi des ODD, défini en 2018 par le Conseil national de l'information statistique (Cnis) et publié chaque année par l'Insee (édition de mai 2026 : https://www.insee.fr/fr/statistiques/2654964).
- **Tendances officielles de la France** : datavisualisations du CGDD/SDES (https://www.statistiques.developpement-durable.gouv.fr/indicateurs-nationaux-de-developpement-durable) et Agenda 2030 en France (https://www.agenda-2030.fr/).
- **Grille embarquée** : `app/src/main/assets/odd_grid_fr.json` – les 17 ODD et une sélection de cibles pertinentes à l'échelle de la France, chargée par l'application.

## 3. Collecte des propositions

Pour chaque candidat, trois types de sources sont admis, par ordre de fiabilité décroissante :

1. **Programme officiel** ou site de campagne (dans l'application : import PDF, photo, OCR ML Kit) ;
2. **Déclarations sourcées** : interviews, discours, tribunes (date + média + URL obligatoires) ;
3. **Propositions de loi et votes parlementaires** (Assemblée nationale, Sénat – l'application interroge déjà l'API NosDéputés.fr / NosSénateurs.fr).

Règle absolue : une proposition sans source datée et accessible n'est pas notée. Chaque proposition comporte un extrait cité ou une paraphrase fidèle, jamais d'interprétation libre.

## 4. Rattachement et notation

- Chaque proposition est rattachée à une ou plusieurs cibles de la grille (codes officiels ONU, ex. 13.2), en plus de son thème actuel.
- La contribution de la proposition à la cible est notée : **favorable**, **neutre** ou **opposée**.
- Chaque notation est accompagnée d'une **justification obligatoire** : une phrase factuelle, vérifiable, sans jugement de valeur.
- **Pas de score global pondéré en version 1** : pas de pondération entre les ODD, pas de classement « meilleur candidat ». Ce choix méthodologique vise la neutralité : l'application présente des faits rattachés à des cibles officielles, elle ne note pas les candidats.

## 5. Neutralité et limites

- Aucune hiérarchie entre les ODD n'est établie.
- Les propositions notées ne préjugent ni de la sincérité ni de la faisabilité des engagements.
- L'état d'avancement de la France par ODD (sources Insee/CGDD) est affiché **séparément** des notations des candidats, comme panneau de contexte.
- Fin 2026, la plupart des programmes complets ne sont pas publiés : la base est incrémentale, chaque donnée est datée, les programmes officiels deviendront la source prioritaire dès leur publication (début 2027).
- Le rattachement initial d'une proposition à une cible peut être proposé automatiquement (mots-clés, comme le classifieur de thèmes existant), mais toute notation doit être validée ou corrigée à la main avant d'être comptée.

## 6. Gouvernance des données

- Grille : `app/src/main/assets/odd_grid_fr.json`, versionnée (champ `version`), livrée avec l'application.
- Mesures : dans l'application, les propositions (Room) portent le rattachement ODD ; le contrat d'export/import JSON est défini dans `docs/odd/schema-mesures.md`.
- Toute modification d'une notation existante met à jour sa date (updatedAt).
- Schéma détaillé et règles de saisie : `docs/odd/schema-mesures.md`.
