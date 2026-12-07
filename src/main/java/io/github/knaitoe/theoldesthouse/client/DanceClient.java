package io.github.knaitoe.theoldesthouse.client;

import com.mojang.math.Axis;
import io.github.knaitoe.theoldesthouse.TheOldestHouse;
import io.github.knaitoe.theoldesthouse.labyrinth.BodyLoss;
import io.github.knaitoe.theoldesthouse.labyrinth.HouseReadShelter;
import io.github.knaitoe.theoldesthouse.labyrinth.LiteraryActor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * The reader's own arms in the shelter's slow dance (0.4.194). The owner: "The NPCs arms look great. The players arms are
 * still in their neutral pose, making the scene look unnatural." While one of the reader's strangers dances an arm's length in
 * front of them, the reader holds the partner at the waist, swaying with the partner's sway: on their model (seen from
 * behind, in a mirror or by anyone who sees the partner) and in their own first-person view, where both hands rest on the
 * partner's sides (0.4.769). Nothing here touches the server; the dance itself and its partner are the shelter's.
 * <p>
 * 0.4.787, the owner: "I really need you to find a way to improve the first person arm animations, for both the dance in the
 * personhood vignette and the moonwalk in tether." At arm's length the partner's waist is below the view, so a reader looking at their
 * partner saw none of their own arms, only the partner's coming at them; now the two have changed holds: the reader's arms are up on
 * the partner's shoulders, the forearms coming up from the foot of the view either side of the partner's face, and the partner's
 * hands are at the reader's waist.
 */
@EventBusSubscriber(modid = TheOldestHouse.MOD_ID, value = Dist.CLIENT)
public final class DanceClient {
    private DanceClient() {}
    /** How near a dancing stranger has to be for the reader to be holding them. */
    static final double REACH = 2.2;

