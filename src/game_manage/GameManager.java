package game_manage;

import pokoje.*;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.StandardOpenOption;
import java.util.*;

public class GameManager {
    AreaTree areaTree = new AreaTree();
    private TreeMap<Map<Integer, Integer>, Area> tree = areaTree.getGameAreas();
    private int health;
    private int maxsize;
    private int score = 0;
    int depth = 0;
    int width = 0;
    private Scanner sc = new Scanner(System.in);

    public void setHealth(int health) {
        this.health = health;
    }

    private RoomValues randomRoom() {
        RoomValues[] values = RoomValues.values();
        int totalWeight = 0;
            RoomValues.NIRWANA.setWeight(RoomValues.NIRWANA.getWeight()*1.1);
            RoomValues.BLACKHOLE.setWeight(RoomValues.BLACKHOLE.getWeight()*1.1);
        for (RoomValues room : values) {
            totalWeight += room.getWeight();
        }
        Random random = new Random();
        int randomIndex = random.nextInt(totalWeight);
        int cumulativeWeight = 0;
        for (RoomValues room : values) {
            cumulativeWeight += room.getWeight();
            if (randomIndex < cumulativeWeight) {
                return room;
            }
        }
        throw new IllegalStateException("How could this happen?");
    }

    public void printTree() {
        for (int i = maxsize - 1; i >= 0; i--) {
            for (int j = i - 1; j >= 0; j--) {
                System.out.print(tree.get(Map.of(i, j)).getRoomEnum() + " ");
            }
            System.out.println();
        }
    }

    public void generateAll(int maxsize) {
        this.maxsize = maxsize;
        addRoomToGameTree(0, 0);
        for (int i = 1; i < maxsize; i++) {
            int width = 0;
            while (width != i) {
                System.out.println("added room with coords: " + i + " " + width);
                addRoomToGameTree(i, width);
                width++;
            }
        }
    }

    private Area generateRandomRoom(int depth, int width) {
        switch (randomRoom()) {
            case NIRWANA -> {
                return new NirwanaRoom(depth, width);
            }
            case REGULAR -> {
                return new RegularRoom(depth, width);
            }
            case TRAPPED -> {
                return new TrappedRoom(depth, width);
            }
            case CORRIDOR -> {
                return new Corridor(depth, width);
            }
            case TREASURE -> {
                return new TreasureRoom(depth, width);
            }
            case BLACKHOLE -> {
                return new BlackHoleRoom(depth, width);
            }
            case null, default -> throw new IllegalStateException("Unexpected value!!!");
        }
    }

    private void addRoomToGameTree(int depth, int width) {
        Area area = generateRandomRoom(depth, width);
        System.out.println(area.getRoomEnum());
        if (area instanceof Corridor) {
            removeRoomsForCorridor(depth, width);
        }
        tree.put(Map.of(depth, width), area);
    }

    public void removeRoomsForCorridor(int depth, int width) {
        for (int i = width; i >= 0; i--) {
            tree.remove(Map.of(depth, i));
            tree.put(Map.of(depth, i), new Corridor(depth, i));
        }
    }

    public Area findHigherRoom(int depth, int width) {
        return tree.get(Map.of(depth + 1, width));
    }

    public int getCorridorWidth(int depth) {
        for (int i = depth; i >= 0; i--) {
            if (tree.get(Map.of(depth + 1, i)).getRoomEnum() == RoomValues.CORRIDOR) {
                return i + 1;
            }
        }
        return 1;
    }


    public void start() throws IOException {
        printTree();
        Area area = tree.get(tree.firstKey());
        while (this.depth < maxsize) {
            area = performAction(area.getRoomEnum());
        }
    }
    private void doContinue() throws IOException {
        System.out.println("Do you wish to continue? (y/n)");
        String isContinueUserInput = sc.nextLine();
        if (!isContinueUserInput.equalsIgnoreCase("Y")) {
            giveUp();
        }
    }

    private Area dealWithCorridor() {
        int whereTo;
        int howManyOptions = getCorridorWidth(this.depth);
        System.out.println("You have reached a corridor! Choose one of the " + howManyOptions + " paths");
        do {
            System.out.println("Choose a number between 1 and " + howManyOptions + ".");
            while (!sc.hasNextInt()) {
                System.out.println("Please enter a valid number.");
                sc.next();
            }
            whereTo = sc.nextInt();
            sc.nextLine(); // Consume the leftover newline
        } while ((whereTo > howManyOptions) || (whereTo < 1));
        this.width = whereTo - 1;
        this.depth++;
        this.score += 100;
        return findHigherRoom(this.depth, this.width);
    }
    private Area dealWithRegular(){
        System.out.println("You have reached a regular room. How boring 🥱");
        this.depth++;
        this.score += 100;
        return findHigherRoom(this.depth, this.width);
    }

    private Area dealWithTrappedOrTreasure(RoomValues room) throws IOException {
        System.out.println("You see a chest in front of you. Would you like to open it? (y/n)");
        String doOpenChest = sc.nextLine();
        if(doOpenChest.equalsIgnoreCase("y")){
            if(room == RoomValues.TRAPPED){
                System.out.println("PSSSS... you barely escape the explosion but are severly bleeding. (-1x❤️)");
                health--;
                hasLost();
            }
            else{
                System.out.println("🪙🪙🪙... you find gold and stuff as much as you can into your pockets! (+500 score)");
                score+=500;
            }
        }
        depth++;
        return findHigherRoom(this.depth, this.width);
    }

    private void hasLost() throws IOException {
        if(health==0)
            endGame();
    }


    private Area performAction(RoomValues roomEnum) throws IOException {
        Area area = switch (roomEnum) {
            case NIRWANA -> dealWithNirwana();
            case REGULAR -> dealWithRegular();
            case TRAPPED, TREASURE -> dealWithTrappedOrTreasure(roomEnum);
            case CORRIDOR -> dealWithCorridor();
            case BLACKHOLE -> dealWithBlackhole();
            case null -> throw new IllegalStateException("Unexpected value!!!");
        };
        doContinue();
        return area;
    }

    private Area dealWithBlackhole() throws IOException {
        System.out.println("You feel an unstoppable force pull you towards it, you've entered a black hole. You can't" +
                " stop yourself from falling into it!");
        endGame();
        return null;
    }

    private void endGame() throws IOException {
        System.out.println("------------------------------------");
        System.out.println("GAME OVER! FINAL SCORE: " + score);
        System.out.println("------------------------------------");
        writeToScoresFile();
        System.exit(0);
    }

    private void writeToScoresFile() throws IOException {
        File scoresFile = new File("scores.txt");
        try(PrintWriter writer = new PrintWriter(new FileWriter(scoresFile, true))){
            writer.println("Score: " + score);
        }
    }

    private void giveUp() throws IOException {
        System.out.println("You decide you've had enough. You exit the labirynth peacefully, tracing your steps.");
        endGame();
    }

    private Area dealWithNirwana() throws IOException {
        System.out.println("You get a feeling of peace in your mind. You know you've won.");
        score+=500;
        endGame();
        return null;
    }
    public static void play(int health, int maxsize) throws IOException {
        GameManager gm = new GameManager();
        gm.setHealth(health);
        gm.generateAll(maxsize);
        gm.start();
    }
}
