import java.util.Scanner;

interface Displayable { void display(); }

class Util {
    static String pad(String s, int w) { while (s.length() < w) s = s + " "; return s; }
    static String pad(int n, int w) { return pad("" + n, w); }
}

abstract class User {
    protected String name;
    private String username, password;
    User(String n, String u, String p) { name = n; username = u; password = p; }
    boolean check(String u, String p) { return username.equalsIgnoreCase(u) && password.equals(p); }
    String getName() { return name; }
    abstract String getRole();
    abstract boolean isAdmin();
}
class Admin extends User {
    Admin(String n, String u, String p) { super(n, u, p); }
    String getRole() { return "Admin"; }
    boolean isAdmin() { return true; }
}
class Viewer extends User {
    Viewer(String n, String u, String p) { super(n, u, p); }
    String getRole() { return "Viewer"; }
    boolean isAdmin() { return false; }
}

abstract class Person implements Displayable {
    protected String name;
    protected int age;
    Person(String n, int a) { name = n; age = a; }
    String getName() { return name; }
    abstract String getRole();
}
abstract class Player extends Person {
    protected int matches, runs, wickets;
    protected String teamName = "-";
    Player(String n, int a) { super(n, a); }
    void setTeamName(String t) { teamName = t; }
    void addPerformance(int r, int w) { runs += r; wickets += w; matches++; }
    int getRuns() { return runs; }
    int getWickets() { return wickets; }
    abstract int getRating();
    public void display() {
        System.out.println(Util.pad(name, 16) + Util.pad(getRole(), 12) + Util.pad(teamName, 14)
            + Util.pad(matches, 5) + Util.pad(runs, 7) + Util.pad(wickets, 6) + getRating());
    }
}
class Batsman extends Player {
    Batsman(String n, int a) { super(n, a); }
    String getRole() { return "Batsman"; }
    int getRating() { return runs; }
}
class Bowler extends Player {
    Bowler(String n, int a) { super(n, a); }
    String getRole() { return "Bowler"; }
    int getRating() { return wickets * 25; }
}
class AllRounder extends Player {
    AllRounder(String n, int a) { super(n, a); }
    String getRole() { return "AllRounder"; }
    int getRating() { return runs + wickets * 25; }
}

class Team implements Displayable {
    static int totalTeams = 0;
    private String name;
    private Player[] squad = new Player[15];
    private int playerCount = 0;
    private int played, won, lost, tied, points;

    Team(String n) { name = n; totalTeams++; }
    String getName() { return name; }
    int getPlayerCount() { return playerCount; }
    Player getPlayer(int i) { return (i < 0 || i >= playerCount) ? null : squad[i]; }
    int getPlayed() { return played; }
    int getWon() { return won; }
    int getLost() { return lost; }
    int getTied() { return tied; }
    int getPoints() { return points; }

    boolean addPlayer(Player p) {
        if (playerCount == squad.length) return false;
        p.setTeamName(name);
        squad[playerCount++] = p;
        return true;
    }
    Player findPlayer(String n) {
        for (int i = 0; i < playerCount; i++)
            if (squad[i].getName().equalsIgnoreCase(n)) return squad[i];
        return null;
    }
    void recordWin() { played++; won++; points += 2; }
    void recordLoss() { played++; lost++; }
    void recordTie() { played++; tied++; points += 1; }

    void showSquad() {
        System.out.println("\n--- Squad of " + name + " ---");
        if (playerCount == 0) { System.out.println("No players added yet."); return; }
        System.out.println(Util.pad("Name", 16) + Util.pad("Role", 12) + Util.pad("Team", 14)
            + Util.pad("M", 5) + Util.pad("Runs", 7) + Util.pad("Wkts", 6) + "Rating");
        for (int i = 0; i < playerCount; i++) squad[i].display();
    }
    public void display() {
        System.out.println(Util.pad(name, 20) + "Players: " + Util.pad(playerCount, 4) + "Points: " + points);
    }
}

class Match implements Displayable {
    private static int counter = 0;
    private final int id;
    private Team team1, team2;
    private String venue;
    private int runs1, wickets1, runs2, wickets2;
    private boolean played = false;
    private String result = "Not played yet";

    Match(Team a, Team b) { this(a, b, "TBD"); }
    Match(Team a, Team b, String venue) { counter++; id = counter; team1 = a; team2 = b; this.venue = venue; }
    int getId() { return id; }
    boolean isPlayed() { return played; }

