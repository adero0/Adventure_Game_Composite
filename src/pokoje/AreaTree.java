package pokoje;

import java.util.Map;
import java.util.TreeMap;

public class AreaTree implements Area {
    @Override
    public void roomAction() {
        throw new IllegalStateException("AreaTree does not contain any action dummy, it's the root!");
    }

    @Override
    public String roomName() {
        return "root";
    }

    @Override
    public int getDepth() {
        throw new IllegalStateException("AreaTree does not contain a depth dummy, it's the root!");
    }

    @Override
    public int getWidth() {
        throw new IllegalStateException("AreaTree does not contain a room width");
    }

    @Override
    public RoomValues getRoomEnum() {
        throw new IllegalStateException("AreaTree does not contain a room enum");
    }

    TreeMap<Map<Integer,Integer>, Area> gameAreas = new TreeMap<>(
            (map1, map2) -> {
        Integer map1First = map1.keySet().iterator().next();
        Integer map1Second = map1.get(map1First);
        Integer map2First = map2.keySet().iterator().next();
        Integer map2Second = map2.get(map2First);
        int firstComparison = map1First.compareTo(map2First);
        if (firstComparison != 0) {
            return firstComparison;
        }
        return map1Second.compareTo(map2Second);
    });

    public void addToGameArea(int depth, int width, Area area) {
        gameAreas.put(Map.of(depth, width), area);
    }
    public TreeMap<Map<Integer,Integer>, Area> getGameAreas() {
        return gameAreas;
    }
}
