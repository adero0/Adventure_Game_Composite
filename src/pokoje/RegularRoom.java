package pokoje;

public class RegularRoom implements Area {
    private final int depth;
    private final int width;

    public RegularRoom(int depth, int width) {
        this.depth = depth;
        this.width = width;
    }

    @Override
    public void roomAction() {

    }

    @Override
    public String roomName() {
        return "[🥱]";
    }

    @Override
    public int getDepth() {
        return 0;
    }

    @Override
    public int getWidth() {
        return width;
    }

    @Override
    public RoomValues getRoomEnum() {
        return RoomValues.REGULAR;
    }
}
