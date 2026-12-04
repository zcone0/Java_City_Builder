package domainpackage.model.structure;

import domainpackage.model.engine.Biome;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class StructureColorsTest {
    @Test
    public void buildCostUsesBiomeMultiplier() {
        assertEquals(100, structureColors.HOUSE.getBuildCost(Biome.PLAINS));
        assertEquals(150, structureColors.HOUSE.getBuildCost(Biome.BEACH));
        assertEquals(200, structureColors.HOUSE.getBuildCost(Biome.FOREST));
        assertEquals(0, structureColors.HOUSE.getBuildCost(Biome.OCEAN));
    }

    @Test
    public void demolitionRefundIsEightyPercentOfAdjustedCost() {
        assertEquals(160, structureColors.HOUSE.getDemolitionRefund(Biome.FOREST));
        assertEquals(12, structureColors.ROAD.getDemolitionRefund(Biome.BEACH));
    }

    @Test
    public void mediumAndHighHomesUseTownhomeAndApartmentNames() {
        assertTrue(structureColors.MEDIUM_RESIDENTIAL_HOME.getDescription()
                .toLowerCase().contains("townhome"));
        assertTrue(structureColors.HIGH_RESIDENTIAL_HOME.getDescription()
                .toLowerCase().contains("apartment"));
    }
}