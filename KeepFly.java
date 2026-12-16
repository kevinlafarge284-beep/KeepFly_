package com.example.keepfly;

import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.ChatComponentText;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;

/**
 * KeepFly : empêche le client de couper le vol quand on touche le sol.
 * Ne donne PAS le droit de voler : il faut que le serveur t'ait déjà autorisé
 * (capabilities.allowFlying). Touche K : active/désactive le mod
 * (désactivé = atterrissage normal).
 */
@Mod(modid = KeepFly.MODID, name = "KeepFly", version = "1.0",
     clientSideOnly = true, acceptedMinecraftVersions = "[1.8.9]")
public class KeepFly {
    public static final String MODID = "keepfly";

    private final Minecraft mc = Minecraft.getMinecraft();
    private KeyBinding toggleKey;
    private boolean enabled = true;
    private boolean wasFlying = false;

    @EventHandler
    public void init(FMLInitializationEvent event) {
        toggleKey = new KeyBinding("Activer/désactiver KeepFly", Keyboard.KEY_K, "KeepFly");
        ClientRegistry.registerKeyBinding(toggleKey);
        // En 1.8.9, les events de tick et de clavier passent par le bus FML
        FMLCommonHandler.instance().bus().register(this);
    }

    @SubscribeEvent
    public void onKey(InputEvent.KeyInputEvent event) {
        if (toggleKey.isPressed()) {
            enabled = !enabled;
            if (mc.thePlayer != null) {
                mc.thePlayer.addChatMessage(new ChatComponentText(
                        "[KeepFly] " + (enabled ? "activé" : "désactivé")));
            }
        }
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        EntityPlayerSP player = mc.thePlayer;
        if (player == null) {
            wasFlying = false;
            return;
        }

        if (event.phase == TickEvent.Phase.START) {
            // État du vol avant que le jeu ne le recalcule ce tick
            wasFlying = player.capabilities.isFlying;
            return;
        }

        // Phase END : le jeu vient peut-être de couper le vol parce qu'on est au sol
        if (enabled
                && wasFlying
                && !player.capabilities.isFlying
                && player.capabilities.allowFlying   // seulement si le serveur autorise le vol
                && player.onGround
                && !player.isSpectator()) {
            player.capabilities.isFlying = true;
            player.sendPlayerAbilities();             // prévient le serveur, comme le fait vanilla
        }
    }
}
