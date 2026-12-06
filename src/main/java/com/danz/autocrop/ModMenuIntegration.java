package com.danz.autocrop;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.AbstractConfigListEntry;
import me.shedaniel.clothconfig2.gui.entries.BooleanListEntry;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import java.util.Optional;

public class ModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return ModMenuIntegration::buildScreen;
    }

    private static Component text(String key) {
        return MinecraftCompat.text("config.autocrop." + key);
    }

    static Screen buildScreen(Screen parent) {
        return buildScreen(parent, new ConfigEditor(AutoCropConfig.get()), false);
    }

    private static Screen buildScreen(Screen parent, ConfigEditor editor, boolean stagedEdits) {
        AutoCropConfig current = AutoCropConfig.get();
        var holder = AutoConfig.getConfigHolder(AutoCropConfig.class);
        AutoCropConfig values = editor.values;
        AutoCropConfig defaults = new AutoCropConfig();
        ConfigBuilder builder = ConfigBuilder.create()
            .setParentScreen(parent)
            .setTitle(text("title"))
            .setSavingRunnable(() -> {
                editor.saveInto(current);
                holder.save();
            });
        var entries = builder.entryBuilder();
        var setup = builder.getOrCreateCategory(text("category.setup"));

        setup.addEntry(entries.startTextDescription(text("setup.description")).build());
        if (AutoCropMod.keyCycleMode == null || AutoCropMod.keyCycleMode.isUnbound()) {
            setup.addEntry(entries.startTextDescription(text("keybind.missing").copy().withStyle(ChatFormatting.YELLOW))
                .setTooltip(text("keybind.missing.tooltip"))
                .build());
        }
        setup.addEntry(entries.startBooleanToggle(text("option.enabled"), editor.enabled)
            .setDefaultValue(true)
            .setTooltip(text("option.enabled.tooltip"))
            .setSaveConsumer(value -> editor.enabled = value)
            .build());

        // Cloth Config 5 predates display requirements. Rebuild from staged values
        // when this switch changes, so manual controls appear without saving live config.
        var manual = new BooleanListEntry(text("option.manualTuning"), editor.manual,
                MinecraftCompat.text("text.cloth-config.reset_value"), () -> false,
                value -> editor.manual = value,
                () -> Optional.of(new Component[] { text("option.manualTuning.tooltip") })) {
            @Override
            public boolean isEdited() {
                // Rebuilding initializes fresh entries; retain pending-save state.
                return stagedEdits || super.isEdited();
            }

            @Override
            public void render(PoseStack matrices, int index, int y, int x, int width, int height,
                               int mouseX, int mouseY, boolean hovered, float delta) {
                super.render(matrices, index, y, x, width, height, mouseX, mouseY, hovered, delta);
                if (getValue() != editor.manual) {
                    for (Object entry : setup.getEntries()) {
                        ((AbstractConfigListEntry<?>) entry).save();
                    }
                    Minecraft.getInstance().setScreen(buildScreen(parent, editor, true));
                }
            }
        };
        var preset = entries.startEnumSelector(text("option.setupPreset"), AutoCropConfig.SetupPreset.class, editor.preset)
            .setDefaultValue(defaults.setupPreset)
            .setEnumNameProvider(value -> MinecraftCompat.text(((AutoCropConfig.SetupPreset) value).translationKey()))
            .setTooltipSupplier(value -> Optional.of(new Component[] {
                MinecraftCompat.text(value.translationKey() + ".description")
            }))

            .setSaveConsumer(value -> editor.preset = value)
            .build();
        preset.setEditable(!editor.manual);
        setup.addEntry(preset);
        setup.addEntry(entries.startBooleanToggle(text("option.autoRefillSeeds"), values.autoRefillSeeds)
            .setDefaultValue(true)
            .setTooltip(text("option.autoRefillSeeds.tooltip"))
            .setSaveConsumer(value -> values.autoRefillSeeds = value)
            .build());
        setup.addEntry(manual);

        if (editor.manual) {
            var advanced = entries.startSubCategory(text("advanced.title"))
                .setExpanded(true)

                .setTooltip(text("advanced.description"));
            advanced.add(entries.startTextDescription(text("advanced.description")).build());
            advanced.add(entries.startSelector(text("option.harvestMode"), new AutoCropConfig.HarvestMode[] {
                    AutoCropConfig.HarvestMode.MANUAL, AutoCropConfig.HarvestMode.HARVEST_RISKY
                }, values.harvestMode)
                .setNameProvider(value -> MinecraftCompat.text(value.translationKey() + ".label"))
                .setDefaultValue(defaults.harvestMode)
                .setTooltip(text("option.harvestMode.tooltip"))

                .setSaveConsumer(value -> values.harvestMode = value)
                .build());
            advanced.add(entries.startIntSlider(text("option.replantDelayTicks"), values.replantDelayTicks, 0, 10)
                .setDefaultValue(defaults.replantDelayTicks)
                .setTooltip(text("option.replantDelayTicks.tooltip"))

                .setSaveConsumer(value -> values.replantDelayTicks = value)
                .build());
            advanced.add(entries.startIntSlider(text("option.auraCooldownTicks"), values.auraCooldownTicks, 1, 20)
                .setDefaultValue(defaults.auraCooldownTicks)
                .setTooltip(text("option.auraCooldownTicks.tooltip"))

                .setSaveConsumer(value -> values.auraCooldownTicks = value)
                .build());
            advanced.add(entries.startIntSlider(text("option.riskBatchSize"), values.riskBatchSize, 1, 32)
                .setDefaultValue(defaults.riskBatchSize)
                .setTooltip(text("option.riskBatchSize.tooltip"))

                .setSaveConsumer(value -> values.riskBatchSize = value)
                .build());
            advanced.add(entries.startBooleanToggle(text("option.rememberMissedReplants"), values.rememberMissedReplants)
                .setDefaultValue(defaults.rememberMissedReplants)
                .setTooltip(text("option.rememberMissedReplants.tooltip"))

                .setSaveConsumer(value -> values.rememberMissedReplants = value)
                .build());
            advanced.add(entries.startIntSlider(text("option.missedReplantRetryCooldownTicks"), values.missedReplantRetryCooldownTicks, 1, 200)
                .setDefaultValue(defaults.missedReplantRetryCooldownTicks)
                .setTooltip(text("option.missedReplantRetryCooldownTicks.tooltip"))

                .setSaveConsumer(value -> values.missedReplantRetryCooldownTicks = value)
                .build());
            advanced.add(entries.startBooleanToggle(text("option.fillEmptyFarmland"), values.fillEmptyFarmland)
                .setDefaultValue(false)
                .setTooltip(text("option.fillEmptyFarmland.tooltip"))

                .setSaveConsumer(value -> values.fillEmptyFarmland = value)
                .build());
            setup.addEntry(advanced.build());
        }
        return builder.build();
    }
}
