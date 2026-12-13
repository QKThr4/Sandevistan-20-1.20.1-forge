package com.sandevistanmod.energy;

/**
 * No NeoForge 1.21.1 este arquivo registrava as capabilities de energia (FE) das baterias, do cabo e dos blocos de energia.
 * Na Forge 1.20.1 isso nao tem evento: a capability e fornecida pelos proprios objetos —
 * BatteryItem.initCapabilities (item), CableEntity.getCapability (cabo), EnergyBlockEntity e StorageBatteryEntity (blocos).
 * A classe fica aqui so para manter a mesma estrutura de arquivos da versao 1.21.1.
 */
public final class EnergyEvents {
    private EnergyEvents() {}
}