    /** The stranger dancing with this player, if one is within reach. */
    public static @Nullable LiteraryActor partner(Player player) {
        if (player == null || player.level() == null) return null;
        LiteraryActor best = null;double nearest = REACH * REACH;
        for (var a : player.level().getEntitiesOfClass(LiteraryActor.class, player.getBoundingBox().inflate(REACH))) {
            if ((a.role() != LiteraryActor.READ_MAN && a.role() != LiteraryActor.READ_WOMAN) || a.gesture() != HouseReadShelter.DANCE) continue;
            if (a.owner().isPresent() && !a.owner().get().equals(player.getUUID())) continue;
            double d = a.distanceToSqr(player);
            if (d < nearest) { nearest = d;best = a; }
        }
        return best;
    }
    /** Every stranger dancing with this player within reach: one, or both of them in the dance with both. */
    static java.util.List<LiteraryActor> partners(Player player) {
        var out = new java.util.ArrayList<LiteraryActor>();
        if (player == null || player.level() == null) return out;
        for (var a : player.level().getEntitiesOfClass(LiteraryActor.class, player.getBoundingBox().inflate(REACH))) {
            if ((a.role() != LiteraryActor.READ_MAN && a.role() != LiteraryActor.READ_WOMAN) || a.gesture() != HouseReadShelter.DANCE) continue;
            if (a.owner().isPresent() && !a.owner().get().equals(player.getUUID())) continue;
            if (a.distanceToSqr(player) < REACH * REACH) out.add(a);
        }
        return out;
    }
    /** The turn the swing carries from one tick to the next (DanceWeight). */
    private static double turn;
    /**
     * 0.4.397, the owner: "the dancer in the personhood vignette needs weight, so the player swings when they move while dancing".
     * Holding a partner, the keys push the reader round them instead of walking (DanceWeight.step): the turn carries on after the
     * keys are let go, a push away leans against the partner's hands and is drawn back, and the view turns with the swing.
     */
    @SubscribeEvent public static void swing(MovementInputUpdateEvent e) {
        var mc = Minecraft.getInstance();
        if (e.getEntity() != mc.player) return;
        var player = mc.player;var held = partners(player);
        if (held.isEmpty() || player.isPassenger() || player.getAbilities().flying || player.isSpectator()) { turn = 0;return; }
        double cx = 0, cz = 0;for (var a : held) { cx += a.getX();cz += a.getZ(); }
        cx /= held.size();cz /= held.size();
        var input = e.getInput();double f = input.forwardImpulse, s = input.leftImpulse, length = Math.sqrt(f * f + s * s);
        if (length > 1) { f /= length;s /= length; }
        // The keys turned into the world, as the game turns them for walking.
        float yaw = player.getYRot() * Mth.DEG_TO_RAD;double sin = Mth.sin(yaw), cos = Mth.cos(yaw);
        var step = io.github.knaitoe.theoldesthouse.labyrinth.DanceWeight.step(player.getX(), player.getZ(), cx, cz, s * cos - f * sin, f * cos + s * sin, turn);
        turn = step.turn();
        input.forwardImpulse = input.leftImpulse = 0;input.up = input.down = input.left = input.right = false;player.setSprinting(false);
        player.setDeltaMovement(step.vx(), player.getDeltaMovement().y, step.vz());
    }
    /** The bearing from the reader to the partner at the last frame, in degrees, and how many partners it was taken from. */
    private static float bearing = Float.NaN;
    private static int held = 0;
    /**
     * 0.4.399, the owner: "dancing animation needs to be smoothed out". The view used to be turned once a tick by the swing's step,
     * and the reader's own view is not interpolated between ticks, so it turned in jerks twenty times a second. Now every frame
     * the view turns by exactly as much as the partner has gone round the reader since the last frame, taken from both of their
     * drawn (interpolated) places: the partner stays in front through a swing or a swirl, smoothly, and the mouse still looks about.
     */
    @SubscribeEvent public static void follow(RenderFrameEvent.Pre e) {
        var mc = Minecraft.getInstance();var player = mc.player;
        if (player == null || mc.isPaused()) { bearing = Float.NaN;return; }
        var partners = partners(player);
        if (partners.isEmpty() || player.isPassenger() || player.isSpectator()) { bearing = Float.NaN;held = 0;return; }
        float partial = e.getPartialTick().getGameTimeDeltaPartialTick(true);
        double cx = 0, cz = 0;for (var a : partners) { var at = a.getPosition(partial);cx += at.x;cz += at.z; }
        cx /= partners.size();cz /= partners.size();
        var me = player.getPosition(partial);
        if (Math.hypot(cx - me.x, cz - me.z) < 1e-3) return;
        float now = (float) Math.toDegrees(Math.atan2(-(cx - me.x), cz - me.z));
        if (!Float.isNaN(bearing) && held == partners.size()) {
            float turned = Mth.wrapDegrees(now - bearing);
            player.setYRot(player.getYRot() + turned);player.yRotO += turned;
        }
        bearing = now;held = partners.size();
    }
    /** The partner's sway, so the two move together. */
    static float sway(LiteraryActor partner, float partial) { return Mth.sin((partner.tickCount + partial) * .06F); }

    /** True while hand() draws the reader's own first-person arms, so pose() leaves them plain for it to place. */
    private static boolean drawingHands;