    void play(int r1, int w1, int r2, int w2) {
        runs1 = r1; wickets1 = w1; runs2 = r2; wickets2 = w2; played = true;
        if (r1 > r2) {
            result = team1.getName() + " won by " + (r1 - r2) + " runs";
            team1.recordWin(); team2.recordLoss();
        } else if (r2 > r1) {
            result = team2.getName() + " won by " + (10 - w2) + " wickets";
            team2.recordWin(); team1.recordLoss();
        } else {
            result = "Match tied";
            team1.recordTie(); team2.recordTie();
        }
    }
    public void display() {
        System.out.println("Match #" + id + ": " + team1.getName() + " vs " + team2.getName() + "  (Venue: " + venue + ")");
        if (played) System.out.println("   " + team1.getName() + " " + runs1 + "/" + wickets1
            + "   " + team2.getName() + " " + runs2 + "/" + wickets2);
        System.out.println("   Result: " + result);
    }
}

class Tournament {
    private String name;
    private Team[] teams = new Team[8];
    private int teamCount = 0;
    private Match[] matches = new Match[30];
    private int matchCount = 0;

    Tournament(String n) { name = n; }
    String getName() { return name; }

    Team findTeam(String n) {
        for (int i = 0; i < teamCount; i++)
            if (teams[i].getName().equalsIgnoreCase(n)) return teams[i];
        return null;
    }
    Team getTeam(int i) { return (i < 0 || i >= teamCount) ? null : teams[i]; }
    boolean addTeam(String n) {
        if (teamCount == teams.length || findTeam(n) != null) return false;
        teams[teamCount++] = new Team(n);
        return true;
    }
    boolean matchListFull() { return matchCount == matches.length; }
    void addMatch(Match m) { matches[matchCount++] = m; }
    Match findMatch(int id) {
        for (int i = 0; i < matchCount; i++)
            if (matches[i].getId() == id) return matches[i];
        return null;
    }

    void showTeams() {
        System.out.println("\n--- Teams in " + name + " (Total: " + Team.totalTeams + ") ---");
        if (teamCount == 0) { System.out.println("No teams added yet."); return; }
        for (int i = 0; i < teamCount; i++) { System.out.print((i + 1) + ". "); teams[i].display(); }
    }
    void showMatches() {
        System.out.println("\n--- Fixtures and Results ---");
        if (matchCount == 0) { System.out.println("No matches scheduled yet."); return; }
        for (int i = 0; i < matchCount; i++) matches[i].display();
    }
    void showPointsTable() {
        System.out.println("\n--- POINTS TABLE ---");
        if (teamCount == 0) { System.out.println("No teams added yet."); return; }
        Team[] t = new Team[teamCount];
        for (int i = 0; i < teamCount; i++) t[i] = teams[i];
        for (int i = 0; i < t.length - 1; i++) {
            for (int j = 0; j < t.length - 1 - i; j++) {
                boolean swap = t[j].getPoints() < t[j + 1].getPoints()
                    || (t[j].getPoints() == t[j + 1].getPoints() && t[j].getWon() < t[j + 1].getWon());
                if (swap) { Team temp = t[j]; t[j] = t[j + 1]; t[j + 1] = temp; }
            }
        }
        System.out.println(Util.pad("Pos", 5) + Util.pad("Team", 20) + Util.pad("P", 4)
            + Util.pad("W", 4) + Util.pad("L", 4) + Util.pad("T", 4) + "Pts");
        for (int i = 0; i < t.length; i++) {
            System.out.println(Util.pad(i + 1, 5) + Util.pad(t[i].getName(), 20)
                + Util.pad(t[i].getPlayed(), 4) + Util.pad(t[i].getWon(), 4)
                + Util.pad(t[i].getLost(), 4) + Util.pad(t[i].getTied(), 4) + t[i].getPoints());
        }
    }
    void showTopPerformers() {
        Player topBat = null, topBowl = null, best = null;
        for (int i = 0; i < teamCount; i++) {
            for (int j = 0; j < teams[i].getPlayerCount(); j++) {
                Player p = teams[i].getPlayer(j);
                if (topBat == null || p.getRuns() > topBat.getRuns()) topBat = p;
                if (topBowl == null || p.getWickets() > topBowl.getWickets()) topBowl = p;
                if (best == null || p.getRating() > best.getRating()) best = p;
            }
        }
        System.out.println("\n--- TOP PERFORMERS ---");
        if (best == null) { System.out.println("No players added yet."); return; }
        System.out.println("Highest run scorer : " + topBat.getName() + " (" + topBat.getRuns() + " runs)");
        System.out.println("Highest wicket taker: " + topBowl.getName() + " (" + topBowl.getWickets() + " wickets)");
        System.out.println("Best rated player   : " + best.getName() + " (rating " + best.getRating() + ")");
    }
    void searchPlayer(String n) {
        for (int i = 0; i < teamCount; i++) {
            Player p = teams[i].findPlayer(n);
            if (p != null) { System.out.println("\nPlayer found:"); p.display(); return; }
        }
        System.out.println("Player not found.");
    }
}

