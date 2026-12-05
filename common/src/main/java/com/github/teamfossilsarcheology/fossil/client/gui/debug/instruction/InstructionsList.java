package com.github.teamfossilsarcheology.fossil.client.gui.debug.instruction;

import com.github.teamfossilsarcheology.fossil.client.gui.debug.DebugRenderList;
import com.github.teamfossilsarcheology.fossil.client.gui.debug.InstructionTab;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

import java.util.List;

public class InstructionsList extends DebugRenderList<Instruction> {

    public InstructionsList(Screen screen, List<Instruction> entries, Minecraft minecraft) {
        super(screen, entries, minecraft);
    }

    @Override
    protected DebugRenderList<Instruction>.ListEntry createListEntry(Instruction entry, Minecraft minecraft) {
        return new InstructionListEntry(entry, minecraft);
    }

    class InstructionListEntry extends ListEntry {

        public InstructionListEntry(Instruction entry, Minecraft minecraft) {
            super(entry, minecraft);
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            if (button == 0) {
                InstructionTab.highlightInstruction = entry;
            }
            return super.mouseClicked(mouseX, mouseY, button);
        }
    }
}
