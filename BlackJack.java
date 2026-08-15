
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class BlackJack {

    private final String[] symbols = new String[]{"2","3","4","5","6","7","8","9","10","J","Q","K","A"};
    private final int[] values = new int[]{2,3,4,5,6,7,8,9,10,10,10,10,11};
    private final List<Card> gameCards;
    private final Random random = new Random();

    static class Card {
        String name;
        int value;

        public Card(String name, int value) {
            this.name = name;
            this.value = value;
        }

        @Override
        public String toString() {
            return name + "(" + value + ")";
        }
    }

    static class Player {
        String name;
        List<Card> cards = new ArrayList<>();

        public Player(String name) {
            this.name = name;
        }
    }

    public static void main(String[] args) {
        new BlackJack().run();
    }

    public BlackJack() {
        this.gameCards = createCards();
    }

    public void run() {
        var playerCountString = IO.readln("How many players: ");
        var playerCount = Integer.parseInt(playerCountString);

        var players = new ArrayList<Player>();
        for (int i = 1; i <= playerCount; i++) {
            players.add(new Player("Player " + i));
        }

        for (Player player : players) {
            playTurn(player);
        }

        showResult(players);
    }

    private void playTurn(Player player) {
        System.out.println();
        System.out.println(player.name + " it's your turn.");

        player.cards.addAll(drawCards(2));
        System.out.println("Your hand: " + player.cards + " = " + getCardValue(player));

        while (getCardValue(player) < 21 && gameCards.isEmpty() == false) {
            var answer = IO.readln("Do you want to draw more cards? (y/n): ");
            if (answer.trim().equalsIgnoreCase("y") == false) {
                break;
            }
            player.cards.add(drawCards(1).get(0));
            System.out.println("Your hand: " + player.cards + " = " + getCardValue(player));
        }

        var value = getCardValue(player);
        if (value > 21) {
            System.out.println("Bust! " + player.name + " is out with " + value + ".");
        } else {
            System.out.println(player.name + " stands with " + value + ".");
        }
    }

    private void showResult(List<Player> players) {
        System.out.println();
        System.out.println("--- Result ---");

        var bestValue = 0;
        for (Player player : players) {
            var value = getCardValue(player);
            System.out.println(player.name + ": " + player.cards + " = " + value + (value > 21 ? " (bust)" : ""));
            if (value <= 21 && value > bestValue) {
                bestValue = value;
            }
        }

        if (bestValue == 0) {
            System.out.println("Everyone is bust, nobody wins.");
            return;
        }

        var winners = new ArrayList<String>();
        for (Player player : players) {
            if (getCardValue(player) == bestValue) {
                winners.add(player.name);
            }
        }

        if (winners.size() == 1) {
            System.out.println(winners.get(0) + " wins with " + bestValue + "!");
        } else {
            System.out.println("It's a draw between " + String.join(", ", winners) + " with " + bestValue + "!");
        }
    }

    private List<Card> createCards() {
        var cards = new ArrayList<Card>();
        var suits = new String[]{"♣","♦","♥","♠"};
        for (String suit : suits) {
            for (int i = 0; i < symbols.length; i++) {
                cards.add(new Card(suit + symbols[i], values[i]));
            }
        }
        return cards;
    }

    private List<Card> drawCards(int count) {
        var drawn = new ArrayList<Card>();
        for (int i = 0; i < count && gameCards.isEmpty() == false; i++) {
            drawn.add(gameCards.remove(random.nextInt(gameCards.size())));
        }
        return drawn;
    }

    private int getCardValue(Player player) {
        var sum = 0;
        var aces = 0;
        for (Card card : player.cards) {
            sum += card.value;
            if (card.value == 11) {
                aces++;
            }
        }
        while (sum > 21 && aces > 0) {
            sum -= 10;
            aces--;
        }
        return sum;
    }
}