    /**
     * On the model: hands forward at the partner's waist, the arms turning with the body's sway. 0.4.769: the arms reach straight
     * out to the partner's sides (lifted to 1.05 from hanging, turned in .2) instead of meeting in front of the reader, as the
     * first-person hands now rest there; while hand() draws the first-person arms they are left at their plain pivots, unturned.
     * 0.4.787: the arms are up on the partner's shoulders (lifted to 1.85, all but straight ahead), as the first-person hands are; the
     * partner's own hands are at the reader's waist (LiteraryRenderers).
     */
    public static void pose(PlayerModel<?> model, LivingEntity entity, float age) {
        if (!(entity instanceof Player player)) return;
        if (drawingHands && player == Minecraft.getInstance().player) {
            model.rightArm.setPos(-5, 2, 0);model.leftArm.setPos(5, 2, 0);model.rightArm.setRotation(0, 0, 0);model.leftArm.setRotation(0, 0, 0);
            model.rightSleeve.copyFrom(model.rightArm);model.leftSleeve.copyFrom(model.leftArm);
            return;
        }
        var partner = partner(player);
        if (partner == null) return;
        float partial = age - entity.tickCount, sway = sway(partner, partial);
        model.body.yRot = -sway * .12F;
        model.rightArm.xRot = model.leftArm.xRot = -1.85F;
        model.rightArm.yRot = -.04F + model.body.yRot;model.leftArm.yRot = .04F + model.body.yRot;
        model.rightArm.zRot = model.leftArm.zRot = 0;
        model.rightLeg.xRot = -sway * .12F;model.leftLeg.xRot = sway * .12F;model.rightLeg.yRot = model.leftLeg.yRot = 0;
        model.rightSleeve.copyFrom(model.rightArm);model.leftSleeve.copyFrom(model.leftArm);
        model.rightPants.copyFrom(model.rightLeg);model.leftPants.copyFrom(model.leftLeg);model.jacket.copyFrom(model.body);
    }

    /** 0.4.769: the field of view the world was drawn at this frame, and the one the hands are drawn at (vanilla's 70, unchanged by the setting). */
    private static double worldFov = Double.NaN, handFov = Double.NaN;
    @SubscribeEvent(priority = EventPriority.LOWEST) public static void fov(ViewportEvent.ComputeFov e) {
        if (e.usedConfiguredFov()) worldFov = e.getFOV();else handFov = e.getFOV();
    }

