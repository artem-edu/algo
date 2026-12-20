package programs;

import com.battle.heroes.army.Unit;
import com.battle.heroes.army.programs.Edge;
import com.battle.heroes.army.programs.UnitTargetPathFinder;

import java.util.*;

public class UnitTargetPathFinderImpl implements UnitTargetPathFinder {
    private static final int WIDTH = 27;
    private static final int HEIGHT = 21;

    @Override
    public List<Edge> getTargetPath(Unit attackUnit, Unit targetUnit, List<Unit> existingUnitList) {
        int startX = attackUnit.getxCoordinate();
        int startY = attackUnit.getyCoordinate();
        int targetX = targetUnit.getxCoordinate();
        int targetY = targetUnit.getyCoordinate();

        if (!inside(startX, startY) || !inside(targetX, targetY)) {
            return Collections.emptyList();
        }

        boolean[][] blocked = new boolean[WIDTH][HEIGHT];
        for (Unit unit : existingUnitList) {
            if (unit.isAlive()) {
                int x = unit.getxCoordinate();
                int y = unit.getyCoordinate();
                if (inside(x, y)) {
                    blocked[x][y] = true;
                }
            }
        }
        blocked[startX][startY] = false;
        blocked[targetX][targetY] = false;

        int[][] previous = new int[WIDTH][HEIGHT];
        for (int[] column : previous) {
            Arrays.fill(column, -1);
        }
        int start = startX * HEIGHT + startY;
        previous[startX][startY] = start;

        Queue<Integer> queue = new ArrayDeque<>();
        queue.add(start);
        while (!queue.isEmpty()) {
            int cell = queue.remove();
            int x = cell / HEIGHT;
            int y = cell % HEIGHT;

            if (x == targetX && y == targetY) {
                List<Edge> path = new ArrayList<>();
                while (cell != start) {
                    int pathX = cell / HEIGHT;
                    int pathY = cell % HEIGHT;
                    path.add(new Edge(pathX, pathY));
                    cell = previous[pathX][pathY];
                }
                path.add(new Edge(startX, startY));
                Collections.reverse(path);
                return path;
            }

            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    if (dx == 0 && dy == 0) {
                        continue;
                    }
                    int nextX = x + dx;
                    int nextY = y + dy;
                    if (inside(nextX, nextY) && !blocked[nextX][nextY]
                            && previous[nextX][nextY] == -1) {
                        previous[nextX][nextY] = cell;
                        queue.add(nextX * HEIGHT + nextY);
                    }
                }
            }
        }
        return Collections.emptyList();
    }

    private boolean inside(int x, int y) {
        return x >= 0 && x < WIDTH && y >= 0 && y < HEIGHT;
    }
}
