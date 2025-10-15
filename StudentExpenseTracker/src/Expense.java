import java.time.LocalDate;

abstract class Expense {
    private String description;
    private double amount;
    private String date;
    private String category;

    public Expense(String description, double amount, String category) {
        this.description = description;
        this.amount = amount;
        this.category = category;
        this.date = LocalDate.now().toString();
    }

    public Expense(String description, double amount, String category, String date) {
        this.description = description;
        this.amount = amount;
        this.category = category;
        this.date = date;
    }

    public String get_Description() { return description; }
    public double get_Amount() { return amount; }
    public String get_Date() { return date; }
    public String get_Category() { return category; }

    public abstract String get_Expense_Details();

    public String to_File_String() {
        return description + "," + amount + "," + category + "," + date;
    }
}