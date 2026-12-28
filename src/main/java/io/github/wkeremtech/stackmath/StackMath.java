package io.github.wkeremtech.stackmath;

import com.mojang.brigadier.arguments.StringArgumentType;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;

public final class StackMath implements ClientModInitializer {
    private static final Pattern OF = Pattern.compile("(.+?)\\s+of\\s+(\\d{1,2})\\s*");
    private static double last;

    @Override
    public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) -> dispatcher.register(
                ClientCommandManager.literal("calc").then(ClientCommandManager.argument("sum", StringArgumentType.greedyString())
                        .executes(context -> {
                            try {
                                context.getSource().sendFeedback(answer(StringArgumentType.getString(context, "sum")));
                                return 1;
                            } catch (Calculator.Problem problem) {
                                context.getSource().sendError(Component.translatable("stack-math." + problem.key, problem.detail));
                                return 0;
                            }
                        }))));
    }

    public static double last() {
        return last;
    }

    private static Component answer(String text) {
        String asked = text.strip();
        int size = Calculator.STACK;
        Matcher of = OF.matcher(text);
        if (of.matches() && Integer.parseInt(of.group(2)) > 0) {
            text = of.group(1);
            size = Integer.parseInt(of.group(2));
        }
        double value = Calculator.solve(text, last);
        last = value;
        String shown = Calculator.show(value);
        MutableComponent out = Component.literal(asked + " = ").withColor(0xA8A8A8).append(Component.literal(shown).withColor(0x7CE06A));
        // Items come in whole numbers.
        if (value >= size && value == Math.rint(value)) {
            long count = (long) value;
            out.append(Component.literal("  =  ").withColor(0xA8A8A8)).append(stacks(count, size).withColor(0xFFD866));
            long box = 27L * size;
            if (count >= box) {
                out.append(Component.literal("  =  ").withColor(0xA8A8A8))
                        .append(Component.translatable("stack-math.boxes", Calculator.show(Math.round(count * 100.0 / box) / 100.0)).withColor(0xC48BFF));
            }
        }
        return out.withStyle(style -> style.withClickEvent(new ClickEvent.CopyToClipboard(shown))
                .withHoverEvent(new HoverEvent.ShowText(Component.translatable("stack-math.copy"))));
    }

    /** "12 stacks + 5", or "12 stacks" when it comes out even. */
    private static MutableComponent stacks(long count, int size) {
        MutableComponent stacks = Component.translatable("stack-math.stacks", count / size);
        return count % size == 0 ? stacks : stacks.append(" + " + count % size);
    }
}
