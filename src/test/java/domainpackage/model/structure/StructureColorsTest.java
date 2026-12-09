package domainpackage.model.structure;

import domainpackage.model.engine.Biome;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class StructureColorsTest {
    @Test
    public void buildCostUsesBiomeMultiplier() {
        assertEquals(150, structureColors.HOUSE.getBuildCost(Biome.PLAINS));
        assertEquals(225, structureColors.HOUSE.getBuildCost(Biome.BEACH));
        assertEquals(300, structureColors.HOUSE.getBuildCost(Biome.FOREST));
        assertEquals(0, structureColors.HOUSE.getBuildCost(Biome.OCEAN));
        assertEquals(15, structureColors.ROAD.getBuildCost(Biome.PLAINS));
        assertEquals(1500, structureColors.POWERPLANT.getBuildCost(Biome.PLAINS));
        assertEquals(1125, structureColors.HOSPITAL.getBuildCost(Biome.PLAINS));
    }

    @Test
    public void demolitionRefundIsEightyPercentOfAdjustedCost() {
        assertEquals(240, structureColors.HOUSE.getDemolitionRefund(Biome.FOREST));
        assertEquals(18, structureColors.ROAD.getDemolitionRefund(Biome.BEACH));
    }

    @Test
    public void mediumAndHighHomesUseTownhomeAndApartmentNames() {
        assertTrue(structureColors.MEDIUM_RESIDENTIAL_HOME.getDescription()
                .toLowerCase().contains("townhome"));
        assertTrue(structureColors.HIGH_RESIDENTIAL_HOME.getDescription()
                .toLowerCase().contains("apartment"));
    }
}