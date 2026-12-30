package model;

public enum Category {
    TRANSPORT("Transport"),
    GROCERIES("Groceries"),
    ENTERTAINMENT("Entertainment"),
    CLOTHING("Clothing"),
    BILLS("Bills"),
    HEALTH("Health"),
    OTHER("Other");

    private final String label;

    Category(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}