    /**
     * First person: each hand rests on the partner's waist, at their side, where the partner really is this frame. 0.4.769 (the
     * owner: "The positioning/dimensions of the players hands still needs to be manipulated to look appropriate, relative to their
     * dancing partners."): the hands used to be fixed points in view space, so they stayed glued to the screen wherever the reader
     * looked and never rested on the partner; the model's own dance pose turned the arm on top of that, and they were drawn at the
     * hands' field of view of 70 whatever the world's was, so beside a wider world they came out too big. Now Reach finds the
     * partner's waist in the world (their drawn place, turn and sway) and takes it into the camera's view; each arm is drawn at the
     * player model's own size and the world's field of view, its hand on that point, running back toward the reader's elbow below
     * the view and only as long as it needs to be to leave the view. A partner swung well round, or too far, lets the hands down to
     * the reader's sides. With both strangers, each hand holds the one on its side.
     */
    @SubscribeEvent public static void hand(RenderHandEvent e) {
        var mc = Minecraft.getInstance();
        if (mc.player == null) return;
        var held = partners(mc.player);
        if (held.isEmpty()) return;
        e.setCanceled(true);
        if (e.getHand() != InteractionHand.MAIN_HAND || !(mc.getEntityRenderDispatcher().getRenderer(mc.player) instanceof PlayerRenderer renderer)) return;
        var player = mc.player;float partial = e.getPartialTick();var camera = mc.gameRenderer.getMainCamera();var eye = camera.getPosition();
        float yaw = camera.getYRot(), pitch = camera.getXRot();double size = player.getScale(), tan = viewTan(), aspect = aspect();var missing = BodyLoss.missing(player);
        for (int side : new int[]{-1, 1}) {
            if (missing == (side < 0 ? HumanoidArm.LEFT : HumanoidArm.RIGHT)) continue;
            var partner = held.get(0);
            for (var a : held) if (across(a, eye, yaw, partial) * side > across(partner, eye, yaw, partial) * side) partner = a;
            var at = partner.getPosition(partial);
            drawArm(e, renderer, player, side, Reach.of(side, eye.x, eye.y, eye.z, yaw, pitch, size, at.x, at.y, at.z, Mth.rotLerp(partial, partner.yBodyRotO, partner.yBodyRot), partner.getScale(), sway(partner, partial), held.size() > 1, tan, aspect));
        }
    }
    /** The world view's half-height at one block: the tangent of half the field of view the world was drawn at this frame. */
    static double viewTan() { return Math.tan(Math.toRadians(Double.isFinite(worldFov) ? worldFov : 70) / 2); }
    /** The window's width over its height. */
    static double aspect() { var w = Minecraft.getInstance().getWindow();return w.getWidth() / (double) Math.max(1, w.getHeight()); }
    /**
     * One of the reader's own first-person arms, drawn where {@code arm} puts it (view space at the world's field of view): the player
     * model's arm at its own size, plain (pose() leaves it unturned), its hand's tip on the point and stretched along to the arm's
     * length. 0.4.787: shared with TetherClient.
     */
    static void drawArm(RenderHandEvent e, PlayerRenderer renderer, LocalPlayer player, int side, Reach arm) {
        float partial = e.getPartialTick();double size = player.getScale(), tan = viewTan();
        // The hands are drawn at their own field of view; squeezing view space by the ratio of the two puts them where the world shows the point.
        double squeeze = Double.isFinite(worldFov) && Double.isFinite(handFov) ? Math.tan(Math.toRadians(handFov) / 2) / tan : 1;
        float tip = player.getSkin().model() == PlayerSkin.Model.SLIM ? 5.5F : 6F, s = .9375F * (float) size;
        float lagY = (player.getViewYRot(partial) - Mth.lerp(partial, player.yBobO, player.yBob)) * .1F, lagX = (player.getViewXRot(partial) - Mth.lerp(partial, player.xBobO, player.xBob)) * .1F;
        // The arm's axes: along it to the hand, its palm (the model's inner side) to the point it faces, and the thumb side square to both.
        var along = new Vector3f((float) -arm.bx(), (float) -arm.by(), (float) -arm.bz());var palm = new Vector3f((float) arm.px(), (float) arm.py(), (float) arm.pz()).mul(side);
        var turn = new Quaternionf().setFromNormalized(new Matrix3f(palm, along, new Vector3f(palm).cross(along)));
        var pose = e.getPoseStack();pose.pushPose();
        // Undo the hands' lag behind a turning view (renderHandsWithItems), so they stay where they are put through a swing.
        pose.mulPose(Axis.YP.rotationDegrees(-lagY));pose.mulPose(Axis.XP.rotationDegrees(-lagX));pose.scale((float) squeeze, (float) squeeze, 1);
        // The tip of the hand (the arm box's end, 12 pixels below its shoulder, 6 or 5.5 out from the middle) onto the point.
        pose.translate(arm.hx(), arm.hy(), arm.hz());pose.mulPose(turn);pose.scale(s, s * (float) (arm.length() / (Reach.ARM * size)), s);pose.translate(side * tip / 16, -12 / 16F, 0);
        drawingHands = true;
        try {
            if (side > 0) renderer.renderRightHand(pose, e.getMultiBufferSource(), e.getPackedLight(), player);
            else renderer.renderLeftHand(pose, e.getMultiBufferSource(), e.getPackedLight(), player);
        } finally { drawingHands = false; }
        pose.popPose();
    }
    /** How far to the right of the view a partner stands (blocks). */
    private static double across(LiteraryActor a, Vec3 eye, float yaw, float partial) {
        var at = a.getPosition(partial);double y = Math.toRadians(yaw);return -(at.x - eye.x) * Math.cos(y) - (at.z - eye.z) * Math.sin(y);
    }

