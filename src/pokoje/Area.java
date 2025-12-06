package pokoje;

public interface Area {
    void roomAction();
    String roomName();
    int getDepth();
    int getWidth();
    RoomValues getRoomEnum();
}
