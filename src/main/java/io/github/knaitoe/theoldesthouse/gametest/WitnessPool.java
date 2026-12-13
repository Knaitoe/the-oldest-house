package io.github.knaitoe.theoldesthouse.gametest;

/**
 * The Witness pool every case pins, in one place, so a new story changes one line here rather than sixteen across the suite:
 * the sources in {@code WitnessAccount.Story}, the resolutions required (75%, rounded up, capped at 33), and the literary places among them.
 * 0.4.209: the closing hall makes 62 / 47 / 40; 0.4.210, the storeroom, 63 / 48 / 41; 0.4.211, the stillness, 64 / 48 / 42; 0.4.212, the line, 65 / 49 / 43; 0.4.213, your own light, 66 / 50 / 44; 0.4.215, the household (not a place), 67 / 51 / 44; 0.4.217, Polybius, 68 / 51 / 45; 0.4.218, the replacement, 69 / 52 / 46.
 0.4.227, the last swimmer: 70 / 53 / 47.
 0.4.228, Vacant Possession: 71 / 54 / 48.
 0.4.253, After the People Lights Have Gone Off: 72 / 54 / 49.
 0.4.257, A Place for You: 73 / 55 / 50.
 0.4.274, Second Person: 74 / 56 / 51.
 0.4.310, A Deer in the Road: 75 / 57 / 52.
 0.4.333, State Route 9: 76 / 57 / 53.
 0.4.348, The Supper: 77 / 58 / 54.
 0.4.349, In the Tall Grass: 78 / 59 / 55.
 0.4.350, Growing Things: 79 / 60 / 56.
 0.4.357, The Last Crossing: 80 / 60 / 57.
 0.4.367, Last Weekend at Pinehook: 81 / 61 / 58.
 0.4.407, The Drawing: 82 / 62 / 59.
 0.4.408, The House on the Corner: 83 / 63 / 60.
 0.4.409, the city on the ice: 84 / 63 / 61.
 0.4.410, the Kept: 85 / 64 / 62.
 0.4.416, Last orders: 86 / 65 / 63.
 0.4.508, Bike night (a source with no first paper, so not among the literary places counted here): 87 / 66 / 63.
 0.4.541, the Pell house: 88 / 66 / 64.
 * 0.4.618, The Ones Already Inside: 89 / 67 / 65.
 * 0.4.630, A Little Longer: 90 / 68 / 66.
 * 0.4.643, A sort of thing: 91 / 69 / 67.
 * 0.4.666, Not yet: 92 / 69 / 68.
 * 0.4.671, Last seen: 93 / 70 / 69.
 * 0.4.684, Fallow: 94 / 33 / 70, the quota now capped at 33 (WitnessAccount.CAP).
 * 0.4.721, The list: 95 / 33 / 71.
 * 0.4.753, The night shift: 96 / 33 / 72.
 * 0.4.757, The back bedroom: 97 / 33 / 73.
 * 0.4.778, Until evening: 98 / 33 / 74.
 * 0.4.807, The repair visit: 99 / 33 / 75.
 * 0.4.808, The other platform: 100 / 33 / 76.
 * 0.4.809, The night collection: 101 / 33 / 77.
 * 0.4.810, A good night out: 102 / 33 / 78.
 * 0.4.814, Off season: 103 / 33 / 79.
 * 0.4.819, He did it: 104 / 33 / 80.
 */
final class WitnessPool {
    private WitnessPool(){}
    static final int SOURCES=104,REQUIRED=33,LITERARY=80;
}
