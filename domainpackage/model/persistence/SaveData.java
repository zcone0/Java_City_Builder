package domainpackage.model.persistence;

import java.io.*;
import java.util.*;

import domainpackage.model.structure.structureColors;

import domainpackage.controller.GridController;
import domainpackage.controller.Point;

/**
 * The save data for all
 */
public record SaveData(long seed, int chunksWide, int chunksHigh, Map<Point, structureColors> grid) {}