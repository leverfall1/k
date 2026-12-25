package com.killstreak.tracker;

import com.killstreak.audio.KillstreakSound;
import com.killstreak.config.KillstreakConfig;
import com.killstreak.hud.KillstreakHud;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableTextContent;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.Vec3d;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class KillTracker {
    private static final long TRACK_EXPIRY_MS = 12_000L;
    private static final long DEDUP_MS = 1_500L;
    private static final double HEAD_OFFSET_Y = 2.25;

    private static final Pattern FORMATTING_CODES = Pattern.compile("§[0-9a-fk-orxA-FK-ORX]");

    // Fallback regexes for custom server plugins that send plain strings instead of TranslatableTextContent.
    // Covers: EN, RU, UK, DE, FR, ES, PT, PL, IT, TR, NL, CS, SV, ZH, JA, KO, AR, ID/MS, VI
    private static final Pattern[] PASSIVE_PATTERNS = new Pattern[]{
            // Russian (RU)
            Pattern.compile("([A-Za-z0-9_]{2,16})\s+был(?:а)?\s+(?:убит|взорван|застрелен|повержен|раздавлен|задавлен|пронз[её]н|утоплен|сожж[её]н|добит)(?:а)?\s+(?:игроком\s+)?(?:\[[^\]]*\]\s*)?([A-Za-z0-9_]{2,16})", Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE),
            Pattern.compile("([A-Za-z0-9_]{2,16})\s+застрелен(?:а)?\s+(?:игроком\s+)?(?:\[[^\]]*\]\s*)?([A-Za-z0-9_]{2,16})", Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE),
            Pattern.compile("([A-Za-z0-9_]{2,16})\s+(?:взорвал(?:ся|ась)|погиб(?:ла)?|умер(?:ла)?|упал(?:а)?|утонул(?:а)?|сгорел(?:а)?).*?(?:от рук|от|из-за|убегая от|спасаясь от)\s+(?:игрока\s+)?(?:\[[^\]]*\]\s*)?([A-Za-z0-9_]{2,16})", Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE),
            // Ukrainian (UK)
            Pattern.compile("([A-Za-z0-9_]{2,16})\s+був(?:ла)?\s+(?:убитий|вбитий|вбита|підірваний|підірвана|застрелений|застрелена|повержений|розчавлений)(?:а)?\s+(?:гравцем\s+)?(?:\[[^\]]*\]\s*)?([A-Za-z0-9_]{2,16})", Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE),
            // English (EN)
            Pattern.compile("([A-Za-z0-9_]{2,16})\s+(?:was\s+)?(?:slain|shot|killed|pummeled|blown up|impaled|squished|speared|pricked|burnt|stung|withered|obliterated|eliminated|finished off|defeated|murdered)\s+by\s+(?:\[[^\]]*\]\s*)?([A-Za-z0-9_]{2,16})", Pattern.CASE_INSENSITIVE),
            Pattern.compile("([A-Za-z0-9_]{2,16})\s+(?:tried to swim in lava|fell|hit the ground too hard|drowned|walked into fire|suffocated|was doomed to fall).*?(?:to escape|whilst trying to escape|by|because of)\s+(?:\[[^\]]*\]\s*)?([A-Za-z0-9_]{2,16})", Pattern.CASE_INSENSITIVE),
            // German (DE)
            Pattern.compile("([A-Za-z0-9_]{2,16})\s+wurde\s+von\s+(?:\[[^\]]*\]\s*)?([A-Za-z0-9_]{2,16})\s+(?:erschlagen|erschossen|getötet|in die Luft gejagt|aufgespießt|zerquetscht)", Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE),
            // French (FR)
            Pattern.compile("([A-Za-z0-9_]{2,16})\s+a\s+été\s+(?:tué|abattu|explosé|empalé|écrasé|éliminé)(?:e)?\s+par\s+(?:\[[^\]]*\]\s*)?([A-Za-z0-9_]{2,16})", Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE),
            // Spanish (ES)
            Pattern.compile("([A-Za-z0-9_]{2,16})\s+(?:fue\s+)?(?:asesinado|matado|disparado|volado|empalado|aplastado|eliminado)(?:a)?\s+por\s+(?:\[[^\]]*\]\s*)?([A-Za-z0-9_]{2,16})", Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE),
            // Portuguese (PT)
            Pattern.compile("([A-Za-z0-9_]{2,16})\s+(?:foi\s+)?(?:morto|abatido|explodido|empalado|esmagado|eliminado|assassinado)(?:a)?\s+por\s+(?:\[[^\]]*\]\s*)?([A-Za-z0-9_]{2,16})", Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE),
            // Polish (PL)
            Pattern.compile("([A-Za-z0-9_]{2,16})\s+został(?:a)?\s+(?:zabity|zabita|zastrzelony|zastrzelona|wysadzony|wysadzona|przebity|zgnieciony|wyeliminowany)\s+przez\s+(?:\[[^\]]*\]\s*)?([A-Za-z0-9_]{2,16})", Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE),
            // Italian (IT)
            Pattern.compile("([A-Za-z0-9_]{2,16})\s+è\s+stato\s+(?:ucciso|colpito|fatto esplodere|impalato|schiacciato|eliminato)\s+da\s+(?:\[[^\]]*\]\s*)?([A-Za-z0-9_]{2,16})", Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE),
            // Turkish (TR)
            Pattern.compile("([A-Za-z0-9_]{2,16}),?\s+(?:\[[^\]]*\]\s*)?([A-Za-z0-9_]{2,16})\s+tarafından\s+(?:öldürüldü|vuruldu|patlatıldı|ezildi)", Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE),
            // Dutch (NL)
            Pattern.compile("([A-Za-z0-9_]{2,16})\s+is\s+(?:gedood|neergeschoten|opgeblazen|verpletterd|geëlimineerd)\s+door\s+(?:\[[^\]]*\]\s*)?([A-Za-z0-9_]{2,16})", Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE),
            // Czech (CS)
            Pattern.compile("([A-Za-z0-9_]{2,16})\s+byl(?:a)?\s+(?:zabit|zastřelen|odpálen|rozmačkán)(?:a)?\s+(?:hráčem\s+)?(?:\[[^\]]*\]\s*)?([A-Za-z0-9_]{2,16})", Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE),
            // Swedish (SV)
            Pattern.compile("([A-Za-z0-9_]{2,16})\s+(?:dödades|sköts|sprängdes|krossades)\s+av\s+(?:\[[^\]]*\]\s*)?([A-Za-z0-9_]{2,16})", Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE),
            // Indonesian / Malay (ID/MS)
            Pattern.compile("([A-Za-z0-9_]{2,16})\s+(?:dibunuh|ditembak|diledakkan|tewas)\s+oleh\s+(?:\[[^\]]*\]\s*)?([A-Za-z0-9_]{2,16})", Pattern.CASE_INSENSITIVE),
            // Vietnamese (VI)
            Pattern.compile("([A-Za-z0-9_]{2,16})\s+bị\s+(?:giết|bắn|nổ tung|nghiền nát)\s+bởi\s+(?:\[[^\]]*\]\s*)?([A-Za-z0-9_]{2,16})", Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE),
            // Chinese (ZH)
            Pattern.compile("([A-Za-z0-9_]{2,16})\s*被\s*(?:\[[^\]]*\]\s*)?([A-Za-z0-9_]{2,16})\s*(?:杀死了|击杀|炸死|射杀|杀死|击败|干掉)"),
            // Japanese (JA)
            Pattern.compile("([A-Za-z0-9_]{2,16})は(?:\[[^\]]*\]\s*)?([A-Za-z0-9_]{2,16})に(?:殺害された|撃ち抜かれた|爆破された|倒された|殺された)"),
            // Korean (KO)
            Pattern.compile("([A-Za-z0-9_]{2,16})이\(가\)\s*(?:\[[^\]]*\]\s*)?([A-Za-z0-9_]{2,16})에게\s*(?:살해당했습니다|쏘여 죽었습니다|폭파당했습니다|처치당했습니다)"),
            // Arabic (AR)
            Pattern.compile("قُتل\s+([A-Za-z0-9_]{2,16})\s+على\s+يد\s+(?:\[[^\]]*\]\s*)?([A-Za-z0-9_]{2,16})")
    };

    private static final Pattern[] ACTIVE_PATTERNS = new Pattern[]{
            // RU / UK active: "<killer> убил/взорвал/вбив <victim>"
            Pattern.compile("([A-Za-z0-9_]{2,16})\s+(?:убил|взорвал|застрелил|добил|вбив|підірвав)(?:а)?\s+(?:игрока\s+|гравця\s+)?(?:\[[^\]]*\]\s*)?([A-Za-z0-9_]{2,16})", Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE),
            // EN active: "<killer> killed/eliminated <victim>"
            Pattern.compile("([A-Za-z0-9_]{2,16})\s+(?:killed|eliminated|slayed|shot|blew up)\s+(?:\[[^\]]*\]\s*)?([A-Za-z0-9_]{2,16})", Pattern.CASE_INSENSITIVE)
    };

    private static final Map<Integer, TrackedTarget> trackedTargets = new HashMap<>();
    private static final Map<String, Vec3d> lastPlayerPositions = new HashMap<>();
    private static final Map<String, Long> recentChatKills = new HashMap<>();

    private static int streak = 0;
    private static long lastKillTimeMs = 0L;
    private static boolean wasPlayerDead = false;

    private static class TrackedTarget {
        final String name;
        final boolean isPlayer;
        final boolean isHostile;
        long attackedAtMs;
        Vec3d lastPos;
        float lastHealth;
        int lastDeathTime;

        TrackedTarget(String name, boolean isPlayer, boolean isHostile, long attackedAtMs, Vec3d lastPos, float lastHealth) {
            this.name = name;
            this.isPlayer = isPlayer;
            this.isHostile = isHostile;
            this.attackedAtMs = attackedAtMs;
            this.lastPos = lastPos;
            this.lastHealth = lastHealth;
            this.lastDeathTime = 0;
        }
    }

    public static void register() {
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
            if (world.isClient() && player == MinecraftClient.getInstance().player && entity instanceof LivingEntity living) {
                trackEntity(living);
            }
            return ActionResult.PASS;
        });

        ClientTickEvents.END_CLIENT_TICK.register(KillTracker::onClientTick);

        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (!overlay) {
                checkKillMessage(message);
            }
        });

        ClientReceiveMessageEvents.CHAT.register((message, signedMessage, sender, params, receptionTimestamp) -> {
            checkKillMessage(message);
        });

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            trackedTargets.clear();
            lastPlayerPositions.clear();
            recentChatKills.clear();
            KillstreakHud.clear();
            streak = 0;
            wasPlayerDead = false;
        });
    }

    private static void trackEntity(LivingEntity entity) {
        if (entity == MinecraftClient.getInstance().player) {
            return;
        }
        String name = stripFormatting(entity.getName().getString());
        boolean isPlayer = entity instanceof PlayerEntity;
        boolean isHostile = entity instanceof HostileEntity;
        Vec3d pos = new Vec3d(entity.getX(), entity.getY() + entity.getHeight() + 0.45, entity.getZ());
        trackedTargets.put(entity.getId(), new TrackedTarget(name, isPlayer, isHostile, System.currentTimeMillis(), pos, entity.getHealth()));
    }

    private static void onClientTick(MinecraftClient client) {
        if (client.player == null || client.world == null) {
            return;
        }

        for (PlayerEntity p : client.world.getPlayers()) {
            if (p != client.player) {
                String cleanName = stripFormatting(p.getName().getString()).toLowerCase();
                lastPlayerPositions.put(cleanName, new Vec3d(p.getX(), p.getY() + p.getHeight() + 0.45, p.getZ()));
            }
        }

        KillstreakConfig cfg = KillstreakConfig.get();

        boolean isDead = client.player.isDead() || client.player.getHealth() <= 0.0f;
        if (isDead && !wasPlayerDead && cfg.resetOnDeath) {
            streak = 0;
        }
        wasPlayerDead = isDead;

        if (cfg.resetTimeoutSeconds > 0 && streak > 0) {
            if (System.currentTimeMillis() - lastKillTimeMs > cfg.resetTimeoutSeconds * 1000L) {
                streak = 0;
            }
        }

        long now = System.currentTimeMillis();
        recentChatKills.entrySet().removeIf(e -> now - e.getValue() > DEDUP_MS);

        Iterator<Map.Entry<Integer, TrackedTarget>> it = trackedTargets.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, TrackedTarget> entry = it.next();
            TrackedTarget target = entry.getValue();
            if (now - target.attackedAtMs > TRACK_EXPIRY_MS) {
                it.remove();
                continue;
            }

            Entity entity = client.world.getEntityById(entry.getKey());
            if (entity instanceof LivingEntity living) {
                target.lastPos = new Vec3d(living.getX(), living.getY() + living.getHeight() + 0.45, living.getZ());
                target.lastHealth = living.getHealth();
                target.lastDeathTime = living.deathTime;

                boolean dead = living.isDead() || !living.isAlive() || living.getHealth() <= 0.0f || living.deathTime > 0;
                if (dead) {
                    it.remove();
                    tryTriggerFromTarget(cfg, target, now);
                }
            } else {
                boolean likelyDied = target.lastDeathTime > 0
                        || (target.lastHealth <= 6.0f && (now - target.attackedAtMs) < 3500L);
                it.remove();
                if (likelyDied) {
                    tryTriggerFromTarget(cfg, target, now);
                }
            }
        }
    }

    private static void tryTriggerFromTarget(KillstreakConfig cfg, TrackedTarget target, long now) {
        if (!matchesTargetMode(cfg.targetMode, target.isPlayer, target.isHostile)) {
            return;
        }
        String key = target.name.toLowerCase();
        if (!recentChatKills.containsKey(key)) {
            recentChatKills.put(key, now);
            triggerKill(target.name, target.lastPos);
        }
    }

    private static void checkKillMessage(Text message) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || message == null) {
            return;
        }
        KillstreakConfig cfg = KillstreakConfig.get();
        if (!cfg.enabled) {
            return;
        }
        String selfName = stripFormatting(client.player.getName().getString());
        long now = System.currentTimeMillis();

        // 1. Universal TranslatableTextContent check — works in ALL 130+ Minecraft languages!
        if (checkTranslatableKill(client, message, selfName, now)) {
            return;
        }

        // 2. Fallback multilingual regex matching for custom server plugins
        String raw = stripFormatting(message.getString()).trim();
        for (Pattern pattern : PASSIVE_PATTERNS) {
            Matcher matcher = pattern.matcher(raw);
            if (matcher.find()) {
                String victim = matcher.group(1);
                String killer = matcher.group(2);
                if (maybeTriggerChatKill(client, victim, killer, selfName, now)) {
                    return;
                }
            }
        }
        for (Pattern pattern : ACTIVE_PATTERNS) {
            Matcher matcher = pattern.matcher(raw);
            if (matcher.find()) {
                String killer = matcher.group(1);
                String victim = matcher.group(2);
                if (maybeTriggerChatKill(client, victim, killer, selfName, now)) {
                    return;
                }
            }
        }
    }

    private static boolean checkTranslatableKill(MinecraftClient client, Text message, String selfName, long now) {
        if (message.getContent() instanceof TranslatableTextContent ttc) {
            String key = ttc.getKey();
            if (key != null && (key.startsWith("death.attack.") || key.startsWith("death.fell."))) {
                Object[] args = ttc.getArgs();
                if (args != null && args.length >= 2) {
                    String victim = extractArgString(args[0]);
                    String killer = extractArgString(args[1]);
                    if (maybeTriggerChatKill(client, victim, killer, selfName, now)) {
                        return true;
                    }
                }
            }
        }
        for (Text sibling : message.getSiblings()) {
            if (checkTranslatableKill(client, sibling, selfName, now)) {
                return true;
            }
        }
        return false;
    }

    private static String extractArgString(Object arg) {
        if (arg instanceof Text t) {
            return stripFormatting(t.getString()).trim();
        }
        return arg == null ? "" : stripFormatting(arg.toString()).trim();
    }

    private static boolean maybeTriggerChatKill(MinecraftClient client, String victim, String killer, String selfName, long now) {
        if (victim.isEmpty() || killer.isEmpty()) {
            return false;
        }
        if (killer.equalsIgnoreCase(selfName) && !victim.equalsIgnoreCase(selfName)) {
            String key = victim.toLowerCase();
            if (!recentChatKills.containsKey(key)) {
                recentChatKills.put(key, now);
                Vec3d pos = findVictimPosition(client, victim);
                triggerKill(victim, pos);
            }
            return true;
        }
        return false;
    }

    private static Vec3d findVictimPosition(MinecraftClient client, String victimName) {
        if (client.world != null) {
            for (PlayerEntity p : client.world.getPlayers()) {
                String cleanName = stripFormatting(p.getName().getString());
                if (cleanName.equalsIgnoreCase(victimName)) {
                    return new Vec3d(p.getX(), p.getY() + p.getHeight() + 0.45, p.getZ());
                }
            }
        }
        return lastPlayerPositions.get(victimName.toLowerCase());
    }

    private static String stripFormatting(String s) {
        if (s == null) return "";
        return FORMATTING_CODES.matcher(s).replaceAll("");
    }

    private static boolean matchesTargetMode(KillstreakConfig.TargetMode mode, boolean isPlayer, boolean isHostile) {
        return switch (mode) {
            case PLAYERS -> isPlayer;
            case HOSTILE -> isPlayer || isHostile;
            case ALL -> true;
        };
    }

    public static void triggerKill(String victimName, Vec3d worldPos) {
        KillstreakConfig cfg = KillstreakConfig.get();
        if (!cfg.enabled) {
            return;
        }
        long now = System.currentTimeMillis();
        if (cfg.resetTimeoutSeconds > 0 && now - lastKillTimeMs > cfg.resetTimeoutSeconds * 1000L) {
            streak = 0;
        }
        streak++;
        lastKillTimeMs = now;

        String title = format(cfg.titleFormat, streak, victimName);
        String subtitle = format(cfg.subtitleFormat, streak, victimName);
        String streakLine = (cfg.showStreakLine && streak >= cfg.streakMinToShow)
                ? format(cfg.streakFormat, streak, victimName)
                : "";

        KillstreakHud.showAt(title, subtitle, streakLine, worldPos);
        KillstreakSound.playConfiguredSound();
    }

    private static String format(String template, int currentStreak, String victimName) {
        if (template == null) return "";
        return template
                .replace("{streak}", String.valueOf(currentStreak))
                .replace("{kills}", String.valueOf(currentStreak))
                .replace("{name}", victimName == null ? "" : victimName);
    }

    public static int getStreak() {
        return streak;
    }

    public static void resetStreak() {
        streak = 0;
    }
}
