package pokoje;

public class BlackHoleRoom implements Area {
    private final int depth;
    private final int width;

    public BlackHoleRoom(int depth,int width) {
        this.depth = depth;
        this.width = width;
    }

    @Override
    public void roomAction() {
    }

    @Override
    public String roomName() {
        return "[️🚽 SKIBIDI  TOILET WYGRALO]";
    }

    @Override
    public int getDepth() {
        return depth;
    }

    @Override
    public int getWidth() {
        return width;
    }

    @Override
    public RoomValues getRoomEnum() {
        return RoomValues.BLACKHOLE;
    }

}
