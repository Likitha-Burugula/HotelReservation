package model;

public class FreeRoom extends Room {

    // Constructor sets price to 0.0 by default
    public FreeRoom(String roomNumber, RoomType roomType) {
        super(roomNumber, 0.0, roomType);
    }

    @Override
    public String toString() {
        return "FreeRoom{" +
                "Number='" + getRoomNumber() + '\'' +
                ", Price=Free" +
                ", Type=" + getRoomType() +
                '}';
    }
}
