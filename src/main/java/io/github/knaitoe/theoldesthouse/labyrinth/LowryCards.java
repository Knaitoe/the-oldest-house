package io.github.knaitoe.theoldesthouse.labyrinth;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * 0.4.797, Until Evening, the camp, part 8 (docs/superpowers/plans/2026-12-07-until-evening-the-camp-part-8.md): In-Between with Lowry's
 * dealers, at a table of {@link CardTables}.
 * <ul>
 * <li><b>Ro</b> deals on the ride in and in the bay while he has his cards out, to day 17, lying weak across his chair as well (0.4.826);
 * <b>Rudd</b> from day 4 to day 14; <b>Lyle</b> on day 7. Nobody deals asleep or beaten down. Spoken to, after their line, each offers to
 * deal the reader in.</li>
 * <li><b>The stakes.</b> On the ride in and on days 1 and 2, peanut shells, a count in the reader's own record, ten from Ro the first
 * time. From day 4, something to eat, a quarter, the cigarettes or the coat. A dealer answers a stake with the same kind if he has it, or
 * with its worth from his camp's box (a thing to eat for food or a quarter, two for the cigarettes, three for the coat), then from his
 * quarters; a stake he cannot answer is not offered. A thing to eat won by Ro he eats; by Rudd or Lyle it goes into their camp's box.</li>
 * <li><b>The dealer's own hand</b> after each of the reader's, on the kind the reader last staked: Ro and Rudd stake it with seven or more
 * between, Lyle with two. Ro weak or worse deals himself nine or more between and the third between them, until he is called.</li>
 * <li><b>Calling Ro.</b> A reader who has seen three of those hands, at his table or within six blocks of it, may call it. At stage 0 or 1
 * he laughs and gives back the last stake he won, and deals fair; from stage 2 he hits them, the six each think one less of them, and he
 * deals to them no more that day.</li>
 * <li><b>Rudd</b> lets a reader win his first two hands on something to eat or a quarter, then asks for the camp's box against a chair at
 * his table, once a stay. The hand is lost. Paid, the box goes to Corliss and they have no chair; refused, Cope beats them down and the box
 * goes all the same; passed, "Suit yourself." and no more that day.</li>
 * <li><b>The pack.</b> The first dealer a reader finishes a game with gives them a pack of cards as they get up, signed inside the lid. It
 * is theirs, not lent.</li>
 * </ul>
 */
public final class LowryCards {
    private LowryCards(){}
    /** What is staked. */
    public static final int SHELL=0,FOOD=1,QUARTER=2,CIGARETTES=3,COAT=4,BOX=5;
    /** What each kind is worth in things to eat, for a dealer who answers it with something else. */
    static final int[] WORTH={1,1,1,2,3,0};
    /** Ro and Rudd stake their own hand with this many between; Lyle with this; Ro weak deals himself this many. */
    public static final int FAIR=7,LYLE_LEAST=2,SPREAD=9;
    /** Ro's cheating hands a reader must see before they may call it; the shells Ro gives the first time. */
    public static final int SEEN_TO_CALL=3,SHELLS_FROM_RO=10;
    /** Rudd's hands let go before he asks for the box. */
    public static final int RUDD_LETS=2;
    /** The quarters each dealer starts a stay with. */
    static int quarters(int who){return who==LowryPeople.RO?3:who==LowryPeople.RUDD?4:who==LowryPeople.LYLE?2:0;}
    public static final String KEY="lowry_cards_deal",RUDD_KEY="lowry_cards_rudd";
    /** RuddBox: the box lost to Rudd and not yet brought (then 1, brought; 2, refused). */
    public static final int OWED=3;
    public static final String DEAL_ME_IN="Deal me in";

    /** A stake as the button reads, what it is, and how many. */
    public record Stake(String label,int kind,int n){}

