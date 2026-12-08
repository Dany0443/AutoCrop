package com.danz.autocrop;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import me.shedaniel.autoconfig.AutoConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;
import java.util.function.IntConsumer;

public class ModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return SettingsScreen::new;
    }

    private static Component text(String key) {
        return Component.translatable("config.autocrop." + key);
    }

    // 26.4 changed button rendering. Use Minecraft's widgets and keep AutoConfig for file storage.
    private static final class SettingsScreen extends Screen {
        private final Screen parent;
        private final AutoCropConfig current = AutoCropConfig.get();
        private final ConfigEditor editor = new ConfigEditor(current);
        private boolean advanced;

        SettingsScreen(Screen parent) {
            super(text("title"));
            this.parent = parent;
        }

        @Override
        protected void init() {
            int columnWidth = Math.min(180, (width - 24) / 2);
            int left = width / 2 - columnWidth - 3;
            int right = width / 2 + 3;
            int top = Math.max(23, (height - 154) / 2);
            addRenderableWidget(new StringWidget(0, top - 21, width, 15,
                advanced ? text("advanced.title") : title, font));

            if (advanced) {
                var values = editor.values;
                addRenderableWidget(CycleButton.builder(
                        (AutoCropConfig.HarvestMode mode) -> Component.translatable(mode.translationKey() + ".label"),
                        values.harvestMode)
                    .withValues(AutoCropConfig.HarvestMode.MANUAL, AutoCropConfig.HarvestMode.HARVEST_RISKY)
                    .withTooltip(mode -> Tooltip.create(text("option.harvestMode.tooltip")))
                    .create(left, top, columnWidth, 20, text("option.harvestMode"),
                        (button, mode) -> values.harvestMode = mode));
                slider("replantDelayTicks", left, top + 24, columnWidth, 0, 10,
                    values.replantDelayTicks, value -> values.replantDelayTicks = value);
                slider("auraCooldownTicks", right, top + 24, columnWidth, 1, 20,
                    values.auraCooldownTicks, value -> values.auraCooldownTicks = value);
                slider("riskBatchSize", left, top + 48, columnWidth, 1, 32,
                    values.riskBatchSize, value -> values.riskBatchSize = value);
                slider("missedReplantRetryCooldownTicks", right, top + 48, columnWidth, 1, 200,
                    values.missedReplantRetryCooldownTicks, value -> values.missedReplantRetryCooldownTicks = value);
                toggle("rememberMissedReplants", left, top + 72, columnWidth,
                    values.rememberMissedReplants, value -> values.rememberMissedReplants = value);
                toggle("fillEmptyFarmland", right, top + 72, columnWidth,
                    values.fillEmptyFarmland, value -> values.fillEmptyFarmland = value);
                addRenderableWidget(Button.builder(Component.translatable("gui.back"), button -> openPage(false))
                    .bounds(width / 2 - 75, top + 111, 150, 20).build());
                return;
            }

            toggle("enabled", left, top + 24, columnWidth, editor.enabled, value -> editor.enabled = value);
            toggle("autoRefillSeeds", right, top + 24, columnWidth,
                editor.values.autoRefillSeeds, value -> editor.values.autoRefillSeeds = value);
            var preset = CycleButton.builder(
                    (AutoCropConfig.SetupPreset mode) -> Component.translatable(mode.translationKey()), editor.preset)
                .withValues(AutoCropConfig.SetupPreset.values())
                .withTooltip(mode -> Tooltip.create(Component.translatable(mode.translationKey() + ".description")))
                .create(left, top + 48, columnWidth, 20, text("option.setupPreset"),
                    (button, mode) -> editor.preset = mode);
            preset.active = !editor.manual;
            addRenderableWidget(preset);
            toggle("manualTuning", right, top + 48, columnWidth, editor.manual, value -> {
                editor.manual = value;
                rebuildWidgets();
            });
            if (editor.manual) {
                addRenderableWidget(Button.builder(text("advanced.title"), button -> openPage(true))
                    .bounds(left, top + 72, columnWidth * 2 + 6, 20)
                    .tooltip(text("advanced.description")).build());
            }
            if (AutoCropMod.keyCycleMode == null || AutoCropMod.keyCycleMode.isUnbound()) {
                var notice = new StringWidget(left, top, columnWidth * 2 + 6, 20,
                    text("keybind.missing").copy().withStyle(ChatFormatting.YELLOW), font);
                notice.setTooltip(Tooltip.create(text("keybind.missing.tooltip")));
                addRenderableWidget(notice);
            }
            addRenderableWidget(Button.builder(Component.translatable("gui.cancel"), button -> onClose())
                .bounds(left, top + 111, columnWidth, 20).build());
            addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> {
                editor.saveInto(current);
                AutoConfig.getConfigHolder(AutoCropConfig.class).save();
                onClose();
            }).bounds(right, top + 111, columnWidth, 20).build());
        }

        private void openPage(boolean manualSettings) {
            advanced = manualSettings;
            rebuildWidgets();
        }

        @Override
        public void onClose() {
            if (advanced) openPage(false);
            else minecraft.gui.setScreen(parent);
        }

        private void toggle(String key, int x, int y, int width, boolean initial, Consumer<Boolean> update) {
            addRenderableWidget(CycleButton.onOffBuilder(initial)
                .withTooltip(value -> Tooltip.create(text("option." + key + ".tooltip")))
                .create(x, y, width, 20, text("option." + key), (button, value) -> update.accept(value)));
        }

        private void slider(String key, int x, int y, int width, int min, int max, int initial, IntConsumer update) {
            var slider = new AbstractSliderButton(x, y, width, 20, Component.empty(), (initial - min) / (double) (max - min)) {
                private int selectedValue() {
                    return min + (int) Math.round(value * (max - min));
                }

                @Override protected void updateMessage() {
                    setMessage(Component.translatable("options.generic_value", text("option." + key), selectedValue()));
                }

                @Override protected void applyValue() {
                    update.accept(selectedValue());
                }

                {
                    updateMessage();
                }
            };
            slider.setTooltip(Tooltip.create(text("option." + key + ".tooltip")));
            addRenderableWidget(slider);
        }
    }
}
