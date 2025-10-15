class Regular_Expense extends Expense {
    public Regular_Expense(String description, double amount, String category) {
        super(description, amount, category);
    }

    public Regular_Expense(String description, double amount, String category, String date) {
        super(description, amount, category, date);
    }

    @Override
    public String get_Expense_Details() {
        return String.format("| %-20s | $%-8.2f | %-12s | %-12s |",
                get_Description().length() > 20 ? get_Description().substring(0, 17) + "..." : get_Description(),
                get_Amount(), get_Category(), get_Date());
    }
}