    // ------------------------------------------------------------------------------------------------ who deals, and when
    /** Whether {@code who} deals now. */
    static boolean deals(UntilEvening.Run r,int who,@Nullable LiteraryActor a){
        if(LowryDeaths.gone(r,who)||r.dying.containsKey(who)||(who<LowryBox.SIX?(r.downed>>>who&1)!=0:(r.struck>>>who&1L)!=0))return false;
        var leg=r.leg;boolean up=a==null||!LowryPeople.asleep(a.gesture());
        return switch(who){
            case LowryPeople.RO->leg==LowryRide.Leg.TO_KIOSK||leg==LowryRide.Leg.AT_KIOSK||leg==LowryRide.Leg.TO_LOWRY
                ||leg==LowryRide.Leg.AT_BAY&&r.day<UntilEvening.LAST&&(a==null||cardsOut(r,a));
            case LowryPeople.RUDD->up&&leg==LowryRide.Leg.AT_BAY&&r.bayDown&&r.day>=2&&r.day<=5;
            case LowryPeople.LYLE->up&&leg==LowryRide.Leg.AT_BAY&&r.bayDown&&r.day==3;
            default->false;
        };
    }
    /** 0.4.826: whether Ro has his cards out: in his hands, or, weak or worse, by him as he lies across his chair or sits shivering by day. It
     * is weak that he cheats, so a Ro who dealt only while he sat up could hardly be caught at it. */
    static boolean cardsOut(UntilEvening.Run r,LiteraryActor a){
        int g=a.gesture();return g==LowryPeople.CARDS||(g==LowryPeople.ACROSS||g==LowryPeople.SHIVER)&&r.nightAt<0&&!UntilEvening.evening(r);
    }
    static boolean shells(UntilEvening.Run r){return r.leg!=LowryRide.Leg.AT_BAY||r.day<=1;}
    static String key(UntilEvening.Run r,int who){return "lowry:"+r.id+":"+who;}

    /** After a dealer's line ({@code said}): the offer to deal the reader in, unless they will not deal to them today. True when made. */
    static boolean offer(ServerPlayer p,LiteraryActor a,UntilEvening.Run r,CompoundTag own,String said){
        int who=LowryPeople.who(a);if(!deals(r,who,a)||refused(r,own,who))return false;
        var name=LowryTexts.NAMES[who];
        Talk.begin(p,KEY,name);if(!said.isEmpty())Talk.line(p,name,said);Talk.line(p,name,INVITE[slot(who)]);
        a.speaks(said.isEmpty()?INVITE[slot(who)]:said+" "+INVITE[slot(who)]);
        Talk.ask(p,Talk.act(DEAL_ME_IN,q->sit(q,a,r)),Talk.act(LowryTexts.NOT_NOW,q->{}));
        return true;
    }
    static boolean refused(UntilEvening.Run r,CompoundTag own,int who){
        return who==LowryPeople.RO&&own.getInt("RoRefused")==r.day+1||who==LowryPeople.RUDD&&own.getInt("RuddNo")==r.day+1;
    }
    static int slot(int who){return who==LowryPeople.RO?0:who==LowryPeople.RUDD?1:2;}

    /** The reader sits down at a dealer's table, or watches if another reader is at it. */
    static @Nullable CardTables.Table sit(ServerPlayer p,LiteraryActor a,UntilEvening.Run r){
        if(UntilEvening.run(r.base)!=r)return null;int who=LowryPeople.who(a);if(!deals(r,who,a))return null;
        var d=LabyrinthData.get(p.server);var own=LiteraryVignettes.personal(d,p.getUUID(),UntilEvening.PLACE);if(refused(r,own,who))return null;
        var key=key(r,who);var at=CardTables.keyed(key);
        if(at==null&&who==LowryPeople.RO&&shells(r)&&!own.contains("Shells")){
            own.putInt("Shells",SHELLS_FROM_RO);LiteraryVignettes.save(d,p.getUUID(),UntilEvening.PLACE,own);
            a.sayTo(p,LowryTexts.NAMES[who],RO_SHELLS);a.speaks(RO_SHELLS);
        }
        return CardTables.deal(p,key,at!=null&&at.host instanceof Dealer?at.host:new Dealer(p.serverLevel(),r,who));
    }
    /** For tests: a reader sits down at {@code who}'s table in the copy at {@code b}, as if they had said Deal me in. */
    public static @Nullable CardTables.Table sit(ServerPlayer p,BlockPos b,int who){
        var r=UntilEvening.run(b);var a=r==null?null:LowryPeople.find(p.serverLevel(),b,who);return a==null?null:sit(p,a,r);
    }

