package proj;

import java.util.*;
import java.io.*;

class Player {

    int id;
    String name;
    int score;
    int level;

    int kills;
    int matchesPlayed;
    int wins;
    int mvpCount;

    double kdRatio;
    String rank;
    String clan;

    Player(int id, String name, int score, int level) {

        this.id = id;
        this.name = name;
        this.score = score;
        this.level = level;

        kills = 0;
        matchesPlayed = 0;
        wins = 0;
        mvpCount = 0;

        kdRatio = 0.0;
        rank = "Bronze";
        clan = "No Clan";
    }

    void updateKD() {
        if (matchesPlayed > 0)
            kdRatio = (double) kills / matchesPlayed;
    }

    void updateRank() {

        if (score >= 5000)
            rank = "Grandmaster";
        else if (score >= 4000)
            rank = "Heroic";
        else if (score >= 3000)
            rank = "Diamond";
        else if (score >= 2000)
            rank = "Platinum";
        else if (score >= 1000)
            rank = "Gold";
        else
            rank = "Bronze";
    }

    public String toString() {

        return id + " | " + name +
                " | Score: " + score +
                " | Rank: " + rank +
                " | Kills: " + kills +
                " | Wins: " + wins +
                " | Clan: " + clan +
                " | MVP: " + mvpCount +
                " | KD: " + String.format("%.2f", kdRatio);
    }
}

public class GameLeaderboard {

    static HashMap<Integer, Player> players = new HashMap<>();
    static Scanner sc = new Scanner(System.in);

    static final String FILE_NAME = "players.txt";

    // Add Player
    static void addPlayer() {

        System.out.print("Enter Player ID: ");
        int id = sc.nextInt();
        sc.nextLine();

        if (players.containsKey(id)) {
            System.out.println("Player ID already exists.");
            return;
        }

        System.out.print("Enter Player Name: ");
        String name = sc.nextLine();

        System.out.print("Enter Score: ");
        int score = sc.nextInt();

        System.out.print("Enter Level: ");
        int level = sc.nextInt();

        Player p = new Player(id, name, score, level);
        players.put(id, p);

        System.out.println("Player added successfully!");
    }

    // Get Player
    static Player getPlayer(int id) {
        return players.get(id);
    }

    // Record Match
    static void recordMatch() {

        System.out.print("Enter Player ID: ");
        int id = sc.nextInt();

        Player p = getPlayer(id);

        if (p == null) {
            System.out.println("Player not found.");
            return;
        }

        System.out.print("Enter Kills: ");
        int kills = sc.nextInt();

        System.out.print("Did player win? (true/false): ");
        boolean win = sc.nextBoolean();

        p.matchesPlayed++;
        p.kills += kills;

        if (win) {
            p.wins++;
            p.score += 200;
        } else {
            p.score += 50;
        }

        p.updateKD();
        p.updateRank();

        System.out.println("Match recorded successfully.");
    }

    // Declare MVP
    static void declareMVP() {

        System.out.print("Enter Player ID: ");
        int id = sc.nextInt();

        Player p = getPlayer(id);

        if (p == null) {
            System.out.println("Player not found.");
            return;
        }

        p.mvpCount++;
        p.score += 100;
        p.updateRank();

        System.out.println(p.name + " is MVP of the match!");
    }

    // Join Clan
    static void joinClan() {

        System.out.print("Enter Player ID: ");
        int id = sc.nextInt();
        sc.nextLine();

        Player p = getPlayer(id);

        if (p == null) {
            System.out.println("Player not found.");
            return;
        }

        System.out.print("Enter Clan Name: ");
        String clan = sc.nextLine();

        p.clan = clan;

        System.out.println("Clan joined successfully.");
    }

    // Display Players
    static void displayPlayers() {

        if (players.isEmpty()) {
            System.out.println("No players available.");
            return;
        }

        for (Player p : players.values()) {
            System.out.println(p);
        }
    }

    // Leaderboard
    static void showLeaderboard() {

        if (players.isEmpty()) {
            System.out.println("No players available.");
            return;
        }

        ArrayList<Player> leaderboard = new ArrayList<>(players.values());

        Collections.sort(leaderboard, (a, b) -> b.score - a.score);

        System.out.println("\n===== LEADERBOARD =====");

        int rank = 1;

        for (Player p : leaderboard) {
            System.out.println(rank + ". " + p);
            rank++;
        }
    }

    // Save Players to File
    static void savePlayersToFile() {

        try {
            BufferedWriter bw = new BufferedWriter(new FileWriter(FILE_NAME));

            for (Player p : players.values()) {

                bw.write(p.id + "," +
                        p.name + "," +
                        p.score + "," +
                        p.level + "," +
                        p.kills + "," +
                        p.matchesPlayed + "," +
                        p.wins + "," +
                        p.mvpCount + "," +
                        p.kdRatio + "," +
                        p.rank + "," +
                        p.clan);

                bw.newLine();
            }

            bw.close();
            System.out.println("Players saved to file.");

        } catch (IOException e) {
            System.out.println("Error saving file.");
        }
    }

    // Load Players from File
    static void loadPlayersFromFile() {

        try {

            File file = new File(FILE_NAME);

            if (!file.exists())
                return;

            BufferedReader br = new BufferedReader(new FileReader(file));

            String line;

            while ((line = br.readLine()) != null) {

                String[] data = line.split(",");

                int id = Integer.parseInt(data[0]);
                String name = data[1];
                int score = Integer.parseInt(data[2]);
                int level = Integer.parseInt(data[3]);

                Player p = new Player(id, name, score, level);

                p.kills = Integer.parseInt(data[4]);
                p.matchesPlayed = Integer.parseInt(data[5]);
                p.wins = Integer.parseInt(data[6]);
                p.mvpCount = Integer.parseInt(data[7]);
                p.kdRatio = Double.parseDouble(data[8]);
                p.rank = data[9];
                p.clan = data[10];

                players.put(id, p);
            }

            br.close();

            System.out.println("Players loaded from file.");

        } catch (Exception e) {
            System.out.println("Error loading file.");
        }
    }

    public static void main(String[] args) {

        loadPlayersFromFile();

        int choice;

        do {

            System.out.println("\n===== GAME LEADERBOARD SYSTEM =====");
            System.out.println("1. Add Player");
            System.out.println("2. Record Match");
            System.out.println("3. Declare MVP");
            System.out.println("4. Join Clan");
            System.out.println("5. Show Players");
            System.out.println("6. Show Leaderboard");
            System.out.println("7. Exit");

            System.out.print("Enter choice: ");
            choice = sc.nextInt();

            switch (choice) {

                case 1:
                    addPlayer();
                    break;

                case 2:
                    recordMatch();
                    break;

                case 3:
                    declareMVP();
                    break;

                case 4:
                    joinClan();
                    break;

                case 5:
                    displayPlayers();
                    break;

                case 6:
                    showLeaderboard();
                    break;

                case 7:
                    savePlayersToFile();
                    System.out.println("Exiting...");
                    break;

                default:
                    System.out.println("Invalid choice.");
            }

        } while (choice != 7);
    }
}