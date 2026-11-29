# UnitedQuarters

Subdivide UnitedLands settlements into 3D areas ("quarters") that can be owned, rented out and given their own permissions.

UnitedQuarters is a fork of [Quarters](https://github.com/jwkerr/Quarters) by **Fruitloopins** (jwkerr), with contributions from **Warriorrr**, originally written for Towny. This fork has been reworked to run on [UnitedLands](https://github.com/United-Lands/UnitedLands) and [UnitedLib](https://github.com/United-Lands/UnitedLib) instead of Towny. All credit for the original design and most of the code goes to the original authors.

## Features

Players use a wand (flint by default) or commands to select two corners forming a cuboid, then turn it into a quarter with `/q selection add` and `/q create`. While holding the wand, the player's current selection and the quarters in the settlement they're standing in are outlined with particles.

![Quarter outlines](images/2023-10-21_17.34.33.png)

## Building

This module is built as part of the [United-Lands Root](https://github.com/United-Lands/Root) Maven project. It depends on UnitedLands and UnitedLib.

## License

Like the original Quarters, this project is licensed under the [GNU General Public License v3.0](LICENSE).
