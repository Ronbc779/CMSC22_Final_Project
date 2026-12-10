<div align="center">

# 🌸 Dah-li-a Na: Flower-raising Simulator 🌸
### CMSC 22 Final Project
#### Group Name: (P. et al., 2026)

</div>

## Members

| # | Name |
|---|---|
| 1 | Ronhitz B. Cabungcag |
| 2 | Matthew Kyle R. Gan |
| 3 | Carl Symon Lacurom |
| 4 | Leila Kerstine S. Masmela |
| 5 | Dodi Sambo |

---

## Description
**Dah-li-a Na** is a Java Swing flower shop management simulator demonstrating core Object-Oriented Programming (OOP) principles, SOLID design, and classic software design patterns. Players cultivate a garden across multiple unlockable plots, manage hydration and random pests/weeds, purchase seeds and care supplies, and fulfill timed orders for distinct customer archetypes to raise their shop's reputation from 50 to 100.

---

## Key Features
| Feature | Description |
|---|---|
| **Accelerated Game Clock** | Real-time simulation running at 10x game speed (`1 real second = 10 game seconds`), driving plant growth, water decay, problems, and customer patience. |
| **Hydration & Growth Stages** | Plants progress through `Seed`, `Bud`, `Sprout`, `Adult`, and `Flowering` stages; water drains continuously and plants wilt (`Dead`) if neglected. |
| **Five Distinct Plants** | **Tulip**, **Rose**, **Sunflower**, **Cactus** (perennial—regrows back to `Adult` after harvesting), and **Poppy**, each with unique growth rates, water lifespans, and market prices. |
| **Pests, Weeds & Care Items** | Random `Insects` and `Weeds` pause growth and threaten plants until cured with **Insecticide** or **Weed Spray**; **Fertilizer** permanently boosts a plant's growth speed by 50%. |
| **Customer Archetypes & Drag-and-Drop** | **Regular**, **Picky** (short patience, 1.5x payout), and **Bulk** (large orders, 0.9x unit price, high reputation) customers arrive dynamically and accept harvested flowers via Swing drag-and-drop. |
| **Progressive Difficulty & Plots** | New flower orders, customer types, and hazards unlock over time while players reinvest profits into unlocking up to 6 garden plots. |

---

## Architecture & Design Patterns
* **Observer Pattern:** `GameClock` notifies `TickObserver` subscribers (`Plant`, `CustomerQueue`, `GardenWindow`, `GameManager`), while `Player` and `Inventory` notify `ChangeObserver` UI windows (`GardenWindow`, `ShopWindow`, `CustomerWindow`).
* **State Pattern:** `PlantStage` (`Seed`, `Bud`, `Sprout`, `Adult`, `Flowering`, `Dead`) encapsulates stage transitions and sprite selection.
* **Factory & Builder Patterns:** `PlantFactory` uses `Plant.Builder` to construct configured plant instances; `CustomerFactory` generates randomized customers scaled by `Difficulty`.
* **Strategy / Polymorphism:** `CareItem` (`Fertilizer`, `Insecticide`, `WeedSpray`), `Problem` (`Insects`, `Weeds`), and `Customer` subclasses encapsulate behavior without conditional type-checking in the UI.
* **Singleton Pattern:** `CustomerSprites` and `PlantImageSet` implementations cache and reuse scaled `ImageIcon` assets.

---

## How to Compile, Run, and Test
Ensure you are in the project root directory containing the `.java` files, `sprites/`, and `customerSprites/` folders:

```bash
# Compile all source and test files
javac *.java

# Run the game
java Main

# Run the automated test suite
java GameTest