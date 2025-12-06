package pokoje;

public class NirwanaRoom implements Area {
    private final int depth;
    private final int width;

    public NirwanaRoom(int depth, int width) {
        this.depth = depth;
        this.width = width;
    }

    @Override
    public void roomAction() {

    }

    @Override
    public String roomName() {
        return "[😩]";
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
        return RoomValues.NIRWANA;
    }
}