    /**
     * 0.4.769: one first-person arm, in view space (the eye at the origin looking down -z, +y up, in blocks, at the world's field
     * of view): where the tip of the hand goes, the way back from it along the arm (a unit vector), how long the arm is drawn
     * from the tip, and the way its palm faces (a unit vector across the arm). Plain arithmetic, so it can be checked outside the game.
     */
    record Reach(double hx, double hy, double hz, double bx, double by, double bz, double length, double px, double py, double pz) {
        /**
         * The tip of a hand on the partner's shoulder, in the cast model's pixels (the body runs from y 0 at the neck to 12 at the hips,
         * its arms from 4 to 8 out): resting on top of the shoulder over the arm, clear of the head, its fingers a little over to the
         * back. 0.4.787: the hold was at the partner's waist, which at arm's length is below the view, so a reader looking at their
         * partner saw nothing of their own arms; now the forearms come up from the foot of the view to the partner's shoulders.
         */
        static final double HOLD_X = 6, HOLD_Y = -1.8, HOLD_Z = 1;
        /** The reader's arm as drawn: twelve pixels, at the player model's 0.9375. */
        static final double ARM = 12 / 16.0 * .9375;
        /** Where the arm runs back toward, from the eye (across, up, ahead): the elbow, low in front of the reader, so the forearm comes
         * up steeply and leaves the view soon rather than passing close by the eye. */
        static final double ELBOW_X = .3, ELBOW_Y = -.72, ELBOW_Z = .35;
        /** The hands let down at the reader's sides, from the eye (across, up, ahead). */
        static final double REST_X = .3, REST_Y = -.88, REST_Z = .22;
        /**
         * The arm's far end has to be out of the view. If that takes no more than EASY times its own length it runs back toward the
         * elbow; past that it is bent as far as it must be toward a short way out: up from the bottom of the view, as vanilla's arm
         * comes in, turning to come in from the side as the way from the bottom grows from EASY to SIDE times the arm's length. It is
         * drawn at most STRETCH times its length, past which the hand comes back along it. EDGE: half the arm's thickness, sleeve and all.
         */
        static final double EASY = 1.1, SIDE = 1.6, STRETCH = 1.4, EDGE = 2.25 / 16 * .9375;

