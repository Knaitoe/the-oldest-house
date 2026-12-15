package io.github.knaitoe.theoldesthouse.labyrinth;

/**
 * One short performance for one actor. The low 55 bits are syllable peaks two ticks apart,
 * the next seven the duration. A client joining halfway through samples the same passage.
 * A private conversation sends no words to bystanders. Reading time remains Dialogue's job.
 */
public final class SpeechRhythm {
    private SpeechRhythm(){}
    public static final int MAX=110;
    private static final int SLOTS=MAX/2;
    public static int duration(long cue){return (int)(cue>>>SLOTS);}

    /** Distribute the stresses across the line. Leave room to close on punctuation, even in a short exchange. */
    public static long cue(String words,int limit){
        if(words==null||words.isBlank()||limit<6)return 0;
        int weight=0;
        for(int i=0;i<words.length();i++)weight+=weight(words.charAt(i));
        int ticks=Math.min(Math.min(MAX,limit),14+2*words.length());
        int end=ticks/2-1, last=-3, at=0;
        long peaks=0;
        boolean word=false,vowel=false,voiced=false;
        for(int i=0;i<words.length();i++){
            char ch=Character.toLowerCase(words.charAt(i));
            boolean letter=Character.isLetterOrDigit(ch);
            boolean open="aeiouy".indexOf(ch)>=0;
            // First beat of a word, then further vowel groups. Two slots minimum between stresses.
            if(letter&&(!word||open&&!vowel)){
                int slot=1+Math.round((end-1)*(at/(float)weight));
                if(slot-last>=2){peaks|=1L<<slot;last=slot;}
                voiced=true;
            }
            at+=weight(ch);
            if(ch!='\''&&ch!='’'){word=letter;vowel=open;}
        }
        return voiced?peaks|((long)ticks<<SLOTS):0;
    }
    private static int weight(char c){
        return switch(c){
            case '.', '!', '?', '…', '\n' -> 5;
            case ',', '—', ':', ';' -> 3;
            default -> 1;
        };
    }

    /** A triangular attack and release around each peak. The Ghosts jaw takes the
     * continuous opening. Painted mouths quantize the same movement to three poses. */
    public static float opening(long cue,int left,float partial,int id){
        int ticks=duration(cue);
        if(left<=0||left>ticks)return 0;
        float time=ticks-left+Math.clamp(partial,0F,1F);
        int nearest=Math.round(time/2F);
        float amount=0;
        for(int slot=Math.max(1,nearest-1);slot<=Math.min(SLOTS-1,nearest+1);slot++){
            if(((cue>>>slot)&1L)==0)continue;
            float stress=Math.floorMod(slot*7+id,5)<2?.58F:1F;
            amount=Math.max(amount,stress*(1-Math.abs(time-2*slot)/2F));
        }
        return amount;
    }
    public static int mouth(long cue,int left,float partial,int id){
        float open=opening(cue,left,partial,id);
        return open<.22F?0:open<.68F?1:2;
    }

    /** Ease a small head movement in and out. No ongoing idle bob between lines. */
    public static float emphasis(long cue,int left,float partial,int id){
        if(left<=0||left>duration(cue))return 0;
        float t=duration(cue)-left+partial;
        float ramp=Math.clamp(Math.min(t/5F,(left-partial)/7F),0F,1F);
        return ramp*ramp*(3-2*ramp)*(.55F+.45F*(float)Math.sin(t*.29F+Math.floorMod(id,7)));
    }
}
