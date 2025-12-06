package pokoje;

public enum RoomValues {
    BLACKHOLE(1),NIRWANA(5),REGULAR(340),TRAPPED(140),TREASURE(180),CORRIDOR(100);
    double rarity;
    RoomValues(double value) {
        this.rarity = value;
    }
    public double getWeight(){
        return this.rarity;
    }
    public void setWeight(double weight){
        this.rarity = weight;
    }
}