    // ------------------------------------------------------------------------------------------------ the dealer
    static final class Dealer implements CardTables.Host {
        final ServerLevel l;final UntilEvening.Run r;final int who;
        /** The stakes last offered, by label; the kind the reader last staked; what the dealer last won from them. */
        final List<Stake> offered=new ArrayList<>();@Nullable Stake staked,won;
        /** Rudd asking for the box this hand; Ro called by the reader at his table, at stage 2 or later. */
        boolean asking,thrown;
        Dealer(ServerLevel l,UntilEvening.Run r,int who){this.l=l;this.r=r;this.who=who;}
        String name(){return LowryTexts.NAMES[who];}
        @Nullable LiteraryActor actor(){return LowryPeople.find(l,r.base,who);}
        CompoundTag own(ServerPlayer p){return LiteraryVignettes.personal(LabyrinthData.get(p.server),p.getUUID(),UntilEvening.PLACE);}
        void save(ServerPlayer p,CompoundTag own){LiteraryVignettes.save(LabyrinthData.get(p.server),p.getUUID(),UntilEvening.PLACE,own);UntilEvening.save(l,r);}
        void say(ServerPlayer p,String line){var a=actor();if(a!=null&&!line.isEmpty())a.speaks(line);}

        @Override public String title(){return name()+"'s table";}
        @Override public String dealer(){return name();}
        @Override public boolean valid(){return UntilEvening.run(r.base)==r&&deals(r,who,actor())&&actor()!=null;}

        @Override public List<String> stakes(CardTables.Table t,ServerPlayer p){
            var own=own(p);offered.clear();
            if(asking){if(r.box!=null&&LowryBox.count(r.box)>0)offered.add(new Stake("Stake the camp's box",BOX,1));}
            else if(shells(r)){if(who==LowryPeople.RO){int s=own.getInt("Shells");if(s>=1)offered.add(new Stake("Stake a shell",SHELL,1));if(s>=3)offered.add(new Stake("Stake three shells",SHELL,3));}}
            else{
                if(LowryThings.food(p,r.id)>0&&answers(own,FOOD))offered.add(new Stake("Stake something to eat",FOOD,1));
                if(LowryThings.count(p,LowryRegistry.QUARTER.get(),r.id)>0&&answers(own,QUARTER))offered.add(new Stake("Stake a quarter",QUARTER,1));
                if(LowryThings.count(p,LowryRegistry.CIGARETTES.get(),r.id)>0&&answers(own,CIGARETTES))offered.add(new Stake("Stake the cigarettes",CIGARETTES,1));
                if(LowryThings.count(p,LowryRegistry.COAT.get(),r.id)>0&&answers(own,COAT))offered.add(new Stake("Stake the coat",COAT,1));
            }
            var out=new ArrayList<String>();for(var s:offered)out.add(s.label());return out;
        }
        @Nullable Stake stake(String label){for(var s:offered)if(s.label().equals(label))return s;return null;}

        @Override public String dealt(CardTables.Table t,ServerPlayer p){
            var own=own(p);
            if(who==LowryPeople.RUDD&&!asking&&!own.getBoolean("RuddAsked")&&own.getInt("RuddWon")>=RUDD_LETS&&r.box!=null&&LowryBox.count(r.box)>0){
                asking=true;own.putBoolean("RuddAsked",true);save(p,own);say(p,RUDD_ASK);return RUDD_ASK;
            }
            return "";
        }