public class Main {
    static Scanner sc = new Scanner(System.in);
    static User[] users = {
        new Admin("Pawan Kumar", "Pawan Kumar", "2k26/CSM/93&98"),
        new Admin("Rawal Sham", "Rawal Sham", "2k26/CSM/93&98"),
        new Admin("Ahmed Khan", "admin", "admin123"),
        new Viewer("Sara Ali", "fan", "fan123")
    };

    static String readLine(String prompt) { System.out.print(prompt); return sc.nextLine().trim(); }

    static int readInt(String prompt) {
        while (true) {
            String s = readLine(prompt);
            boolean ok = s.length() > 0 && s.length() <= 6;
            for (int i = 0; i < s.length(); i++)
                if (s.charAt(i) < '0' || s.charAt(i) > '9') ok = false;
            if (ok) {
                int v = 0;
                for (int i = 0; i < s.length(); i++) v = v * 10 + (s.charAt(i) - '0');
                return v;
            }
            System.out.println("Please enter a valid whole number.");
        }
    }

    static User login() {
        System.out.println("\n===== LOGIN =====");
        for (int attempt = 1; attempt <= 3; attempt++) {
            String u = readLine("Username: ");
            String p = readLine("Password: ");
            for (int i = 0; i < users.length; i++)
                if (users[i].check(u, p)) return users[i];
            System.out.println("Wrong username or password. Attempts left: " + (3 - attempt));
        }
        return null;
    }

    static boolean needAdmin(User u) {
        if (!u.isAdmin()) { System.out.println("Access denied: this option is for Admin only."); return false; }
        return true;
    }

    static void seedData(Tournament t) {
        t.addTeam("Pakistan"); t.addTeam("India"); t.addTeam("Australia");
        Team a = t.findTeam("Pakistan");
        a.addPlayer(new Batsman("Babar Azam", 31));
        a.addPlayer(new Bowler("Shaheen Afridi", 26));
        a.addPlayer(new AllRounder("Shadab Khan", 28));
        Team b = t.findTeam("India");
        b.addPlayer(new Batsman("Virat Kohli", 38));
        b.addPlayer(new Bowler("Jasprit Bumrah", 32));
        b.addPlayer(new AllRounder("Hardik Pandya", 33));
        Team c = t.findTeam("Australia");
        c.addPlayer(new Batsman("Steve Smith", 37));
        c.addPlayer(new Bowler("Pat Cummins", 33));
        c.addPlayer(new AllRounder("Glenn Maxwell", 38));
    }

    static void addTeamUI(Tournament t) {
        String n = readLine("Team name: ");
        if (n.length() == 0) System.out.println("Name cannot be empty.");
        else if (t.addTeam(n)) System.out.println("Team added.");
        else System.out.println("Cannot add: name already exists or tournament is full (max 8 teams).");
    }

    static void addPlayerUI(Tournament t) {
        Team team = t.findTeam(readLine("Team name: "));
        if (team == null) { System.out.println("Team not found."); return; }
        String n = readLine("Player name: ");
        int age = readInt("Age (15-50): ");
        if (n.length() == 0 || age < 15 || age > 50) { System.out.println("Invalid name or age."); return; }
        int type = readInt("Type (1=Batsman, 2=Bowler, 3=AllRounder): ");
        Player p;
        if (type == 1) p = new Batsman(n, age);
        else if (type == 2) p = new Bowler(n, age);
        else if (type == 3) p = new AllRounder(n, age);
        else { System.out.println("Invalid player type."); return; }
        if (team.addPlayer(p)) System.out.println("Player added to " + team.getName() + ".");
        else System.out.println("Squad is full (max 15 players).");
    }

