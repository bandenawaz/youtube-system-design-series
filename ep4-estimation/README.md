# Episode 4: Back-of-the-envelope estimation

`Estimator.java` checks the whiteboard maths from Episode 4. Every line prints two answers side by side: the rounded "mental" answer you would say in an interview, and the exact calculation.

It runs two examples from the video:

1. **ShopEasy flash sale** (from Episode 3): 10 million users, 5 requests each, first 5 minutes.
2. **URL shortener** (preview of Episode 15): 100 million new links a month, kept for 5 years.

Every input is an assumption, stated at the top of each example, the same way you would say it out loud in an interview.

## Run it

Needs Java 17 or later. No other dependencies.

```bash
cd ep4-estimation
javac Estimator.java
java Estimator
```

## What to look for

The biggest gap between mental and exact is the cache size for the URL shortener: about 40 GB mental against 33 GB exact, roughly 20%. Both still fit on one Redis server, so the design decision is the same. That is the point of the episode: round hard, and spend your time on what the numbers mean for the design.

## Try your own app

Change the numbers in `main` (users, requests per user, item size, how long you keep data, requests one server can handle) and run it again to see which boxes your design needs.

## The five numbers from the episode

| Number | Rounded value |
|---|---|
| Seconds in a day | 86,400, about 10^5 (1 lakh) |
| Seconds in a month | about 2.5 × 10^6 |
| Size ladder | K = 10^3, M = 10^6, G = 10^9, T = 10^12 |
| Rough sizes | 1 character ≈ 1 byte, a DB row ≈ 1 KB, a photo ≈ 200 KB to 1 MB |
| Rough speeds | RAM ≈ 100 ns, SSD ≈ 100 µs, data-centre hop ≈ 0.5 ms, across continents ≈ 150 ms |