        @Override public int third(CardTables.Table t,ServerPlayer p,String label){
            var s=stake(label);
            if(s!=null&&s.kind()==BOX)return t.deck.pick(t.a,t.b,InBetween.LOSE);
            if(who==LowryPeople.RUDD&&s!=null&&(s.kind()==FOOD||s.kind()==QUARTER)&&own(p).getInt("RuddWon")<RUDD_LETS&&!own(p).getBoolean("RuddAsked"))return t.deck.pick(t.a,t.b,InBetween.WIN);
            return t.deck.draw();
        }

        @Override public String settle(CardTables.Table t,ServerPlayer p,String label,int out){
            var s=stake(label);if(s==null)return "";var own=own(p);staked=s;
            String cards=InBetween.name(t.a)+" and "+InBetween.name(t.b)+", and "+InBetween.name(t.c)+".";
            if(s.kind()==BOX){
                asking=false;save(p,own);
                // Rudd's deck makes sure of this hand; only a deck that has no card to lose it with leaves it between.
                if(out==InBetween.WIN){say(p,RUDD_KEEP);String said=cards+" Between. "+RUDD_KEEP;CardTables.close(t,said);return said;}
                String hand=cards+(out==InBetween.POST?" The post.":" Outside.");lostTheBox(t,p,hand);return hand;
            }
            String said;
            if(out==InBetween.WIN){
                said=cards+" Between. "+name()+" "+dealerPays(p,own,s.kind(),s.n());
                if(who==LowryPeople.RUDD&&(s.kind()==FOOD||s.kind()==QUARTER))own.putInt("RuddWon",own.getInt("RuddWon")+1);
            }else{
                int n=out==InBetween.POST?s.n()*2:s.n();int paid=readerPays(p,own,s.kind(),n);
                said=cards+(out==InBetween.POST?" The post.":" Outside.")+" "+(paid>0?name()+" takes "+what(s.kind(),paid)+".":"You have nothing left to pay with. "+name()+" lets it go.");
                if(paid>0)won=new Stake("",s.kind(),Math.min(paid,s.n()));
            }
            hand(own,s.kind(),out);save(p,own);say(p,out==InBetween.WIN?LOSES[slot(who)]:WINS[slot(who)]);
            return said;
        }

        @Override public String passed(CardTables.Table t,ServerPlayer p){
            if(asking){asking=false;var own=own(p);own.putInt("RuddNo",r.day+1);save(p,own);say(p,SUIT_YOURSELF);CardTables.close(t,SUIT_YOURSELF);return SUIT_YOURSELF;}
            return "You pass.";
        }

        /** The dealer's own hand, on what the reader last staked. */
        @Override public String own(CardTables.Table t,ServerPlayer p,@Nullable String label){
            if(!CardTables.open(t)||staked==null||staked.kind()==BOX)return "";
            var own=own(p);int kind=staked.kind();
            if(kind==SHELL&&!shells(r)||kind!=SHELL&&shells(r))return "";
            // Against a reader left with none of what they staked he plays no hand: he could only pay out of the box.
            if(!holds(p,own,kind))return "";
            boolean cheat=who==LowryPeople.RO&&cheats(own);
            int[] h=cheat?t.deck.wide(SPREAD):t.deck.two();String his=InBetween.name(h[0])+" and "+InBetween.name(h[1]);
            if(cheat)sawRo(t,p,own);
            if(!cheat&&!InBetween.stakes(h[0],h[1],who==LowryPeople.LYLE?LYLE_LEAST:FAIR))return name()+" deals himself "+his+" and lets it go.";
            int c=cheat?t.deck.pick(h[0],h[1],InBetween.WIN):t.deck.draw();int out=InBetween.outcome(h[0],h[1],c);
            String said=name()+" deals himself "+his+", stakes, and turns "+InBetween.name(c)+".";
            if(out==InBetween.WIN){int paid=readerPays(p,own,kind,1);if(paid>0)won=new Stake("",kind,paid);said+=paid>0?" He takes "+what(kind,paid)+" from you.":" You have nothing to pay him with.";}
            else said+=" He "+dealerPays(p,own,kind,out==InBetween.POST?2:1);
            save(p,own);return said;
        }

