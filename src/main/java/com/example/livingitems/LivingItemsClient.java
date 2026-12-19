package com.example.livingitems;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

public class LivingItemsClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ItemTooltipCallback.EVENT.register((stack, context, type, lines) -> {
            LivingState st = stack.get(LivingComponents.LIVING);
            if (st == null) return;

            lines.add(Text.literal("✦ Живой предмет").formatted(Formatting.LIGHT_PURPLE, Formatting.ITALIC));

            for (Affinity a : Affinity.values()) {
                int lvl = LivingData.levelFor(st.count(a));
                if (lvl <= 0) continue;
                int percent = Math.round(LivingData.SPEED_PER_LEVEL * lvl * 100);
                String extra = a == Affinity.SAND ? ", песчаный след" : "";
                lines.add(Text.literal(" " + a.title + " " + LivingData.roman(lvl)
                        + " (+" + percent + "% скорость" + extra + ")").formatted(Formatting.GOLD));
            }

            if (st.kills() > 0) {
                lines.add(Text.literal(" Побед: " + st.kills()).formatted(Formatting.RED));
            }
            if (st.wakes() > 0) {
                lines.add(Text.literal(" Пробуждений: " + st.wakes()).formatted(Formatting.DARK_PURPLE));
            }

            List<String> history = st.history();
            if (!history.isEmpty()) {
                // Обычно — 3 последние записи, с F3+H — вся история.
                int from = type.isAdvanced() ? 0 : Math.max(0, history.size() - 3);
                lines.add(Text.literal("История:").formatted(Formatting.GRAY, Formatting.UNDERLINE));
                for (int i = from; i < history.size(); i++) {
                    lines.add(Text.literal(" • " + history.get(i)).formatted(Formatting.GRAY));
                }
                if (from > 0) {
                    lines.add(Text.literal("F3+H — показать всю историю").formatted(Formatting.DARK_GRAY));
                }
            }
        });
    }
}
