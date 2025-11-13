package by.mebelminsk.model;

public class Product {
    private int id;
    private String name;
    private String description;
    private double price;
    private double cost;
    private int quantity;
    private String imageUrl;

    public Product() {}

    public Product(String name, String description, double price, double cost, int quantity, String imageUrl) {
        this.name = name;
        this.description = description;
        this.price = price;
        this.cost = cost;
        this.quantity = quantity;
        this.imageUrl = imageUrl;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public double getCost() { return cost; }
    public void setCost(double cost) { this.cost = cost; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public double getProfit() {
        return price - cost;
    }
}