        @Override public boolean canCall(CardTables.Table t,ServerPlayer p){return who==LowryPeople.RO&&cheats(own(p))&&own(p).getInt("SawRoDeal")>=SEEN_TO_CALL;}
        @Override public String call(CardTables.Table t,ServerPlayer p){
            // Called by the reader at the table or by one watching: what he took goes back to the reader he took it from, and he is called
            // for both of them; the one who called is the one he answers.
            var seated=t.seats.isEmpty()?null:l.getServer().getPlayerList().getPlayer(t.seats.get(0));
            var own=own(p);own.putInt("CalledRo",r.day+1);
            if(r.stage<=1){
                save(p,own);String back="";
                if(seated!=null){var so=own(seated);so.putInt("CalledRo",r.day+1);if(won!=null)back=" "+name()+" "+dealerPays(seated,so,won.kind(),won.n());save(seated,so);}
                won=null;say(p,RO_CAUGHT);return RO_CAUGHT+back;
            }
            own.putInt("RoRefused",r.day+1);save(p,own);if(seated==p)thrown=true;
            for(int w=0;w<LowryBox.SIX;w++)if(!LowryDeaths.gone(r,w))LowryRegard.change(r,p.getUUID(),w,-1);
            LowryBlows.hitBack(l,r,p,LowryPeople.RO,RO_CALLED);UntilEvening.save(l,r);
            CardTables.close(t,RO_CALLED);return RO_CALLED;
        }
        @Override public void left(CardTables.Table t,ServerPlayer p,int hands){
            if(UntilEvening.run(r.base)!=r)return;
            if(asking){asking=false;var own=own(p);own.putInt("RuddNo",r.day+1);save(p,own);}
            // The pack to a reader who played and is alive to take it.
            if(hands>0&&p.isAlive())pack(p,this,thrown?RO_THROWS:GIVE[slot(who)]);
        }
        @Override public boolean away(ServerPlayer p){return LowryBlows.readerDown(r.base,p.getUUID())||LowryBox.down(r.base,p.getUUID())||LowryBeat.beaten(r,p.getUUID());}
        @Override public int heldShells(CardTables.Table t,ServerPlayer p){return who==LowryPeople.RO&&LowryCards.shells(r)?own(p).getInt("Shells"):0;}
        /** Whether the reader still has any of a kind they staked. */
        boolean holds(ServerPlayer p,CompoundTag own,int kind){
            return switch(kind){
                case SHELL->own.getInt("Shells")>0;
                case FOOD->LowryThings.food(p,r.id)>0;
                case QUARTER->LowryThings.count(p,LowryRegistry.QUARTER.get(),r.id)>0;
                case CIGARETTES->LowryThings.count(p,LowryRegistry.CIGARETTES.get(),r.id)>0;
                case COAT->LowryThings.count(p,LowryRegistry.COAT.get(),r.id)>0;
                default->false;
            };
        }

        /** Whether Ro deals himself a spread to this reader: weak or worse, and not yet called by them. */
        boolean cheats(CompoundTag own){return LowryBlows.weak(r,LowryPeople.RO)&&own.getInt("CalledRo")==0;}
        /** One of Ro's cheating hands, seen by the reader at the table and every reader within six blocks of it. The reader's own record is
         * {@code own}, the one the caller saves, so the count is not written over. */
        void sawRo(CardTables.Table t,ServerPlayer p,CompoundTag own){
            own.putInt("SawRoDeal",own.getInt("SawRoDeal")+1);
            var d=LabyrinthData.get(p.server);
            for(var q:UntilEvening.readers(l,r.base))if(q!=p&&q.distanceTo(p)<=CardTables.REACH){
                var o=LiteraryVignettes.personal(d,q.getUUID(),UntilEvening.PLACE);o.putInt("SawRoDeal",o.getInt("SawRoDeal")+1);LiteraryVignettes.save(d,q.getUUID(),UntilEvening.PLACE,o);
            }
        }

