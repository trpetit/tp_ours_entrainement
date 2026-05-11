[![Review Assignment Due Date](https://classroom.github.com/assets/deadline-readme-button-22041afd0340ce965d47ae6ef1cefeee28c7c493a6346c4f15d667ab976d596c.svg)](https://classroom.github.com/a/zZLmYEUE)

# Membres du groupe :

- Matias ZOCLI
- Bastien DUBILE
- Tristan PETIT

# Remarques :

- On a pas implémenté les chasseurs "Jumeaux" car on a eu des difficultés et un manque de temps concernant ce chasseur.
- Les conditions en jeu pour tester le chasseur "prêteur" ont été compliquées, on a seulement réalisé l'implémentation.

# Explication des choix techniques et conceptuels :

## Design Pattern : Strategy

**Où :** `HunterStrategy` + ses implémentations / comportements de `HunterTest`.

La classe centrale `HunterTest` ne contient aucune logique métier en dur. Son comportement est entièrement délégué :

- **Stratégie globale** (`HunterStrategy`) : détermine le rôle du chasseur à chaque cycle.
    - `ClassicHunterStrategy` : chasseur standard — emprunte, s'équipe, chasse, vend, rembourse.
    - `CityTraderStrategy` : citadin — consomme une file partagée de peaux et les revend en ville.
    - `LenderStrategy` : étend `ClassicHunterStrategy` — une fois ses dettes remboursées, il dépose son équipement au
      comptoir pour le louer.

- **Comportements fins** (sous-package `behavior`) : chaque étape du cycle est isolée dans une interface dédiée,
  permettant de les combiner librement.
    - `BorrowBehavior` → `ClassicBorrowBehavior` : demande de prêt au service financier.
    - `EquipBehavior` → `BuyEquipBehavior` : achat d'un fusil et d'un chien.
    - `HuntBehavior` → `ForestHuntBehavior` : chasse en forêt.
    - `SellBehavior` → `QueueSellBehavior` : dépose la peau dans la file des citadins.
    - `RepayBehavior` → `StandardRepayBehavior` : remboursement partiel ou total de la dette.

---

## Design Pattern : Observer

**Où :** `EquipmentSubject` / `EquipmentObserver` — `RentalDesk` notifie les chasseurs abonnés.

Pour implémenter le mécanisme de location d'équipement, nous avons utilisé le pattern Observer :

- `RentalDesk` (Singleton) joue le rôle de **sujet** (`EquipmentSubject`) : il maintient une liste d'observateurs et les
  notifie dès qu'un équipement est disponible à la location.
- `ClassicHunterStrategy` implémente `EquipmentObserver` : à réception de la notification `onEquipmentAvailable()`, le
  chasseur sait qu'il peut tenter de louer l'équipement lors de son prochain cycle.

---

## Design Pattern : Decorator

**Où :** `FakeQualitySellBehavior` décore `SellBehavior` / `FakeHighBearSkinQuality` décore `BearSkin`.

Pour simuler un chasseur fraudeur (le **Faussaire**), nous avons appliqué le pattern Decorator :

- `FakeHighBearSkinQuality` implémente `BearSkin` et **enveloppe** un `BearSkin` réel passé en constructeur. Il
  surcharge uniquement `getQuality()` pour retourner `SkinQuality.HIGH`, quelle que soit la qualité réelle de la peau.
- `FakeQualitySellBehavior` implémente `SellBehavior` et **enveloppe** n'importe quel `SellBehavior` existant. Avant
  de déléguer, il remplace la peau par un `FakeHighBearSkinQuality`
- Le Faussaire est un `HunterTest` standard dont le seul `SellBehavior` est
  `new FakeQualitySellBehavior(new QueueSellBehavior())`. Aucune sous-classe n'est nécessaire.

---

## Design Pattern : Singleton

**Où :** `RentalDesk`.

Le comptoir de location est unique dans toute la simulation. Il est implémenté comme un Singleton.

---

## Gestion de la concurrence

Toutes les interactions avec les services partagés (armurerie, chenil, service financier) sont protégées par des blocs
`synchronized` sur l'objet service concerné. Les méthodes de `RentalDesk` sont également synchronisées pour éviter les
conditions de course lors des dépôts et locations.

La vente des peaux transite par une `LinkedBlockingQueue` dans `CityTraderStrategy`, assurant un échange thread-safe
entre les chasseurs producteurs et les citadins consommateurs.
