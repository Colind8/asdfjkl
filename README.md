# asdfjkl;
CS.3354.R01
Colin C.

# The Alchemist
This is a turn-based adventure game where you brew potions to defeat enemies.

## Setup
Requires Java 25. Entry-point class is `Game.java`.

To play, run `java Game.java`. After entering a name, explore locations by scavenging
for ingredients, starting random encounters, and traveling to connected locations.
Winning a battle awards experience and shows the winnings before returning to the
location overview.

## How to play
You need to defeat the enemy by brewing a potion. Potions are created with ingredients in your inventory. Each ingredient has a unique effect that can apply to the potion.

When you create a potion, you can throw it at either yourself or your enemies.

The effect of the potion will activate when their turn starts. (for now potions just change HP).

Use check to view you or your enemy's health, description, and applied effects.

## Completed features
- Battle system
- Inventory system
- Potion brewing
- Enemy implementation
- Status effects

## Known limitations
Game not throughly tested, mostly end conditions.

## Planned features
- Explorable world (on a linear path)
- Shop system
- Finding ingredients in the wild
- Upgrades
- Limits for potion brewing