        // ---- what moves ----
        /** This dealer's camp's box. */
        @Nullable LowryBox.Stock stock(){return LowryBox.stock(r,LowryPeople.camp(who));}
        int inStock(){var s=stock();return s==null?0:LowryBox.count(s);}
        /** How many of a kind this dealer has against this reader: quarters from his purse; the cigarettes and the coat Sumner Falls has. */
        int has(CompoundTag own,int kind){
            var purse=own.getCompound("Purse");String k=Integer.toString(who);
            return switch(kind){
                case QUARTER->quarters(who)+purse.getInt("Q"+k);
                case CIGARETTES->(who==LowryPeople.LYLE&&!traded(own,LowryPeople.MARNIE)?1:0)+purse.getInt("C"+k);
                case COAT->(who==LowryPeople.LYLE&&!traded(own,LowryPeople.GIL)?1:0)+purse.getInt("K"+k);
                case FOOD->inStock();
                default->0;
            };
        }
        void purse(CompoundTag own,String key,int delta){var purse=own.getCompound("Purse");String k=key+who;purse.putInt(k,purse.getInt(k)+delta);own.put("Purse",purse);}
        /** Whether this dealer can answer a stake of this kind. */
        boolean answers(CompoundTag own,int kind){
            if(kind==SHELL)return who==LowryPeople.RO;
            return has(own,kind)>0||inStock()+has(own,QUARTER)>=WORTH[kind];
        }
        /** The dealer pays the reader {@code n} of a kind, each with the thing itself if he has it, else its worth in things to eat from his
         * camp's box, then quarters; what is said ("pushes a quarter across."). */
        String dealerPays(ServerPlayer p,CompoundTag own,int kind,int n){
            var got=new ArrayList<String>();
            for(int i=0;i<n;i++){
                if(kind==SHELL){own.putInt("Shells",own.getInt("Shells")+1);got.add("a shell");continue;}
                if(kind==FOOD||kind==QUARTER||has(own,kind)<=0){
                    int worth=kind==QUARTER&&has(own,QUARTER)>0?0:WORTH[kind];
                    if(kind==QUARTER&&has(own,QUARTER)>0){purse(own,"Q",-1);LowryThings.lend(p,LowryThings.quarters(1),r.id,own);got.add("a quarter");continue;}
                    for(int w=0;w<worth;w++){
                        var s=stock();var f=s==null?ItemStack.EMPTY:LowryBox.take(s);
                        if(!f.isEmpty()){got.add(thing(f));LowryThings.lend(p,f,r.id,own);}
                        else if(has(own,QUARTER)>0){purse(own,"Q",-1);LowryThings.lend(p,LowryThings.quarters(1),r.id,own);got.add("a quarter");}
                    }
                    continue;
                }
                if(kind==CIGARETTES){purse(own,"C",-1);LowryThings.lend(p,LowryThings.keep(LowryThings.Keep.CIGARETTES),r.id,own);got.add("the cigarettes");}
                else if(kind==COAT){purse(own,"K",-1);LowryThings.lend(p,LowryThings.keep(LowryThings.Keep.COAT),r.id,own);got.add("the coat");}
            }
            return got.isEmpty()?"has nothing left to pay you with.":"pushes "+paid(got)+" across.";
        }
        /** The reader pays the dealer up to {@code n} of a kind, as many as they have now; how many they paid. */
        int readerPays(ServerPlayer p,CompoundTag own,int kind,int n){
            switch(kind){
                case SHELL->{int has=own.getInt("Shells"),k=Math.min(has,n);own.putInt("Shells",has-k);return k;}
                case FOOD->{
                    int k=Math.min(n,LowryThings.food(p,r.id));
                    for(var f:LowryThings.takeFood(p,r.id,k)){
                        if(who==LowryPeople.RO){var food=f.get(DataComponents.FOOD);r.need[LowryPeople.RO]=Math.min(LowryHunger.MAX,r.need[LowryPeople.RO]+(food==null?0:food.nutrition()));}
                        else{var s=stock();if(s!=null)s.addItem(f);}
                    }
                    return k;
                }
                case QUARTER->{int k=Math.min(n,LowryThings.count(p,LowryRegistry.QUARTER.get(),r.id));if(k>0&&LowryThings.spend(p,LowryRegistry.QUARTER.get(),r.id,k))purse(own,"Q",k);else k=0;return k;}
                case CIGARETTES->{if(LowryThings.spend(p,LowryRegistry.CIGARETTES.get(),r.id,1)){purse(own,"C",1);return 1;}return 0;}
                case COAT->{if(LowryThings.spend(p,LowryRegistry.COAT.get(),r.id,1)){purse(own,"K",1);return 1;}return 0;}
                default->{return 0;}
            }
        }

