package io.github.knaitoe.theoldesthouse.labyrinth;

/**
 * 0.4.797, cards (docs/superpowers/plans/2026-12-07-until-evening-the-camp-part-8.md): the rules of In-Between, pure. A card is packed as
 * {@code rank*4+suit}, rank 2 to 14 (the ace high), suit 0 to 3 (clubs, diamonds, hearts, spades). Two cards are dealt face up; a third
 * strictly between them wins the stake, outside it loses, and equal to either (the post) loses twice the stake.
 */
public final class InBetween {
    private InBetween(){}
    /** The outcomes of a third card. */
    public static final int WIN=0,LOSE=1,POST=2;
    public static int card(int rank,int suit){return rank*4+suit;}
    public static int rank(int card){return card>>2;}
    public static int suit(int card){return card&3;}
    /** Whether a suit is red. */
    public static boolean red(int card){int s=suit(card);return s==1||s==2;}
    private static final String[] RANKS={"","","2","3","4","5","6","7","8","9","10","J","Q","K","A"},SUITS={"♣","♦","♥","♠"};
    /** A card written short: "10" and a suit sign. */
    public static String name(int card){return card<0?"?":RANKS[rank(card)]+SUITS[suit(card)];}
    public static String rankName(int card){return card<0?"":RANKS[rank(card)];}
    public static String suitSign(int card){return card<0?"":SUITS[suit(card)];}
    /** How many ranks lie strictly between two cards. */
    public static int gap(int a,int b){return Math.max(0,Math.abs(rank(a)-rank(b))-1);}
    /** Whether a third card can fall between two: neither equal nor next to each other. */
    public static boolean spread(int a,int b){return gap(a,b)>0;}
    /** Whether a third card falls strictly between two. */
    public static boolean between(int a,int b,int c){int lo=Math.min(rank(a),rank(b)),hi=Math.max(rank(a),rank(b)),r=rank(c);return r>lo&&r<hi;}
    /** Whether a third card is the post: the rank of either. */
    public static boolean post(int a,int b,int c){return rank(c)==rank(a)||rank(c)==rank(b);}
    public static int outcome(int a,int b,int c){return between(a,b,c)?WIN:post(a,b,c)?POST:LOSE;}
    /** A dealer's own hand: whether they stake on it, staking only when at least {@code least} ranks lie between. */
    public static boolean stakes(int a,int b,int least){return gap(a,b)>=least;}

    /** A deck, shuffled by a seed: the same seed, the same order. Fewer than {@link #LOW} left, it is gathered and shuffled again. */
    public static final class Deck {
        public static final int LOW=10;
        private final int[] cards=new int[52];private int at;private long seed;
        public Deck(long seed){this.seed=seed;shuffle();}
        private void shuffle(){
            int n=0;for(int r=2;r<=14;r++)for(int s=0;s<4;s++)cards[n++]=card(r,s);
            var rnd=new java.util.Random(seed);seed=rnd.nextLong();
            for(int i=cards.length-1;i>0;i--){int j=rnd.nextInt(i+1);int t=cards[i];cards[i]=cards[j];cards[j]=t;}
            at=0;
        }
        public int left(){return cards.length-at;}
        public int draw(){if(left()<LOW)shuffle();return cards[at++];}
        /** The next card that gives {@code want} against {@code a} and {@code b}, the cards passed over put back under in their order. A
         * loss wanted where none can come (no rank outside them) is the post; anything else none left can give, the next card at all. */
        public int pick(int a,int b,int want){
            if(left()<LOW)shuffle();
            for(int i=at;i<cards.length;i++)if(outcome(a,b,cards[i])==want){
                int c=cards[i];System.arraycopy(cards,at,cards,at+1,i-at);cards[at]=c;return cards[at++];
            }
            return want==LOSE?pick(a,b,POST):draw();
        }
        /** Two cards with room between them, the ones with none set aside. */
        public int[] two(){int a=draw(),b=draw();while(!spread(a,b)){a=draw();b=draw();}return new int[]{a,b};}
        /** Two cards with at least {@code least} ranks between, as a dealer dealing themselves a spread would deal them. */
        public int[] wide(int least){
            for(int tries=0;tries<200;tries++){var h=two();if(gap(h[0],h[1])>=least)return h;}
            return new int[]{card(2,0),card(14,3)};
        }
    }
}
