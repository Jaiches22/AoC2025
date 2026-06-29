# Advent of Code 2025 — Enunciados

Recopilación de los enunciados de los 12 ejercicios resueltos en este proyecto.
Cada día incluye la **Parte 1** y la **Parte 2** (cuando existe) y la respuesta obtenida.

> Nota: el Día 12 solo tiene Parte 1.

## Índice
- [Day 1: Secret Entrance](#day-1-secret-entrance)
- [Day 2: Gift Shop](#day-2-gift-shop)
- [Day 3: Lobby](#day-3-lobby)
- [Day 4: Printing Department](#day-4-printing-department)
- [Day 5: Cafeteria](#day-5-cafeteria)
- [Day 6: Trash Compactor](#day-6-trash-compactor)
- [Day 7: Laboratories](#day-7-laboratories)
- [Day 8: Playground](#day-8-playground)
- [Day 9: Movie Theater](#day-9-movie-theater)
- [Day 10: Factory](#day-10-factory)
- [Day 11: Reactor](#day-11-reactor)
- [Day 12: Christmas Tree Farm](#day-12-christmas-tree-farm)

---

## Day 1: Secret Entrance

The safe has a dial with only an arrow on it; around the dial are the numbers 0 through 99 in order. As you turn the dial, it makes a small click noise as it reaches each number.

The attached document (your puzzle input) contains a sequence of rotations, one per line, which tell you how to open the safe. A rotation starts with an `L` or `R` which indicates whether the rotation should be to the left (toward lower numbers) or to the right (toward higher numbers). Then, the rotation has a distance value which indicates how many clicks the dial should be rotated in that direction.

So, if the dial were pointing at 11, a rotation of `R8` would cause the dial to point at 19. After that, a rotation of `L19` would cause it to point at 0.

Because the dial is a circle, turning the dial left from 0 one click makes it point at 99. Similarly, turning the dial right from 99 one click makes it point at 0.

So, if the dial were pointing at 5, a rotation of `L10` would cause it to point at 95. After that, a rotation of `R5` could cause it to point at 0.

The dial starts by pointing at 50.

### Part One
The actual password is the number of times the dial is left pointing at 0 after any rotation in the sequence.

Example rotations:
```
L68
L30
R48
L5
R60
L55
L1
L99
R14
L82
```

Following these rotations:
```
The dial starts by pointing at 50.
L68 -> 82
L30 -> 52
R48 -> 0
L5  -> 95
R60 -> 55
L55 -> 0
L1  -> 99
L99 -> 0
R14 -> 14
L82 -> 32
```
The dial points at 0 a total of three times, so the password in this example is **3**.

**What's the actual password to open the door?**

> Puzzle answer: **1036**

### Part Two
Using "method 0x434C49434B" you count the number of times any click causes the dial to point at 0, regardless of whether it happens during a rotation or at the end of one.

With the same example, the dial points at 0 three times at the end of a rotation, plus three more times during a rotation, so the new password would be **6**.

Be careful: if the dial were pointing at 50, a single rotation like `R1000` would cause the dial to point at 0 ten times before returning back to 50.

**Using password method 0x434C49434B, what is the password to open the door?**

> Puzzle answer: **6228**

---

## Day 2: Gift Shop

You only have a few product ID ranges (your puzzle input) that you'll need to check. For example:
```
11-22,95-115,998-1012,1188511880-1188511890,222220-222224,
1698522-1698528,446443-446449,38593856-38593862,565653-565659,
824824821-824824827,2121212118-2121212124
```
(The ID ranges are wrapped here for legibility; in your input, they appear on a single long line.)

The ranges are separated by commas (`,`); each range gives its first ID and last ID separated by a dash (`-`).

None of the numbers have leading zeroes; `0101` isn't an ID at all (`101` is a valid ID that you would ignore).

### Part One
An ID is invalid if it is made only of some sequence of digits repeated **twice**. So `55` (`5` twice), `6464` (`64` twice), and `123123` (`123` twice) would all be invalid IDs.

From the example:
- `11-22` has two invalid IDs, `11` and `22`.
- `95-115` has one invalid ID, `99`.
- `998-1012` has one invalid ID, `1010`.
- `1188511880-1188511890` has one invalid ID, `1188511885`.
- `222220-222224` has one invalid ID, `222222`.
- `1698522-1698528` contains no invalid IDs.
- `446443-446449` has one invalid ID, `446446`.
- `38593856-38593862` has one invalid ID, `38593859`.
- The rest of the ranges contain no invalid IDs.

Adding up all the invalid IDs in this example produces `1227775554`.

**What do you get if you add up all of the invalid IDs?**

> Puzzle answer: **38437576669**

### Part Two
Now, an ID is invalid if it is made only of some sequence of digits repeated **at least twice**. So `12341234` (`1234` two times), `123123123` (`123` three times), `1212121212` (`12` five times), and `1111111` (`1` seven times) are all invalid IDs.

From the same example:
- `11-22` still has two invalid IDs, `11` and `22`.
- `95-115` now has two invalid IDs, `99` and `111`.
- `998-1012` now has two invalid IDs, `999` and `1010`.
- `1188511880-1188511890` still has one invalid ID, `1188511885`.
- `222220-222224` still has one invalid ID, `222222`.
- `1698522-1698528` still contains no invalid IDs.
- `446443-446449` still has one invalid ID, `446446`.
- `38593856-38593862` still has one invalid ID, `38593859`.
- `565653-565659` now has one invalid ID, `565656`.
- `824824821-824824827` now has one invalid ID, `824824824`.
- `2121212118-2121212124` now has one invalid ID, `2121212121`.

Adding up all the invalid IDs in this example produces `4174379265`.

**What do you get if you add up all of the invalid IDs using these new rules?**

> Puzzle answer: **49046150754**

---

## Day 3: Lobby

The batteries are each labeled with their joltage rating, a value from 1 to 9 (your puzzle input). For example:
```
987654321111111
811111111111119
234234234234278
818181911112111
```
The batteries are arranged into banks; each line of digits corresponds to a single bank. Within each bank you turn on exactly N batteries; the joltage produced equals the number formed by the digits on the batteries you turned on (you cannot rearrange batteries).

### Part One
Turn on exactly **two** batteries per bank to make the largest possible joltage. In the example:
- `987654321111111` → `98` (first two batteries).
- `811111111111119` → `89` (the `8` and the `9`).
- `234234234234278` → `78` (last two batteries).
- `818181911112111` → `92`.

Total output joltage: `98 + 89 + 78 + 92 = 357`.

**Find the maximum joltage possible from each bank; what is the total output joltage?**

> Puzzle answer: **17095**

### Part Two
Now make the largest joltage by turning on exactly **twelve** batteries within each bank (12 digits per bank's output instead of two). For the same example:
- `987654321111111` → `987654321111`
- `811111111111119` → `811111111119`
- `234234234234278` → `434234234278`
- `818181911112111` → `888911112111`

Total: `987654321111 + 811111111119 + 434234234278 + 888911112111 = 3121910778619`.

**What is the new total output joltage?**

> Puzzle answer: **168794698570517**

---

## Day 4: Printing Department

The rolls of paper (`@`) are arranged on a large grid (your puzzle input). For example:
```
..@@.@@@@.
@@@.@.@.@@
@@@@@.@.@@
@.@@@@..@.
@@.@@@@.@@
.@@@@@@@.@
.@.@.@.@@@
@.@@@.@@@@
.@@@@@@@@.
@.@.@@@.@.
```
A forklift can only access a roll of paper if there are **fewer than four** rolls of paper in the eight adjacent positions.

### Part One
In the example, there are 13 rolls of paper that can be accessed by a forklift.

**How many rolls of paper can be accessed by a forklift?**

> Puzzle answer: **1451**

### Part Two
Once a roll can be accessed, it can be removed. Once removed, the forklifts might be able to access more rolls, which they might also remove. The process repeats; in each round, all currently-accessible rolls are removed simultaneously, then accessibility is recomputed. Stop once no more rolls are accessible.

In the example, a total of 43 rolls of paper can be removed (rounds removing 13, 12, 7, 5, 2, 1, 1, 1, 1).

**How many rolls of paper in total can be removed by the Elves and their forklifts?**

> Puzzle answer: **8701**

---

## Day 5: Cafeteria

The database consists of a list of fresh ingredient ID ranges, a blank line, and a list of available ingredient IDs. For example:
```
3-5
10-14
16-20
12-18

1
5
8
11
17
32
```
The fresh ID ranges are inclusive: `3-5` means IDs `3`, `4`, and `5` are all fresh. Ranges can overlap; an ID is fresh if it is in any range.

### Part One
Determine which of the available IDs are fresh:
- `1` is spoiled (not in any range).
- `5` is fresh (range `3-5`).
- `8` is spoiled.
- `11` is fresh (range `10-14`).
- `17` is fresh (ranges `16-20` and `12-18`).
- `32` is spoiled.

So `3` of the available IDs are fresh.

**How many of the available ingredient IDs are fresh?**

> Puzzle answer: **758**

### Part Two
Now the second section (available IDs) is irrelevant. Find all IDs that the fresh ranges consider to be fresh (the size of the union of all ranges). For the example ranges, the fresh IDs are `3, 4, 5, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20` — a total of `14`.

**How many ingredient IDs are considered to be fresh according to the fresh ingredient ID ranges?**

> Puzzle answer: **343143696885053**

---

## Day 6: Trash Compactor

The math worksheet (your puzzle input) consists of a list of problems; each problem has a group of numbers that need to be either added (`+`) or multiplied (`*`) together. The problems are presented next to each other in a very long horizontal list. For example:
```
123 328  51 64 
 45 64  387 23 
  6 98  215 314
*   +   *   +  
```
Each problem's numbers are arranged vertically; at the bottom of the problem is the symbol for the operation. Problems are separated by a full column of only spaces. The left/right alignment of numbers within each problem can be ignored.

### Part One
Read each problem **by rows**. The example contains four problems:
- `123 * 45 * 6 = 33210`
- `328 + 64 + 98 = 490`
- `51 * 387 * 215 = 4243455`
- `64 + 23 + 314 = 401`

The grand total is `33210 + 490 + 4243455 + 401 = 4277556`.

**What is the grand total found by adding together all of the answers to the individual problems?**

> Puzzle answer: **4076006202939**

### Part Two
Cephalopod math is written **right-to-left in columns**. Each number is given in its own column, with the most significant digit at the top and the least significant at the bottom. Reading the same example right-to-left:
- Rightmost: `4 + 431 + 623 = 1058`
- Second from right: `175 * 581 * 32 = 3253600`
- Third from right: `8 + 248 + 369 = 625`
- Leftmost: `356 * 24 * 1 = 8544`

Grand total: `1058 + 3253600 + 625 + 8544 = 3263827`.

**What is the grand total found by adding together all of the answers to the individual problems?**

> Puzzle answer: **7903168391557**

---

## Day 7: Laboratories

A tachyon beam enters the manifold (your puzzle input) at the location marked `S`; beams always move downward. They pass freely through empty space (`.`). If a beam encounters a splitter (`^`), the beam is stopped; instead, a new beam continues from the immediate left and from the immediate right of the splitter.

For example:
```
.......S.......
...............
.......^.......
...............
......^.^......
...............
.....^.^.^.....
...............
....^.^...^....
...............
...^.^...^.^...
...............
..^...^.....^..
...............
.^.^.^.^.^...^.
...............
```
The beam splits repeatedly until all beams reach a splitter or exit the manifold.

### Part One
In this example, a tachyon beam is split a total of 21 times.

**How many times will the beam be split?**

> Puzzle answer: **1590**

### Part Two
With a quantum tachyon manifold, a single particle takes both the left and right path at each splitter. Using the many-worlds interpretation, each time a particle reaches a splitter, time itself splits: one timeline goes left, the other goes right. You need the number of timelines active after a single particle completes all of its possible journeys.

In the example, the particle ends up on 40 different timelines.

**In total, how many different timelines would a single tachyon particle end up on?**

> Puzzle answer: **20571740188555**

---

## Day 8: Playground

You have a list of all of the junction boxes' positions in 3D space (your puzzle input). For example:
```
162,817,812
57,618,57
906,360,560
592,479,940
352,342,300
466,668,158
542,29,236
431,825,988
739,650,466
52,470,668
216,146,977
819,987,18
117,168,530
805,96,715
346,949,466
970,615,88
941,993,340
862,61,35
984,92,344
425,690,689
```
Connect pairs of junction boxes that are as close together as possible according to straight-line distance. When two boxes are connected, they become part of the same circuit. Connecting two boxes already in the same circuit does nothing.

### Part One
After making the ten shortest connections in the example, there are 11 circuits: one of size 5, one of size 4, two of size 2, and seven of size 1. Multiplying the sizes of the three largest circuits (5, 4, 2) produces 40.

Connect together the **1000 pairs** of junction boxes which are closest together.

**What do you get if you multiply together the sizes of the three largest circuits?**

> Puzzle answer: **117000**

### Part Two
Keep connecting the closest unconnected pairs until they are all in one large circuit. In the example, the first connection causing a single circuit is between `216,146,977` and `117,168,530`; multiplying the X coordinates (216 and 117) produces 25272.

**What do you get if you multiply together the X coordinates of the last two junction boxes you need to connect?**

> Puzzle answer: **8368033065**

---

## Day 9: Movie Theater

Some of the tiles are red; you have a list of where the red tiles are located (your puzzle input). For example:
```
7,1
11,1
11,7
9,7
9,5
2,5
2,3
7,3
```
Showing red tiles as `#`:
```
..............
.......#...#..
..............
..#....#......
..............
..#......#....
..............
.........#.#..
..............
```
You can choose any two red tiles as the opposite corners of your rectangle.

### Part One
Find the largest rectangle possible using two red tiles as opposite corners. In the example, the largest area is 50 (between `2,5` and `11,1`).

**What is the largest area of any rectangle you can make?**

> Puzzle answer: **4786902990**

### Part Two
Now the rectangle can only include red or green tiles. Every red tile is connected to the previous and next red tile by a straight line of green tiles (the list wraps). Adjacent tiles in the list are always on the same row or column. In addition, all tiles inside this loop of red and green tiles are also green.

The rectangle still must have red tiles in opposite corners, but any other tiles it includes must now be red or green. In the example, the largest such rectangle has area 24 (between `9,5` and `2,3`).

**What is the largest area of any rectangle you can make using only red and green tiles?**

> Puzzle answer: **1571016172**

---

## Day 10: Factory

The manual describes one machine per line (your puzzle input). Each line contains an indicator light diagram in `[square brackets]`, one or more button wiring schematics in `(parentheses)`, and joltage requirements in `{curly braces}`. For example:
```
[.##.] (3) (1,3) (2) (2,3) (0,2) (0,1) {3,5,4,7}
[...#.] (0,2,3,4) (2,3) (0,4) (0,1,2) (1,2,3,4) {7,5,12,7,2}
[.###.#] (0,1,2,3,4) (0,3,4) (0,1,2,4,5) (1,2) {10,11,11,5,10,5}
```

### Part One
The indicator lights are all initially off; the goal is to match the diagram (`.` off, `#` on). A button schematic like `(0,3,4)` toggles the first, fourth, and fifth lights each time it's pressed. You can press each button any non-negative integer number of times. Find the fewest total presses required to correctly configure all indicator lights for all machines.

In the example: machine 1 needs 2, machine 2 needs 3, machine 3 needs 2 → `2 + 3 + 2 = 7`.

**What is the fewest button presses required to correctly configure the indicator lights on all of the machines?**

> Puzzle answer: **434**

### Part Two
Now switch the buttons to increasing joltage levels (ignore the indicator diagrams). Each machine has a set of counters (one per joltage requirement), all initially 0; the goal is to match `{a,b,...}`. A button schematic like `(1,3)` now increases the second and fourth counters by 1 each press. Find the fewest total presses to configure each machine's counters.

In the example: machine 1 needs 10, machine 2 needs 12, machine 3 needs 11 → `10 + 12 + 11 = 33`.

**What is the fewest button presses required to correctly configure the joltage level counters on all of the machines?**

> Puzzle answer: **15132**

---

## Day 11: Reactor

You have a list of the devices and their outputs (your puzzle input). For example:
```
aaa: you hhh
you: bbb ccc
bbb: ddd eee
ccc: ddd eee fff
ddd: ggg
eee: out
fff: out
ggg: out
hhh: ccc fff iii
iii: out
```
Each line gives a device followed by the devices to which its outputs are attached. Data only flows from a device through its outputs; it can't flow backwards.

### Part One
Find every path from `you` to `out`. In this example there are 5 such paths:
```
you -> bbb -> ddd -> ggg -> out
you -> bbb -> eee -> out
you -> ccc -> ddd -> ggg -> out
you -> ccc -> eee -> out
you -> ccc -> fff -> out
```

**How many different paths lead from `you` to `out`?**

> Puzzle answer: **615**

### Part Two
Find every path from `svr` to `out` that visits **both** `dac` and `fft` (in any order). For example:
```
svr: aaa bbb
aaa: fft
fft: ccc
bbb: tty
tty: ccc
ccc: ddd eee
ddd: hub
hub: fff
eee: dac
dac: fff
fff: ggg hhh
ggg: out
hhh: out
```
There are eight `svr`→`out` paths, but only `2` of them visit both `dac` and `fft`.

**Find all of the paths that lead from `svr` to `out`. How many of those paths visit both `dac` and `fft`?**

> Puzzle answer: **303012373210128**

---

## Day 12: Christmas Tree Farm

> This puzzle has only **Part One**.

The input first lists the present shapes, then the size of the region under each tree and the number of presents of each shape that need to fit there. For example:
```
0:
###
##.
##.

1:
###
##.
.##

2:
.##
###
##.

3:
##.
###
##.

4:
###
#..
###

5:
###
.#.
###

4x4: 0 0 0 0 2 0
12x5: 1 0 1 0 2 2
12x5: 1 0 1 0 3 2
```
Each shape starts with its index and a colon, then the shape (`#` is part of the shape, `.` is not). Each region line starts with the width and length (`12x5` = 12 wide, 5 long); the rest lists the quantity of each shape required. Presents can be rotated and flipped but must be placed on the grid; shapes can't overlap, but the `.` parts don't block other presents. Presents can't be stacked.

### Part One
Determine how many of the regions can fit all of the presents listed. In the example:
- The first region (`4x4`, two of shape 4) can fit both presents.
- The second region (`12x5: 1 0 1 0 2 2`) can fit all of its presents.
- The third region (`12x5: 1 0 1 0 3 2`, one extra shape 4) cannot fit all of them.

So `2` regions can fit all of their listed presents.

**How many of the regions can fit all of the presents listed?**

> Puzzle answer: **575**
