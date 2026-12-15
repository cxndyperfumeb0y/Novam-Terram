package net.candyperfumeboy.novamterram.golemtrim;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

/** Iron golem plating: the base of the golem trim smithing recipe. Once trimmed it carries a golem_trim component. */
public class GolemPlatingItem extends Item {
    public GolemPlatingItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        GolemTrim trim = stack.get(NTGolemTrims.TRIM_COMPONENT.get());
        if (trim == null) {
            return;
        }
        lines.add(Component.translatable("item.novamterram.golem_plating.trim").withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("trim_pattern.novamterram." + trim.pattern()).withStyle(
                Style.EMPTY.withColor(TextColor.fromRgb(NTGolemTrims.colourOf(trim.material())))));
        lines.add(Component.translatable("trim_material.novamterram.golem." + trim.material()).withStyle(
                Style.EMPTY.withColor(TextColor.fromRgb(NTGolemTrims.colourOf(trim.material())))));
    }
}
