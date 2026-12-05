package com.mrcrayfish.furniture.refurbished.client.electricity;

import com.mojang.renderpearl.api.commands.RenderPass;

public interface ElectricityPhaseExecutor
{
    boolean refurbished_furniture$hasElectricity();

    void refurbished_furniture$executeElectricity(RenderPass renderPass);
}
