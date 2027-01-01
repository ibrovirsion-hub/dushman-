package uz.armorview;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.options.KeyBinding;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import org.lwjgl.glfw.GLFW;

public class ArmorView implements ClientModInitializer {
    private static final EquipmentSlot[] SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS,
            EquipmentSlot.FEET, EquipmentSlot.MAINHAND };
    private boolean enabled = true;

    @Override
    public void onInitializeClient() {
        KeyBinding key = KeyBindingHelper.registerKeyBinding(
                new KeyBinding("Armor View", GLFW.GLFW_KEY_F10, "Armor View"));
        ClientTickEvents.END_CLIENT_TICK.register(c -> {
            while (key.wasPressed()) enabled = !enabled;
        });
        HudRenderCallback.EVENT.register(this::render);
    }

    private void render(MatrixStack matrices, float delta) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!enabled || !(mc.targetedEntity instanceof PlayerEntity)) return;
        PlayerEntity target = (PlayerEntity) mc.targetedEntity;
        if (target.isInvisible()) return;

        int x = mc.getWindow().getScaledWidth() / 2 + 15;
        int y = mc.getWindow().getScaledHeight() / 2 - 8;
        mc.textRenderer.drawWithShadow(matrices, target.getEntityName(), x, y - 11, 0xFFFFFF);
        for (EquipmentSlot slot : SLOTS) {
            ItemStack stack = target.getEquippedStack(slot);
            if (stack.isEmpty()) continue;
            mc.getItemRenderer().renderInGuiWithOverrides(stack, x, y);
            x += 18;
        }
    }
}
