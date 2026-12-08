package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.Map;

/**
 * 0.4.812, Starward (docs/STARWARD_0_4_812.md): letters five stars wide and seven high, for writing the record holder's name and time
 * in the sky (StarwardSky.writing). A name is letters, digits and the underscore; a time adds the colon and the point.
 */
public final class StarFont {
    private StarFont(){}
    public static final int WIDE=5,HIGH=7;
    private static final Map<Character,String> GLYPHS=Map.ofEntries(
        Map.entry('A',".###.#...##...#######...##...##...#"),
        Map.entry('B',"####.#...##...#####.#...##...#####."),
        Map.entry('C',".#####....#....#....#....#.....####"),
        Map.entry('D',"####.#...##...##...##...##...#####."),
        Map.entry('E',"######....#....####.#....#....#####"),
        Map.entry('F',"######....#....####.#....#....#...."),
        Map.entry('G',".#####....#....#..###...##...#.####"),
        Map.entry('H',"#...##...##...#######...##...##...#"),
        Map.entry('I',"#####..#....#....#....#....#..#####"),
        Map.entry('J',"..###...#....#....#....#.#..#..##.."),
        Map.entry('K',"#...##..#.#.#..##...#.#..#..#.#...#"),
        Map.entry('L',"#....#....#....#....#....#....#####"),
        Map.entry('M',"#...###.###.#.##.#.##...##...##...#"),
        Map.entry('N',"#...###..##.#.##..###...##...##...#"),
        Map.entry('O',".###.#...##...##...##...##...#.###."),
        Map.entry('P',"####.#...##...#####.#....#....#...."),
        Map.entry('Q',".###.#...##...##...##.#.##..#..##.#"),
        Map.entry('R',"####.#...##...#####.#.#..#..#.#...#"),
        Map.entry('S',".#####....#.....###.....#....#####."),
        Map.entry('T',"#####..#....#....#....#....#....#.."),
        Map.entry('U',"#...##...##...##...##...##...#.###."),
        Map.entry('V',"#...##...##...##...##...#.#.#...#.."),
        Map.entry('W',"#...##...##...##.#.##.#.##.#.#.#.#."),
        Map.entry('X',"#...##...#.#.#...#...#.#.#...##...#"),
        Map.entry('Y',"#...##...#.#.#...#....#....#....#.."),
        Map.entry('Z',"#####....#...#...#...#...#....#####"),
        Map.entry('0',".###.#...##..###.#.###..##...#.###."),
        Map.entry('1',"..#...##....#....#....#....#...###."),
        Map.entry('2',".###.#...#....#...#...#...#...#####"),
        Map.entry('3',"####.....#....#.###.....#....#####."),
        Map.entry('4',"...#...##..#.#.#..#.#####...#....#."),
        Map.entry('5',"######....####.....#....##...#.###."),
        Map.entry('6',".###.#....#....####.#...##...#.###."),
        Map.entry('7',"#####....#...#...#...#....#....#..."),
        Map.entry('8',".###.#...##...#.###.#...##...#.###."),
        Map.entry('9',".###.#...##...#.####....#....#.###."),
        Map.entry('_',"..............................#####"),
        Map.entry(':',".......#....#.........#....#......."),
        Map.entry('.',"..........................##...##.."),
        Map.entry(' ',"..................................."));
    /** Whether the star at column x (0 at the left) and row y (0 at the top) of a character is lit; an unknown character is blank. */
    public static boolean lit(char c,int x,int y){var g=GLYPHS.get(Character.toUpperCase(c));return g!=null&&g.charAt(y*WIDE+x)=='#';}
    public static boolean known(char c){return GLYPHS.containsKey(Character.toUpperCase(c));}
}