        /** Rudd's big stake lost, the hand shown as the table closes: pay up, or not. Owed until answered; a prompt left is a no (tick). */
        void lostTheBox(CardTables.Table t,ServerPlayer p,String hand){
            var own=own(p);own.putInt("RuddBox",OWED);save(p,own);
            CardTables.close(t,hand);var name=name();
            Talk.begin(p,RUDD_KEY,name);Talk.line(p,name,RUDD_WON_BOX);say(p,RUDD_WON_BOX);
            Talk.ask(p,Talk.act(PAY_UP,q->boxPaid(q,true)),Talk.act(LowryTexts.NO,q->boxPaid(q,false)));
        }
        void boxPaid(ServerPlayer p,boolean pay){
            if(Talk.key(p).equals(RUDD_KEY))Talk.end(p);
            if(UntilEvening.run(r.base)!=r)return;var own=own(p);int was=own.getInt("RuddBox");if(was!=0&&was!=OWED)return;
            var from=r.box;var to=LowryBox.stock(r,LowryPeople.Camp.CORLISS);
            if(from!=null&&to!=null)for(int i=0;i<from.getContainerSize();i++){var s=from.removeItemNoUpdate(i);if(!s.isEmpty())from.setItem(i,to.addItem(s));}
            own.putInt("RuddBox",pay?1:2);save(p,own);
            if(pay){say(p,RUDD_PAID);p.displayClientMessage(Component.literal(RUDD_PAID),true);return;}
            say(p,RUDD_REFUSED);
            var at=new Vec3(p.getX()-r.base.getX(),p.getY()-r.base.getY(),p.getZ()-r.base.getZ());
            LowryBeat.beatDown(r,p.getUUID(),at,p.getYRot(),new int[]{LowryPeople.COPE});UntilEvening.save(l,r);
        }

        void hand(CompoundTag own,int kind,int out){
            var list=own.getList("Hands",Tag.TAG_COMPOUND);var h=new CompoundTag();h.putInt("Who",who);h.putInt("Day",LowryAccount.board(r.day));h.putInt("Kind",kind);h.putInt("Out",out);
            list.add(h);own.put("Hands",list);
        }
    }

