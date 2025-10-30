import java.util.*;

public class MiniTwitter {

    // ---------- Tweet Class ----------
    static class Tweet {
        private String author;
        private String content;
        private Date timestamp;
        private Set<String> likes = new HashSet<>();

        public Tweet(String author, String content) {
            this.author = author;
            this.content = content;
            this.timestamp = new Date();
        }

        public String getAuthor() {
            return author;
        }

        public String getContent() {
            return content;
        }

        public String getFormattedTimestamp() {
            return timestamp.toString();
        }

        public void like(String username) {
            likes.add(username);
        }

        public int getLikeCount() {
            return likes.size();
        }

        @Override
        public String toString() {
            return author + ": " + content + " (" + getLikeCount() + " likes, " + getFormattedTimestamp() + ")";
        }
    }

    // ---------- User Class ----------
    static class User {
        private String username;
        private String password;
        private String bio = "Hello! I'm using MiniTwitter.";
        private Set<String> following = new HashSet<>();
        private Set<String> followers = new HashSet<>();
        private List<Tweet> tweets = new ArrayList<>();

        public User(String username, String password) {
            this.username = username;
            this.password = password;
        }

        public String getUsername() {
            return username;
        }

        public boolean checkPassword(String password) {
            return this.password.equals(password);
        }

        public void follow(User other) {
            if (other.username.equals(this.username)) {
                System.out.println("You can't follow yourself!");
                return;
            }
            if (following.add(other.username)) {
                other.followers.add(this.username);
                System.out.println("You are now following " + other.username);
            } else {
                System.out.println("You already follow " + other.username);
            }
        }

        public void unfollow(User other) {
            if (following.remove(other.username)) {
                other.followers.remove(this.username);
                System.out.println("Unfollowed " + other.username);
            } else {
                System.out.println("You don't follow " + other.username);
            }
        }

        public Set<String> getFollowing() {
            return following;
        }

        public Set<String> getFollowers() {
            return followers;
        }

        public void postTweet(String content) {
            tweets.add(new Tweet(username, content));
            System.out.println("Tweet posted!");
        }

        public List<Tweet> getTweets() {
            return tweets;
        }

        public void setBio(String bio) {
            this.bio = bio;
        }

        public String getBio() {
            return bio;
        }
    }

    // ---------- MiniTwitter Main App ----------
    private Map<String, User> users = new HashMap<>();
    private User currentUser = null;
    private Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        new MiniTwitter().run();
    }

    public void run() {
        while (true) {
            System.out.println("\n===== Mini Twitter =====");
            if (currentUser != null)
                System.out.println("Logged in as: @" + currentUser.getUsername());
            System.out.println("1. Create Account");
            System.out.println("2. Login");
            System.out.println("3. Logout");
            System.out.println("4. Post Tweet");
            System.out.println("5. View My Tweets");
            System.out.println("6. View Feed");
            System.out.println("7. Follow User");
            System.out.println("8. Unfollow User");
            System.out.println("9. View Following & Followers");
            System.out.println("10. Edit Bio");
            System.out.println("11. View User Profile");
            System.out.println("12. Exit");

            System.out.print("Choose: ");
            String choice = scanner.nextLine();

            switch (choice) {
                case "1": createAccount(); break;
                case "2": login(); break;
                case "3": logout(); break;
                case "4": postTweet(); break;
                case "5": viewMyTweets(); break;
                case "6": viewFeed(); break;
                case "7": followUser(); break;
                case "8": unfollowUser(); break;
                case "9": viewConnections(); break;
                case "10": editBio(); break;
                case "11": viewProfile(); break;
                case "12": System.out.println("Goodbye!"); return;
                default: System.out.println("Invalid choice.");
            }
        }
    }

    // ---------- Helper Methods ----------

    private void createAccount() {
        System.out.print("Enter username: ");
        String username = scanner.nextLine();
        if (users.containsKey(username)) {
            System.out.println("Username already exists.");
            return;
        }
        System.out.print("Enter password: ");
        String password = scanner.nextLine();
        users.put(username, new User(username, password));
        System.out.println("Account created for @" + username);
    }

    private void login() {
        System.out.print("Username: ");
        String username = scanner.nextLine();
        User user = users.get(username);
        if (user == null) {
            System.out.println("User not found.");
            return;
        }
        System.out.print("Password: ");
        String password = scanner.nextLine();
        if (user.checkPassword(password)) {
            currentUser = user;
            System.out.println("Welcome back, @" + username + "!");
        } else {
            System.out.println("Incorrect password.");
        }
    }

    private void logout() {
        if (!isLoggedIn()) return;
        currentUser = null;
        System.out.println("Logged out.");
    }

    private void postTweet() {
        if (!isLoggedIn()) return;
        System.out.print("Enter tweet content: ");
        String content = scanner.nextLine();
        if (content.isBlank()) {
            System.out.println("Tweet cannot be empty!");
            return;
        }
        currentUser.postTweet(content);
    }

    private void viewMyTweets() {
        if (!isLoggedIn()) return;
        List<Tweet> tweets = currentUser.getTweets();
        if (tweets.isEmpty()) {
            System.out.println("You haven't tweeted yet.");
            return;
        }
        System.out.println("\n--- Your Tweets ---");
        for (Tweet t : tweets) System.out.println(t);
    }

    private void viewFeed() {
        if (!isLoggedIn()) return;
        System.out.println("\n--- Your Feed ---");
        boolean found = false;
        for (String followed : currentUser.getFollowing()) {
            User u = users.get(followed);
            if (u == null) continue;
            for (Tweet t : u.getTweets()) {
                System.out.println(t);
                found = true;
            }
        }
        if (!found) System.out.println("No tweets from people you follow yet.");
    }

    private void followUser() {
        if (!isLoggedIn()) return;
        System.out.print("Enter username to follow: ");
        String username = scanner.nextLine();
        User other = users.get(username);
        if (other == null) {
            System.out.println("User not found.");
            return;
        }
        currentUser.follow(other);
    }

    private void unfollowUser() {
        if (!isLoggedIn()) return;
        System.out.print("Enter username to unfollow: ");
        String username = scanner.nextLine();
        User other = users.get(username);
        if (other == null) {
            System.out.println("User not found.");
            return;
        }
        currentUser.unfollow(other);
    }

    private void viewConnections() {
        if (!isLoggedIn()) return;
        System.out.println("\n--- Following ---");
        if (currentUser.getFollowing().isEmpty()) System.out.println("(none)");
        else currentUser.getFollowing().forEach(u -> System.out.println("- " + u));

        System.out.println("\n--- Followers ---");
        if (currentUser.getFollowers().isEmpty()) System.out.println("(none)");
        else currentUser.getFollowers().forEach(u -> System.out.println("- " + u));
    }

    private void editBio() {
        if (!isLoggedIn()) return;
        System.out.print("Enter new bio: ");
        String bio = scanner.nextLine();
        currentUser.setBio(bio);
        System.out.println("Bio updated!");
    }

    private void viewProfile() {
        System.out.print("Enter username: ");
        String username = scanner.nextLine();
        User user = users.get(username);
        if (user == null) {
            System.out.println("User not found.");
            return;
        }
        System.out.println("\n@" + user.getUsername());
        System.out.println("Bio: " + user.getBio());
        System.out.println("Followers: " + user.getFollowers().size() + " | Following: " + user.getFollowing().size());
        System.out.println("--- Recent Tweets ---");
        for (Tweet t : user.getTweets()) System.out.println(t);
    }

    private boolean isLoggedIn() {
        if (currentUser == null) {
            System.out.println("Please log in first.");
            return false;
        }
        return true;
    }
}