    static void updatePerformanceUI(Tournament t) {
        Team team = t.findTeam(readLine("Team name: "));
        if (team == null) { System.out.println("Team not found."); return; }
        Player p = team.findPlayer(readLine("Player name: "));
        if (p == null) { System.out.println("Player not found."); return; }
        int r = readInt("Runs scored in the match: ");
        int w = readInt("Wickets taken in the match: ");
        if (w > 10) { System.out.println("Wickets cannot be more than 10."); return; }
        p.addPerformance(r, w);
        System.out.println("Performance updated.");
    }

    static void scheduleMatchUI(Tournament t) {
        if (t.matchListFull()) { System.out.println("Fixture list is full."); return; }
        t.showTeams();
        int a = readInt("First team number: ");
        int b = readInt("Second team number: ");
        Team t1 = t.getTeam(a - 1), t2 = t.getTeam(b - 1);
        if (t1 == null || t2 == null || a == b) { System.out.println("Invalid team selection."); return; }
        String venue = readLine("Venue (press Enter to skip): ");
        Match m;
        if (venue.length() == 0) m = new Match(t1, t2);
        else m = new Match(t1, t2, venue);
        t.addMatch(m);
        System.out.println("Match scheduled with ID " + m.getId() + ".");
    }

    static void enterResultUI(Tournament t) {
        t.showMatches();
        Match m = t.findMatch(readInt("Match ID: "));
        if (m == null) { System.out.println("Match not found."); return; }
        if (m.isPlayed()) { System.out.println("Result already entered for this match."); return; }
        System.out.println("(First team bats first, second team chases.)");
        int r1 = readInt("First team runs: ");
        int w1 = readInt("First team wickets lost (0-10): ");
        int r2 = readInt("Second team runs: ");
        int w2 = readInt("Second team wickets lost (0-10): ");
        if (w1 > 10 || w2 > 10) { System.out.println("Wickets must be between 0 and 10."); return; }
        m.play(r1, w1, r2, w2);
        System.out.println("Result saved. Points table updated.");
    }

    static void viewSquadUI(Tournament t) {
        Team team = t.findTeam(readLine("Team name: "));
        if (team == null) System.out.println("Team not found.");
        else team.showSquad();
    }

    static void menu(User user, Tournament t) {
        boolean running = true;
        while (running) {
            System.out.println("\n===== " + t.getName() + " - MAIN MENU (" + user.getRole() + ") =====");
            if (user.isAdmin()) {
                System.out.println("1.  Add team");
                System.out.println("2.  Add player to a team");
                System.out.println("3.  Update player performance");
                System.out.println("4.  Schedule a match");
                System.out.println("5.  Enter match result");
            }
            System.out.println("6.  View all teams");
            System.out.println("7.  View team squad");
            System.out.println("8.  View fixtures and results");
            System.out.println("9.  View points table");
            System.out.println("10. View top performers");
            System.out.println("11. Search a player");
            System.out.println("0.  Logout");
            int choice = readInt("Enter choice: ");
            switch (choice) {
                case 1: if (needAdmin(user)) addTeamUI(t); break;
                case 2: if (needAdmin(user)) addPlayerUI(t); break;
                case 3: if (needAdmin(user)) updatePerformanceUI(t); break;
                case 4: if (needAdmin(user)) scheduleMatchUI(t); break;
                case 5: if (needAdmin(user)) enterResultUI(t); break;
                case 6: t.showTeams(); break;
                case 7: viewSquadUI(t); break;
                case 8: t.showMatches(); break;
                case 9: t.showPointsTable(); break;
                case 10: t.showTopPerformers(); break;
                case 11: t.searchPlayer(readLine("Player name: ")); break;
                case 0: running = false; System.out.println("Logged out."); break;
                default: System.out.println("Invalid choice. Try again.");
            }
        }
    }

    public static void main(String[] args) {
        Tournament t = new Tournament("Premier Cricket League");
        seedData(t);
        boolean again = true;
        while (again) {
            User u = login();
            if (u == null) { System.out.println("Too many wrong attempts. Program closed."); break; }
            System.out.println("\nWelcome, " + u.getName() + " (" + u.getRole() + ")");
            menu(u, t);
            again = readLine("Login again? (y/n): ").equalsIgnoreCase("y");
        }
        System.out.println("Goodbye!");
    }
}
