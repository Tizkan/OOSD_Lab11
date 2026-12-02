package bookstore.catalog;

public enum BookCategory {
    TECH("Công nghệ"),
    FICTION("Văn học"),
    BUSINESS("Kinh doanh"),
    SCIENCE("Khoa học");

    private final String displayName;

    BookCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}