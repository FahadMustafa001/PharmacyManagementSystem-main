package models;

public interface ISearchable {
    String getSearchKey();
    boolean matchesSearch(String query);
}
