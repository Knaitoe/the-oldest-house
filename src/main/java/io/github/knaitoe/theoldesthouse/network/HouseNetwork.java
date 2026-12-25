package io.github.knaitoe.theoldesthouse.network;

import io.github.knaitoe.theoldesthouse.client.HouseFadeState;
import io.github.knaitoe.theoldesthouse.client.HouseRoomDoorClient;
import io.github.knaitoe.theoldesthouse.client.HouseSightlineState;
import io.github.knaitoe.theoldesthouse.client.HotelPlaqueClientState;
import io.github.knaitoe.theoldesthouse.client.ClapGameClientState;
import io.github.knaitoe.theoldesthouse.client.DoorLeakClientState;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

public final class HouseNetwork {
    private HouseNetwork() {
    }

    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("239")
                // TEMPORARY testing aid: the vignette panel (client.VignettePanelScreen, command.PlaytestCommands "panel").
                .playToClient(VignettePanelPayload.TYPE,VignettePanelPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.VignettePanelScreen.accept(payload)))
                // 0.4.812: Starward's record holder, written in the sky (StarwardClient).
                .playToClient(StarwardPayload.TYPE,StarwardPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.StarwardClient.record(payload)))
                // 0.4.797: cards, a table's view to each seat and what they did back (CardTables).
                .playToClient(CardTablePayload.TYPE,CardTablePayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.CardTableScreen.accept(payload)))
                .playToServer(CardActionPayload.TYPE,CardActionPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->{if(context.player() instanceof net.minecraft.server.level.ServerPlayer p)io.github.knaitoe.theoldesthouse.labyrinth.CardTables.act(p,payload);}))
                .playToClient(LowryRationPayload.TYPE,LowryRationPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.LowryRationScreen.accept(payload)))
                .playToServer(LowryRationSetPayload.TYPE,LowryRationSetPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->{if(context.player() instanceof net.minecraft.server.level.ServerPlayer p)io.github.knaitoe.theoldesthouse.labyrinth.LowryRation.set(p,payload.day(),payload.ids(),payload.shares());}))
                .playToClient(TetherClipPayload.TYPE,TetherClipPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.TetherClient.pulled(payload)))
                .playToServer(BikeKeysPayload.TYPE,BikeKeysPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->{if(context.player() instanceof net.minecraft.server.level.ServerPlayer p&&p.getVehicle() instanceof io.github.knaitoe.theoldesthouse.labyrinth.RiddenBike bike&&bike.getFirstPassenger()==p)bike.keys(payload.jump(),payload.turbo(),payload.trick());}))
                .playToClient(TetherPayload.TYPE,TetherPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.TetherClient.state(payload)))
                .playToClient(BorrascaLetterPayload.TYPE,BorrascaLetterPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.BorrascaLetterScreen.accept(payload)))
                .playToServer(BorrascaLetterSeenPayload.TYPE,BorrascaLetterSeenPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->{if(context.player() instanceof net.minecraft.server.level.ServerPlayer p)io.github.knaitoe.theoldesthouse.labyrinth.BorrascaGarritys.seen(p,payload.back());}))
                .playToClient(BorrascaCardsPayload.TYPE,BorrascaCardsPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.BorrascaCardsScreen.accept(payload)))
                .playToServer(BorrascaCardSeenPayload.TYPE,BorrascaCardSeenPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->{if(context.player() instanceof net.minecraft.server.level.ServerPlayer p)io.github.knaitoe.theoldesthouse.labyrinth.BorrascaCards.seen(p,payload.index());}))
                .playToClient(BorrascaArcadeWatchPayload.TYPE,BorrascaArcadeWatchPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.BorrascaArcadeScreen.watch(payload)))
                .playToClient(BorrascaComicPayload.TYPE,BorrascaComicPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.BorrascaComicScreen.accept(payload)))
                .playToServer(BorrascaComicPagePayload.TYPE,BorrascaComicPagePayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->{if(context.player() instanceof net.minecraft.server.level.ServerPlayer p)io.github.knaitoe.theoldesthouse.labyrinth.BorrascaComic.page(p,payload.page());}))
                .playToClient(BorrascaPayphonePayload.TYPE,BorrascaPayphonePayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.BorrascaPayphoneScreen.accept(payload)))
                .playToServer(BorrascaDialPayload.TYPE,BorrascaDialPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->{if(context.player() instanceof net.minecraft.server.level.ServerPlayer p)io.github.knaitoe.theoldesthouse.labyrinth.BorrascaPayphone.dialled(p,payload.number());}))
                .playToServer(SwingJumpPayload.TYPE,SwingJumpPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->{if(context.player() instanceof net.minecraft.server.level.ServerPlayer p){if(p.getVehicle() instanceof io.github.knaitoe.theoldesthouse.labyrinth.SeesawSeat)io.github.knaitoe.theoldesthouse.labyrinth.SeesawSeat.jump(p);else io.github.knaitoe.theoldesthouse.labyrinth.HouseReadSwing.jump(p);}}))
                .playToClient(PoolStatePayload.TYPE,PoolStatePayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.PoolClient.state(payload)))
                .playToClient(PoolShotPayload.TYPE,PoolShotPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.PoolClient.shot(payload)))
                // 0.4.829: the camp's two games (TableTennisTables, ArcheryRanges).
                .playToClient(TableTennisPayload.TYPE,TableTennisPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.TableTennisClient.state(payload)))
                .playToServer(TableTennisStrokePayload.TYPE,TableTennisStrokePayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->{if(context.player() instanceof net.minecraft.server.level.ServerPlayer p)io.github.knaitoe.theoldesthouse.labyrinth.TableTennisTables.stroke(p,payload.table(),payload.serial(),payload.time(),payload.depth(),payload.across(),payload.drive());}))
                .playToClient(ArcheryPayload.TYPE,ArcheryPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.ArcheryClient.state(payload)))
                .playToClient(CampPlanPayload.TYPE,CampPlanPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.CampPlanScreen.open(payload.plan())))
                .playToClient(DartsStatePayload.TYPE,DartsStatePayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.DartsClient.state(payload)))
                .playToServer(PoolShootPayload.TYPE,PoolShootPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->{if(context.player() instanceof net.minecraft.server.level.ServerPlayer p)io.github.knaitoe.theoldesthouse.labyrinth.PoolTables.shoot(p,payload.table(),payload.angle(),payload.power(),payload.placeX(),payload.placeY());}))
                .playToClient(PrizeWearPayload.TYPE,PrizeWearPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.labyrinth.PrizeWear.clientSet(payload.player(),payload.worn())))
                // 0.4.816: the finale's keepsakes, to their keeper's own screen (EndingKeepsakeClient).
                .playToClient(EndingKeepsakePayload.TYPE,EndingKeepsakePayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.EndingKeepsakeClient.accept(payload)))
                .playToClient(HeldViewPayload.TYPE,HeldViewPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.HeldViewClient.accept(payload)))
                .playToServer(GoodNightLetGoPayload.TYPE,GoodNightLetGoPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->{if(context.player() instanceof net.minecraft.server.level.ServerPlayer p)io.github.knaitoe.theoldesthouse.labyrinth.GoodNightPeople.letGo(p);}))
                .playToServer(PrizeTakeOffPayload.TYPE,PrizeTakeOffPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->{if(context.player() instanceof net.minecraft.server.level.ServerPlayer p)io.github.knaitoe.theoldesthouse.labyrinth.PrizeWear.takeOff(p);}))
                .playToClient(GhostsLorePayload.TYPE,GhostsLorePayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.GhostsLoreScreen.open(payload)))
                .playToClient(YardCrawlPayload.TYPE,YardCrawlPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.YardCrawlClient.accept(payload)))
                .playToServer(CompanionNearbyPayload.TYPE,CompanionNearbyPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->{if(context.player() instanceof net.minecraft.server.level.ServerPlayer p)io.github.knaitoe.theoldesthouse.opening.CompanionOrders.openNearest(p);}))
                .playToServer(JournalRibbonPayload.TYPE,JournalRibbonPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->{if(context.player() instanceof net.minecraft.server.level.ServerPlayer p)io.github.knaitoe.theoldesthouse.journal.Journals.ribbon(p,payload.page());}))
                .playToClient(SourceMarkPayload.TYPE,SourceMarkPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.SourceMarkClient.accept(payload)))
                .playToClient(NotYetSeamsPayload.TYPE,NotYetSeamsPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.NotYetClient.seams(payload.player(),payload.seams())))
                .playToClient(LowryRidePayload.TYPE,LowryRidePayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.LowryRideClient.accept(payload)))
                // 0.4.795: the snow past the cut (LowrySnow).
                .playToClient(LowrySnowPayload.TYPE,LowrySnowPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.LowrySnowClient.accept(payload)))
                .playToClient(WaxLookPayload.TYPE,WaxLookPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.WaxClient.look(payload)))
                .playToClient(WaxMonitorPayload.TYPE,WaxMonitorPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.WaxCameras.open(payload)))
                .playToServer(WaxFeedPayload.TYPE,WaxFeedPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->{if(context.player() instanceof net.minecraft.server.level.ServerPlayer p)io.github.knaitoe.theoldesthouse.labyrinth.WaxMonitors.feed(p,payload.feed(),payload.note());}))
                .playToClient(WaxBlinkPayload.TYPE,WaxBlinkPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.WaxClient.blink(payload)))
                .playToClient(NotYetStatePayload.TYPE,NotYetStatePayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.NotYetClient.state(payload)))
                .playToClient(FaceLossPayload.TYPE,FaceLossPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.labyrinth.FaceLoss.clientSet(payload.player(),payload.gone())))
                .playToClient(CityPayload.TYPE,CityPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.CityClient.accept(payload)))
                .playToClient(PinehookTimePayload.TYPE,PinehookTimePayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.PinehookClient.accept(payload)))
                .playToClient(CornerPayload.TYPE,CornerPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.CornerClient.accept(payload)))
                .playToClient(PellPayload.TYPE,PellPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.PellClient.accept(payload)))
                .playToClient(PellCutPayload.TYPE,PellCutPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.PellCutClient.accept(payload)))
                .playToClient(PellTapePayload.TYPE,PellTapePayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.PellTapeClient.accept(payload)))
                .playToClient(PellTillyPayload.TYPE,PellTillyPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.PellTillyLook.accept(payload)))
                .playToClient(PellSensePayload.TYPE,PellSensePayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.PellTillySight.accept(payload)))
                .playToClient(KingStatePayload.TYPE,KingStatePayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.KingClient.accept(payload)))
                .playToClient(SecondPersonPayload.TYPE,SecondPersonPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.SecondPersonClient.accept(payload)))
                .playToClient(CrossingPayload.TYPE,CrossingPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.CrossingClient.accept(payload)))
                .playToClient(KeptStatePayload.TYPE,KeptStatePayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.KeptClient.accept(payload)))
                .playToClient(PolybiusBrawlPayload.TYPE,PolybiusBrawlPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.PolybiusBrawlScreen.accept(payload)))
                .playToServer(PolybiusBrawlKeysPayload.TYPE,PolybiusBrawlKeysPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->{if(context.player() instanceof net.minecraft.server.level.ServerPlayer p)io.github.knaitoe.theoldesthouse.labyrinth.PolybiusBrawl.keys(p,payload.keys());}))
                .playToClient(BorrascaArcadePayload.TYPE,BorrascaArcadePayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.BorrascaArcadeScreen.accept(payload)))
                .playToServer(BorrascaArcadeScorePayload.TYPE,BorrascaArcadeScorePayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->{if(context.player() instanceof net.minecraft.server.level.ServerPlayer p)io.github.knaitoe.theoldesthouse.labyrinth.BorrascaArcade.submit(p,payload.token(),payload.runs());}))
                .playToClient(PolybiusPayload.TYPE,PolybiusPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.PolybiusScreen.accept(payload)))
                .playToServer(PolybiusScorePayload.TYPE,PolybiusScorePayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->{if(context.player() instanceof net.minecraft.server.level.ServerPlayer p)io.github.knaitoe.theoldesthouse.labyrinth.Polybius.submit(p,payload.token(),payload.runs());}))
                .playToClient(LateBodiesPayload.TYPE,LateBodiesPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.LateBodyClient.accept(payload)))
                .playToClient(PittPayload.TYPE,PittPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.PittClient.set(payload)))
                .playToClient(DeadAirPayload.TYPE,DeadAirPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.DeadAirClient.set(payload)))
                .playToClient(HallFeedPayload.TYPE,HallFeedPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.HallFeedClient.accept(payload)))
                .playToClient(LeftRightFogPayload.TYPE,LeftRightFogPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.LeftRightClient.fog(payload)))
                .playToClient(PolaroidFlashPayload.TYPE,PolaroidFlashPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.PolaroidClient.flash(payload)))
                .playToClient(PolaroidViewPayload.TYPE,PolaroidViewPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.PolaroidClient.view(payload)))
                .playToClient(LastSeenFolderPayload.TYPE,LastSeenFolderPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.LastSeenFolderScreen.accept(payload)))
                .playToClient(LastSeenDrawerPayload.TYPE,LastSeenDrawerPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.LastSeenFolderScreen.drawer(payload)))
                .playToClient(LastSeenTimePayload.TYPE,LastSeenTimePayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.LastSeenClient.accept(payload)))
                .playToClient(FallowStrikePayload.TYPE,FallowStrikePayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.FallowStrikeClient.accept(payload)))
                .playToClient(WorkPrintFilmPayload.TYPE,WorkPrintFilmPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.WorkPrintClient.film(payload)))
                // 0.4.831: a film from the shop's shelves on a set nearby (ShelfFilms).
                .playToClient(ShelfFilmPayload.TYPE,ShelfFilmPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.ShelfFilmClient.accept(payload)))
                .playToClient(WorkPrintHauntPayload.TYPE,WorkPrintHauntPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.WorkPrintClient.haunt(payload)))
                .playToClient(WayOutPayload.TYPE,WayOutPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.WayOutClient.accept(payload)))
                .playToClient(GroundingPayload.TYPE,GroundingPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.GroundingClient.accept(payload)))
                .playToServer(JournalTearPayload.TYPE,JournalTearPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->{if(context.player() instanceof net.minecraft.server.level.ServerPlayer p){if(payload.back())io.github.knaitoe.theoldesthouse.journal.TornPages.reclaim(p,payload.page());else io.github.knaitoe.theoldesthouse.journal.TornPages.tear(p,payload.page());}}))
                .playToClient(TornPagePayload.TYPE,TornPagePayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.TornPageScreen.open(payload.writer(),payload.page())))
                .playToServer(JournalViewPayload.TYPE,JournalViewPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->{if(context.player() instanceof net.minecraft.server.level.ServerPlayer p)io.github.knaitoe.theoldesthouse.journal.CoAuthor.viewing(p,payload.spread());}))
                .playToClient(JournalOpenPayload.TYPE,JournalOpenPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.JournalScreen.open(payload.journal())))
                .playToServer(JournalEditPayload.TYPE,JournalEditPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->{if(context.player() instanceof net.minecraft.server.level.ServerPlayer p)io.github.knaitoe.theoldesthouse.journal.Journals.edit(p,payload.page(),payload.content());}))
                .playToClient(ZampanoFolderPayload.TYPE,ZampanoFolderPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.ZampanoScreen.open(payload.folder(),payload.leaf(),payload.pulled())))
                .playToServer(ZampanoDrawerActionPayload.TYPE,ZampanoDrawerActionPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->{if(context.player() instanceof net.minecraft.server.level.ServerPlayer p)io.github.knaitoe.theoldesthouse.labyrinth.ZampanoDrawers.act(p,payload.leaf());}))
                .playToClient(DareStatePayload.TYPE,DareStatePayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.DareClient.accept(payload)))
                .playToServer(HouseReadCardActionPayload.TYPE,HouseReadCardActionPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->{
                    if(context.player() instanceof net.minecraft.server.level.ServerPlayer p)
                        io.github.knaitoe.theoldesthouse.labyrinth.HouseReadStory.cardAction(p,payload.token(),payload.finished());
                }))
                .playToClient(HouseReadLinePayload.TYPE,HouseReadLinePayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.HouseReadLineScreen.show(payload)))
                .playToClient(HouseReadLookPayload.TYPE,HouseReadLookPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.HouseReadLookClient.accept(payload)))
                .playToClient(HouseBodiesPayload.TYPE,HouseBodiesPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.HouseBodyClient.accept(payload)))
                .playToClient(UncannyViewPayload.TYPE,UncannyViewPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.UncannyClient.accept(payload)))
                .playToServer(UncannyCameraPayload.TYPE,UncannyCameraPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->{if(context.player() instanceof net.minecraft.server.level.ServerPlayer p)io.github.knaitoe.theoldesthouse.labyrinth.UncannySenses.camera(p,payload);}))
                .playToClient(TalkPayload.TYPE,TalkPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.TalkScreen.accept(payload)))
                .playToClient(SpokenPayload.TYPE,SpokenPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.SpokenClient.accept(payload)))
                .playToClient(SphinxVoicePayload.TYPE,SphinxVoicePayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.SphinxMouth.accept(payload)))
                .playToClient(KeptVoicePayload.TYPE,KeptVoicePayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.KeptVoiceClient.accept(payload)))
                .playToClient(SphinxDreamPayload.TYPE,SphinxDreamPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.SphinxDreamClient.accept(payload)))
                .playToClient(StateRouteWreckPayload.TYPE,StateRouteWreckPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.StateRouteClient.wreck(payload)))
                .playToClient(TalkHistoryPayload.TYPE,TalkHistoryPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.JournalScreen.heard(payload)))
                .playToServer(TalkHistoryRequestPayload.TYPE,TalkHistoryRequestPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->{if(context.player() instanceof net.minecraft.server.level.ServerPlayer p&&io.github.knaitoe.theoldesthouse.journal.Journals.get(p.server).carries(p))io.github.knaitoe.theoldesthouse.labyrinth.TalkHistory.send(p);}))
                .playToServer(TalkReplyPayload.TYPE,TalkReplyPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->{if(context.player() instanceof net.minecraft.server.level.ServerPlayer p)io.github.knaitoe.theoldesthouse.labyrinth.Talk.reply(p,payload.token(),payload.reply());}))
                .playToClient(HarriganPhonePayload.TYPE,HarriganPhonePayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.HarriganPhoneScreen.accept(payload)))
                .playToServer(HarriganPhoneActionPayload.TYPE,HarriganPhoneActionPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->{if(context.player() instanceof net.minecraft.server.level.ServerPlayer p)io.github.knaitoe.theoldesthouse.labyrinth.HarriganVignette.phoneAction(p,payload.action(),payload.text());}))
                .playToServer(ShallowsSwingPayload.TYPE,ShallowsSwingPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->{if(context.player() instanceof net.minecraft.server.level.ServerPlayer p)io.github.knaitoe.theoldesthouse.labyrinth.Shallows.swing(p,payload.side());}))
                .playToClient(MovieNightPayload.TYPE,MovieNightPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.MovieNightClient.accept(payload)))
                .playToClient(ShallowsCuePayload.TYPE,ShallowsCuePayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.ShallowsClient.accept(payload)))
                .playToClient(BorrascaViewPayload.TYPE,BorrascaViewPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.BorrascaAtmosphere.accept(payload)))
                .playToServer(CanoePushPayload.TYPE,CanoePushPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->{if(context.player() instanceof net.minecraft.server.level.ServerPlayer p&&p.getVehicle() instanceof io.github.knaitoe.theoldesthouse.labyrinth.LakeHouseCanoe canoe)canoe.push(p,payload.side());}))
                // 0.4.836: wind, water and whatever else carries a reader, added to their own steps (Carry).
                .playToClient(CarryPayload.TYPE,CarryPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.CarryClient.accept(payload)))
                .playToClient(HazardViewPayload.TYPE,HazardViewPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.HazardClient.accept(payload)))
                .playToClient(EndingBookPayload.TYPE,EndingBookPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.EndingBookClient.accept(payload)))
                .playToClient(CamcorderExposurePayload.TYPE,CamcorderExposurePayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.CamcorderClient.expose(payload)))
                .playToServer(CamcorderFramePayload.TYPE,CamcorderFramePayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->{if(context.player() instanceof net.minecraft.server.level.ServerPlayer p)io.github.knaitoe.theoldesthouse.labyrinth.GhostsSet.receiveFrame(p,payload.nonce(),payload.pixels());}))
                .playToClient(PlainExposurePayload.TYPE,PlainExposurePayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.PlainCameraClient.expose(payload)))
                .playToServer(PlainFramePayload.TYPE,PlainFramePayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->{if(context.player() instanceof net.minecraft.server.level.ServerPlayer p)io.github.knaitoe.theoldesthouse.labyrinth.NovelVignettes.capturePlainFrame(p,payload);}))
                .playToClient(BodyLossPayload.TYPE,BodyLossPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.labyrinth.BodyLoss.clientSet(payload.player(),payload.arm())))
                .playToClient(CabinStormPayload.TYPE,CabinStormPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.CabinStormClient.accept(payload)))
                .playToClient(BikeNightMistPayload.TYPE,BikeNightMistPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.BikeNightMistClient.accept(payload)))
                .playToClient(StaircaseLeakPayload.TYPE,StaircaseLeakPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.StaircaseLeakClient.accept(payload)))
                .playToClient(BurnEmbersPayload.TYPE,BurnEmbersPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.BurnEmbersClient.accept(payload)))
                .playToClient(LakePartnerPayload.TYPE,LakePartnerPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.LakePartnerLook.accept(payload)))
                .playToClient(LakeHouseViewPayload.TYPE,LakeHouseViewPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.LakeHouseAtmosphere.accept(payload)))
                .playToClient(LiteraryViewPayload.TYPE,LiteraryViewPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.LiteraryView.accept(payload)))
                .playToClient(PawClutchPayload.TYPE,PawClutchPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.PawClutchClient.accept(payload)))
                .playToClient(CampBedPayload.TYPE,CampBedPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.CampBedClient.accept(payload)))
                .playToClient(HotelAtmospherePayload.TYPE,HotelAtmospherePayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.HotelAtmosphere.accept(payload)))
                .playToClient(SeanceViewPayload.TYPE,SeanceViewPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.SeanceView.accept(payload)))
                .playToClient(StaircaseLightPayload.TYPE,StaircaseLightPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.StaircaseDarkness.accept(payload)))
                .playToClient(StairLightFallPayload.TYPE,StairLightFallPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.StaircaseFallingLights.accept(payload)))
                .playToClient(PettingPayload.TYPE,PettingPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.CompanionAnimation.accept(payload)))
                .playToClient(HomeEchoPayload.TYPE,HomeEchoPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.HomeEchoClient.accept(payload)))
                .playToClient(PersonalProjectionPayload.TYPE,PersonalProjectionPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.PersonalProjectionClient.accept(payload)))
                .playToClient(NovelScenePayload.TYPE,NovelScenePayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.NovelSceneClient.accept(payload)))
                .playToClient(TheListNightPayload.TYPE,TheListNightPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.TheListClient.accept(payload)))
                .playToClient(TheListBodyPayload.TYPE,TheListBodyPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.TheListBodyClient.accept(payload)))
                .playToClient(TheListMarksPayload.TYPE,TheListMarksPayload.STREAM_CODEC,(payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.TheListMarks.accept(payload)))
                .playToClient(CaverCrawlPayload.TYPE,CaverCrawlPayload.STREAM_CODEC,
                        (payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.CaverCrawlClient.accept(payload)))
                .playToClient(GoatmanScenePayload.TYPE,GoatmanScenePayload.STREAM_CODEC,
                        (payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.GoatmanClient.accept(payload)))
                .playToClient(LakePhonePayload.TYPE,LakePhonePayload.STREAM_CODEC,
                        (payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.LakePhoneClient.accept(payload)))
                .playToClient(CompanionMenuPayload.TYPE, CompanionMenuPayload.STREAM_CODEC,
                        (payload, context) -> context.enqueueWork(() -> io.github.knaitoe.theoldesthouse.client.CompanionWheel.open(payload.entityId(),payload.order())))
                .playToServer(CompanionOrderPayload.TYPE, CompanionOrderPayload.STREAM_CODEC,
                        (payload, context) -> context.enqueueWork(() -> {
                            if (context.player() instanceof net.minecraft.server.level.ServerPlayer player)
                                io.github.knaitoe.theoldesthouse.opening.CompanionOrders.command(player, payload.entityId(), payload.order());
                        }))
                .playToClient(DoorLeaksPayload.TYPE, DoorLeaksPayload.STREAM_CODEC,
                        (payload, context) -> DoorLeakClientState.accept(payload))
                .playToClient(ClapCuePayload.TYPE,ClapCuePayload.STREAM_CODEC,
                        (payload,context)->context.enqueueWork(()->io.github.knaitoe.theoldesthouse.client.ClapCueClient.accept(payload)))
                .playToClient(ClapGamePayload.TYPE, ClapGamePayload.STREAM_CODEC,
                        (payload, context) -> ClapGameClientState.accept(payload))
                .playToClient(
                        HouseSightlineStatePayload.TYPE,
                        HouseSightlineStatePayload.STREAM_CODEC,
                        (payload, context) ->
                                HouseSightlineState.set(
                                        payload.origin(),
                                        payload.revealed()
                                )
                )
                .playToClient(
                        HouseFadePayload.TYPE,
                        HouseFadePayload.STREAM_CODEC,
                        (payload, context) -> HouseFadeState.begin(payload.fadeIn(), payload.hold(), payload.fadeOut())
                )
                .playToClient(
                        HouseSealedDoorsPayload.TYPE,
                        HouseSealedDoorsPayload.STREAM_CODEC,
                        (payload, context) -> HouseRoomDoorClient.setSealed(payload.doors())
                )
                .playToClient(
                        HouseRoomDoorPayload.TYPE,
                        HouseRoomDoorPayload.STREAM_CODEC,
                        (payload, context) -> HouseRoomDoorClient.set(payload.door(), payload.present())
                )
                .playToClient(
                        HouseTransitionContextPayload.TYPE,
                        HouseTransitionContextPayload.STREAM_CODEC,
                        (payload, context) -> HouseTransitionContextState.set(payload.kind(), payload.token())
                )
                // Nothing is acknowledged back: the context and the move that
                // follows it travel on one ordered connection and are handled
                // on the client's main thread in order, so the context is
                // always in place before the dimension switch arrives.
                .playToClient(
                        HouseTransitionCancelPayload.TYPE,
                        HouseTransitionCancelPayload.STREAM_CODEC,
                        (payload, context) -> HouseTransitionContextState.clear(payload.token())
                )
                // The front and back doors: the handle turning (the view turns to the door), the client's word that its
                // held frame has lifted (the far door opens), and every open and shut drawn as a swing.
                .playToClient(
                        HouseDoorHandlePayload.TYPE,
                        HouseDoorHandlePayload.STREAM_CODEC,
                        (payload, context) -> io.github.knaitoe.theoldesthouse.client.HouseDoorHandleClient.begin(payload.token(), payload.door())
                )
                .playToServer(
                        HouseTransitionLiftedPayload.TYPE,
                        HouseTransitionLiftedPayload.STREAM_CODEC,
                        (payload, context) -> context.enqueueWork(() -> {
                            if (context.player() instanceof net.minecraft.server.level.ServerPlayer p) {
                                io.github.knaitoe.theoldesthouse.house.HouseTransitionEvents.frameLifted(p, payload.token());
                            }
                        })
                )
                .playToClient(
                        FurnitureSlidePayload.TYPE, FurnitureSlidePayload.STREAM_CODEC,
                        (payload, context) -> io.github.knaitoe.theoldesthouse.client.HouseDoorSwingClient.slide(payload.from(), payload.to())
                )
                .playToClient(
                        HouseDoorSwingPayload.TYPE,
                        HouseDoorSwingPayload.STREAM_CODEC,
                        (payload, context) -> io.github.knaitoe.theoldesthouse.client.HouseDoorSwingClient.swing(payload.door(), payload.open())
                )
                .playToClient(
                        HouseDoorShiftPayload.TYPE,
                        HouseDoorShiftPayload.STREAM_CODEC,
                        (payload, context) -> io.github.knaitoe.theoldesthouse.client.HouseDoorSwingClient.shift(payload.door())
                )
                .playToClient(
                        HouseTagPayload.TYPE,
                        HouseTagPayload.STREAM_CODEC,
                        (payload, context) -> io.github.knaitoe.theoldesthouse.client.PetNameReader.shown(payload.here())
                )
                .playToClient(
                        HotelRoomNumbersPayload.TYPE,
                        HotelRoomNumbersPayload.STREAM_CODEC,
                        (payload, context) -> HotelPlaqueClientState.set(payload.base(), payload.laps())
                );
    }
}