        /**
         * The arm on {@code side} (1 right, -1 left) of a reader whose eye is at ({@code ex},{@code ey},{@code ez}) looking at
         * {@code yaw}/{@code pitch} (degrees), holding a partner standing at ({@code px},{@code py},{@code pz}) turned to
         * {@code partnerYaw}, at their own scale and sway; {@code inner}: the partner is one of two, held at their side toward the
         * reader's middle. {@code tan} and {@code aspect} are the world view's half-height at one block and its width over height.
         */
        static Reach of(int side, double ex, double ey, double ez, float yaw, float pitch, double size, double px, double py, double pz, float partnerYaw, double partnerScale, float sway, boolean inner, double tan, double aspect) {
            double yr = Math.toRadians(yaw), sy = Math.sin(yr), cy = Math.cos(yr), pr = Math.toRadians(pitch), sp = Math.sin(pr), cp = Math.cos(pr);
            // The shoulder point on the partner's body as it sways (LiteraryRenderers: body yRot sway*.12, zRot sway*.03, about the neck),
            // then into the world as LivingEntityRenderer draws the model: turned to 180 - yaw, flipped, 1.501 up, at the actor's scale.
            double turn = sway * .12, lean = sway * .03, mx = (inner ? -side : side) * HOLD_X;
            double tx = mx * Math.cos(turn) + HOLD_Z * Math.sin(turn), tz = -mx * Math.sin(turn) + HOLD_Z * Math.cos(turn);
            double lx = tx * Math.cos(lean) - HOLD_Y * Math.sin(lean), ly = tx * Math.sin(lean) + HOLD_Y * Math.cos(lean);
            double qr = Math.toRadians(partnerYaw), qs = Math.sin(qr), qc = Math.cos(qr), wx = px + partnerScale * (lx * qc + tz * qs) / 16, wy = py + partnerScale * (1.501 - ly / 16), wz = pz + partnerScale * (lx * qs - tz * qc) / 16;
            // Let down toward the reader's sides when the partner is round to one side of the view, too far or off the floor.
            double[] seen = level(px - ex, py - ey, pz - ez, sy, cy);double bearing = Math.toDegrees(Math.atan2(seen[0], seen[2]));
            double down = Math.max(ease(40, 75, Math.abs(bearing)), Math.max(ease(1.35, 1.9, Math.hypot(seen[0], seen[2])), ease(.5, 1, Math.abs(seen[1] + 1.62 * size))));
            // The reader's body faces the partner (up to 60 degrees off the view; the head may look elsewhere), or between the two of them.
            double face = Math.toRadians(inner ? 0 : Math.max(-60, Math.min(60, bearing)) * (1 - down)), fs = Math.sin(face), fc = Math.cos(face);
            double[] want = level(wx - ex, wy - ey, wz - ez, Math.sin(yr + face), Math.cos(yr + face));
            // From here on in the body's frame. Kept to sensible reaches, then let down.
            double lat = side * Math.max(-.35 * size, Math.min(.8 * size, side * want[0])), up = Math.max(-1.1 * size, Math.min(.1 * size, want[1])), ahead = Math.max(.12 * size, Math.min(1.1 * size, want[2]));
            lat += (side * REST_X * size - lat) * down;up += (REST_Y * size - up) * down;ahead += (REST_Z * size - ahead) * down;
            // The palm down on the shoulder, turned a little in toward the partner's neck; toward the reader's own side as the hand comes down.
            double nl = -side * .3, nu = -1, nf = .1, nn = Math.sqrt(nl * nl + nu * nu + nf * nf);
            nl /= nn;nu /= nn;nf /= nn;
            nl += (-side - nl) * down;nu -= nu * down;nf -= nf * down;
            double rl = side * ELBOW_X * size, ru = ELBOW_Y * size, rf = ELBOW_Z * size;
            // Turned from the body's frame to the view's level frame, then into view space (up and ahead tilt with the pitch).
            double hl = lat * fc + ahead * fs, hf = -lat * fs + ahead * fc, pl0 = nl * fc + nf * fs, pf = -nl * fs + nf * fc, el = rl * fc + rf * fs, ef = -rl * fs + rf * fc;
            return toward(side, hl, up * cp + hf * sp, up * sp - hf * cp, pl0, nu * cp + pf * sp, nu * sp - pf * cp, el, ru * cp + ef * sp, ru * sp - ef * cp, cp, sp, size, tan, aspect, STRETCH, true);
        }
        /**
         * 0.4.787: an arm with the tip of its hand at ({@code hx},{@code hy},{@code hz}) in view space, its palm facing
         * ({@code nx},{@code ny},{@code nz}), running back toward ({@code rx},{@code ry},{@code rz}), the elbow or shoulder it comes
         * from, also in view space; {@code cp} and {@code sp} are the cosine and sine of the view's pitch. Bent toward the shortest
         * way out of the view as Reach does for the dance, and drawn at most {@code stretch} times its length; with {@code sides}, a hand high in the view
         * has its arm come in from the side rather than the foot. Shared with TetherClient, whose hands hold the rail.
         */
        static Reach toward(int side, double hx, double hy, double hz, double nx, double ny, double nz, double rx, double ry, double rz, double cp, double sp, double size, double tan, double aspect, double stretch, boolean sides) {
            double[] home = unit(rx - hx, ry - hy, rz - hz);
            if (home == null) home = unit(0, -cp - sp, cp - sp);
            // The way back along the arm: toward the elbow, or bent as far as it has to be toward the shortest way out of the view:
            // straight down through its bottom edge, or, when that grows long (the hand high in the view), out through its side.
            double w = tan * aspect, nw = Math.sqrt(1 + w * w), nt = Math.sqrt(1 + tan * tan), ell = ARM * size, edge = EDGE * size;
            double[] below = {0, -1 / nt, tan / nt}, beside = {side / nw, 0, w / nw}, way = home;
            double[] gate = sides ? mix(below, beside, ease(EASY, SIDE, leave(hx, hy, hz, below[0], below[1], below[2], tan, aspect, edge) / ell)) : below;
            double out = leave(hx, hy, hz, way[0], way[1], way[2], tan, aspect, edge);
            if (out > EASY * ell) {
                double lo = 0, hi = 1;
                if (leave(hx, hy, hz, gate[0], gate[1], gate[2], tan, aspect, edge) <= EASY * ell) for (int i = 0; i < 14; i++) {
                    double mid = (lo + hi) / 2;var bent = mix(home, gate, mid);
                    if (leave(hx, hy, hz, bent[0], bent[1], bent[2], tan, aspect, edge) > EASY * ell) lo = mid;else hi = mid;
                }
                way = mix(home, gate, hi);out = leave(hx, hy, hz, way[0], way[1], way[2], tan, aspect, edge);
            }
            double bx = way[0], by = way[1], bz = way[2], length = Math.max(ell, out);
            if (length > stretch * ell) { double back = length - stretch * ell;hx += bx * back;hy += by * back;hz += bz * back;length = stretch * ell; }
            // The palm square to the arm.
            double nb = nx * bx + ny * by + nz * bz;nx -= nb * bx;ny -= nb * by;nz -= nb * bz;double pl = Math.sqrt(nx * nx + ny * ny + nz * nz);
            if (pl < 1e-3) { nx = -side;ny = cp;nz = sp;nb = nx * bx + ny * by + nz * bz;nx -= nb * bx;ny -= nb * by;nz -= nb * bz;pl = Math.max(1e-9, Math.sqrt(nx * nx + ny * ny + nz * nz)); }
            return new Reach(hx, hy, hz, bx, by, bz, length, nx / pl, ny / pl, nz / pl);
        }
        /** A world offset in the reader's level frame: across to the right of the view, up, and ahead. */
        static double[] level(double dx, double dy, double dz, double sy, double cy) { return new double[]{-dx * cy - dz * sy, dy, -dx * sy + dz * cy}; }
        /** 0 below {@code from}, 1 above {@code to}, smoothly between. */
        static double ease(double from, double to, double x) { double t = Math.max(0, Math.min(1, (x - from) / (to - from)));return t * t * (3 - 2 * t); }
        /** The vector made one long, or null if it is too short to have a way. */
        static double[] unit(double x, double y, double z) { double l = Math.sqrt(x * x + y * y + z * z);return l < 1e-6 ? null : new double[]{x / l, y / l, z / l}; }
        /** Partway ({@code t}) from one way to another, one long. */
        static double[] mix(double[] a, double[] b, double t) { var m = unit(a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t);return m == null ? b : m; }
        /**
         * How far along the ray from ({@code x},{@code y},{@code z}) going ({@code bx},{@code by},{@code bz}) (one long) it leaves
         * the view for good, or 0 if it never enters it: the view being |x| < tan*aspect*-z and |y| < tan*-z, past the near plane at
         * -z = .05. With a {@code margin}, a square of that half-width across the ray must be out of the view too.
         */
        static double leave(double x, double y, double z, double bx, double by, double bz, double tan, double aspect, double margin) {
            double lo = -1e9, hi = 1e9, w = tan * aspect;
            for (var n : new double[][]{{1, 0, w, 0}, {-1, 0, w, 0}, {0, 1, tan, 0}, {0, -1, tan, 0}, {0, 0, 1, -.05}}) {
                double len = Math.sqrt(n[0] * n[0] + n[1] * n[1] + n[2] * n[2]), rate = n[0] * bx + n[1] * by + n[2] * bz, cos = rate / len;
                // The square's corners reach at most margin * sqrt 2 times the part of the edge's normal that lies across the ray;
                // a twentieth of the margin more keeps the end off the edge itself.
                double at = n[0] * x + n[1] * y + n[2] * z - n[3] - margin * (Math.sqrt(2 * Math.max(0, 1 - cos * cos)) + .05) * len;
                if (Math.abs(rate) < 1e-12) { if (at > 0) return 0;continue; }
                if (rate > 0) hi = Math.min(hi, -at / rate);else lo = Math.max(lo, -at / rate);
            }
            return hi > lo && hi > 0 ? hi : 0;
        }
    }
}