    static boolean traded(CompoundTag own,int who){return own.getCompound("Traded").contains(Integer.toString(who));}
    /** For LowryTrade: whether Sumner Falls's {@code item} has gone from them at cards to this reader, so it is not offered in trade. */
    static boolean goneAtCards(CompoundTag own,LowryThings.Keep item){
        var purse=own.getCompound("Purse");String k=Integer.toString(LowryPeople.LYLE);
        return item==LowryThings.Keep.CIGARETTES&&purse.getInt("C"+k)<0||item==LowryThings.Keep.COAT&&purse.getInt("K"+k)<0;
    }
    /** Each second: a reader who left Rudd's prompt without an answer (closed it, or was taken into another exchange) has said no. */
    static void tick(ServerLevel l,UntilEvening.Run r,List<ServerPlayer> in){
        if(r.now%20!=0)return;var d=LabyrinthData.get(l.getServer());
        for(var p:in)if(!Talk.waiting(p,RUDD_KEY)&&LiteraryVignettes.personal(d,p.getUUID(),UntilEvening.PLACE).getInt("RuddBox")==OWED)new Dealer(l,r,LowryPeople.RUDD).boxPaid(p,false);
    }
    /** A thing a dealer pays out, as it is said: "a candy bar", "a bag of peanuts". */
    public static String thing(ItemStack s){
        for(var f:LowryThings.Food.values())if(s.is(f.item()))return switch(f){case CANDY->"a candy bar";case SODA->"a soda";case NUTS->"a bag of peanuts";case CRACKERS->"a pack of crackers";};
        return s.getHoverName().getString().toLowerCase(java.util.Locale.ROOT);
    }
    /** Things said in a row: "a, b and c". */
    public static String and(List<String> l){
        if(l.isEmpty())return "";if(l.size()==1)return l.get(0);
        return String.join(", ",l.subList(0,l.size()-1))+" and "+l.get(l.size()-1);
    }
    /** What is paid, in a row, the same things counted: "two quarters and a candy bar". */
    public static String paid(List<String> got){
        var order=new ArrayList<String>();var n=new java.util.HashMap<String,Integer>();
        for(var g:got){if(!n.containsKey(g))order.add(g);n.merge(g,1,Integer::sum);}
        var out=new ArrayList<String>();for(var g:order)out.add(many(g,n.get(g)));return and(out);
    }
    static final String[] NUMBERS={"","one","two","three","four","five","six","seven","eight","nine","ten"};
    static String many(String thing,int n){
        if(n<=1||!thing.startsWith("a "))return thing;String num=n<NUMBERS.length?NUMBERS[n]:Integer.toString(n),w=thing.substring(2);int of=w.indexOf(" of ");
        return num+" "+(of>0?w.substring(0,of)+"s"+w.substring(of):w+"s");
    }
    static String what(int kind,int n){
        return switch(kind){
            case SHELL->n==1?"a shell":n+" shells";
            case FOOD->n==1?"something to eat":n+" things to eat";
            case QUARTER->n==1?"a quarter":n+" quarters";
            case CIGARETTES->"the cigarettes";
            case COAT->"the coat";
            default->"the box";
        };
    }

    // ------------------------------------------------------------------------------------------------ the pack
    /** The signer of each dealer's pack, by slot (Ro, Rudd, Lyle), and what each wrote inside the lid. */
    public static final String[] INSCRIPTION={"Cut first. Then deal. Ro","Practice up. Rudd","Better luck than mine. Lyle"};
    static final String[] GIVE={"Keep the deck. I can't eat it.","Take these. Practice up.","Here. They're yours. I mean it."};
    /** A reader who has played gets up: the first dealer to deal them a hand this stay gives them his pack, with {@code line} said aloud. */
    static void pack(ServerPlayer p,Dealer d,String line){
        var own=d.own(p);if(own.contains("PackFrom"))return;
        int slot=slot(d.who);var s=PackOfCards.signed(d.name(),INSCRIPTION[slot]);
        if(!p.getInventory().add(s))p.drop(s,false);
        own.putString("PackFrom",d.name());d.save(p,own);
        var a=d.actor();if(a!=null){a.sayTo(p,d.name(),line);a.speaks(line);}
    }

    // ------------------------------------------------------------------------------------------------ the words
    static final String[] INVITE={"Want to play? In-Between. Ace is high.","You play In-Between? Sit down a minute.","You want to play? I'm not very good."};
    static final String RO_SHELLS="Here, ten shells to start you. They're worth exactly what you think.";
    static final String[] WINS={"Mine.","That's the game.","Oh. I won one."},LOSES={"Take it. Next hand.","Good for you.","See? I told you."};
    public static final String RO_CAUGHT="Can't blame a man for trying.",RO_CALLED="Say that again. Go on, say it.";
    public static final String RUDD_ASK="You're on a run. Let's make it worth something. Your camp's box against a chair at my table.";
    public static final String SUIT_YOURSELF="Suit yourself.",RUDD_WON_BOX="That's the box, then. Bring it over.",PAY_UP="Bring it",
        RUDD_PAID="Pleasure doing business.",RUDD_REFUSED="Cope. Help them carry it.";
    /** 0.4.798: Ro's pack to a reader who called him at stage 2; Rudd when his deck has nothing to lose the box hand with. */
    public static final String RO_THROWS="Take the deck and get away from me.",RUDD_KEEP="Huh. Keep your box. I'm out of chairs.";
}
